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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** UI state of the Home screen. */
sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Content(val program: Program, val selectedWeek: Int) : HomeUiState
    data class Error(val message: String?) : HomeUiState
}

class HomeViewModel(private val programRepository: ProgramRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadProgram()
    }

    fun loadProgram() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            _uiState.value = try {
                val program = programRepository.loadProgram()
                HomeUiState.Content(program = program, selectedWeek = 1)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                HomeUiState.Error(e.message)
            }
        }
    }

    fun selectWeek(week: Int) {
        _uiState.update { current ->
            if (current is HomeUiState.Content) {
                current.copy(selectedWeek = week.coerceIn(1, current.program.weeks))
            } else {
                current
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as? TotalPowerApp
                    ?: error("Application missing from CreationExtras")
                HomeViewModel(app.container.programRepository)
            }
        }
    }
}
