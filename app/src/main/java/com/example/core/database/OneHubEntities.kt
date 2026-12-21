package com.example.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: Long
)

@Entity(
    tableName = "connected_accounts",
    indices = [
        Index(value = ["providerId"]),
        Index(value = ["providerId", "providerUserId"], unique = true)
    ]
)
data class ConnectedAccountEntity(
    @PrimaryKey val id: String,
    val providerId: String,
    val providerUserId: String,
    val displayName: String,
    val email: String?,
    val avatarUrl: String?,
    val categoryId: String?,
    val colorHex: Long,
    val isFavorite: Boolean,
    val isDefault: Boolean,
    val connectionStatus: String,
    val isDemoData: Boolean,
    val grantedScopesCsv: String,
    val connectedAt: Long,
    val lastSyncAt: Long?
)

@Entity(
    tableName = "email_cache",
    foreignKeys = [
        ForeignKey(
            entity = ConnectedAccountEntity::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["accountId"]), Index(value = ["folder"])]
)
data class EmailCacheEntity(
    @PrimaryKey val id: String,
    val accountId: String,
    val senderName: String,
    val senderEmail: String,
    val recipientEmail: String,
    val subject: String,
    val snippet: String,
    val bodyPreview: String,
    val folder: String,
    val isUnread: Boolean,
    val isStarred: Boolean,
    val hasAttachment: Boolean,
    val attachmentName: String?,
    val receivedAt: Long,
    val isDemoData: Boolean
)

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["accountId"])]
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val accountId: String?,
    val providerId: String?,
    val title: String,
    val message: String,
    val category: String,
    val isRead: Boolean,
    val createdAt: Long,
    val isDemoData: Boolean
)

@Entity(
    tableName = "activity_logs",
    indices = [Index(value = ["accountId"])]
)
data class ActivityLogEntity(
    @PrimaryKey val id: String,
    val accountId: String?,
    val action: String,
    val detail: String,
    val createdAt: Long
)
