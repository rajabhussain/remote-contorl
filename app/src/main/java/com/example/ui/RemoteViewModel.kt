package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ConnectionProfile
import com.example.data.ConnectionRepository
import com.example.network.UdpSender
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class ControllerMode {
    GAMEPAD,
    TRACKPAD,
    WASD,
    MEDIA,
    SETUP
}

class RemoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ConnectionRepository
    
    // UI state streams
    private val _currentMode = MutableStateFlow(ControllerMode.GAMEPAD)
    val currentMode: StateFlow<ControllerMode> = _currentMode.asStateFlow()

    private val _ipAddress = MutableStateFlow("192.168.1.100")
    val ipAddress: StateFlow<String> = _ipAddress.asStateFlow()

    private val _portValue = MutableStateFlow(5000)
    val portValue: StateFlow<Int> = _portValue.asStateFlow()

    private val _sensitivity = MutableStateFlow(1.5f)
    val sensitivity: StateFlow<Float> = _sensitivity.asStateFlow()

    private val _hapticEnabled = MutableStateFlow(true)
    val hapticEnabled: StateFlow<Boolean> = _hapticEnabled.asStateFlow()

    private val _trafficLogs = MutableStateFlow<List<String>>(emptyList())
    val trafficLogs: StateFlow<List<String>> = _trafficLogs.asStateFlow()

    // Room database connection profiles
    val savedProfiles: StateFlow<List<ConnectionProfile>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ConnectionRepository(database.connectionProfileDao())
        
        savedProfiles = repository.allProfiles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Listen for internal UDP sender logs to show in UI console
        viewModelScope.launch {
            UdpSender.logs.collect { logLine ->
                _trafficLogs.update { current ->
                    (listOf(logLine) + current).take(20) // Keep last 20 logs
                }
            }
        }

        // Load the last-used connection configuration or seed default
        viewModelScope.launch {
            val lastProfile = repository.getLastUsedProfile()
            if (lastProfile != null) {
                _ipAddress.value = lastProfile.ipAddress
                _portValue.value = lastProfile.port
            } else {
                val defaultProfile = ConnectionProfile(
                    label = "Default Profile",
                    ipAddress = "192.168.1.100",
                    port = 5000,
                    isLastUsed = true
                )
                repository.insert(defaultProfile)
            }
        }
    }

    fun setMode(mode: ControllerMode) {
        _currentMode.value = mode
    }

    fun setSensitivity(sens: Float) {
        _sensitivity.value = sens
    }

    fun setHapticsEnabled(enabled: Boolean) {
        _hapticEnabled.value = enabled
    }

    fun updateConnectionSettings(ip: String, portStr: String) {
        val parsedPort = portStr.toIntOrNull() ?: 5000
        _ipAddress.value = ip.trim()
        _portValue.value = parsedPort

        // Save or update active profile in background database
        viewModelScope.launch {
            val existing = savedProfiles.value.find { it.ipAddress == ip.trim() && it.port == parsedPort }
            if (existing != null) {
                repository.setLastUsed(existing.id)
            } else {
                val newProfile = ConnectionProfile(
                    label = "PC @ " + ip.substringAfterLast("."),
                    ipAddress = ip.trim(),
                    port = parsedPort,
                    isLastUsed = true
                )
                repository.insert(newProfile)
            }
        }
    }

    fun selectProfile(profile: ConnectionProfile) {
        _ipAddress.value = profile.ipAddress
        _portValue.value = profile.port
        viewModelScope.launch {
            repository.setLastUsed(profile.id)
        }
    }

    fun deleteProfile(profile: ConnectionProfile) {
        viewModelScope.launch {
            repository.delete(profile)
        }
    }

    fun clearLogs() {
        _trafficLogs.value = emptyList()
    }

    fun triggerAction(actionCode: String) {
        UdpSender.sendCommand(_ipAddress.value, _portValue.value, actionCode)
    }
}
