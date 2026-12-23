package com.nova.browser.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlin.math.*

@Composable
internal fun CupsPage() {
    val context=LocalContext.current
    val prefs=context.companionPrefs()
    val config=LocalConfiguration.current
    val landscape=config.screenWidthDp>config.screenHeightDp
    val motion=LocalOptions.current.animations
    val pixels=LocalDensity.current
    var level by remember { mutableIntStateOf(prefs.getInt("level",1).coerceIn(0,2)) }
    var score by remember { mutableStateOf(CupScore(prefs.getInt("points",0),prefs.getInt("streak",0),prefs.getInt("best",0))) }
    var serial by remember { mutableIntStateOf(0) }
    var menu by remember { mutableStateOf(false) }
    val levels=listOf(tr("Лёгкий","Easy"),tr("Средний","Medium"),tr("Сложный","Hard"))
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val width=maxWidth
        val plan=remember(level,serial,width,landscape,config.screenWidthDp) {
            round(level,width.value.toInt(),landscape,config.screenWidthDp)
        }
        key(plan,serial,level,width) {
            val positions=remember { List(plan.count) { Animatable(it.toFloat()) } }
            var phase by remember { mutableIntStateOf(if(serial>0) 1 else 0) }
            var guess by remember { mutableIntStateOf(-1) }
            var pair by remember { mutableStateOf<Move?>(null) }
            val progress=remember { Animatable(0f) }
            val lift=remember { Animatable(1f) }
            val scroll=rememberScrollState()
            LaunchedEffect(phase) {
                if(phase==1) {
                    if(landscape) scroll.scrollTo(with(pixels) { 94.dp.roundToPx() })
                    delay(950)
                    lift.animateTo(0f,tween(if(motion) 240 else 0))
                    phase=2
                } else if(phase==2) {
                    for(move in plan.moves) {
                        val a=positions[move.a]
                        val b=positions[move.b]
                        val x=a.value
                        val y=b.value
                        progress.snapTo(0f)
                        pair=move
                        if(motion) progress.animateTo(1f,tween(plan.millis)) else delay(plan.millis.toLong())
                        if(!move.fake) { a.snapTo(y); b.snapTo(x) }
                        pair=null
                    }
                    phase=3
                } else if(phase==4) lift.animateTo(1f,tween(if(motion) 240 else 0))
            }
            Column(Modifier.fillMaxSize().verticalScroll(scroll),verticalArrangement=Arrangement.spacedBy(16.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    NovaHeading(tr("Где шарик?","Find the ball"),Modifier.weight(1f))
                    Box {
                        OutlinedButton({menu=true},enabled=phase !in 1..2,modifier=Modifier.heightIn(min=48.dp)) { Text(levels[level]) }
                        DropdownMenu(menu,{menu=false}) {
                            levels.forEachIndexed { index,label ->
                                DropdownMenuItem(text={ Text(label) },onClick={
                                    menu=false; serial=0; level=index
                                    prefs.edit().putInt("level",level).apply()
                                })
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().softPanel().padding(vertical=16.dp),verticalAlignment=Alignment.CenterVertically) {
                    listOf(tr("Очки","Score") to score.points,tr("Серия","Streak") to score.streak,
                        tr("Рекорд","Best") to score.best).forEach { (name,value) ->
                        Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) {
                            Text(name,color=NovaSurface.muted(),fontSize=14.sp)
                            Text(value.toString(),fontSize=24.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.Medium)
                        }
                    }
                }
                val edge=if(NovaSurface.day()) Color(0xFF686685) else Color(0xFFB4B5CB)
                val lane=minOf(96.dp,(width-12.dp*(plan.count-1))/plan.count)
                val step=minOf(124.dp,(width-lane)/(plan.count-1))
                val start=(width-lane-step*(plan.count-1))/2
                Box(Modifier.fillMaxWidth().height(192.dp)) {
                    if(phase!=2 && phase!=3) Canvas(Modifier.matchParentSize()) {
                        val c=Offset(start.toPx()+positions[plan.ball].value*step.toPx()+lane.toPx()/2,126.dp.toPx())
                        drawCircle(Brush.radialGradient(listOf(Color.White,Color(0xFFDB8665)),c,15.dp.toPx()),15.dp.toPx(),c)
                    }
                    positions.forEachIndexed { id,pos ->
                        val destination=pos.value.roundToInt()
                        Box(Modifier.size(lane,96.dp).graphicsLayer {
                            val m=pair
                            val moving=m!=null && (id==m.a || id==m.b)
                            val f=progress.value
                            val arc=if(moving && motion) sin(PI.toFloat()*f) else 0f
                            val other=if(moving && m!=null) positions[if(id==m.a) m.b else m.a].value else pos.value
                            val mix=if(m?.fake==true) arc*.24f else f
                            translationX=start.toPx()+(pos.value+(other-pos.value)*mix)*step.toPx()
                            translationY=58.dp.toPx()+arc*(if(id==m?.a) -34 else 34).dp.toPx()-
                                (if(id==plan.ball || id==guess) lift.value*54.dp.toPx() else 0f)
                        }.semantics { contentDescription="Кружка ${destination+1}" }
                            .clickable(enabled=phase==3) {
                                if(phase!=3) return@clickable
                                context.pulse()
                                guess=id
                                phase=4
                                score=score.after(id==plan.ball,level)
                                prefs.edit().putInt("points",score.points).putInt("streak",score.streak).putInt("best",score.best).apply()
                            }) {
                            Canvas(Modifier.fillMaxSize()) {
                                val w=size.width
                                val h=size.height
                                val tint=if(!motion && (pair?.a==id || pair?.b==id)) Color(0xFFDB8665) else edge
                                val path=Path().apply {
                                    moveTo(w*.055f,h*.85f)
                                    lineTo(w*.15f,h*.16f)
                                    quadraticTo(w*.46f,0f,w*.78f,h*.16f)
                                    lineTo(w*.88f,h*.85f)
                                    quadraticTo(w*.46f,h,w*.055f,h*.85f)
                                    close()
                                }
                                drawOval(tint,Offset(w*.64f,h*.28f),Size(w*.33f,h*.37f),style=Stroke(4.dp.toPx()))
                                drawPath(path,Brush.linearGradient(listOf(Color(0xFFBABBD1),Color(0xFF7F819D),Color(0xFF51536D))))
                                drawPath(path,tint,style=Stroke(2.dp.toPx()))
                                drawLine(Color.White.copy(.65f),Offset(w*.24f,h*.24f),Offset(w*.19f,h*.61f),3.dp.toPx(),StrokeCap.Round)
                                drawCircle(Color.White.copy(.66f),3.dp.toPx(),Offset(w*.48f,h*.46f))
                            }
                        }
                    }
                }
                Pane {
                    Text(when(phase) {
                        0,1 -> tr("Запомни, где шарик.","Remember the ball.")
                        2 -> tr("Следи за кружками…","Watch the cups…")
                        3 -> tr("Выбери кружку","Choose a cup")
                        else -> if(guess==plan.ball) tr("Хм… Ловко!","Nice!")+" +${10*(level+1)}"
                            else tr("Почти! Кружка №","Almost! Cup #")+(positions[plan.ball].value.toInt()+1)
                    })
                    Spacer(Modifier.height(12.dp))
                    Button({serial++},Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=phase==0 || phase==4) {
                        Text(if(phase==4) tr("Играть снова","Play again") else tr("Начать","Start"))
                    }
                }
            }
        }
    }
}
