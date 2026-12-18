package com.totalpower.anatomy

import android.app.Application
import android.content.Context
import com.totalpower.anatomy.data.CompletionStore
import com.totalpower.anatomy.data.ProgramRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * Manual dependency container (the MVP intentionally skips Hilt).
 * Constructed once in [TotalPowerApp.onCreate] and shared with ViewModels
 * through their factories.
 */
class AppContainer(context: Context) {
    private val appContext: Context = context.applicationContext

    val ioDispatcher: CoroutineDispatcher = Dispatchers.IO

    /** Loads and caches assets/program.json (the whole 8-week hybrid program). */
    val programRepository: ProgramRepository = ProgramRepository(appContext, ioDispatcher)

    /** Persistent "تم" (done) marks for every exercise, keyed by week/day/exercise. */
    val completionStore: CompletionStore = CompletionStore(appContext)
}

/**
 * Application entry point that owns the [AppContainer].
 * Declared in AndroidManifest.xml via `android:name=".TotalPowerApp"`.
 */
class TotalPowerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
