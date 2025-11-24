package com.example.uniplanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val store: UniPlannerDataStore) : ViewModel() {

    // Lee valores guardados
    val darkMode = store.darkModeFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, false
    )

    val notifications = store.notifFlow.stateIn(
        viewModelScope, SharingStarted.Eagerly, true
    )

    // Guarda valores cuando cambias un switch
    fun toggleDarkMode(value: Boolean) {
        viewModelScope.launch { store.setDarkMode(value) }
    }

    fun toggleNotifications(value: Boolean) {
        viewModelScope.launch { store.setNotifications(value) }
    }
}
