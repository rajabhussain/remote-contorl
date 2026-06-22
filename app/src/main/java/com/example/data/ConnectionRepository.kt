package com.example.data

import kotlinx.coroutines.flow.Flow

class ConnectionRepository(private val connectionProfileDao: ConnectionProfileDao) {
    val allProfiles: Flow<List<ConnectionProfile>> = connectionProfileDao.getAllProfiles()

    suspend fun getLastUsedProfile(): ConnectionProfile? = connectionProfileDao.getLastUsedProfile()

    suspend fun insert(profile: ConnectionProfile) = connectionProfileDao.insertProfile(profile)

    suspend fun update(profile: ConnectionProfile) = connectionProfileDao.updateProfile(profile)

    suspend fun setLastUsed(profileId: Int) = connectionProfileDao.setLastUsedProfile(profileId)

    suspend fun delete(profile: ConnectionProfile) = connectionProfileDao.deleteProfile(profile)
}
