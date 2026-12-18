package com.totalpower.anatomy.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Kotlinx-serialization models that map 1:1 onto `assets/program.json`
 * (the full 8-week hybrid PHAT / Powerbuilding program).
 *
 * JSON uses snake_case; Kotlin properties use camelCase and are linked with
 * [SerialName] so the payload is matched exactly (see `program.json`).
 */

@Serializable
data class Program(
    val id: String,
    val name: String,
    val subtitle: String,
    val language: String = "ar",
    val direction: String = "rtl",
    @SerialName("anatomical_language") val anatomicalLanguage: String = "en",
    @SerialName("days_per_week") val daysPerWeek: Int,
    val weeks: Int,
    val methodology: Methodology,
    val blocks: List<Block> = emptyList(),
    @SerialName("schedule_note") val scheduleNote: String = "",
    @SerialName("schedule_suggestion") val scheduleSuggestion: List<String> = emptyList(),
    val days: List<TrainingDay> = emptyList(),
    val progression: Progression,
    val guidelines: List<Guideline> = emptyList(),
    @SerialName("muscle_video_map") val muscleVideoMap: Map<String, String> = emptyMap(),
    @SerialName("video_streaming_note") val videoStreamingNote: String = "",
)

@Serializable
data class Methodology(
    val model: String = "",
    val pillars: List<Pillar> = emptyList(),
)

/** One methodology pillar: strength / hypertrophy / endurance with its prescription ranges. */
@Serializable
data class Pillar(
    val id: String,
    val name: String,
    @SerialName("name_en") val nameEn: String = "",
    val reps: String,
    val load: String,
    @SerialName("rest_s") val restS: Int,
    val rpe: String = "",
)

/** A mesocycle block (weeks 1-4 strength, weeks 5-8 hypertrophy). */
@Serializable
data class Block(
    val id: Int,
    val name: String,
    @SerialName("name_en") val nameEn: String = "",
    val weeks: List<Int> = emptyList(),
    val goal: String = "",
    @SerialName("goal_en") val goalEn: String = "",
    val emphasis: String = "",
)

/** A training day (d1..d4) with its sections and exercises. */
@Serializable
data class TrainingDay(
    val id: String,
    val order: Int,
    val name: String,
    @SerialName("name_en") val nameEn: String = "",
    @SerialName("focus_muscles") val focusMuscles: List<String> = emptyList(),
    val video: String? = null,
    val sections: List<Section> = emptyList(),
)

/** A section of a training day (max strength / hypertrophy / endurance finisher). */
@Serializable
data class Section(
    val kind: SectionKind,
    val name: String,
    @SerialName("name_en") val nameEn: String = "",
    val exercises: List<Exercise> = emptyList(),
)

/** Section kinds as they appear in the JSON `kind` field. */
@Serializable
enum class SectionKind {
    @SerialName("strength") STRENGTH,
    @SerialName("hypertrophy") HYPERTROPHY,
    @SerialName("endurance") ENDURANCE,
}

@Serializable
data class Exercise(
    val name: String,
    @SerialName("name_en") val nameEn: String = "",
    val muscle: String = "",
    val rx: List<Prescription> = emptyList(),
    val cue: String = "",
)

/** Per-block prescription (`rx`) of an exercise: sets/reps/load/rest. */
@Serializable
data class Prescription(
    val block: Int,
    val sets: Int,
    val reps: String,
    val load: String,
    @SerialName("rest_s") val restS: Int,
)

@Serializable
data class Progression(
    @SerialName("strength_block_weeks") val strengthBlockWeeks: List<WeekPlan> = emptyList(),
    @SerialName("hypertrophy_block_weeks") val hypertrophyBlockWeeks: List<WeekPlan> = emptyList(),
    @SerialName("double_progression_rule") val doubleProgressionRule: String = "",
)

/** Weekly progression entry: target load + coaching note. */
@Serializable
data class WeekPlan(
    val week: Int,
    val load: String = "",
    val note: String = "",
)

@Serializable
data class Guideline(
    val title: String,
    val text: String,
)

/** Returns the block the given week (1..8) belongs to, or null when out of range. */
fun Program.blockForWeek(week: Int): Block? = blocks.firstOrNull { week in it.weeks }

/** Returns the per-week progression plan (load + note) for the given week. */
fun Program.progressionForWeek(week: Int): WeekPlan? =
    progression.strengthBlockWeeks.firstOrNull { it.week == week }
        ?: progression.hypertrophyBlockWeeks.firstOrNull { it.week == week }

/**
 * Resolves the prescription of an exercise for the given block id:
 * the matching `rx` entry, falling back to the first one.
 */
fun Exercise.rxForBlock(blockId: Int): Prescription? =
    rx.firstOrNull { it.block == blockId } ?: rx.firstOrNull()
