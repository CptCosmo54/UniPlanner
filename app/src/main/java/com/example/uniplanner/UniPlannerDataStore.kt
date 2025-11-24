package com.example.uniplanner

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "uniplanner_store")

class UniPlannerDataStore(private val context: Context) {

    private val TASKS_KEY = stringPreferencesKey("tasks_json")
    private val SUBJECTS_KEY = stringPreferencesKey("subjects_json")

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val tasksFlow: Flow<List<Task>> =
        context.dataStore.data.map { prefs ->
            prefs[TASKS_KEY]?.let {
                runCatching { json.decodeFromString<List<Task>>(it) }.getOrNull()
            } ?: emptyList()
        }

    val subjectsFlow: Flow<List<SubjectGrade>> =
        context.dataStore.data.map { prefs ->
            prefs[SUBJECTS_KEY]?.let {
                runCatching { json.decodeFromString<List<SubjectGrade>>(it) }.getOrNull()
            } ?: emptyList()
        }

    suspend fun saveTasks(tasks: List<Task>) {
        context.dataStore.edit { prefs ->
            prefs[TASKS_KEY] = json.encodeToString(tasks)
        }
    }

    suspend fun saveSubjects(subjects: List<SubjectGrade>) {
        context.dataStore.edit { prefs ->
            prefs[SUBJECTS_KEY] = json.encodeToString(subjects)
        }
    }
    private val DARK_KEY = booleanPreferencesKey("dark_mode")
    private val NOTIF_KEY = booleanPreferencesKey("notifications_enabled")

    val darkModeFlow: Flow<Boolean> =
        context.dataStore.data.map { it[DARK_KEY] ?: false }

    val notifFlow: Flow<Boolean> =
        context.dataStore.data.map { it[NOTIF_KEY] ?: true }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[DARK_KEY] = enabled }
    }

    suspend fun setNotifications(enabled: Boolean) {
        context.dataStore.edit { it[NOTIF_KEY] = enabled }
    }

    // helper one-shot
    suspend fun getNotificationsEnabledOnce(): Boolean {
        return context.dataStore.data.map { it[NOTIF_KEY] ?: true }.first()
    }

}
