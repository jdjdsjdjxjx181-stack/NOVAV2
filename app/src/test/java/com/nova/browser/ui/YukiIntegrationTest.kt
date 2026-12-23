package com.nova.browser.ui

import com.nova.browser.data.*
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class YukiIntegrationTest {
    @Test fun importIsLocalAndRepeatable() {
        val json="""{"format":"nova-yuki-1","name":"Лёша","sound":false,"vibrate":true,"level":2,
          "theme":"dark","pets":14,"stats":{"points":90,"streak":1,"best":4},
          "history":[{"role":"user","text":"Привет","time":10},{"role":"assistant","text":"Хм","time":12}]}"""
        val backup=parseYukiBackup(json)
        val old=List(250){ChatMessage("assistant","old $it",it+100L)}
        val merged=backup.merge(old)
        assertEquals(252,merged.size)
        assertEquals(merged,backup.merge(merged))
        assertEquals(old,merged.filterNot { it.localArchive })
        assertEquals(14,backup.pets)
        assertEquals(CupScore(90,1,4),backup.score)
        assertTrue(runCatching {parseYukiBackup(json.replace("user","system"))}.isFailure)
    }
    @Test fun cupLanesAndShuffle() {
        val rng=Random(76)
        for(width in listOf(320,360,384,419,420,480,780)) for(level in 0..2) repeat(200) {
            val r=round(level,width,true,width+32,rng)
            assertEquals(if(level==0) 2 else if(level==2 && width>=420) 4 else 3,r.count)
            assertTrue(r.moves.count { !it.fake } in listOf(1..2,3..4,5..7)[level])
            val ids=(0 until r.count).toMutableList()
            // Moves refer to cup identities. Track the inverse permutation by slot.
            val cupsBySlot=ids.toMutableList()
            for(move in r.moves) {
                assertNotEquals(move.a,move.b)
                if(!move.fake) {
                    java.util.Collections.swap(ids,move.a,move.b)
                    java.util.Collections.swap(cupsBySlot,cupsBySlot.indexOf(move.a),cupsBySlot.indexOf(move.b))
                }
            }
                assertEquals(cupsBySlot.indexOf(r.ball),ids[r.ball])
                for(id in ids.indices) assertEquals(id,cupsBySlot[ids[id]])

        }
        assertEquals(3,round(2,500,false,540).count)
        assertEquals(CupScore(30,0,1),CupScore().after(true,2).after(false,2))
    }
    @Test fun zonesAndLocalChat() {
        assertEquals(TouchZone.HEAD,touchZone(.42f,.18f))
        assertEquals(TouchZone.HAND,touchZone(.31f,.42f))
        assertEquals(TouchZone.BODY,touchZone(.47f,.67f))
        assertNull(touchZone(.1f,.4f))
        val first=CompanionLines.reply(DefaultYuki,"анекдот",null)
        assertNotEquals(first,CompanionLines.reply(DefaultYuki,"ещё",first))
    }
}
