package com.totalpower.anatomy.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.totalpower.anatomy.AccentBlue
import com.totalpower.anatomy.AccentGold
import com.totalpower.anatomy.EnduranceMint
import com.totalpower.anatomy.R
import com.totalpower.anatomy.StrengthRed
import com.totalpower.anatomy.model.Program
import com.totalpower.anatomy.model.SectionKind
import com.totalpower.anatomy.model.blockForWeek

// ── Accent color mapping ────────────────────────────────────────────────────

/** Palette used to color-code the two mesocycle blocks (and beyond). */
private val BlockPalette = listOf(AccentBlue, AccentGold)

/** Stable accent color for a block id (1 -> blue, 2 -> gold, wraps around). */
fun blockAccent(blockId: Int): Color = BlockPalette[(blockId - 1).mod(BlockPalette.size)]

/** Section-kind color: strength = red-ish, hypertrophy = gold, endurance = mint. */
fun sectionAccent(kind: SectionKind): Color = when (kind) {
    SectionKind.STRENGTH -> StrengthRed
    SectionKind.HYPERTROPHY -> AccentGold
    SectionKind.ENDURANCE -> EnduranceMint
}

// ── Muscle names ────────────────────────────────────────────────────────────

private val MuscleLabelRes = mapOf(
    "chest" to R.string.muscle_chest,
    "back" to R.string.muscle_back,
    "shoulders" to R.string.muscle_shoulders,
    "biceps" to R.string.muscle_biceps,
    "triceps" to R.string.muscle_triceps,
    "quads" to R.string.muscle_quads,
    "hamstrings" to R.string.muscle_hamstrings,
    "calves" to R.string.muscle_calves,
    "abs" to R.string.muscle_abs,
)

/** Localized display name of a muscle key, falling back to a capitalized key. */
@Composable
fun muscleLabel(muscleKey: String): String =
    MuscleLabelRes[muscleKey]?.let { stringResource(it) }
        ?: muscleKey.replaceFirstChar { it.uppercaseChar() }

// ── Loading / error states ──────────────────────────────────────────────────

@Composable
fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ErrorState(message: String?, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.error_loading_program),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            message?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
        }
    }
}

// ── Headers & titles ────────────────────────────────────────────────────────

@Composable
fun ScreenHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, accent: Color = AccentBlue) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 4.dp, height = 18.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

// ── Small building blocks ───────────────────────────────────────────────────

/** Rounded, tinted chip used for prescriptions (sets/load/rest), week and block tags. */
@Composable
fun TintedChip(text: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.14f),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = accent,
        )
    }
}

/** Arabic (or fallback English) tag for a muscle key. */
@Composable
fun MuscleTag(muscleKey: String, modifier: Modifier = Modifier) {
    TintedChip(
        text = muscleLabel(muscleKey),
        accent = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}

/** Circular numbered badge used in the training-day rows. */
@Composable
fun NumberBadge(number: Int, accent: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.15f))
            .border(1.dp, accent, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = number.toString(),
            style = MaterialTheme.typography.titleSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Week chip color-coded by the block the week belongs to. */
@Composable
fun WeekChip(
    week: Int,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        label = { Text(stringResource(R.string.week_number, week)) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = accent.copy(alpha = 0.10f),
            labelColor = accent.copy(alpha = 0.85f),
            selectedContainerColor = accent.copy(alpha = 0.28f),
            selectedLabelColor = accent,
        ),
        border = BorderStroke(1.dp, accent.copy(alpha = if (selected) 1f else 0.35f)),
    )
}

/** Horizontal strip of week chips (1..weeks), each colored by its block. */
@Composable
fun WeekChipsRow(
    program: Program,
    selectedWeek: Int,
    onWeekSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        items((1..program.weeks).toList(), key = { it }) { week ->
            val accent = program.blockForWeek(week)?.let { blockAccent(it.id) } ?: AccentBlue
            WeekChip(
                week = week,
                selected = week == selectedWeek,
                accent = accent,
                onClick = { onWeekSelected(week) },
            )
        }
    }
}
