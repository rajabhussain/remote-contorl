package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ConnectionProfileDao {
    @Query("SELECT * FROM connection_profiles ORDER BY timestamp DESC")
    fun getAllProfiles(): Flow<List<ConnectionProfile>>

    @Query("SELECT * FROM connection_profiles WHERE isLastUsed = 1 LIMIT 1")
    suspend fun getLastUsedProfile(): ConnectionProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ConnectionProfile)

    @Update
    suspend fun updateProfile(profile: ConnectionProfile)

    @Query("UPDATE connection_profiles SET isLastUsed = 0")
    suspend fun clearLastUsed()

    @Transaction
    suspend fun setLastUsedProfile(profileId: Int) {
        clearLastUsed()
        updateLastUsed(profileId)
    }

    @Query("UPDATE connection_profiles SET isLastUsed = 1 WHERE id = :profileId")
    suspend fun updateLastUsed(profileId: Int)

    @Delete
    suspend fun deleteProfile(profile: ConnectionProfile)
}
