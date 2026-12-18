package com.totalpower.anatomy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import com.totalpower.anatomy.TotalPowerApp
import com.totalpower.anatomy.data.ProgramRepository
import com.totalpower.anatomy.model.Program
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** One playable anatomy video derived from `muscle_video_map`. */
data class VideoEntry(
    val muscleKey: String,
    val assetName: String,
    val isAvailable: Boolean,
)

/** UI state of the AnatomyVideos screen. */
sealed interface VideosUiState {
    data object Loading : VideosUiState
    data class Content(val program: Program, val entries: List<VideoEntry>) : VideosUiState
    data class Error(val message: String?) : VideosUiState
}

class VideosViewModel(private val programRepository: ProgramRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<VideosUiState>(VideosUiState.Loading)
    val uiState: StateFlow<VideosUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = VideosUiState.Loading
            _uiState.value = try {
                val program = programRepository.loadProgram()
                val bundled = programRepository.listBundledVideos()
                val entries = program.muscleVideoMap.map { (muscleKey, assetName) ->
                    VideoEntry(
                        muscleKey = muscleKey,
                        assetName = assetName,
                        isAvailable = isRemoteVideo(assetName) || assetName in bundled,
                    )
                }
                VideosUiState.Content(program = program, entries = entries)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                VideosUiState.Error(e.message)
            }
        }
    }

    private fun isRemoteVideo(assetName: String): Boolean =
        assetName.startsWith("http://") || assetName.startsWith("https://")

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as? TotalPowerApp
                    ?: error("Application missing from CreationExtras")
                VideosViewModel(app.container.programRepository)
            }
        }
    }
}
