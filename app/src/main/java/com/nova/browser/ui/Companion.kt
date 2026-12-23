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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.*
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
internal fun Terrace() {
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.yuki_terrace),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            listOf(Color(0x70091425),Color.Transparent,Color.Transparent,Color(0x76091328)))))
    }
}

@Composable
internal fun CompanionPage(chat:()->Unit, game:()->Unit, quit:()->Unit, searchOptions:()->Unit, mouthEnabled:Boolean=true) {
    val ctx = LocalContext.current
    val prefs = ctx.companionPrefs()
    val options = LocalOptions.current
    val scope = rememberCoroutineScope()
    var pets by remember { mutableIntStateOf(prefs.getInt("pets",0)) }
    var sound by remember { mutableStateOf(prefs.getBoolean("sound",true)) }
    val name = prefs.getString("name","").orEmpty()
    var quote by remember { mutableStateOf(if(name.isBlank()) "Привет! Как прошёл день?" else "Привет, $name! Как ты?") }
    val motion = remember { Animatable(1f) }
    var zone by remember { mutableStateOf(TouchZone.HEAD) }
    var speaking by remember { mutableStateOf(false) }
    LaunchedEffect(quote) {
        speaking=true
        delay((quote.length*48L).coerceIn(720L,2300L))
        speaking=false
    }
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
    val color = NovaSurface.label()
    val light = NovaSurface.day()
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val tight = maxHeight < 580.dp
        val h = minOf((maxHeight - if (tight) 200.dp else 254.dp).coerceAtLeast(206.dp),(maxWidth-32.dp) * 1.30f)
        val scene = maxOf(h + 12.dp, maxHeight - if(tight) 222.dp else 260.dp)
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if(tight) 8.dp else 16.dp)) {
            Row(Modifier.fillMaxWidth().padding(top=8.dp),verticalAlignment=Alignment.CenterVertically) {
                GlassIcon(NovaIcons.ExpandMore,tr("Поиск","Search"),Color.White,quit)
                Text(tr("Моя Юки","My Yuki"),Modifier.weight(1f),fontSize=21.sp,fontWeight=FontWeight.Medium,color=Color.White)
                GlassIcon(NovaIcons.Sparkle,tr("Юки в поиске","Yuki in search"),Color.White,searchOptions)
                GlassIcon(if(sound) NovaIcons.SoundOn else NovaIcons.SoundOff,
                    if(sound) tr("Выключить звук","Mute") else tr("Включить звук","Unmute"), Color.White) {
                    sound=!sound
                    prefs.edit().putBoolean("sound",sound).apply()
                }
            }
            Column(Modifier.widthIn(max=300.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                val bubble = if (light) Color(0xFAFAF9FF) else Color(0xE6232634)
                Box(Modifier.background(bubble, RoundedCornerShape(22.dp))
                    .padding(horizontal=20.dp,vertical=14.dp)) {
                    Text(quote, color=color, textAlign=TextAlign.Center, fontSize=16.sp, lineHeight=22.sp)
                }
                Canvas(Modifier.size(20.dp,8.dp)) {
                    val tip=Path().apply {
                        moveTo(0f,0f)
                        lineTo(size.width,0f)
                        quadraticTo(size.width*.5f,size.height*1.9f,0f,0f)
                        close()
                    }
                    drawPath(tip,bubble)
                }
            }
            Box(Modifier.fillMaxWidth().height(scene),contentAlignment = Alignment.Center) {
                Canvas(Modifier.matchParentSize()) {
                    val at = Offset(size.width*.47f,(size.height+h.toPx())/2-3.dp.toPx())
                    val w = h.toPx()*.65f
                    val base = Offset(at.x-w/2,at.y-10.dp.toPx())
                    drawOval(Brush.radialGradient(listOf(Color.Black.copy(.5f),Color.Transparent),at,w/2),
                        base,Size(w,22.dp.toPx()))
                }
                Box(Modifier.height(h).aspectRatio(.75f).graphicsLayer {
                    val t=motion.value
                    rotationZ=sin(t*6.28318f)*(1-t)*3.2f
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
                    YukiChibiModel(h,speaking,mouthEnabled,fullBody=true) {
                        sin(motion.value * PI.toFloat()).coerceAtLeast(0f)
                    }
                    val heart=remember { Path().apply {
                        moveTo(0f,.84f)
                        cubicTo(-1.7f,-.35f,-.46f,-1.25f,0f,-.5f)
                        cubicTo(.46f,-1.25f,1.7f,-.35f,0f,.84f)
                        close()
                    } }
                    Canvas(Modifier.matchParentSize()) {
                        val t=motion.value
                        if(zone==TouchZone.HEAD && t<1f) {
                            fun blush(x: Float,y: Float) {
                                val center=Offset(size.width*x,size.height*y)
                                val radius=size.width*.057f
                                val tint=Color(1f,.24f,.43f,.37f*sin(t*3.14159f))
                                drawCircle(Brush.radialGradient(listOf(tint,Color.Transparent),center,radius),radius,center)
                            }
                            blush(.344f,.263f)
                            blush(.565f,.231f)
                            for (i in 0..5) {
                                val k=((t-i*.045f)/.77f).coerceIn(0f,1f)
                                if (k<=0f || k>=1f) continue
                                val sign=if(i%2==0) -1f else 1f
                                val r=(6+i%3*2).dp.toPx()*(.65f+.35f*k)
                                val x=size.width*(.45f+sign*(.22f+.055f*(i%3)+k*.08f))
                                val y=size.height*(.245f-.29f*k+.022f*(i%2))
                                val canvas=drawContext.canvas
                                canvas.save()
                                canvas.translate(x,y)
                                canvas.rotate(sign*18f*k)
                                canvas.scale(r,r)
                                drawPath(heart,Color(0xFFFFC5D6),alpha=sin(PI.toFloat()*k).coerceIn(0f,1f))
                                canvas.restore()
                            }
                        }
                    }
                    if(zone==TouchZone.HAND) Text("👋",Modifier.align(Alignment.CenterEnd).graphicsLayer {
                        alpha=1-motion.value
                        rotationZ=sin(motion.value*24)*23
                    },fontSize=36.sp)
                }
            }
            Row(Modifier.fillMaxWidth().widthIn(max=480.dp).softPanel(36.dp,floating=true).padding(8.dp),
                horizontalArrangement=Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f).heightIn(min=56.dp).pressable(onClick=game),
                    horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                    Icon(NovaIcons.SportsEsports,null,Modifier.size(23.dp),tint=color)
                    Text(tr("Кружки","Cups"),color=color,fontSize=13.sp)
                }
                Row(Modifier.weight(1.8f).heightIn(min=54.dp).clip(CircleShape)
                    .background(color).pressable { react(TouchZone.HEAD) }.padding(horizontal=6.dp,vertical=8.dp),
                    horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically) {
                    Icon(NovaIcons.Favorite,null,Modifier.size(20.dp),tint=NovaSurface.base())
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Погладить · ","Pet · ")+pets,color=NovaSurface.base(),fontSize=14.sp,
                        fontWeight=FontWeight.SemiBold,textAlign=TextAlign.Center)
                }
                Column(Modifier.weight(1f).heightIn(min=56.dp).pressable(onClick=chat),
                    horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                    Icon(NovaIcons.SmartToy,null,Modifier.size(22.dp),tint=color)
                    Text(tr("В чат","Chat"),color=color,fontSize=13.sp)
                }
            }
            Spacer(Modifier.height(4.dp))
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
