package com.videoconverter.util

import java.util.Locale

/**
 * Keyboard entry of a trim Start / End time (type the time instead of dragging the seek bar).
 *
 * The time is typed as digits only - the digits fill the clock from the right, like a kitchen timer:
 *
 *   1 3 0         ->  01:30      (MM:SS, media shorter than 1 hour)
 *   1 3 0 5 0     ->  01:30:50   (HH:MM:SS, media of 1 hour or more)
 *
 * - Minutes / seconds above 59 carry over (typing 90 shows 00:90 and means 01:30).
 * - A time past the end of the media is clamped to the media length.
 * - A Start / End pair that would cross each other is reported as invalid and is not applied.
 *
 * Everything here is plain Kotlin (no Compose / Android) so it can be unit tested on the JVM.
 */
object TrimTimeInput {

    /** Smallest clip (in ms) that typing accepts between the Start and the End time. */
    const val MIN_CLIP_MS = 100L

    private const val MS_PER_HOUR = 3_600_000L

    /** HH:MM:SS is only needed (and shown) when the media is an hour or longer. */
    fun usesHours(totalMs: Long): Boolean = totalMs >= MS_PER_HOUR

    /** How many digits a field holds: MMSS = 4, HHMMSS = 6. */
    fun maxDigits(useHours: Boolean): Int = if (useHours) 6 else 4

    /** Milliseconds -> field digits (whole seconds), e.g. 90_000 -> "0130" or "000130". */
    fun msToDigits(ms: Long, useHours: Boolean): String {
        val totalSeconds = ms.coerceAtLeast(0L) / 1000L
        val seconds = totalSeconds % 60L
        val digits = if (useHours) {
            val hours = totalSeconds / 3600L
            val minutes = (totalSeconds % 3600L) / 60L
            String.format(Locale.US, "%02d%02d%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d%02d", totalSeconds / 60L, seconds)
        }
        return digits.takeLast(maxDigits(useHours))
    }

    /** Field digits -> milliseconds. Digits fill from the right, minutes / seconds above 59 carry over. */
    fun digitsToMs(digits: String): Long {
        val padded = digits.toAsciiDigits().takeLast(6).padStart(6, '0')
        val hours = padded.substring(0, 2).toLong()
        val minutes = padded.substring(2, 4).toLong()
        val seconds = padded.substring(4, 6).toLong()
        return ((hours * 60L + minutes) * 60L + seconds) * 1000L
    }

    /** Field digits -> "MM:SS" / "HH:MM:SS" for display (always zero padded). */
    fun formatDigits(digits: String, useHours: Boolean): String {
        val size = maxDigits(useHours)
        val padded = digits.toAsciiDigits().takeLast(size).padStart(size, '0')
        return if (useHours) {
            "${padded.substring(0, 2)}:${padded.substring(2, 4)}:${padded.substring(4, 6)}"
        } else {
            "${padded.substring(0, 2)}:${padded.substring(2, 4)}"
        }
    }

    /**
     * Result of one keystroke in a time field.
     *
     * @property digits digits the field should show now (already clamped to the media length)
     * @property ms the time those digits stand for
     * @property isValid false when the time falls outside the allowed range and must not be applied
     */
    data class Edit(val digits: String, val ms: Long, val isValid: Boolean)

    /**
     * Works out what a keystroke means.
     *
     * @param shownDigits digits the field showed before the keystroke
     * @param rawInput the field's new text as reported by the keyboard
     * @param startFresh true for the first key after the field got focus: the typed digit starts a
     *        brand new time instead of pushing the old digits to the left
     * @param totalMs media length, typed times are clamped to it
     * @param minMs / [maxMs] allowed range for this field (inclusive)
     */
    fun applyTyping(
        shownDigits: String,
        rawInput: String,
        startFresh: Boolean,
        useHours: Boolean,
        totalMs: Long,
        minMs: Long,
        maxMs: Long
    ): Edit {
        val typed = rawInput.toAsciiDigits()
        val added = typed.length - shownDigits.length
        val digits = if (startFresh && added > 0) typed.takeLast(added) else typed
        val capped = digits.takeLast(maxDigits(useHours))

        val parsedMs = digitsToMs(capped)
        val ms = parsedMs.coerceAtMost(totalMs)
        val shown = if (ms != parsedMs) msToDigits(ms, useHours) else capped
        return Edit(digits = shown, ms = ms, isValid = ms in minMs..maxMs)
    }

    /** Keeps only the digits; also turns non-ASCII digits (e.g. Devanagari) into 0-9. */
    private fun String.toAsciiDigits(): String {
        val out = StringBuilder(length)
        for (c in this) {
            val d = Character.digit(c, 10)
            if (d >= 0) out.append('0' + d)
        }
        return out.toString()
    }
}
