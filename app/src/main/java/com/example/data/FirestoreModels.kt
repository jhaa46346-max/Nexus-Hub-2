package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val workspaceMode: String = "Study",
    val selectedSubField: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NoteDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val content: String = "",
    val notebook: String = "Study",
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TaskDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val deadline: String = "",
    val priority: String = "Medium",
    val category: String = "Study",
    val completed: Boolean = false,
    val workspaceMode: String = "Study",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HabitDoc(
    @DocumentId val id: String = "",
    val name: String = "",
    val completedDatesStr: String = "",
    val streak: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteResourceDoc(
    @DocumentId val id: String = "",
    val url: String = "",
    val title: String = "",
    val category: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AssignmentDoc(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val deadline: String = "",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceDoc(
    @DocumentId val id: String = "",
    val subject: String = "",
    val attended: Long = 0L,
    val total: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InternshipDoc(
    @DocumentId val id: String = "",
    val company: String = "",
    val role: String = "",
    val status: String = "Applied",
    val notes: String = "",
    val appliedDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
