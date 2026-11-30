package io.github.koppor.koppter.ui

import androidx.compose.ui.ExperimentalComposeUiApi
import kotlin.test.Test
import kotlin.test.assertFalse

class DialogPropertiesTest {
    // [utest->dsn~dialog-without-animation~1]
    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun dialogsDoNotFade() {
        assertFalse(dialogProperties().animateTransition)
        assertFalse(dialogProperties(usePlatformDefaultWidth = false).animateTransition)
    }
}
