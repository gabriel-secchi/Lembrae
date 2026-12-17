package com.gma.lembrae.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val TrackHeight = 18.dp
private val ThumbSize = 34.dp
private val ThumbBorder = 4.dp

@Composable
fun VolumeTrack(
    value: Float,
    label: String,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    primary: Color,
    modifier: Modifier = Modifier
) {
    var widthPx by remember { mutableIntStateOf(0) }
    val thumbPx = with(LocalDensity.current) { ThumbSize.toPx() }
    val currentOnChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)

    fun valueAt(x: Float): Float {
        val usable = (widthPx - thumbPx).coerceAtLeast(1f)
        return ((x - thumbPx / 2f) / usable).coerceIn(0f, 1f)
    }

    val coerced = value.coerceIn(0f, 1f)
    val usableDp = with(LocalDensity.current) { ((widthPx - thumbPx).coerceAtLeast(0f)).toDp() }
    val thumbOffset = usableDp * coerced

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(ThumbSize + 8.dp)
            .onSizeChanged { widthPx = it.width }
            .semantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(coerced, 0f..1f)
                setProgress { target ->
                    currentOnChange(target.coerceIn(0f, 1f))
                    currentOnFinished()
                    true
                }
            }
            .pointerInput(widthPx) {
                detectTapGestures { offset ->
                    currentOnChange(valueAt(offset.x))
                    currentOnFinished()
                }
            }
            .pointerInput(widthPx) {
                detectDragGestures(
                    onDragStart = { offset -> currentOnChange(valueAt(offset.x)) },
                    onDragEnd = { currentOnFinished() },
                    onDragCancel = { currentOnFinished() }
                ) { change, _ ->
                    change.consume()
                    currentOnChange(valueAt(change.position.x))
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(TrackHeight)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFE9E1FA))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(thumbOffset + ThumbSize / 2)
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFFB08CF0), primary))
                    )
            )
        }
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(ThumbSize)
                .background(Color.White, CircleShape)
                .border(ThumbBorder, primary, CircleShape)
        )
    }
}
