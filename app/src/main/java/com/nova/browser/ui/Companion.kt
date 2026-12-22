package com.nova.browser.ui

import android.content.Context
import android.media.AudioTrack
import android.media.AudioFormat
import android.media.AudioAttributes
import android.os.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.*
import com.nova.browser.R
import kotlinx.coroutines.*
import kotlin.math.*

internal fun Context.companionPrefs() = getSharedPreferences("nova_companion",Context.MODE_PRIVATE)
internal fun Context.pulse() {
    if (companionPrefs().getBoolean("vibrate", true)) runCatching {
        getSystemService(android.os.Vibrator::class.java)?.vibrate(VibrationEffect.createOneShot(15, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
private suspend fun purr() = withContext(Dispatchers.IO) {
    val samples = ShortArray(11200) { i ->
        val t = i / 16000.0
        (5100*sin(2*PI*(175*t-56*t*t))*sin(PI*t/.7)*(.55+.45*sin(50*PI*t))).toInt().toShort()
    }
    val audio = runCatching {
        AudioTrack.Builder().setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
            .setAudioFormat(AudioFormat.Builder().setSampleRate(16000).setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
            .setBufferSizeInBytes(samples.size*2).setTransferMode(AudioTrack.MODE_STATIC).build()
    }.getOrNull() ?: return@withContext
    try {
        audio.write(samples,0,samples.size)
        audio.play()
        delay(750)
    } catch (_: IllegalStateException) {
    } finally { audio.release() }
}

@Composable
internal fun CompanionPage(chat:()->Unit, game:()->Unit) {
    val ctx = LocalContext.current
    val prefs = ctx.companionPrefs()
    val options = LocalOptions.current
    val scope = rememberCoroutineScope()
    var pets by remember { mutableIntStateOf(prefs.getInt("pets",0)) }
    val name = prefs.getString("name","").orEmpty()
    var quote by remember { mutableStateOf(if(name.isBlank()) "Хмпф… Я вовсе не ждала тебя!" else "О, $name! Я тут просто мимо проходила…") }
    val motion = remember { Animatable(1f) }
    var zone by remember { mutableStateOf(TouchZone.HEAD) }
    var last by remember { mutableLongStateOf(-2000L) }
    fun react(hit:TouchZone) {
        val now = SystemClock.elapsedRealtime()
        if (now-last < 1350) return
        last = now
        zone = hit
        ctx.pulse()
        val words = when(hit) {
            TouchZone.HEAD -> {
                pets++
                prefs.edit().putInt("pets",pets).apply()
                if(prefs.getBoolean("sound",true)) scope.launch { purr() }
                listOf("Эй… Ну ладно, ещё чуть-чуть.","Я не мурлычу! Это наушники…","Только ушки не помни, хорошо?","М-м… Никому об этом ни слова!","Твоя рука такая тёплая…")
            }
            TouchZone.HAND -> listOf("Привет-привет! Я тебя вижу.","Ладно, держи пять!","А вот и ты!")
            TouchZone.BODY -> listOf("Хи-хи… Щекотно же!","Эй, осторожнее с худи!","Ну всё, теперь моя очередь!")
        }
        quote = words.filterNot { it == quote }.random()
        if(options.animations && options.yukiMotion) scope.launch {
            motion.snapTo(0f)
            motion.animateTo(1f,tween(990,easing=LinearEasing))
        }
    }
    val respond by rememberUpdatedState<(TouchZone)->Unit> { react(it) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val h = minOf((maxHeight-194.dp).coerceAtLeast(206.dp),maxWidth*1.28f,
            androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp*.6f)
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally,
            verticalArrangement=Arrangement.spacedBy(10.dp)) {
            Pane {
                Text("Юки",color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.titleLarge)
                Text(quote, minLines=2)
            }
            Box(Modifier.fillMaxWidth().height(h+12.dp),contentAlignment=Alignment.TopCenter) {
                Canvas(Modifier.matchParentSize()) {
                    drawCircle(Brush.radialGradient(listOf(Color(0x398A5CFF),Color.Transparent)),size.minDimension*.5f)
                    val w=size.width*.62f
                    val pos=Offset((size.width-w)/2,size.height-29.dp.toPx())
                    val oval=Size(w,26.dp.toPx())
                    drawOval(Brush.horizontalGradient(listOf(Color(0x5500E5FF),Color(0x55FF2FD0))),pos,oval)
                    drawOval(Color(0xAA00E5FF),pos,oval,style=Stroke(1.dp.toPx()))
                }
                Box(Modifier.height(h).aspectRatio(.75f).graphicsLayer {
                    val t=motion.value
                    rotationZ=sin(t*12.566f)*(1-t)*5
                    translationY=if(zone==TouchZone.BODY) -abs(sin(t*18.85f))*8.dp.toPx()*(1-t) else 0f
                    transformOrigin=TransformOrigin(.5f,.95f)
                }.pointerInput(Unit) {
                    awaitEachGesture {
                        val down=awaitFirstDown()
                        val hit=touchZone(down.position.x/size.width,down.position.y/size.height)
                        down.consume()
                        var fired=false
                        val ended=withTimeoutOrNull(450L) {
                            while(true) {
                                val change=awaitPointerEvent().changes.firstOrNull { it.id==down.id } ?: break
                                change.consume()
                                if (!change.pressed) {
                                    if(hit!=null && touchZone(change.position.x/size.width,change.position.y/size.height)==hit) respond(hit)
                                    fired=true
                                    break
                                }
                                if(hit==TouchZone.HEAD && (change.position-down.position).getDistance()>viewConfiguration.touchSlop) {
                                    respond(hit)
                                    fired=true
                                    break
                                }
                            }
                            true
                        }
                        if(ended==null && !fired && hit!=null) respond(hit)
                        while (currentEvent.changes.any { it.pressed }) awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }) {
                    Image(painterResource(R.drawable.yuki_full),"Юки",Modifier.fillMaxSize())
                    Canvas(Modifier.matchParentSize()) {
                        val t=motion.value
                        if(zone==TouchZone.HEAD && t<1f) for(x in listOf(.357f,.519f))
                            drawOval(Color(1f,.24f,.52f,.42f*sin(t*3.14159f)),Offset(size.width*x,size.height*.222f),Size(size.width*.072f,size.height*.024f))
                    }
                    if(zone==TouchZone.HAND) Text("👋",Modifier.align(Alignment.CenterEnd).graphicsLayer {
                        alpha=1-motion.value
                        rotationZ=sin(motion.value*24)*23
                    },fontSize=36.sp)
                    if(zone==TouchZone.HEAD) repeat(9) { i ->
                        Icon(NovaIcons.Favorite,null,Modifier.align(Alignment.Center).size((14+i%4*3).dp).graphicsLayer {
                            val t=motion.value
                            alpha=1-t
                            translationX=(if(i%2==0) 1 else -1)*(38+i*5+t*35).dp.toPx()
                            translationY= -h.toPx()*(.2f+t*(.15f+i*.014f))
                        },tint=Color(0xFFFF60CD))
                    }
                }
            }
            Button(onClick={react(TouchZone.HEAD)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)) {
                Icon(NovaIcons.Favorite,null)
                Text(tr("  Погладить · ","  Pet · ")+pets)
            }
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                OutlinedButton(chat,Modifier.weight(1f).heightIn(min=48.dp)) { Text(tr("В чат","Chat")) }
                OutlinedButton(game,Modifier.weight(1f).heightIn(min=48.dp)) { Text(tr("Кружки","Cups")) }
            }
        }
    }
}

@Composable
internal fun CompanionOptions() {
    val prefs=LocalContext.current.companionPrefs()
    var sound by remember(prefs.getBoolean("sound",true)) { mutableStateOf(prefs.getBoolean("sound",true)) }
    var vibration by remember(prefs.getBoolean("vibrate",true)) { mutableStateOf(prefs.getBoolean("vibrate",true)) }
    var name by remember(prefs.getString("name","")) { mutableStateOf(prefs.getString("name","").orEmpty()) }
    OutlinedTextField(name,{name=it.take(40); prefs.edit().putString("name",name).apply()},
        label={Text(tr("Как тебя называть?","Your name"))},singleLine=true,modifier=Modifier.fillMaxWidth())
    Toggle(tr("Звук Юки","Yuki sound"),sound) {sound=it; prefs.edit().putBoolean("sound",it).apply()}
    Toggle(tr("Вибрация","Vibration"),vibration) {vibration=it; prefs.edit().putBoolean("vibrate",it).apply()}
}

@Composable
internal fun TypingDots() {
    val animate = LocalOptions.current.animations
    val phase = remember { Animatable(0f) }
    LaunchedEffect(animate) {
        if (animate) phase.animateTo(1f, infiniteRepeatable(tween(1000,easing=LinearEasing)))
    }
    Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
        repeat(3) { i ->
            Box(Modifier.size(6.dp).graphicsLayer {
                alpha = if (animate) .65f + .35f*sin(phase.value*6.28318f - i*1.6f) else 1f
            }.background(MaterialTheme.colorScheme.primary,CircleShape))
        }
    }
}
