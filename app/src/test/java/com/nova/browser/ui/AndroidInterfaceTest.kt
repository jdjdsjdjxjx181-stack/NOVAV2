package com.nova.browser.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import com.nova.browser.data.*
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[36], qualifiers="w360dp-h780dp-port-xxhdpi")
class AndroidInterfaceTest {
    @get:Rule val compose = createComposeRule()

    private fun start(font: Float) {
        val store = NovaStore(RuntimeEnvironment.getApplication())
        store.savePreferences(NovaPreferences(animations=false,showNews=false))
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density,font)) { NovaApp() }
        }
    }

    @Test fun homeAndChat() {
        start(1f)
        compose.onNodeWithText("Поиск или адрес сайта").assertIsDisplayed()
        compose.onNodeWithText("Погода").performScrollTo().performClick()
        compose.onNodeWithText("Название города").assertExists()
        compose.onNodeWithText("Закрыть").performClick()
        compose.onNodeWithContentDescription("Чат с помощником").performClick()
        compose.onAllNodesWithText("Юки").onFirst().assertExists()
    }

    @Test fun settingsAtLargeFont() {
        start(1.3f)
        compose.onNodeWithContentDescription("Меню").performClick()
        listOf("Основные","Внешний вид","ИИ и помощники","Юки","Браузер","Погода и новости","О приложении").forEach { label ->
            compose.onNodeWithText(label).performScrollTo().performClick()
            compose.onNodeWithContentDescription("Назад").performClick()
            compose.onNodeWithText("Настройки").assertExists()
        }
    }
}
