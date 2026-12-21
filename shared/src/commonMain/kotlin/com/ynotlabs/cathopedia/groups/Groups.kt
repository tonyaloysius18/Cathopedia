package com.ynotlabs.cathopedia.groups

import com.ynotlabs.cathopedia.pilgrimage.Pilgrimage
import com.ynotlabs.cathopedia.pilgrimage.PilgrimagePlans
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.Direction
import dev.gitlive.firebase.firestore.FieldValue
import dev.gitlive.firebase.firestore.firestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/** Pilgrimage groups: invite-only, readable by their members alone. See GroupModels.kt for the layout. */
object Groups {
    const val MAX_POST = 1000
    const val MAX_MEMBERS = 200
    const val ANNOUNCEMENTS = "announcements"
    const val INTENTIONS = "intentions"

    private val db get() = Firebase.firestore
    private fun groups() = db.collection("groups")
    private fun group(id: String) = groups().document(id)
    private fun members(id: String) = group(id).collection("members")
    private fun posts(id: String, kind: String) = group(id).collection(kind)
    private fun invites() = db.collection("invites")

    private fun me(): String = PilgrimAccount.uid ?: error("Not signed in")

    /** Turns a plan into a group led by the signed-in person. Returns the new group's id. */
    suspend fun create(plan: Pilgrimage, leaderName: String): GroupDoc {
        val uid = me()
        val id = newId()
        val code = newJoinCode()
        val now = nowMillis()
        val doc = GroupDoc(
            id = id, name = plan.name, ownerId = uid,
            members = mapOf(uid to GroupRole.LEADER), memberIds = listOf(uid),
            plan = PilgrimagePlans.toShare(plan), joinCode = code, updatedAt = now,
        )
        val batch = db.batch()
        batch.set(group(id), doc)
        batch.set(members(id).document(uid), MemberDoc(uid, leaderName.cleanName(), GroupRole.LEADER, Coming.GOING, code, now))
        batch.set(invites().document(code), InviteDoc(id, plan.name, uid, now))
        batch.commit()
        return doc
    }

    suspend fun get(id: String): GroupDoc? = runCatching {
        val snap = group(id).get()
        if (snap.exists) snap.data(GroupDoc.serializer()) else null
    }.getOrNull()

    // Live listeners end in PERMISSION_DENIED the moment the reader stops being a member (the group is
    // deleted, they leave or are removed). Uncaught, that crashes the app, so each one ends quietly.
    fun watch(id: String): Flow<GroupDoc?> =
        group(id).snapshots.map { if (it.exists) it.data(GroupDoc.serializer()) else null }.catch { emit(null) }

    fun watchMembers(id: String): Flow<List<MemberDoc>> =
        members(id).snapshots.map { s -> s.documents.map { it.data(MemberDoc.serializer()) }.sortedBy { it.joinedAt } }
            .catch { emit(emptyList()) }

    fun watchPosts(id: String, kind: String): Flow<List<PostDoc>> =
        posts(id, kind).orderBy("createdAt", Direction.DESCENDING).limit(100).snapshots
            .map { s -> s.documents.map { it.data(PostDoc.serializer()) } }
            .catch { emit(emptyList()) }

    /** The groups the signed-in person belongs to. */
    suspend fun mine(): List<GroupDoc> {
        val uid = PilgrimAccount.uid ?: return emptyList()
        return groups().where { "memberIds" contains uid }.get().documents.map { it.data(GroupDoc.serializer()) }
    }

    /** The leader shares a changed plan with the group. */
    suspend fun updatePlan(id: String, plan: Pilgrimage) {
        group(id).update("plan" to PilgrimagePlans.toShare(plan), "name" to plan.name, "updatedAt" to nowMillis())
    }

    suspend fun setMeeting(id: String, point: String, time: String) {
        group(id).update("meetingPoint" to point.trim().take(300), "meetingTime" to time.trim().take(60), "updatedAt" to nowMillis())
    }

