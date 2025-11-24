package com.example.uniplanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class GradesViewModelFactory(
    private val store: UniPlannerDataStore
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GradesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GradesViewModel(store) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
