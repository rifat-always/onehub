package com.example.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity)
}

@Dao
interface AccountDao {
    @Query("SELECT * FROM connected_accounts ORDER BY isDefault DESC, isFavorite DESC, connectedAt DESC")
    fun observeAll(): Flow<List<ConnectedAccountEntity>>

    @Query("SELECT * FROM connected_accounts WHERE id = :accountId LIMIT 1")
    fun observeById(accountId: String): Flow<ConnectedAccountEntity?>

    @Query("SELECT * FROM connected_accounts WHERE id = :accountId LIMIT 1")
    suspend fun getById(accountId: String): ConnectedAccountEntity?

    @Query("SELECT COUNT(*) FROM connected_accounts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: ConnectedAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(accounts: List<ConnectedAccountEntity>)

    @Update
    suspend fun update(account: ConnectedAccountEntity)

    @Query("UPDATE connected_accounts SET isFavorite = :isFavorite WHERE id = :accountId")
    suspend fun updateFavorite(accountId: String, isFavorite: Boolean)

    @Query("UPDATE connected_accounts SET isDefault = CASE WHEN id = :accountId THEN 1 ELSE 0 END")
    suspend fun setDefaultAccount(accountId: String)

    @Query("UPDATE connected_accounts SET displayName = :displayName, categoryId = :categoryId, colorHex = :colorHex WHERE id = :accountId")
    suspend fun updateMetadata(accountId: String, displayName: String, categoryId: String?, colorHex: Long)

    @Query("UPDATE connected_accounts SET connectionStatus = :status, lastSyncAt = :lastSyncAt WHERE id = :accountId")
    suspend fun updateStatus(accountId: String, status: String, lastSyncAt: Long?)

    @Query("DELETE FROM connected_accounts WHERE id = :accountId")
    suspend fun deleteById(accountId: String)

    @Query("DELETE FROM connected_accounts WHERE isDemoData = 1")
    suspend fun deleteAllDemo()
}

@Dao
interface EmailDao {
    @Query("SELECT * FROM email_cache ORDER BY receivedAt DESC")
    fun observeAll(): Flow<List<EmailCacheEntity>>

    @Query("SELECT * FROM email_cache WHERE id = :emailId LIMIT 1")
    fun observeById(emailId: String): Flow<EmailCacheEntity?>

    @Query("SELECT COUNT(*) FROM email_cache WHERE isUnread = 1 AND folder != 'ARCHIVE'")
    fun observeUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(email: EmailCacheEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(emails: List<EmailCacheEntity>)

    @Query("UPDATE email_cache SET isUnread = :isUnread WHERE id = :emailId")
    suspend fun updateUnread(emailId: String, isUnread: Boolean)

    @Query("UPDATE email_cache SET isStarred = :isStarred WHERE id = :emailId")
    suspend fun updateStarred(emailId: String, isStarred: Boolean)

    @Query("UPDATE email_cache SET folder = :folder WHERE id = :emailId")
    suspend fun updateFolder(emailId: String, folder: String)

    @Query("DELETE FROM email_cache WHERE accountId = :accountId")
    suspend fun deleteByAccount(accountId: String)

    @Query("DELETE FROM email_cache WHERE isDemoData = 1")
    suspend fun deleteAllDemo()

    @Query("DELETE FROM email_cache")
    suspend fun clearAll()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun observeUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllRead()

    @Query("DELETE FROM notifications WHERE accountId = :accountId")
    suspend fun deleteByAccount(accountId: String)

    @Query("DELETE FROM notifications WHERE isDemoData = 1")
    suspend fun deleteAllDemo()

    @Query("DELETE FROM notifications")
    suspend fun clearAll()
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY createdAt DESC LIMIT 40")
    fun observeRecent(): Flow<List<ActivityLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ActivityLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<ActivityLogEntity>)

    @Query("DELETE FROM activity_logs WHERE accountId = :accountId")
    suspend fun deleteByAccount(accountId: String)

    @Query("DELETE FROM activity_logs")
    suspend fun clearAll()
}
