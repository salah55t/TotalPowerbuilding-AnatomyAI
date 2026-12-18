package com.totalpower.anatomy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import com.totalpower.anatomy.TotalPowerApp
import com.totalpower.anatomy.data.CompletionStore
import com.totalpower.anatomy.data.ProgramRepository
import com.totalpower.anatomy.model.Block
import com.totalpower.anatomy.model.TrainingDay
import com.totalpower.anatomy.model.blockForWeek
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** UI state of the DayDetail screen. */
sealed interface DayDetailUiState {
    data object Loading : DayDetailUiState

    data class Content(
        val day: TrainingDay,
        val week: Int,
        val block: Block,
        val doneIndices: Set<Int>,
    ) : DayDetailUiState {
        val totalExercises: Int get() = day.sections.sumOf { it.exercises.size }
        val doneCount: Int get() = doneIndices.size
    }

    data class Error(val message: String?) : DayDetailUiState
}

/**
 * Holds the training day resolved from the nav arguments plus the "تم" marks
 * persisted through [CompletionStore] for the selected week.
 */
class DayDetailViewModel(
    private val programRepository: ProgramRepository,
    private val completionStore: CompletionStore,
    private val dayId: String,
    private val week: Int,
) : ViewModel() {

    private val _uiState = MutableStateFlow<DayDetailUiState>(DayDetailUiState.Loading)
    val uiState: StateFlow<DayDetailUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = DayDetailUiState.Loading
            _uiState.value = try {
                val program = programRepository.loadProgram()
                val day = program.days.firstOrNull { it.id == dayId }
                    ?: error("Unknown training day id: $dayId")
                val block = program.blockForWeek(week) ?: program.blocks.first()
                DayDetailUiState.Content(
                    day = day,
                    week = week,
                    block = block,
                    doneIndices = completionStore.doneIndices(week, dayId),
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                DayDetailUiState.Error(e.message)
            }
        }
    }

    /** Toggles the "تم" mark of an exercise and persists it immediately. */
    fun toggleDone(exerciseIndex: Int) {
        val content = _uiState.value as? DayDetailUiState.Content ?: return
        val isDone = exerciseIndex in content.doneIndices
        val updatedIndices =
            if (isDone) content.doneIndices - exerciseIndex else content.doneIndices + exerciseIndex
        completionStore.setDone(week, dayId, exerciseIndex, !isDone)
        _uiState.value = content.copy(doneIndices = updatedIndices)
    }

    companion object {
        fun factory(dayId: String, week: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as? TotalPowerApp
                    ?: error("Application missing from CreationExtras")
                DayDetailViewModel(
                    programRepository = app.container.programRepository,
                    completionStore = app.container.completionStore,
                    dayId = dayId,
                    week = week,
                )
            }
        }
    }
}
