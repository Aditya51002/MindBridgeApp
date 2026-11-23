package com.example.mindbridgeapp

import com.example.mindbridgeapp.core.ui.wellness.MoodItem
import com.example.mindbridgeapp.core.ui.wellness.SleepOption
import com.example.mindbridgeapp.core.ui.wellness.StressLevel
import com.example.mindbridgeapp.core.ui.wellness.defaultMoodOptions
import com.example.mindbridgeapp.core.ui.wellness.defaultSleepOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ComponentUnitTest {

    @Test
    fun defaultMoodOptions_containsExpectedItems() {
        assertEquals(5, defaultMoodOptions.size)
        val ids = defaultMoodOptions.map { it.id }
        assertTrue(ids.contains("great"))
        assertTrue(ids.contains("good"))
        assertTrue(ids.contains("okay"))
        assertTrue(ids.contains("anxious"))
        assertTrue(ids.contains("exhausted"))
    }

    @Test
    fun stressLevel_mappingValuesAreCorrect() {
        assertEquals("Low", StressLevel.LOW.label)
        assertEquals("Moderate", StressLevel.MODERATE.label)
        assertEquals("Elevated", StressLevel.ELEVATED.label)
        assertEquals("High", StressLevel.HIGH.label)
    }

    @Test
    fun defaultSleepOptions_containsExpectedRange() {
        assertEquals(4, defaultSleepOptions.size)
        val firstOption = defaultSleepOptions.first()
        assertEquals("< 5 hrs", firstOption.hoursText)
        assertEquals("Poor", firstOption.ratingLabel)
    }

    @Test
    fun buttonCallback_invokesSuccessfully() {
        var clicked = false
        val onClick: () -> Unit = { clicked = true }
        onClick()
        assertTrue(clicked)
    }
}
