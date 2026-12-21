package com.example.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "parallel_spaces")
data class ParallelSpaceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorHex: Long,
    val sortOrder: Int,
    val createdAt: Long,
    val isHidden: Boolean = false,
    val isLocked: Boolean = false,
    val focusMuted: Boolean = false,
    val focusStartHour: Int = 18,
    val focusEndHour: Int = 8
)

@Entity(tableName = "cloned_apps")
data class ClonedAppEntity(
    @PrimaryKey val id: String,
    val spaceId: String,
    val templateId: String,
    val name: String,
    val shortCode: String,
    val url: String,
    val brandColorHex: Long,
    val profileName: String,
    val instanceNumber: Int,
    val requiresSystemBrowser: Boolean,
    val sortOrder: Int,
    val createdAt: Long,
    val lastOpenedAt: Long? = null,
    val packageName: String? = null,
    val userSerial: Long? = null,
    val isLocked: Boolean = false,
    val customBadge: String? = null,
    val customIconPath: String? = null,
    val desktopMode: Boolean = false,
    val forceDark: Boolean = false,
    val textZoom: Int = 100,
    val isEphemeralSandbox: Boolean = false
) {
    val isInstalledApp: Boolean get() = !packageName.isNullOrBlank()
}

@Dao
interface ParallelDao {
    @Query("SELECT * FROM parallel_spaces ORDER BY sortOrder ASC, createdAt ASC")
    fun observeSpaces(): Flow<List<ParallelSpaceEntity>>

    @Query("SELECT * FROM parallel_spaces ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getAllSpaces(): List<ParallelSpaceEntity>

    @Query("SELECT COUNT(*) FROM parallel_spaces")
    suspend fun countSpaces(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpace(space: ParallelSpaceEntity)

    @Query("UPDATE parallel_spaces SET name = :name WHERE id = :id")
    suspend fun renameSpace(id: String, name: String)

    @Query(
        """
        UPDATE parallel_spaces
        SET name = :name,
            colorHex = :colorHex,
            isHidden = :isHidden,
            isLocked = :isLocked,
            focusMuted = :focusMuted,
            focusStartHour = :focusStartHour,
            focusEndHour = :focusEndHour
        WHERE id = :id
        """
    )
    suspend fun updateSpaceSettings(
        id: String,
        name: String,
        colorHex: Long,
        isHidden: Boolean,
        isLocked: Boolean,
        focusMuted: Boolean,
        focusStartHour: Int,
        focusEndHour: Int
    )

    @Query("UPDATE parallel_spaces SET focusMuted = :focusMuted WHERE id = :id")
    suspend fun setSpaceFocusMuted(id: String, focusMuted: Boolean)

    @Query("DELETE FROM parallel_spaces WHERE id = :id")
    suspend fun deleteSpace(id: String)

    @Query("SELECT * FROM cloned_apps ORDER BY sortOrder ASC, createdAt ASC")
    fun observeClonedApps(): Flow<List<ClonedAppEntity>>

    @Query("SELECT * FROM cloned_apps ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getAllClonedApps(): List<ClonedAppEntity>

    @Query("SELECT * FROM cloned_apps WHERE spaceId = :spaceId ORDER BY sortOrder ASC, createdAt ASC")
    suspend fun getAppsInSpace(spaceId: String): List<ClonedAppEntity>

    @Query("SELECT COUNT(*) FROM cloned_apps")
    suspend fun countClonedApps(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClonedApp(app: ClonedAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClonedApps(apps: List<ClonedAppEntity>)

    @Query("UPDATE cloned_apps SET name = :name WHERE id = :id")
    suspend fun renameClonedApp(id: String, name: String)

    @Query(
        """
        UPDATE cloned_apps
        SET name = :name,
            shortCode = :shortCode,
            brandColorHex = :brandColorHex,
            customBadge = :customBadge,
            customIconPath = :customIconPath,
            isLocked = :isLocked
        WHERE id = :id
        """
    )
    suspend fun updateClonedAppAppearance(
        id: String,
        name: String,
        shortCode: String,
        brandColorHex: Long,
        customBadge: String?,
        customIconPath: String?,
        isLocked: Boolean
    )

    @Query(
        """
        UPDATE cloned_apps
        SET desktopMode = :desktopMode,
            forceDark = :forceDark,
            textZoom = :textZoom
        WHERE id = :id
        """
    )
    suspend fun updateClonedAppWebPrefs(
        id: String,
        desktopMode: Boolean,
        forceDark: Boolean,
        textZoom: Int
    )

    @Query("UPDATE cloned_apps SET isEphemeralSandbox = :ephemeral WHERE id = :id")
    suspend fun updateClonedAppEphemeral(id: String, ephemeral: Boolean)

    @Query(
        """
        UPDATE cloned_apps
        SET templateId = :templateId,
            url = :url,
            profileName = :profileName,
            packageName = NULL,
            userSerial = NULL,
            requiresSystemBrowser = :requiresSystemBrowser,
            brandColorHex = :brandColorHex,
            shortCode = :shortCode
        WHERE id = :id
        """
    )
    suspend fun convertToWebSandbox(
        id: String,
        templateId: String,
        url: String,
        profileName: String,
        requiresSystemBrowser: Boolean,
        brandColorHex: Long,
        shortCode: String
    )

    @Query("UPDATE cloned_apps SET sortOrder = :sortOrder WHERE id = :id")
    suspend fun updateAppSortOrder(id: String, sortOrder: Int)

    @Transaction
    suspend fun reorderApps(orderedIds: List<String>) {
        orderedIds.forEachIndexed { index, id ->
            updateAppSortOrder(id, index)
        }
    }

    @Query("UPDATE cloned_apps SET lastOpenedAt = :timestamp WHERE id = :id")
    suspend fun updateLastOpened(id: String, timestamp: Long)

    @Query("DELETE FROM cloned_apps WHERE id = :id")
    suspend fun deleteClonedApp(id: String)

    @Query("DELETE FROM cloned_apps WHERE spaceId = :spaceId")
    suspend fun deleteAppsInSpace(spaceId: String)
}
