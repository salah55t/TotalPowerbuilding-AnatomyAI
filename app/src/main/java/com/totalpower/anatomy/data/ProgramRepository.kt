package com.totalpower.anatomy.data

import android.content.Context
import com.totalpower.anatomy.model.Program
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Loads the full training program from `assets/program.json` exactly once and
 * caches it in memory. Also lists the bundled explainer videos in
 * `assets/videos` so the UI can mark availability.
 */
class ProgramRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val appContext: Context = context.applicationContext

    private val json = Json { ignoreUnknownKeys = true }

    private val _programState = MutableStateFlow<Program?>(null)

    /** Currently cached program, or null before the first successful load. */
    val programState: StateFlow<Program?> = _programState.asStateFlow()

    @Volatile
    private var cachedProgram: Program? = null

    /** Loads (and caches) the program; safe to call from multiple screens. */
    suspend fun loadProgram(): Program {
        cachedProgram?.let { return it }
        return withContext(ioDispatcher) {
            cachedProgram ?: decodeProgram().also { cachedProgram = it }
        }
    }

    /** File names of the videos actually bundled under assets/videos (e.g. "ar-back.mp4"). */
    suspend fun listBundledVideos(): Set<String> = withContext(ioDispatcher) {
        try {
            appContext.assets.list(VIDEO_DIR)?.filter { it.endsWith(".mp4") }?.toSet().orEmpty()
        } catch (_: Exception) {
            emptySet()
        }
    }

    private fun decodeProgram(): Program {
        val text = appContext.assets.open(PROGRAM_ASSET)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        return json.decodeFromString<Program>(text).also { _programState.value = it }
    }

    private companion object {
        const val PROGRAM_ASSET = "program.json"
        const val VIDEO_DIR = "videos"
    }
}
