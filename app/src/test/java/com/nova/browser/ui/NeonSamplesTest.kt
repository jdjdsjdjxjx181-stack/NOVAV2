package com.nova.browser.ui

import android.graphics.Bitmap
import android.graphics.Canvas as PlatformCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.view.View
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.nova.browser.data.*
import java.io.File
import kotlin.math.*
import kotlin.random.Random
import org.junit.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Offline, synthetic page fixtures only. No WebView data or production user state enters a report. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk=[36], qualifiers="w360dp-h780dp-port-xxhdpi")
class NeonSamplesTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var view: View
    private val tabs = listOf(
        BrowserTab("0","Сияние","https://sever.example"),
        BrowserTab("1","Киото","https://tabi.example"),
        BrowserTab("2","Озёра Алтая","https://atlas.example"),
        BrowserTab("3","Дюны","https://dunes.example")
    )

    @Test fun galleryAndGestures() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.companionPrefs().edit().clear().putBoolean("sound",false).putBoolean("vibrate",false).commit()
        val pages = tabs.indices.map { landscapePage(it).asImageBitmap() }
        var scene by mutableIntStateOf(0)
        var day by mutableStateOf(false)
        compose.setContent {
            view = LocalView.current
            CompositionLocalProvider(LocalOptions provides NovaPreferences(animations=false)) {
                MaterialTheme(colorScheme = if (day) lightColorScheme() else darkColorScheme()) {
                    val destinations = listOf(Triple(0,"Поиск",NovaIcons.Language),Triple(1,"Чат",NovaIcons.SmartToy),
                        Triple(2,"Моя Юки",NovaIcons.Favorite),Triple(3,"Архив",NovaIcons.Bookmark),Triple(4,"Меню",NovaIcons.Settings))
                    Scaffold(modifier = Modifier.neonSky(), containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = { GlassDock(if(scene == 2) 2 else 0,destinations,2,1f) { if (it == 2 || it == 0) scene = it } }
                    ) { pad ->
                        Box(Modifier.fillMaxSize().padding(pad).padding(horizontal = 12.dp)) {
                            when (scene) {
                                0 -> Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    BrowserAddress(tabs.first().url, tabs.size, emptyList(), {}, {}, { scene=1 }, {})
                                    Image(pages.first(),null,Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(22.dp)),
                                        contentScale = ContentScale.FillBounds)
                                    WebTools({},{},{},{})
                                }
                                1 -> TabShelf(tabs,"0",{ pages[it.toInt()] },{ scene=0 },{},{},{scene=0})
                                2 -> CompanionPage({}, {})
                            }
                        }
                    }
                }
            }
        }
        photograph("01-Browser")
        compose.onNodeWithContentDescription("Вкладки: 4").performClick()
        compose.onNodeWithText("Сияние").assertIsDisplayed()
        photograph("02-Tabs")
        compose.onNodeWithContentDescription("Моя Юки").performClick()
        compose.onNodeWithText("Погладить · 0").assertIsDisplayed()
        photograph("03-Yuki")
        compose.onNodeWithContentDescription("Юки").performTouchInput {
            swipe(Offset(width*.33f,height*.15f), Offset(width*.62f,height*.21f), durationMillis=320)
        }
        compose.onNodeWithText("Погладить · 1").assertExists()
        compose.onNodeWithText("Погладить · 1").performClick()
        compose.onNodeWithText("Погладить · 1").assertExists()
        compose.runOnIdle { day = true }
        photograph("04-Light")
    }

    private fun photograph(name: String) {
        compose.waitForIdle()
        compose.runOnIdle {
            val b = Bitmap.createBitmap(view.width,view.height,Bitmap.Config.ARGB_8888)
            view.draw(PlatformCanvas(b))
            val folder = File("build/reports/neon").apply { mkdirs() }
            File(folder,"$name.png").outputStream().use { b.compress(Bitmap.CompressFormat.PNG,100,it) }
        }
    }

    /** Test-only artwork, drawn at the same density as the phone. */
    private fun landscapePage(index: Int): Bitmap {
        val b = Bitmap.createBitmap(1008,1632,Bitmap.Config.ARGB_8888)
        val c = PlatformCanvas(b)
        c.scale(3f,3f)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val colors = listOf(
            longArrayOf(0xFF070F27,0xFF103456,0xFF307BA4,0xFFFF98AE),
            longArrayOf(0xFF492953,0xFFAE5975,0xFFFF9882,0xFFFFD6B0),
            longArrayOf(0xFF0A4268,0xFF288AB0,0xFF8FDEEB,0xFFE6FBFF),
            longArrayOf(0xFF302046,0xFF865166,0xFFF5884F,0xFFFFDC7D)
        )[index].map { it.toInt() }.toIntArray()
        p.shader = LinearGradient(0f,0f,0f,342f,colors,null,Shader.TileMode.CLAMP)
        c.drawRect(0f,0f,336f,544f,p)
        p.shader = null
        val rand = Random(107 + index)
        repeat(350) {
            p.color = android.graphics.Color.argb(rand.nextInt(45,235),243,251,255)
            c.drawCircle(rand.nextFloat()*336,rand.nextFloat()*276,rand.nextFloat()*.7f,p)
        }
        if (index == 0) {
            for (i in 0..1) for (x in 0..336) {
                val y = 124f+i*78f + 32f*sin(x*.016f+i) + 10f*cos(x*.047f) + x*.085f
                val rgb = if (i==0) 0x0038FFD1 else 0x00A797FF
                val alpha = ((.6f+.35f*sin(x*.04f)) * rand.nextInt(140,244)).toInt()
                p.shader = LinearGradient(x.toFloat(), y, x+30f, y-116f,
                    intArrayOf(rgb, rgb or (alpha shl 24),rgb or (alpha/2 shl 24),rgb),
                    floatArrayOf(0f,.10f,.32f,1f), Shader.TileMode.CLAMP)
                p.strokeWidth = 1.4f
                c.drawLine(x.toFloat(),y,x+30f,y-116f,p)
            }
            p.shader = null
        } else {
            p.color = 0xFFFFEDCC.toInt()
            c.drawCircle(215f,162f,45f,p)
        }
        for (i in 0..4) {
            val ridge = Path().apply { moveTo(0f,544f) }
            for (x in 0..336) {
                val peak = abs((x-170+i*14)%220) * .28f
                val sharp = if (index == 3) 0f else 6f*sin(x*.12f+i)+rand.nextFloat()*4f
                val y = 240f + i*38f + peak + 32f*cos(x*.025f+i*2+index) + sharp
                ridge.lineTo(x.toFloat(), y)
            }
            ridge.lineTo(336f,544f)
            ridge.close()
            p.color = listOf(0xFF505F87,0xFF273C61,0xFF1F3051,0xFF101D39,0xFF07152C)[i].toInt()
            if (index%2 != 0) p.color = listOf(0xFFB96856,0xFFA44243,0xFF762C40,0xFF502139,0xFF321B33)[i].toInt()
            c.drawPath(ridge,p)
        }
        p.color = android.graphics.Color.WHITE
        p.isFakeBoldText = true
        p.textSize = 17f
        c.drawText(listOf("С Е В Е Р","T A B I","А Т Л А С","D U N E S")[index],20f,35f,p)
        p.strokeWidth = 1.6f
        for (y in 24..34 step 5) c.drawLine(296f,y.toFloat(),316f,y.toFloat(),p)
        p.textSize = 12f
        c.drawText("ПУТЕШЕСТВИЯ     /     6 МИН",20f,386f,p)
        p.textSize = 33f
        c.drawText(listOf("В погоне за","Киото","Дикие озёра","За горизонт")[index],20f,431f,p)
        c.drawText(listOf("сиянием","на закате","Алтая","Сахары")[index],20f,470f,p)
        p.isFakeBoldText = false
        p.textSize = 16f
        c.drawText("Читать статью    →",20f,516f,p)
        return b
    }
}
