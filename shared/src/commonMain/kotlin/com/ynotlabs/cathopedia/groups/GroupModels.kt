package com.ynotlabs.cathopedia.groups

import kotlinx.serialization.Serializable
import kotlin.time.Clock
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/*
 * Pilgrimage groups and public pilgrimages, stored in the Firebase project cathopedia-app (Firestore, EU).
 * The access rules are in firebase/firestore.rules; keep these field names in step with them.
 *
 * groups/{groupId}                     a group: its plan, its members and their roles
 *   members/{uid}                      who is in it, by the name they chose, and whether they are coming
 *   announcements/{id}                 posted by the leader or a helper
 *   intentions/{id}                    prayer intentions any member shares with the group
 * invites/{code}                       a join code, pointing at its group
 * listings/{groupId}                   a group's public listing, shown once an administrator approves it
 * reports/{id}                         a report about a listing or a post, read by administrators only
 * users/{uid}                          the name a person uses and when they agreed to the group terms
 * admins/{uid}                         who may review listings and reports (set by hand in the console)
 */

object GroupRole {
    const val LEADER = "leader"
    const val HELPER = "helper"
    const val PILGRIM = "pilgrim"
}

object Coming {
    const val GOING = "yes"
    const val UNSURE = "maybe"
    const val NOT_GOING = "no"
}

object ListingStatus {
    const val PENDING = "pending"
    const val APPROVED = "approved"
    const val REJECTED = "rejected"
}

@Serializable
data class GroupDoc(
    val id: String = "",
    val name: String = "",
    val ownerId: String = "",
    /** uid to role. */
    val members: Map<String, String> = emptyMap(),
    val memberIds: List<String> = emptyList(),
    /** The shared plan, as PilgrimagePlans.toShare writes it: no notes, no novena, nothing ticked. */
    val plan: String = "",
    val meetingPoint: String = "",
    val meetingTime: String = "",
    val joinCode: String = "",
    val updatedAt: Long = 0,
) {
    fun roleOf(uid: String?): String? = uid?.let { members[it] }
}

@Serializable
data class MemberDoc(
    val uid: String = "",
    val name: String = "",
    val role: String = GroupRole.PILGRIM,
    val coming: String = Coming.GOING,
    /** The join code used: the rules check it against the group's own. */
    val code: String = "",
    val joinedAt: Long = 0,
)

/** An announcement or a prayer intention. */
@Serializable
data class PostDoc(
    val id: String = "",
    val text: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val createdAt: Long = 0,
)

@Serializable
data class InviteDoc(
    val groupId: String = "",
    val groupName: String = "",
    val createdBy: String = "",
    val createdAt: Long = 0,
)

@Serializable
data class ListingDoc(
    val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    /** YYYY-MM-DD */
    val start: String = "",
    val days: Int = 1,
    val place: String = "",
    val language: String = "",
    val organiser: String = "",
    val parish: String = "",
    /** A website or an email address. */
    val contact: String = "",
    val description: String = "",
    val status: String = ListingStatus.PENDING,
    val note: String = "",
    val submittedAt: Long = 0,
    val reviewedAt: Long = 0,
)

@Serializable
data class ReportDoc(
    val id: String = "",
    /** "listing", "announcement" or "intention" */
    val kind: String = "",
    val targetId: String = "",
    val groupId: String = "",
    val text: String = "",
    val reason: String = "",
    val reporterId: String = "",
    val createdAt: Long = 0,
)

@Serializable
data class UserDoc(
    val name: String = "",
    val agreedAt: Long = 0,
)

internal fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

@OptIn(ExperimentalUuidApi::class)
internal fun newId(): String = Uuid.random().toHexString().take(20)

/** Ten letters and digits that cannot be mistaken for each other when read aloud or typed. */
@OptIn(ExperimentalUuidApi::class)
internal fun newJoinCode(): String {
    val alphabet = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    return Uuid.random().toByteArray().take(10).joinToString("") { alphabet[(it.toInt() and 0xFF) % alphabet.length].toString() }
}

object JoinLinks {
    const val HOST = "cathopedia-app.web.app"
    fun url(code: String) = "https://$HOST/j/$code"

    /** The code in an invite link, a cathopedia://join/ link, or typed on its own. */
    fun codeOf(text: String): String? {
        // A pasted invitation message holds the link and the code; take the code from the link.
        LINK_CODE.find(text)?.let { return it.groupValues[1].uppercase() }
        val raw = text.trim().substringAfterLast("/j/").substringAfterLast("join/").substringBefore("?").trim()
        val code = raw.uppercase().filter { it.isLetterOrDigit() }
        return code.takeIf { it.length in 6..16 }
    }

    private val LINK_CODE = Regex("(?:/j/|join/)([A-Za-z0-9]{6,16})")
}
