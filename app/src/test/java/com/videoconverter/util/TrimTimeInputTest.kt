package com.videoconverter.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrimTimeInputTest {

    /** 02:30.480 - a media length that is not a whole number of seconds. */
    private val total = 150_480L

    @Test
    fun usesHours_onlyForOneHourOrLonger() {
        assertFalse(TrimTimeInput.usesHours(3_599_999L))
        assertTrue(TrimTimeInput.usesHours(3_600_000L))
    }

    @Test
    fun msToDigits_formatsWholeSeconds() {
        assertEquals("0130", TrimTimeInput.msToDigits(90_000L, useHours = false))
        assertEquals("0130", TrimTimeInput.msToDigits(90_999L, useHours = false))
        assertEquals("000130", TrimTimeInput.msToDigits(90_000L, useHours = true))
        assertEquals("013050", TrimTimeInput.msToDigits(5_450_000L, useHours = true))
        assertEquals("0000", TrimTimeInput.msToDigits(-5L, useHours = false))
    }

    @Test
    fun digitsToMs_fillsFromTheRight() {
        assertEquals(0L, TrimTimeInput.digitsToMs(""))
        assertEquals(5_000L, TrimTimeInput.digitsToMs("5"))
        assertEquals(90_000L, TrimTimeInput.digitsToMs("130"))
        assertEquals(90_000L, TrimTimeInput.digitsToMs("0130"))
        assertEquals(5_450_000L, TrimTimeInput.digitsToMs("13050"))
        // seconds above 59 carry over into minutes
        assertEquals(90_000L, TrimTimeInput.digitsToMs("0090"))
    }

    @Test
    fun formatDigits_showsAClock() {
        assertEquals("00:00", TrimTimeInput.formatDigits("", useHours = false))
        assertEquals("00:05", TrimTimeInput.formatDigits("5", useHours = false))
        assertEquals("01:30", TrimTimeInput.formatDigits("130", useHours = false))
        assertEquals("00:90", TrimTimeInput.formatDigits("90", useHours = false))
        assertEquals("00:00:05", TrimTimeInput.formatDigits("5", useHours = true))
        assertEquals("01:30:50", TrimTimeInput.formatDigits("13050", useHours = true))
        // only the last digits fit in the field
        assertEquals("23:45", TrimTimeInput.formatDigits("12345", useHours = false))
    }

    @Test
    fun applyTyping_firstKeyStartsANewTime() {
        // Field shows 01:30, the user taps it and types 5 -> 00:05 (not 13:05)
        val edit = TrimTimeInput.applyTyping(
            shownDigits = "0130",
            rawInput = "01305",
            startFresh = true,
            useHours = false,
            totalMs = total,
            minMs = 0L,
            maxMs = total
        )
        assertEquals("5", edit.digits)
        assertEquals(5_000L, edit.ms)
        assertTrue(edit.isValid)
    }

    @Test
    fun applyTyping_typingAWholeTimeDigitByDigit() {
        var shown = "0000"
        var fresh = true
        for (key in "130") {
            val edit = TrimTimeInput.applyTyping(
                shownDigits = shown,
                rawInput = shown + key,
                startFresh = fresh,
                useHours = false,
                totalMs = total,
                minMs = 0L,
                maxMs = total
            )
            if (edit.digits != shown) fresh = false
            shown = edit.digits
        }
        assertEquals("130", shown)
        assertEquals("01:30", TrimTimeInput.formatDigits(shown, useHours = false))
        assertEquals(90_000L, TrimTimeInput.digitsToMs(shown))
    }

    @Test
    fun applyTyping_backspaceRemovesTheLastDigit() {
        val edit = TrimTimeInput.applyTyping(
            shownDigits = "0130",
            rawInput = "013",
            startFresh = false,
            useHours = false,
            totalMs = total,
            minMs = 0L,
            maxMs = total
        )
        assertEquals("013", edit.digits)
        assertEquals(13_000L, edit.ms)
        assertTrue(edit.isValid)
    }

    @Test
    fun applyTyping_clampsToTheMediaLength() {
        // 23:09 is past the end of a 02:30 clip -> clamped to the clip length
        val edit = TrimTimeInput.applyTyping(
            shownDigits = "0230",
            rawInput = "02309",
            startFresh = false,
            useHours = false,
            totalMs = total,
            minMs = 0L,
            maxMs = total
        )
        assertEquals(total, edit.ms)
        assertEquals("0230", edit.digits)
        assertTrue(edit.isValid)
    }

    @Test
    fun applyTyping_endBeforeStartIsInvalid() {
        // Start is at 02:00 and the user types an End of 00:03
        val edit = TrimTimeInput.applyTyping(
            shownDigits = "0230",
            rawInput = "02303",
            startFresh = true,
            useHours = false,
            totalMs = total,
            minMs = 120_000L + TrimTimeInput.MIN_CLIP_MS,
            maxMs = total
        )
        assertEquals("3", edit.digits)
        assertEquals(3_000L, edit.ms)
        assertFalse(edit.isValid)
    }

    @Test
    fun applyTyping_startAfterEndIsInvalid() {
        // End is at 01:00 and the user types a Start of 02:00
        val edit = TrimTimeInput.applyTyping(
            shownDigits = "",
            rawInput = "200",
            startFresh = false,
            useHours = false,
            totalMs = total,
            minMs = 0L,
            maxMs = 60_000L - TrimTimeInput.MIN_CLIP_MS
        )
        assertEquals(120_000L, edit.ms)
        assertFalse(edit.isValid)
    }

    @Test
    fun applyTyping_dropsSymbolsAndAcceptsOtherDigitScripts() {
        // ':' typed on a keyboard is ignored, the digits stay as they were
        val symbols = TrimTimeInput.applyTyping(
            shownDigits = "0130",
            rawInput = "01:30",
            startFresh = false,
            useHours = false,
            totalMs = total,
            minMs = 0L,
            maxMs = total
        )
        assertEquals("0130", symbols.digits)

        // Devanagari digits (1 3 0) are read as 130
        val devanagari = TrimTimeInput.applyTyping(
            shownDigits = "",
            rawInput = "१३०",
            startFresh = false,
            useHours = false,
            totalMs = total,
            minMs = 0L,
            maxMs = total
        )
        assertEquals("130", devanagari.digits)
        assertEquals(90_000L, devanagari.ms)
    }

    @Test
    fun applyTyping_hourLongMedia() {
        val twoHours = 7_200_000L
        val edit = TrimTimeInput.applyTyping(
            shownDigits = "",
            rawInput = "13050",
            startFresh = false,
            useHours = true,
            totalMs = twoHours,
            minMs = 0L,
            maxMs = twoHours
        )
        assertEquals(5_450_000L, edit.ms)
        assertEquals("13050", edit.digits)
        assertEquals("01:30:50", TrimTimeInput.formatDigits(edit.digits, useHours = true))
        assertTrue(edit.isValid)
    }
}
