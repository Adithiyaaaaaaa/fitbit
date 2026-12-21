package com.freefit.pulse
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressTest {
    private fun row(mode:Int, day:String="2026-12-21")=Log(day,mode,"test",1.0,1)

    @Test fun dailyCap(){
        assertEquals(0,score(emptyList()))
        assertEquals(60,score(listOf(row(0),row(0),row(4))))
        assertEquals(100,score((0..6).map{row(it)}+row(5)+row(6)))
        assertEquals(160,score((0..6).map{row(it)}+row(4,"2026-12-22")))
    }

    @Test fun rankBoundaries(){
        assertEquals("F",rank(9))
        assertEquals("E",rank(10))
        assertEquals("SSS",rank(199))
        assertEquals("EX",rank(200))
    }

    @Test fun elapsedTime(){
        assertEquals("00:00:00",clock(-1000))
        assertEquals("12:01:03",clock(43263000))
    }
}
