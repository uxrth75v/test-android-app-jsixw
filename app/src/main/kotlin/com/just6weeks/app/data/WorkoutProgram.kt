package com.just6weeks.app.data

import kotlin.math.max
import kotlin.math.roundToInt

/** A single training day made up of 5 sets, with rest seconds between sets. */
data class Session(
    val index: Int,        // 1..18
    val week: Int,         // 1..6
    val dayInWeek: Int,    // 1..3
    val targetReps: List<Int> // 5 values, one per set
) {
    val totalTarget: Int get() = targetReps.sum()
}

object WorkoutProgram {

    const val SESSIONS_PER_WEEK = 3
    const val WEEKS = 6
    const val TOTAL_SESSIONS = WEEKS * SESSIONS_PER_WEEK // 18
    const val REST_BETWEEN_SETS_SECONDS = 60
    const val REST_BEFORE_LAST_SET_SECONDS = 90
    const val FINAL_TEST_GOAL = 100

    /**
     * Builds the full 18-session plan from a single starting data point: the most
     * pushups the person could do in one unbroken set (their "max test").
     *
     * Each session has 5 sets. The first four sets build steady volume; the fifth
     * set is always "max effort" and is the one that ramps up the fastest, since
     * it's the rep range that determines real progress toward 100.
     */
    fun buildProgram(initialMax: Int): List<Session> {
        val base = max(1, initialMax)
        val sessions = mutableListOf<Session>()
        for (i in 1..TOTAL_SESSIONS) {
            val progress = (i - 1).toFloat() / (TOTAL_SESSIONS - 1) // 0f .. 1f
            val s1 = scaled(base, 0.55f, 0.55f, progress)
            val s2 = scaled(base, 0.45f, 0.55f, progress)
            val s3 = scaled(base, 0.35f, 0.55f, progress)
            val s4 = scaled(base, 0.35f, 0.55f, progress)
            val s5 = max(s1, scaled(base, 0.55f, 0.95f, progress))
            val week = ((i - 1) / SESSIONS_PER_WEEK) + 1
            val day = ((i - 1) % SESSIONS_PER_WEEK) + 1
            sessions.add(Session(i, week, day, listOf(s1, s2, s3, s4, s5)))
        }
        return sessions
    }

    private fun scaled(base: Int, startFactor: Float, growth: Float, progress: Float): Int {
        val value = base * (startFactor + growth * progress)
        return max(2, value.roundToInt())
    }

    fun restSecondsAfterSet(setNumberJustFinished: Int): Int {
        // Longer rest right before the final, hardest set.
        return if (setNumberJustFinished == 4) REST_BEFORE_LAST_SET_SECONDS else REST_BETWEEN_SETS_SECONDS
    }
}
