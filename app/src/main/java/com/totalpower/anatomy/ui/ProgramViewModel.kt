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

/** UI state of the Program screen. */
sealed interface ProgramUiState {
    data object Loading : ProgramUiState
    data class Content(val program: Program) : ProgramUiState
    data class Error(val message: String?) : ProgramUiState
}

class ProgramViewModel(private val programRepository: ProgramRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ProgramUiState>(ProgramUiState.Loading)
    val uiState: StateFlow<ProgramUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = ProgramUiState.Loading
            _uiState.value = try {
                ProgramUiState.Content(programRepository.loadProgram())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ProgramUiState.Error(e.message)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as? TotalPowerApp
                    ?: error("Application missing from CreationExtras")
                ProgramViewModel(app.container.programRepository)
            }
        }
    }
}
