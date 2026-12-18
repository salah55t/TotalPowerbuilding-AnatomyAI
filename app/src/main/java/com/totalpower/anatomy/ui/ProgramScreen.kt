package com.totalpower.anatomy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.totalpower.anatomy.AccentBlue
import com.totalpower.anatomy.R
import com.totalpower.anatomy.model.Program
import com.totalpower.anatomy.model.TrainingDay
import com.totalpower.anatomy.model.blockForWeek
import com.totalpower.anatomy.ui.components.ErrorState
import com.totalpower.anatomy.ui.components.LoadingState
import com.totalpower.anatomy.ui.components.MuscleTag
import com.totalpower.anatomy.ui.components.NumberBadge
import com.totalpower.anatomy.ui.components.SectionTitle
import com.totalpower.anatomy.ui.components.WeekChipsRow
import com.totalpower.anatomy.ui.components.blockAccent

/** Program screen: week timeline color-coded by block + the four training days. */
@Composable
fun ProgramScreen(
    onDayClick: (dayId: String, week: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProgramViewModel = viewModel(factory = ProgramViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (val s = state) {
        ProgramUiState.Loading -> LoadingState(modifier)
        is ProgramUiState.Error -> ErrorState(message = s.message, onRetry = viewModel::load, modifier = modifier)
        is ProgramUiState.Content -> ProgramContent(
            program = s.program,
            onDayClick = onDayClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun ProgramContent(
    program: Program,
    onDayClick: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedWeek by rememberSaveable { mutableStateOf(1) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentBlue,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.program_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        item(key = "week_strip") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(stringResource(R.string.program_week_strip_title))
                WeekChipsRow(
                    program = program,
                    selectedWeek = selectedWeek,
                    onWeekSelected = { selectedWeek = it },
                )
            }
        }
        item(key = "legend") { BlockLegend(program) }
        items(program.days, key = { it.id }) { day ->
            val accent = program.blockForWeek(selectedWeek)?.let { blockAccent(it.id) } ?: AccentBlue
            ProgramDayCard(
                day = day,
                week = selectedWeek,
                accent = accent,
                onDayClick = onDayClick,
            )
        }
    }
}

@Composable
private fun BlockLegend(program: Program, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        program.blocks.forEach { block ->
            val accent = blockAccent(block.id)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = block.name,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = block.weeks.joinToString("، "),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ProgramDayCard(
    day: TrainingDay,
    week: Int,
    accent: Color,
    onDayClick: (String, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val totalExercises = day.sections.sumOf { it.exercises.size }
    ElevatedCard(
        onClick = { onDayClick(day.id, week) },
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NumberBadge(number = day.order, accent = accent)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = day.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = day.nameEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (day.focusMuscles.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    day.focusMuscles.forEach { muscle ->
                        MuscleTag(muscleKey = muscle)
                    }
                }
            }
            Text(
                text = stringResource(R.string.program_day_stats, day.sections.size, totalExercises),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
