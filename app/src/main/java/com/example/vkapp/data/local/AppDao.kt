package com.example.vkapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    @Query("SELECT * FROM app_table WHERE id = :id")
    fun observeAppById(id: String): Flow<AppEntity?>

    @Query(
        """
        UPDATE app_table 
        SET isInWishlist = :isInWishlist 
        WHERE id = :id
        """
    )
    suspend fun updateWishlistStatus(
        id: String,
        isInWishlist: Boolean
    )

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertApps(apps: List<AppEntity>)

    @Query(
        """
        UPDATE app_table
        SET isInWishlist = NOT isInWishlist
        WHERE id = :id
        """
    )
    suspend fun toggleWishlist(id: String)

    @Query(
        """
        SELECT * FROM app_table 
        WHERE isInWishlist = 1 
        ORDER BY name, id
        """
    )
    fun observeWishlist(): Flow<List<AppEntity>>

    @Query(
        """
        SELECT * FROM app_table 
        WHERE isInstalled = 1 
        ORDER BY name, id
        """
    )
    fun observeInstalledApps(): Flow<List<AppEntity>>

    @Query(
        """
        UPDATE app_table 
        SET isInstalled = :isInstalled 
        WHERE id = :id
        """
    )
    suspend fun setInstalled(
        id: String,
        isInstalled: Boolean
    )

    @Query(
        """
        UPDATE app_table
        SET screenshots = :screenshots
        WHERE id = :id AND screenshots != :screenshots
        """
    )
    suspend fun updateScreenshots(
        id: String,
        screenshots: String
    )

    @Transaction
    suspend fun saveCatalog(apps: List<AppEntity>) {
        insertApps(apps)

        val converter = ScreenshotConverter()

        apps.forEach { app ->
            updateScreenshots(
                id = app.id,
                screenshots = converter.fromScreenshots(app.screenshots)
            )
        }
    }
}