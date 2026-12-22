package com.nova.browser.ui

import kotlin.random.Random

internal enum class TouchZone { HEAD, HAND, BODY }
internal fun touchZone(x: Float, y: Float): TouchZone? = when {
    y !in 0f..1f -> null
    y < .34f && x in .19f.. .76f -> TouchZone.HEAD
    y in .34f.. .56f && (x in .26f.. .4f || x in .5f.. .65f) -> TouchZone.HAND
    y in .34f.. .91f && x in .24f.. .68f -> TouchZone.BODY
    else -> null
}

internal data class Move(val a: Int, val b: Int, val fake: Boolean)
internal data class Round(val count: Int, val ball: Int, val moves: List<Move>, val millis: Int)
internal fun round(level: Int, width: Int, landscape: Boolean, screen: Int, rng: Random = Random.Default): Round {
    val n = when {
        level == 0 -> 2
        level == 2 && landscape && width >= 420 && screen >= 452 -> 4
        else -> 3
    }
    val steps = listOf(1..2,3..4,5..7)[level].random(rng)
    val moves = buildList {
        repeat(steps) { step ->
            val ids = (0 until n).shuffled(rng)
            val pair = Move(ids[0], ids[1], false)
            if (level == 2 && step > 0 && rng.nextFloat() < .22f) add(pair.copy(fake=true))
            add(pair)
        }
    }
    return Round(n,rng.nextInt(n),moves,listOf(1000,700,450)[level])
}
internal data class CupScore(val points:Int=0,val streak:Int=0,val best:Int=0) {
    fun after(win:Boolean, level:Int):CupScore {
        val next = if (win) streak+1 else 0
        return CupScore(points + (if(win) (level+1)*10 else 0),next,maxOf(best,next))
    }
}
