package com.gymbro.local.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse

import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutPlanSeedTest {
    @Test fun `all plans have unique stable records`() {
        val seeds = WorkoutPlanSeedData.all

        assertEquals(listOf("gymbro-ppl-45-v2", "gymbro-upper-lower-45"), seeds.map { it.plan.id })
        assertEquals(seeds.flatMap { it.days }.size, seeds.flatMap { it.days }.map { it.id }.toSet().size)
        assertEquals(seeds.flatMap { it.prescriptions }.size, seeds.flatMap { it.prescriptions }.map { it.id }.toSet().size)
        assertTrue(seeds.flatMap { it.prescriptions }.all { prescription ->
            seeds.flatMap { it.exercises }.any { it.id == prescription.exerciseId }
        })
    }

    @Test fun `upper lower seed preserves the approved two day prescriptions`() {
        val seed = WorkoutPlanSeedData.upperLower45

        assertEquals("gymbro-upper-lower-45", seed.plan.id)
        assertEquals(2, seed.plan.sessionsPerWeek)
        assertEquals(listOf("upper-lower-upper", "upper-lower-lower"), seed.days.map { it.id })
        assertEquals(
            listOf(
                "chest-press", "lat-pulldown", "incline-press", "seated-row",
                "shoulder-press", "rear-delt", "triceps-pushdown", "cable-curl",
            ),
            seed.prescriptions.filter { it.dayId == "upper-lower-upper" }.sortedBy { it.position }.map { it.exerciseId },
        )
        assertEquals(
            listOf("smith-squat", "smith-rdl", "hip-thrust", "leg-curl-machine", "hip-abductor", "calf-raise"),
            seed.prescriptions.filter { it.dayId == "upper-lower-lower" }.sortedBy { it.position }.map { it.exerciseId },
        )
        assertEquals(
            ExercisePrescriptionEntity(
                "upper-lower-lower-leg-curl-machine", "upper-lower-lower", "leg-curl-machine", 3, 2, 10, 15, 90, true,
            ),
            seed.prescriptions.single { it.exerciseId == "leg-curl-machine" },
        )
    }

    @Test fun `canonical PPL seed has stable ids and complete V2 library and prescriptions`() {
        val seed = WorkoutPlanSeedData.ppl45v2

        assertEquals("gymbro-ppl-45-v2", seed.plan.id)
        assertEquals(listOf("push", "pull", "legs"), seed.days.map { it.id })
        assertEquals(29, seed.exercises.size)
        assertEquals(
            listOf("chest-press", "incline-press", "shoulder-press", "lateral-raise", "triceps-pushdown"),
            seed.prescriptions.filter { it.dayId == "push" }.sortedBy { it.position }.map { it.exerciseId },
        )
        assertEquals("Rope Triceps Pushdown", seed.exercises.single { it.id == "triceps-pushdown" }.name)
        assertTrue(seed.exercises.none { it.id == "rope-triceps-pushdown" })
        assertEquals(
            ExercisePrescriptionEntity("legs-hip-abductor", "legs", "hip-abductor", 3, 2, 12, 20, 60, true),
            seed.prescriptions.single { it.dayId == "legs" && it.exerciseId == "hip-abductor" },
        )
    }

    @Test fun `untouched recognized seed refreshes but edited record is preserved`() {
        val oldCanonical = ExerciseEntity("stable", "Old seed", "back", "machine", true)
        val newCanonical = oldCanonical.copy(name = "New seed")

        assertEquals(newCanonical, refreshSeedRecord(oldCanonical, oldCanonical, newCanonical))
        assertEquals(
            oldCanonical.copy(name = "My edit", isSeeded = false),
            refreshSeedRecord(oldCanonical.copy(name = "My edit", isSeeded = false), oldCanonical, newCanonical),
        )
        assertEquals(newCanonical, refreshSeedRecord(null, oldCanonical, newCanonical))
    }

    @Test fun `prescription edit and reorder mark recognized seed as user edited`() {
        val original = WorkoutPlanSeedData.ppl45v2.prescriptions.first()

        val edited = original.userEdited(sets = 4, minReps = 5, maxReps = 8, restSeconds = 150, position = 2)

        assertEquals(4, edited.sets)
        assertEquals(5, edited.minReps)
        assertEquals(8, edited.maxReps)
        assertEquals(150, edited.restSeconds)
        assertEquals(2, edited.position)
        assertFalse(edited.isSeeded)
        assertTrue(original.isSeeded)
    }
}