    suspend fun post(id: String, kind: String, text: String, authorName: String) {
        val postId = newId()
        posts(id, kind).document(postId).set(
            PostDoc(postId, text.trim().take(MAX_POST), me(), authorName.cleanName(), nowMillis()),
        )
    }

    suspend fun deletePost(id: String, kind: String, postId: String) = posts(id, kind).document(postId).delete()

    suspend fun setComing(id: String, coming: String) = members(id).document(me()).update("coming" to coming)

    suspend fun rename(id: String, name: String) = members(id).document(me()).update("name" to name.cleanName())

    /** The leader makes someone a helper or a pilgrim again. */
    suspend fun setRole(id: String, uid: String, role: String) {
        val batch = db.batch()
        batch.update(group(id), "members.$uid" to role)
        batch.update(members(id).document(uid), "role" to role)
        batch.commit()
    }

    /** The leader takes someone out of the group. */
    suspend fun remove(id: String, uid: String) {
        val batch = db.batch()
        batch.delete(members(id).document(uid))
        batch.update(group(id), "members.$uid" to FieldValue.delete, "memberIds" to FieldValue.arrayRemove(uid))
        batch.commit()
    }

    /** Leaves a group, taking one's own announcements and intentions along. */
    suspend fun leave(id: String) {
        val uid = me()
        deleteOwnPosts(id, uid)
        remove(id, uid)
    }

    suspend fun invite(code: String): InviteDoc? = runCatching {
        val snap = invites().document(code).get()
        if (snap.exists) snap.data(InviteDoc.serializer()) else null
    }.getOrNull()

    /** Joins the group behind [code] as a pilgrim. Returns the group, or null if the code is not valid any more. */
    suspend fun join(code: String, name: String): GroupDoc? {
        val uid = me()
        val invite = invite(code) ?: return null
        val id = invite.groupId
        // Already in it (the leader, or someone opening the link twice): just open it. Only members
        // can read a group, so a stranger's read fails here and they go on to join.
        runCatching { get(id) }.getOrNull()?.let { if (it.memberIds.contains(uid)) return it }
        val batch = db.batch()
        batch.set(members(id).document(uid), MemberDoc(uid, name.cleanName(), GroupRole.PILGRIM, Coming.GOING, code, nowMillis()))
        batch.update(group(id), "members.$uid" to GroupRole.PILGRIM, "memberIds" to FieldValue.arrayUnion(uid))
        batch.commit()
        return get(id)
    }

    /** A new code for the group; the old link stops working. */
    suspend fun newCode(old: GroupDoc): String {
        val code = newJoinCode()
        val batch = db.batch()
        batch.set(invites().document(code), InviteDoc(old.id, old.name, me(), nowMillis()))
        batch.update(group(old.id), "joinCode" to code)
        if (old.joinCode.isNotEmpty()) batch.delete(invites().document(old.joinCode))
        batch.commit()
        return code
    }

    /** The leader deletes the whole group: members, posts, its invite and its public listing. */
    suspend fun delete(doc: GroupDoc) {
        for (kind in listOf(ANNOUNCEMENTS, INTENTIONS)) {
            posts(doc.id, kind).get().documents.forEach { it.reference.delete() }
        }
        members(doc.id).get().documents.filter { it.id != doc.ownerId }.forEach { it.reference.delete() }
        runCatching { Listings.withdraw(doc.id) }
        if (doc.joinCode.isNotEmpty()) runCatching { invites().document(doc.joinCode).delete() }
        members(doc.id).document(doc.ownerId).delete()
        group(doc.id).delete()
    }

    /** For account deletion: delete the groups this person leads and leave the others. */
    internal suspend fun deleteAllFor(uid: String) {
        for (doc in mine()) {
            if (doc.ownerId == uid) delete(doc) else runCatching { leave(doc.id) }
        }
    }

    private suspend fun deleteOwnPosts(id: String, uid: String) {
        for (kind in listOf(ANNOUNCEMENTS, INTENTIONS)) {
            runCatching {
                posts(id, kind).where { "authorId" equalTo uid }.get().documents.forEach { it.reference.delete() }
            }
        }
    }
}
