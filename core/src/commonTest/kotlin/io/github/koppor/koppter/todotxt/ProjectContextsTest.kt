package io.github.koppor.koppter.todotxt

import kotlin.test.Test
import kotlin.test.assertEquals

class ProjectContextsTest {
    private fun tasks(text: String) = TodoFile.parse(text.trimIndent()).entries.map { it.task }

    // [utest->dsn~edit-related-names~2]
    @Test
    fun theContextOfEveryEarlierTaskOfTheProjectIsFound() {
        val tasks = tasks(
            """
            x 2026-11-02 Get the flu shot +Impfung @Gesundheit
            Book the booster +Impfung @Gesundheit
            Call the office @phone
            """,
        )
        assertEquals(listOf("Gesundheit"), contextsUsedWith(tasks, "Impfung", 3))
    }

    // [utest->dsn~edit-related-names~2]
    @Test
    fun theContextsOnTheMostTasksComeFirstAndALowerProjectCounts() {
        val tasks = tasks(
            """
            A +Fair @phone
            B +Fair>Booth @errands
            C +Fair @errands
            D +Fair @home
            E +Fair @desk
            F +Fairground @garden
            """,
        )
        assertEquals(listOf("errands", "phone", "home"), contextsUsedWith(tasks, "Fair", 3))
    }

    // [utest->dsn~edit-related-names~2]
    @Test
    fun aProjectWithoutTasksHasNoContexts() {
        assertEquals(emptyList(), contextsUsedWith(tasks("A +Other @phone"), "Fair", 3))
    }
}
