package com.totalpower.anatomy.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Persistent store for the per-exercise "تم" (done) marks, backed by
 * SharedPreferences (MVP choice — see README for the DataStore upgrade path).
 *
 * Key format: `done_{week}_{dayId}_{exerciseIndex}` where exerciseIndex is the
 * 0-based position of the exercise across all sections of that day.
 */
class CompletionStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isDone(week: Int, dayId: String, exerciseIndex: Int): Boolean =
        prefs.getBoolean(doneKey(week, dayId, exerciseIndex), false)

    /** Indices of all exercises marked done for the given week/day. */
    fun doneIndices(week: Int, dayId: String): Set<Int> =
        prefs.all.keys.mapNotNull { key ->
            key.removePrefix(donePrefix(week, dayId)).toIntOrNull()
        }.toSet()

    fun setDone(week: Int, dayId: String, exerciseIndex: Int, done: Boolean) {
        prefs.edit()
            .putBoolean(doneKey(week, dayId, exerciseIndex), done)
            .apply()
    }

    private fun donePrefix(week: Int, dayId: String): String = "done_${week}_${dayId}_"

    private fun doneKey(week: Int, dayId: String, exerciseIndex: Int): String =
        "${donePrefix(week, dayId)}$exerciseIndex"

    private companion object {
        const val PREFS_NAME = "exercise_completions"
    }
}
