package com.totalpower.anatomy.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.totalpower.anatomy.AccentGold
import com.totalpower.anatomy.EnduranceMint
import com.totalpower.anatomy.R
import com.totalpower.anatomy.StrengthRed
import com.totalpower.anatomy.model.Block
import com.totalpower.anatomy.model.Guideline
import com.totalpower.anatomy.model.Pillar
import com.totalpower.anatomy.model.Program
import com.totalpower.anatomy.model.TrainingDay
import com.totalpower.anatomy.model.WeekPlan
import com.totalpower.anatomy.model.blockForWeek
import com.totalpower.anatomy.model.progressionForWeek
import com.totalpower.anatomy.ui.components.ErrorState
import com.totalpower.anatomy.ui.components.LoadingState
import com.totalpower.anatomy.ui.components.NumberBadge
import com.totalpower.anatomy.ui.components.SectionTitle
import com.totalpower.anatomy.ui.components.TintedChip
import com.totalpower.anatomy.ui.components.WeekChipsRow
import com.totalpower.anatomy.ui.components.blockAccent

/** Home screen: program summary, week selector, block indicator, quick day row, videos card and methodology pillars. */
@Composable
fun HomeScreen(
    onDayClick: (dayId: String, week: Int) -> Unit,
    onVideosClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (val s = state) {
        HomeUiState.Loading -> LoadingState(modifier)
        is HomeUiState.Error -> ErrorState(message = s.message, onRetry = viewModel::loadProgram, modifier = modifier)
        is HomeUiState.Content -> HomeContent(
            program = s.program,
            selectedWeek = s.selectedWeek,
            onWeekSelected = viewModel::selectWeek,
            onDayClick = onDayClick,
            onVideosClick = onVideosClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun HomeContent(
    program: Program,
    selectedWeek: Int,
    onWeekSelected: (Int) -> Unit,
    onDayClick: (String, Int) -> Unit,
    onVideosClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val block = program.blockForWeek(selectedWeek)
    val weekPlan = program.progressionForWeek(selectedWeek)
    val blockColor = block?.let { blockAccent(it.id) } ?: AccentBlue

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") { HomeHeader(program) }
        item(key = "summary") { ProgramSummaryCard(program) }
        item(key = "weeks") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionTitle(stringResource(R.string.home_select_week))
                WeekChipsRow(
                    program = program,
                    selectedWeek = selectedWeek,
                    onWeekSelected = onWeekSelected,
                )
            }
        }
        block?.let { b ->
            item(key = "block") { BlockCard(block = b) }
        }
        weekPlan?.let { plan ->
            item(key = "week_plan") { WeekPlanCard(week = selectedWeek, plan = plan, accent = blockColor) }
        }
        item(key = "start_day_title") { SectionTitle(stringResource(R.string.home_start_day)) }
        items(program.days, key = { it.id }) { day ->
            DayQuickCard(day = day, accent = blockColor, onClick = { onDayClick(day.id, selectedWeek) })
        }
        item(key = "videos") { VideosTeaserCard(onVideosClick) }
        item(key = "pillars_title") { SectionTitle(stringResource(R.string.home_methodology_title)) }
        items(program.methodology.pillars, key = { it.id }) { pillar ->
            PillarCard(pillar = pillar, accent = pillarAccent(pillar.id))
        }
        item(key = "progression") { DoubleProgressionCard(program) }
        item(key = "guidelines_title") { SectionTitle(stringResource(R.string.home_guidelines_title)) }
        items(program.guidelines, key = { it.title }) { guideline ->
            GuidelineCard(guideline)
        }
    }
}

@Composable
private fun HomeHeader(program: Program, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.labelLarge,
            color = AccentBlue,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = program.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = program.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ProgramSummaryCard(program: Program, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.home_weeks_days, program.weeks, program.daysPerWeek),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.home_methodology_model, program.methodology.model),
                style = MaterialTheme.typography.bodyMedium,
                color = AccentBlue,
            )
            if (program.scheduleSuggestion.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = stringResource(R.string.home_schedule_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = program.scheduleSuggestion.joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (program.scheduleNote.isNotEmpty()) {
                    Text(
                        text = program.scheduleNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun BlockCard(block: Block, modifier: Modifier = Modifier) {
    val accent = blockAccent(block.id)
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(accent),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.home_block_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.home_block_weeks, block.weeks.joinToString("، ")),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = block.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = block.nameEn,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = block.goal, style = MaterialTheme.typography.bodyMedium)
            if (block.emphasis.isNotEmpty()) {
                Text(
                    text = block.emphasis,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WeekPlanCard(week: Int, plan: WeekPlan, accent: Color, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.home_week_note, week),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            if (plan.load.isNotEmpty()) {
                TintedChip(text = plan.load, accent = accent)
            }
            Text(text = plan.note, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun DayQuickCard(day: TrainingDay, accent: Color, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ElevatedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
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
    }
}

@Composable
private fun VideosTeaserCard(onVideosClick: () -> Unit, modifier: Modifier = Modifier) {
    ElevatedCard(onClick = onVideosClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = AccentBlue,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_videos_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.home_videos_subtitle),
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
    }
}

@Composable
private fun PillarCard(pillar: Pillar, accent: Color, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = pillar.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = pillar.nameEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PillarStat(stringResource(R.string.pillar_reps_format, pillar.reps), accent)
            PillarStat(stringResource(R.string.pillar_load_format, pillar.load), accent)
            PillarStat(stringResource(R.string.pillar_rest_format, pillar.restS), accent)
            if (pillar.rpe.isNotEmpty()) {
                PillarStat(stringResource(R.string.pillar_rpe_format, pillar.rpe), accent)
            }
        }
    }
}

@Composable
private fun PillarStat(text: String, accent: Color, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accent),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DoubleProgressionCard(program: Program, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.home_double_progression_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = AccentBlue,
            )
            Text(text = program.progression.doubleProgressionRule, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun GuidelineCard(guideline: Guideline, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = guideline.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = AccentGold,
            )
            Text(
                text = guideline.text,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun pillarAccent(pillarId: String): Color = when (pillarId) {
    "strength" -> StrengthRed
    "hypertrophy" -> AccentGold
    "endurance" -> EnduranceMint
    else -> AccentBlue
}
