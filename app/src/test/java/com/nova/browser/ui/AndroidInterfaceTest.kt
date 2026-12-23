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
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(sdk=[36], qualifiers="w360dp-h780dp-port-xxhdpi")
class AndroidInterfaceTest {
    @get:Rule val compose = createComposeRule()

    private lateinit var root: android.view.View

    private fun currentWebView(view: android.view.View = root): android.webkit.WebView? {
        if (view is android.webkit.WebView) return view
        if (view is android.view.ViewGroup) for (i in 0 until view.childCount) {
            currentWebView(view.getChildAt(i))?.let { return it }
        }
        return null
    }

    private fun start(font: Float) {
        val store = NovaStore(RuntimeEnvironment.getApplication())
        store.savePreferences(NovaPreferences(animations=false,showNews=false))
        compose.setContent {
            root = androidx.compose.ui.platform.LocalView.current.rootView
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density,font)) { NovaApp() }
        }
    }

    @Test fun companionAndGame() {
        start(1f)
        compose.onNodeWithContentDescription("Моя Юки").performClick()
        compose.onNodeWithText("Погладить",substring=true).performScrollTo().performClick()
        compose.onNodeWithText("Погладить · 1",substring=true).assertExists()
        compose.onNodeWithText("Кружки").performScrollTo().performClick()
        compose.onNodeWithText("Где шарик?").assertExists()
        compose.onNodeWithContentDescription("Поиск").performClick()
        compose.onNodeWithText("Поиск или адрес сайта").assertExists()
    }

    @Test fun cityPicker() {
        start(1f)
        compose.onNodeWithText("Поиск или адрес сайта").assertIsDisplayed()
        compose.onNodeWithText("Погода").assertIsDisplayed().performClick()
        compose.onNodeWithText("Название города").assertExists()
        compose.onNodeWithText("Закрыть").performClick()
    }

    @Test fun homeAndChat() {
        start(1f)
        compose.onNodeWithContentDescription("Чат с помощником").performClick()
        compose.onAllNodesWithText("Юки").onFirst().assertExists()
    }

    @Test fun settingsAtLargeFont() {
        start(1.3f)
        compose.onNodeWithContentDescription("Меню").performClick()
        compose.onNodeWithText("Настройки").performClick()
        listOf("Основные","Внешний вид","ИИ и помощники","Юки","Браузер","Погода и новости","О приложении").forEach { label ->
            compose.onNodeWithText(label).performScrollTo().performClick()
            compose.onNodeWithContentDescription("Назад").performClick()
            compose.onNodeWithText("Настройки").assertExists()
        }
    }

    @Test fun searchAndTabs() {
        start(1f)
        compose.onNode(hasSetTextAction()).performTextInput("example.org")
        compose.onNodeWithContentDescription("Перейти").performClick()
        compose.onNodeWithText("https://example.org",substring=true).assertExists()
        compose.onNodeWithContentDescription("Новая вкладка").performClick()
        compose.onNodeWithContentDescription("Вкладки: 2").assertExists()
    }

    @Test fun sameBrowserViewAfterChatCompanionAndShelf() {
        start(1f)
        compose.onNode(hasSetTextAction()).performTextInput("example.org")
        compose.onNodeWithContentDescription("Перейти").performClick()
        val first = compose.runOnIdle { checkNotNull(currentWebView()) }
        for (page in listOf("Чат","Моя Юки","Вкладки: 1")) {
            if (page=="Чат") {
                compose.onNodeWithContentDescription("Меню").performClick()
                compose.onNodeWithText("Чат").performClick()
            } else compose.onNodeWithContentDescription(page).performClick()
            compose.onNodeWithContentDescription("Поиск").performClick()
            compose.runOnIdle { Assert.assertSame(first, currentWebView()) }
        }
    }

    @Test fun searchOptionsRequireExplicitAction() {
        start(1f)
        compose.onNodeWithContentDescription("Юки в поиске").performClick()
        compose.onNodeWithText("Настроить API").assertExists()
        compose.onNodeWithText("Закрыть").performClick()
        compose.onNodeWithText("Поиск или адрес сайта").assertExists()
    }

    private fun capture(name:String) {
        compose.waitForIdle()
        compose.runOnIdle {
            val b=android.graphics.Bitmap.createBitmap(root.width,root.height,android.graphics.Bitmap.Config.ARGB_8888)
            root.draw(android.graphics.Canvas(b))
            val folder=java.io.File("build/reports/neon").apply { mkdirs() }
            java.io.File(folder,"$name.png").outputStream().use {
                b.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it)
            }
        }
    }

    @Test fun startChatAndDraftSurviveSwitching() {
        start(1f)
        capture("06-Home")
        compose.onNodeWithContentDescription("Чат с помощником").performClick()
        capture("07-Chat")
        compose.onNodeWithText("Анекдот").performClick()
        compose.mainClock.advanceTimeBy(2100)
        compose.onNodeWithText("Расскажи анекдот").assertExists()
        compose.onNodeWithText("Ещё").assertExists()
        capture("08-Offline")
        compose.onNode(hasSetTextAction()).performTextInput("черновик")
        compose.onNodeWithContentDescription("Поиск").performClick()
        compose.onNodeWithContentDescription("Чат с помощником").performClick()
        compose.onNodeWithText("черновик").assertExists()
    }

    @Test fun librarySettingsAndGameGallery() {
        start(1f)
        compose.onNodeWithContentDescription("Архив").performClick()
        compose.onNodeWithText("Библиотека").assertIsDisplayed()
        capture("09-Library")
        compose.onNodeWithText("Угадай кружку").performScrollTo().performClick()
        compose.onNodeWithText("Где шарик?").assertExists()
        capture("10-Cups")
        compose.onNodeWithContentDescription("Меню").performClick()
        compose.onNodeWithText("Настройки").performClick()
        capture("11-Settings")
        compose.onNodeWithText("Основные").performClick()
        compose.onNodeWithText("Тема").performClick()
        compose.onNodeWithText("Светлая").performClick()
        compose.onNodeWithContentDescription("Поиск").performClick()
        capture("12-Day")
    }

    @Test fun preservesNovaAndImportsWebChatOnlyOnce() {
        val ctx=RuntimeEnvironment.getApplication()
        val prefs=ctx.getSharedPreferences("nova_local_store",0)
        prefs.edit().clear().putString("chat","""[{"role":"user","text":"NOVA","createdAt":7}]""").commit()
        val store=NovaStore(ctx)
        store.addHistory(HistoryEntry("https://atlas.example","Atlas",123))
        store.addBookmark(Bookmark("https://tabi.example","Kyoto",456))
        store.savePreferences(NovaPreferences(theme="light",language="en",saveHistory=false,cornerRadius=18f))
        store.saveChat("other",listOf(ChatMessage("user","Other assistant",4)))
        val file="""{"format":"nova-yuki-1","name":"A","theme":"dark","pets":42,"vibrate":false,
          "sound":false,"level":2,"stats":{"points":5,"streak":1,"best":2},
          "history":[{"role":"assistant","text":"From web","time":9}]}"""
        repeat(2) {
            val current=NovaStore(ctx)
            current.saveChat("yuki",parseYukiBackup(file).merge(current.loadChat("yuki")))
        }
        val fresh=NovaStore(ctx)
        Assert.assertEquals(listOf("NOVA","From web"),fresh.loadChat().map { it.text })
        Assert.assertTrue(fresh.loadChat().last().localArchive)
        Assert.assertEquals("Other assistant",fresh.loadChat("other").single().text)
        Assert.assertEquals("Kyoto",fresh.loadBookmarks().single().title)
        Assert.assertEquals("Atlas",fresh.loadHistory().single().title)
        Assert.assertEquals("light",fresh.loadPreferences().theme)
        Assert.assertFalse(fresh.loadPreferences().saveHistory)
        Assert.assertFalse(prefs.contains("chat"))
    }

    @Test fun linkingYukiDoesNotEnableSearchImplicitly() {
        start(1f)
        compose.onNodeWithContentDescription("Юки в поиске").performClick()
        compose.onNodeWithText("Настроить API").performClick()
        compose.onNodeWithText("Подключение · Юки").assertExists()
        compose.onNodeWithText("Проверить и сохранить").assertIsNotEnabled()
        compose.onNodeWithText("Закрыть").performClick()
        compose.runOnIdle {
            Assert.assertFalse(RuntimeEnvironment.getApplication().companionPrefs().contains("search_provider"))
        }
    }

    @Test fun cupsRoundWithoutNetwork() {
        start(1f)
        compose.onNodeWithContentDescription("Моя Юки").performClick()
        compose.onNodeWithText("Кружки").performScrollTo().performClick()
        compose.onNodeWithText("Начать").performScrollTo().performClick()
        compose.mainClock.advanceTimeBy(18000)
        compose.onNodeWithText("Выбери кружку").assertExists()
        compose.onNodeWithContentDescription("Кружка 1").performClick()
        compose.onNodeWithText("Играть снова").assertExists()
    }

    @Test fun forecastExpansion() {
        val place = com.nova.browser.briefing.Place("Амстердам",52.37,4.90)
        val forecast = com.nova.browser.briefing.parseForecast("""{
          "current":{"time":"2026-12-22T10:15","temperature_2m":3.4,"apparent_temperature":1,"weather_code":61,"is_day":1},
          "hourly":{"time":["2026-12-22T09:00","2026-12-22T10:00"],"temperature_2m":[2,3],"precipitation_probability":[30,65]},
          "daily":{"time":["2026-12-22"],"temperature_2m_min":[0],"temperature_2m_max":[6],"weather_code":[61],"precipitation_probability_max":[70]}}
        """)
        compose.setContent {
            androidx.compose.material3.MaterialTheme { WeatherPanel(place,forecast,false,false,{},{},{}) }
        }
        compose.onNodeWithText("3°C",substring=true).performClick()
        compose.onNodeWithText("10:00").assertExists()
        compose.onNodeWithText("09:00").assertDoesNotExist()
        compose.onNodeWithText("70%").assertExists()
    }
}
