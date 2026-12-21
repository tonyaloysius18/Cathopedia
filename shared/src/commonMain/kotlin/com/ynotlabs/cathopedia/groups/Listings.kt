package com.ynotlabs.cathopedia.groups

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.Direction
import dev.gitlive.firebase.firestore.firestore

/**
 * Public pilgrimages: a group leader asks for a listing, an administrator checks the organiser, and only then
 * does it show to everyone. The app never takes bookings or payments; "Contact" opens the organiser's own site or email.
 */
object Listings {
    const val MAX_TEXT = 1200
    private val db get() = Firebase.firestore
    private fun listings() = db.collection("listings")
    private fun reports() = db.collection("reports")

    /** Approved pilgrimages that have not ended yet, soonest first. Filtering by place and language happens on the phone. */
    suspend fun approved(today: String): List<ListingDoc> =
        listings().where { "status" equalTo ListingStatus.APPROVED }
            .orderBy("start", Direction.ASCENDING)
            .limit(200)
            .get().documents.map { it.data(ListingDoc.serializer()) }
            .filter { it.endIsoOnOrAfter(today) }

    suspend fun forGroup(groupId: String): ListingDoc? = runCatching {
        val snap = listings().document(groupId).get()
        if (snap.exists) snap.data(ListingDoc.serializer()) else null
    }.getOrNull()

    /** Sends a listing for review. Changing an approved one sends it back for review. */
    suspend fun submit(listing: ListingDoc) {
        val uid = PilgrimAccount.uid ?: error("Not signed in")
        listings().document(listing.id).set(
            listing.copy(
                ownerId = uid,
                name = listing.name.trim().take(80),
                place = listing.place.trim().take(120),
                organiser = listing.organiser.trim().take(120),
                parish = listing.parish.trim().take(120),
                contact = listing.contact.trim().take(200),
                description = listing.description.trim().take(MAX_TEXT),
                status = ListingStatus.PENDING,
                note = "",
                submittedAt = nowMillis(),
                reviewedAt = 0,
            ),
        )
    }

    suspend fun withdraw(groupId: String) = listings().document(groupId).delete()

    suspend fun report(kind: String, targetId: String, groupId: String, text: String, reason: String) {
        val id = newId()
        reports().document(id).set(
            ReportDoc(id, kind, targetId, groupId, text.take(MAX_TEXT), reason.trim().take(500), PilgrimAccount.uid.orEmpty(), nowMillis()),
        )
    }

    // ---- Administrators only; the rules refuse these for anyone not in admins/ ----

    suspend fun isAdmin(): Boolean {
        val uid = PilgrimAccount.uid ?: return false
        return runCatching { db.collection("admins").document(uid).get().exists }.getOrDefault(false)
    }

    suspend fun pending(): List<ListingDoc> =
        listings().where { "status" equalTo ListingStatus.PENDING }.get().documents
            .map { it.data(ListingDoc.serializer()) }.sortedBy { it.submittedAt }

    suspend fun review(id: String, approve: Boolean, note: String) {
        listings().document(id).update(
            "status" to (if (approve) ListingStatus.APPROVED else ListingStatus.REJECTED),
            "note" to note.trim().take(500),
            "reviewedAt" to nowMillis(),
        )
    }

    suspend fun openReports(): List<ReportDoc> =
        reports().orderBy("createdAt", Direction.DESCENDING).limit(100).get().documents.map { it.data(ReportDoc.serializer()) }

    suspend fun closeReport(id: String) = reports().document(id).delete()
}

/** True when the pilgrimage's last day is on or after [today] (both YYYY-MM-DD). */
internal fun ListingDoc.endIsoOnOrAfter(today: String): Boolean = runCatching {
    val end = kotlinx.datetime.LocalDate.parse(start).plusDays(days - 1)
    end.toString() >= today
}.getOrDefault(false)

private fun kotlinx.datetime.LocalDate.plusDays(n: Int): kotlinx.datetime.LocalDate =
    kotlinx.datetime.LocalDate.fromEpochDays(toEpochDays() + n)
