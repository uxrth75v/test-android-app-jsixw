package com.just6weeks.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "just6weeks_progress")

/** Result actually logged by the user for one completed session. */
data class SessionResult(val sessionIndex: Int, val reps: List<Int>) {
    val total: Int get() = reps.sum()
}

data class ProgressState(
    val onboarded: Boolean = false,
    val initialMax: Int = 0,
    val results: Map<Int, SessionResult> = emptyMap(),
    val finalTestReps: Int? = null
) {
    val completedCount: Int get() = results.size
    fun isSessionDone(index: Int) = results.containsKey(index)
}

class ProgressRepository(private val context: Context) {

    private object Keys {
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val INITIAL_MAX = intPreferencesKey("initial_max")
        val RESULTS = stringPreferencesKey("results") // "1:12,11,9,9,15;2:13,..."
        val FINAL_TEST = intPreferencesKey("final_test_reps")
    }

    val state: Flow<ProgressState> = context.dataStore.data.map { prefs ->
        ProgressState(
            onboarded = prefs[Keys.ONBOARDED] ?: false,
            initialMax = prefs[Keys.INITIAL_MAX] ?: 0,
            results = parseResults(prefs[Keys.RESULTS] ?: ""),
            finalTestReps = prefs[Keys.FINAL_TEST]?.takeIf { it >= 0 }
        )
    }

    suspend fun saveInitialMax(max: Int) {
        context.dataStore.edit { it[Keys.INITIAL_MAX] = max; it[Keys.ONBOARDED] = true }
    }

    suspend fun saveSessionResult(sessionIndex: Int, reps: List<Int>) {
        context.dataStore.edit { prefs ->
            val current = parseResults(prefs[Keys.RESULTS] ?: "").toMutableMap()
            current[sessionIndex] = SessionResult(sessionIndex, reps)
            prefs[Keys.RESULTS] = serializeResults(current)
        }
    }

    suspend fun saveFinalTest(reps: Int) {
        context.dataStore.edit { it[Keys.FINAL_TEST] = reps }
    }

    suspend fun resetAll() {
        context.dataStore.edit { it.clear() }
    }

    private fun parseResults(raw: String): Map<Int, SessionResult> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";").filter { it.isNotBlank() }.mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size != 2) return@mapNotNull null
            val idx = parts[0].toIntOrNull() ?: return@mapNotNull null
            val reps = parts[1].split(",").mapNotNull { it.toIntOrNull() }
            idx to SessionResult(idx, reps)
        }.toMap()
    }

    private fun serializeResults(map: Map<Int, SessionResult>): String =
        map.values.sortedBy { it.sessionIndex }
            .joinToString(";") { "${it.sessionIndex}:${it.reps.joinToString(",")}" }
}
