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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.totalpower.anatomy.AccentBlue
import com.totalpower.anatomy.AccentGold
import com.totalpower.anatomy.EnduranceMint
import com.totalpower.anatomy.R
import com.totalpower.anatomy.model.Block
import com.totalpower.anatomy.model.Exercise
import com.totalpower.anatomy.model.Prescription
import com.totalpower.anatomy.model.SectionKind
import com.totalpower.anatomy.model.TrainingDay
import com.totalpower.anatomy.model.rxForBlock
import com.totalpower.anatomy.ui.components.ErrorState
import com.totalpower.anatomy.ui.components.LoadingState
import com.totalpower.anatomy.ui.components.MuscleTag
import com.totalpower.anatomy.ui.components.ScreenHeader
import com.totalpower.anatomy.ui.components.TintedChip
import com.totalpower.anatomy.ui.components.blockAccent
import com.totalpower.anatomy.ui.components.sectionAccent

/** Day detail: sections (strength/hypertrophy/endurance) with per-exercise prescriptions and "تم" checkboxes. */
@Composable
fun DayDetailScreen(
    dayId: String,
    week: Int,
    onBack: () -> Unit,
    onPlayVideo: (assetName: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DayDetailViewModel = viewModel(factory = DayDetailViewModel.factory(dayId, week)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (val s = state) {
        DayDetailUiState.Loading -> LoadingState(modifier)
        is DayDetailUiState.Error -> ErrorState(message = s.message, onRetry = viewModel::load, modifier = modifier)
        is DayDetailUiState.Content -> DayDetailContent(
            day = s.day,
            week = s.week,
            block = s.block,
            doneIndices = s.doneIndices,
            onToggleDone = viewModel::toggleDone,
            onBack = onBack,
            onPlayVideo = onPlayVideo,
            modifier = modifier,
        )
    }
}

@Composable
private fun DayDetailContent(
    day: TrainingDay,
    week: Int,
    block: Block,
    doneIndices: Set<Int>,
    onToggleDone: (Int) -> Unit,
    onBack: () -> Unit,
    onPlayVideo: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ScreenHeader(title = day.name, subtitle = day.nameEn, onBack = onBack)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TintedChip(text = stringResource(R.string.week_number, week), accent = AccentBlue)
                    TintedChip(text = block.name, accent = blockAccent(block.id))
                }
            }
        }
        item(key = "progress") {
            val total = day.sections.sumOf { it.exercises.size }
            ProgressCard(done = doneIndices.size, total = total)
        }
        day.video?.let { video ->
            item(key = "video") { WatchVideoCard(assetName = video, onPlayVideo = onPlayVideo) }
        }
        day.sections.forEachIndexed { sectionIndex, section ->
            item(key = "section_$sectionIndex") {
                SectionHeader(
                    kind = section.kind,
                    name = section.name,
                    nameEn = section.nameEn,
                )
            }
            // Exercise index is the 0-based position across all sections of the day;
            // it matches the CompletionStore key "done_{week}_{dayId}_{exerciseIndex}".
            val baseIndex = day.sections.take(sectionIndex).sumOf { it.exercises.size }
            itemsIndexed(
                items = section.exercises,
                key = { index, _ -> "ex_${sectionIndex}_$index" },
            ) { index, exercise ->
                ExerciseCard(
                    exercise = exercise,
                    rx = exercise.rxForBlock(block.id),
                    isDone = (baseIndex + index) in doneIndices,
                    accent = sectionAccent(section.kind),
                    onToggleDone = { onToggleDone(baseIndex + index) },
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(kind: SectionKind, name: String, nameEn: String, modifier: Modifier = Modifier) {
    val accent = sectionAccent(kind)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(accent),
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = nameEn,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ProgressCard(done: Int, total: Int, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.day_detail_progress),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.progress_summary, done, total),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            LinearProgressIndicator(
                progress = { if (total <= 0) 0f else done.toFloat() / total },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            if (total > 0 && done >= total) {
                Text(
                    text = stringResource(R.string.day_all_done),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = EnduranceMint,
                )
            }
        }
    }
}

@Composable
private fun WatchVideoCard(assetName: String, onPlayVideo: (String) -> Unit, modifier: Modifier = Modifier) {
    ElevatedCard(
        onClick = { onPlayVideo(assetName) },
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentGold.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = AccentGold,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.day_watch_video),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = assetName,
                    style = MaterialTheme.typography.labelSmall,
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
private fun ExerciseCard(
    exercise: Exercise,
    rx: Prescription?,
    isDone: Boolean,
    accent: Color,
    onToggleDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (isDone) TextDecoration.LineThrough else null,
                    )
                    Text(
                        text = exercise.nameEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    MuscleTag(muscleKey = exercise.muscle)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Checkbox(
                        checked = isDone,
                        onCheckedChange = { onToggleDone() },
                        colors = CheckboxDefaults.colors(checkedColor = accent),
                    )
                    Text(
                        text = stringResource(R.string.done),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (rx != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TintedChip(text = stringResource(R.string.sets_reps_format, rx.sets, rx.reps), accent = accent)
                    if (rx.load.isNotEmpty()) {
                        TintedChip(text = stringResource(R.string.load_format, rx.load), accent = accent)
                    }
                    TintedChip(text = stringResource(R.string.rest_format, rx.restS), accent = accent)
                }
            }
            if (exercise.cue.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = 0.10f),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.cue_title),
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = exercise.cue,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
