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
        BrowserTab("0","Исландия","https://atlas.example"),
        BrowserTab("1","Киото","https://tabi.example"),
        BrowserTab("2","Погода","https://meteo.example"),
        BrowserTab("3","Дюны","https://dunes.example")
    )

    @Test fun animatedPettingAndBreathing() {
        val ctx = RuntimeEnvironment.getApplication()
        ctx.companionPrefs().edit().clear().putBoolean("sound",false).putBoolean("vibrate",false).commit()
        compose.mainClock.autoAdvance=false
        compose.setContent {
            view=LocalView.current
            CompositionLocalProvider(LocalOptions provides NovaPreferences(animations=true,yukiMotion=true)) {
                MaterialTheme(colorScheme=darkColorScheme()) {
                    Box(Modifier.fillMaxSize()) {
                        Terrace()
                        CompanionPage({},{},{},{})
                    }
                }
            }
        }
        compose.mainClock.advanceTimeBy(100)
        fun modelFrame(): Bitmap {
            val rect=compose.onNodeWithContentDescription("Юки").fetchSemanticsNode().boundsInRoot
            return compose.runOnIdle {
                val frame=Bitmap.createBitmap(rect.width.toInt(),rect.height.toInt(),Bitmap.Config.ARGB_8888)
                val canvas=PlatformCanvas(frame)
                canvas.translate(-rect.left,-rect.top)
                view.draw(canvas)
                frame
            }
        }
        val before=modelFrame()
        compose.mainClock.advanceTimeBy(1440)
        val idle=modelFrame()
        Assert.assertFalse("Yuki should move even before touch",before.sameAs(idle))
        compose.onNodeWithText("Погладить · 0").performClick()
        compose.mainClock.advanceTimeBy(420)
        compose.onNodeWithText("Погладить · 1").assertExists()
        val pet=modelFrame()
        Assert.assertFalse("Petting should change the pose",idle.sameAs(pet))
        photograph("05-Pet")
        compose.mainClock.advanceTimeBy(1500)
        compose.onNodeWithText("Погладить · 1").assertExists()
        Assert.assertFalse("Pet reaction should subside",pet.sameAs(modelFrame()))
    }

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
                    Scaffold(containerColor=NovaSurface.base(),contentWindowInsets=WindowInsets.safeDrawing) { pad ->
                        Box(Modifier.fillMaxSize().padding(pad)) {
                            when(scene) {
                                0 -> Column(Modifier.fillMaxSize()) {
                                    Image(pages.first(),null,Modifier.weight(1f).fillMaxWidth(),contentScale=ContentScale.FillBounds)
                                    BrowserAddress(tabs.first().url,emptyList(),false,{},{},{},{})
                                    BrowseDock(tabs.size,BrowserActions({},{},{},{scene=1},{scene=2},{},{},{},{},{}))
                                }
                                1 -> TabShelf(tabs,"0",{ pages[it.toInt()] },{ scene=0 },{},{},{scene=0},{scene=2})
                                2 -> {
                                    Terrace()
                                    CompanionPage({},{},{scene=0},{})
                                }
                            }
                        }
                    }
                }
            }
        }
        photograph("01-Browser")
        compose.onNodeWithContentDescription("Вкладки: 4").performClick()
        compose.onNodeWithText("Исландия").assertIsDisplayed()
        photograph("02-Tabs")
        compose.onNode(hasSetTextAction()).performTextInput("tabi")
        compose.onNodeWithText("Киото").assertExists()
        compose.onNodeWithText("Исландия").assertDoesNotExist()
        compose.onNodeWithContentDescription("Очистить").performClick()
        compose.onNodeWithContentDescription("Список").performClick()
        compose.onNodeWithText("Исландия").assertExists()
        compose.onNodeWithContentDescription("Сетка").performClick()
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
        compose.onNodeWithContentDescription("Поиск").performClick()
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
        if (index==0) {
            val page = Bitmap.createBitmap(1080,1980,Bitmap.Config.ARGB_8888)
            val canvas = PlatformCanvas(page)
            val pen = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.scale(3f,3f)
            canvas.drawColor(0xFFFAF9F6.toInt())
            val shore = javaClass.getResourceAsStream("/shore.webp")!!.use { android.graphics.BitmapFactory.decodeStream(it)!! }
            canvas.drawBitmap(shore,null,android.graphics.RectF(0f,62f,360f,512f),pen)
            pen.color = 0xFF22231F.toInt()
            pen.textSize=21f
            pen.isFakeBoldText=true
            canvas.drawText("A T L A S",20f,39f,pen)
            pen.strokeWidth=1.6f
            for (y in 26..36 step 5) canvas.drawLine(316f,y.toFloat(),338f,y.toFloat(),pen)
            pen.textSize=11f
            canvas.drawText("МАРШРУТЫ     /     7 МИН",20f,543f,pen)
            pen.isFakeBoldText=false
            pen.textSize=31f
            pen.typeface=android.graphics.Typeface.SERIF
            canvas.drawText("Исландия. У края",20f,587f,pen)
            canvas.drawText("Атлантики",20f,623f,pen)
            return page
        }
        if(index==2) {
            val page=Bitmap.createBitmap(600,930,Bitmap.Config.ARGB_8888)
            val canvas=PlatformCanvas(page)
            canvas.scale(2f,2f)
            val p=Paint(Paint.ANTI_ALIAS_FLAG)
            p.shader=LinearGradient(0f,0f,0f,420f,0xFFACCCEA.toInt(),0xFFEAF2FB.toInt(),Shader.TileMode.CLAMP)
            canvas.drawRect(0f,0f,300f,465f,p)
            p.shader=null
            p.color=0xFF23314D.toInt()
            p.textSize=22f
            canvas.drawText("Рейкьявик",22f,43f,p)
            p.textSize=74f
            canvas.drawText("12°",22f,134f,p)
            p.color=0xFFFFE08D.toInt()
            canvas.drawCircle(215f,102f,36f,p)
            p.color=0xFFFAFBFF.toInt()
            canvas.drawCircle(197f,133f,21f,p)
            canvas.drawCircle(220f,126f,28f,p)
            canvas.drawCircle(246f,137f,17f,p)
            canvas.drawRect(196f,126f,246f,154f,p)
            canvas.drawRoundRect(16f,200f,284f,434f,24f,24f,p)
            p.color=0xFF23314D.toInt()
            p.textSize=17f
            for(i in 0..3) {
                val y=240f+50*i
                canvas.drawText(listOf("Сегодня","Завтра","Четверг","Пятница")[i],32f,y,p)
                canvas.drawText("${12+i}°",220f,y,p)
            }
            return page
        }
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
