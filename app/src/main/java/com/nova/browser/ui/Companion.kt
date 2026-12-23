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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.shape.RoundedCornerShape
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
    var sound by remember { mutableStateOf(prefs.getBoolean("sound",true)) }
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
                if(sound) scope.launch { purr() }
                listOf("Эй… Ну ладно, ещё чуть-чуть.","Я не мурлычу! Это наушники…","Только ушки не помни, хорошо?","М-м… Никому об этом ни слова!","Твоя рука такая тёплая…")
            }
            TouchZone.HAND -> listOf("Привет-привет! Я тебя вижу.","Ладно, держи пять!","А вот и ты!")
            TouchZone.BODY -> listOf("Хи-хи… Щекотно же!","Эй, осторожнее с худи!","Ну всё, теперь моя очередь!")
        }
        quote = words.filterNot { it == quote }.random()
        if(options.animations && options.yukiMotion) scope.launch {
            motion.snapTo(0f)
            motion.animateTo(1f,tween(840,easing=LinearEasing))
        }
    }
    val respond by rememberUpdatedState<(TouchZone)->Unit> { react(it) }
    val color = Neon.label()
    val accent = Neon.accent()
    val day = Neon.light()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val tight = maxHeight < 610.dp
        val h = minOf((maxHeight - if (tight) 252.dp else 288.dp).coerceAtLeast(218.dp), maxWidth * 1.28f)
        val blank = (maxHeight - h - 300.dp).coerceIn(0.dp, 44.dp)
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (tight) 8.dp else 12.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(NovaIcons.Sparkle, null, Modifier.size(26.dp), tint = accent)
                Spacer(Modifier.width(10.dp))
                Text(tr("Моя Юки","My Yuki"), Modifier.weight(1f), color = color, fontWeight = FontWeight.Bold,
                    fontSize = 26.sp)
                Box(Modifier.crystal(999.dp)) {
                    GlassIcon(if (sound) NovaIcons.SoundOn else NovaIcons.SoundOff,
                        if (sound) tr("Выключить звук","Mute") else tr("Включить звук","Unmute")) {
                        sound = !sound
                        prefs.edit().putBoolean("sound",sound).apply()
                    }
                }
            }
            Box(Modifier.fillMaxWidth().crystal().padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center) {
                Text(quote, color = color, textAlign = TextAlign.Center, fontSize = 16.sp, lineHeight = 22.sp)
            }
            Box(Modifier.fillMaxWidth().height(h + 24.dp + blank),contentAlignment = Alignment.Center) {
                Canvas(Modifier.matchParentSize()) {
                    val w = size.width
                    val center = Offset(w / 2f, size.height * .45f)
                    val pulse = sin(motion.value * PI.toFloat()).coerceAtLeast(0f)
                    drawCircle(Brush.radialGradient(listOf(Neon.pink.copy(.36f + .38f * pulse),
                        Neon.violet.copy(.30f), Neon.violet.copy(0f)), center, w * .56f), w * .56f, center)
                    val ring = Brush.linearGradient(listOf(Neon.cyan.copy(.64f),Color.White.copy(.12f),
                        Neon.pink.copy(.56f)))
                    drawCircle(ring, w * .45f, center, style = Stroke(1.dp.toPx()))
                    drawCircle(ring, w * .41f, center, style = Stroke(.5.dp.toPx()))
                    val stars = listOf(.12f to .18f,.89f to .25f,.19f to .64f,.8f to .71f,
                        .08f to .48f,.94f to .52f,.28f to .08f,.75f to .1f,.14f to .82f,.9f to .9f)
                    stars.forEachIndexed { index, (x,y) ->
                        val point = Offset(w*x, size.height*y)
                        val tint = if (index % 2 == 0) Neon.cyan else Neon.pink
                        val radius = (if (index % 3 == 0) 4.dp else 2.dp).toPx()
                        drawCircle(Brush.radialGradient(listOf(tint.copy(.65f),tint.copy(0f)),point,radius*4), radius*4, point)
                        drawLine(if(day) tint else Color.White,point-Offset(radius,0f),point+Offset(radius,0f),1.dp.toPx())
                        drawLine(if(day) tint else Color.White,point-Offset(0f,radius),point+Offset(0f,radius),1.dp.toPx())
                    }
                    val base = Offset(w*.5f, (size.height+h.toPx())/2-7.dp.toPx())
                    val colors = listOf(Neon.cyan,Color(0xFFE8DAFF),Neon.pink)
                    val rect = Size(w*.74f, 27.dp.toPx())
                    val pos = base - Offset(rect.width/2, rect.height/2)
                    drawOval(Brush.horizontalGradient(colors.map { it.copy(.21f) }), pos, rect)
                    drawOval(Brush.horizontalGradient(colors), pos, rect,style = Stroke(1.5.dp.toPx()))
                    drawOval(Brush.horizontalGradient(colors.map { it.copy(.45f) }),
                        pos+Offset(0f,5.dp.toPx()),rect,style = Stroke(1.dp.toPx()))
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
                        if (hit == null) return@awaitEachGesture
                        down.consume()
                        var fired=false
                        val ended=withTimeoutOrNull(450L) {
                            while(true) {
                                val change=awaitPointerEvent().changes.firstOrNull { it.id==down.id } ?: break
                                change.consume()
                                if (!change.pressed) {
                                    if(touchZone(change.position.x/size.width,change.position.y/size.height)==hit) respond(hit)
                                    fired=true
                                    break
                                }
                                if ((change.position-down.position).getDistance()>viewConfiguration.touchSlop &&
                                    touchZone(change.position.x/size.width, change.position.y/size.height)==TouchZone.HEAD) {
                                    respond(TouchZone.HEAD)
                                    fired=true
                                    break
                                }
                            }
                            true
                        }
                        if(ended==null && !fired) respond(hit)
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
            Row(Modifier.fillMaxWidth().heightIn(min = 54.dp)
                .clip(RoundedCornerShape(Neon.button)).background(Neon.primary)
                .pressable { react(TouchZone.HEAD) }.padding(8.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(NovaIcons.Favorite,null, tint = Color.White)
                Spacer(Modifier.width(10.dp))
                Text(tr("Погладить · ","Pet · ")+pets,color = Color.White,
                    fontSize = 17.sp,fontWeight = FontWeight.SemiBold)
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                listOf(Triple(tr("В чат","Chat"),NovaIcons.SmartToy,chat),
                    Triple(tr("Кружки","Cups"),NovaIcons.Cup,game)).forEach { (title,icon,action) ->
                    Row(Modifier.weight(1f).crystal(Neon.button).heightIn(min=48.dp)
                        .pressable(onClick=action).padding(8.dp),
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon,null,Modifier.size(20.dp),tint=accent)
                        Spacer(Modifier.width(8.dp))
                        Text(title,color=color,fontSize=16.sp,fontWeight=FontWeight.Medium)
                    }
                }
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
