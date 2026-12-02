package com.videoconverter.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.videoconverter.ui.theme.AccentRed
import com.videoconverter.ui.theme.CardBorderColor
import com.videoconverter.ui.theme.PurpleGradientStart
import com.videoconverter.ui.theme.TextPrimary
import com.videoconverter.ui.theme.TextSecondary
import com.videoconverter.util.TimeUtils
import com.videoconverter.util.TrimTimeInput

/**
 * What the user typed into one field.
 * [baseMs] is the slider value this draft belongs to - once the seek bar moves away from it
 * the draft is stale and the field goes back to showing the slider value.
 */
private data class TimeDraft(val digits: String, val baseMs: Long, val isValid: Boolean)

/**
 * Start / End time boxes for the trim seek bar, so the range can also be set with the keyboard.
 *
 * Type digits only, they fill the clock from the right (1 3 0 -> 01:30). The boxes always follow the
 * seek bar, and a valid typed time moves the seek bar straight away ([onRangeChange]).
 *
 * @param startMs current trim start (slider value)
 * @param endMs current trim end (slider value)
 * @param totalMs full length of the media (same range the slider uses)
 * @param onRangeChange called with the new (startMs, endMs) whenever a typed time is valid
 */
@Composable
fun TrimTimeFields(
    startMs: Long,
    endMs: Long,
    totalMs: Long,
    onRangeChange: (startMs: Long, endMs: Long) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PurpleGradientStart
) {
    val focusManager = LocalFocusManager.current
    val useHours = TrimTimeInput.usesHours(totalMs)

    var startDraft by remember { mutableStateOf<TimeDraft?>(null) }
    var endDraft by remember { mutableStateOf<TimeDraft?>(null) }
    var startFresh by remember { mutableStateOf(false) }
    var endFresh by remember { mutableStateOf(false) }

    // A draft only counts while the seek bar is still where the draft left it,
    // so dragging the seek bar always wins over an older typed value.
    val activeStart = startDraft?.takeIf { it.baseMs == startMs }
    val activeEnd = endDraft?.takeIf { it.baseMs == endMs }

    val startDigits = activeStart?.digits ?: TrimTimeInput.msToDigits(startMs, useHours)
    val endDigits = activeEnd?.digits ?: TrimTimeInput.msToDigits(endMs, useHours)
    val startInvalid = activeStart?.isValid == false
    val endInvalid = activeEnd?.isValid == false

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TrimTimeField(
                label = "Start",
                digits = startDigits,
                useHours = useHours,
                isError = startInvalid,
                accentColor = accentColor,
                imeAction = ImeAction.Next,
                onImeAction = { focusManager.moveFocus(FocusDirection.Next) },
                onTyped = { raw ->
                    val edit = TrimTimeInput.applyTyping(
                        shownDigits = startDigits,
                        rawInput = raw,
                        startFresh = startFresh,
                        useHours = useHours,
                        totalMs = totalMs,
                        minMs = 0L,
                        maxMs = endMs - TrimTimeInput.MIN_CLIP_MS
                    )
                    if (edit.digits != startDigits) startFresh = false
                    if (edit.isValid) {
                        startDraft = TimeDraft(edit.digits, baseMs = edit.ms, isValid = true)
                        onRangeChange(edit.ms, endMs)
                    } else {
                        startDraft = TimeDraft(edit.digits, baseMs = startMs, isValid = false)
                    }
                },
                onFocusChange = { focused ->
                    startFresh = focused
                    if (!focused) startDraft = null
                },
                testTag = "trim_start_input",
                modifier = Modifier.weight(1f)
            )

            TrimTimeField(
                label = "End",
                digits = endDigits,
                useHours = useHours,
                isError = endInvalid,
                accentColor = accentColor,
                imeAction = ImeAction.Done,
                onImeAction = { focusManager.clearFocus() },
                onTyped = { raw ->
                    val edit = TrimTimeInput.applyTyping(
                        shownDigits = endDigits,
                        rawInput = raw,
                        startFresh = endFresh,
                        useHours = useHours,
                        totalMs = totalMs,
                        minMs = startMs + TrimTimeInput.MIN_CLIP_MS,
                        maxMs = totalMs
                    )
                    if (edit.digits != endDigits) endFresh = false
                    if (edit.isValid) {
                        endDraft = TimeDraft(edit.digits, baseMs = edit.ms, isValid = true)
                        onRangeChange(startMs, edit.ms)
                    } else {
                        endDraft = TimeDraft(edit.digits, baseMs = endMs, isValid = false)
                    }
                },
                onFocusChange = { focused ->
                    endFresh = focused
                    if (!focused) endDraft = null
                },
                testTag = "trim_end_input",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        val hasError = startInvalid || endInvalid
        Text(
            text = when {
                startInvalid -> "Start must be before End (${TimeUtils.formatDuration(endMs)})"
                endInvalid -> "End must be after Start (${TimeUtils.formatDuration(startMs)})"
                else -> "Selected length: ${TimeUtils.formatDuration(endMs - startMs)}"
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (hasError) AccentRed else TextPrimary
        )
        Text(
            text = if (useHours) {
                "Tap Start or End and type digits only, e.g. 13050 = 01:30:50"
            } else {
                "Tap Start or End and type digits only, e.g. 130 = 01:30"
            },
            fontSize = 11.sp,
            color = TextSecondary
        )
    }
}

@Composable
private fun TrimTimeField(
    label: String,
    digits: String,
    useHours: Boolean,
    isError: Boolean,
    accentColor: Color,
    imeAction: ImeAction,
    onImeAction: () -> Unit,
    onTyped: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val transformation = remember(useHours) { TimeMaskTransformation(useHours) }

    OutlinedTextField(
        value = digits,
        onValueChange = onTyped,
        modifier = modifier
            .onFocusChanged { onFocusChange(it.isFocused) }
            .testTag(testTag),
        textStyle = LocalTextStyle.current.copy(
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        ),
        label = { Text(text = label, fontSize = 12.sp) },
        isError = isError,
        singleLine = true,
        visualTransformation = transformation,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = { onImeAction() },
            onDone = { onImeAction() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accentColor,
            unfocusedBorderColor = CardBorderColor,
            errorBorderColor = AccentRed,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            errorTextColor = TextPrimary,
            focusedLabelColor = accentColor,
            unfocusedLabelColor = TextSecondary,
            errorLabelColor = AccentRed,
            cursorColor = accentColor,
            errorCursorColor = AccentRed
        )
    )
}

/**
 * Shows the typed digits as a clock ("0130" -> "01:30") and keeps the cursor at the end,
 * so the field behaves like a timer input.
 */
private class TimeMaskTransformation(private val useHours: Boolean) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val formatted = TrimTimeInput.formatDigits(text.text, useHours)
        return TransformedText(
            AnnotatedString(formatted),
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int = formatted.length
                override fun transformedToOriginal(offset: Int): Int = text.text.length
            }
        )
    }
}
