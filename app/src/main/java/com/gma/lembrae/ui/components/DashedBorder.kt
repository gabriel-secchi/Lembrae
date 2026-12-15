package com.gma.lembrae.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gma.lembrae.ui.theme.Baloo2

fun Modifier.dashedBorder(
    color: Color,
    strokeWidth: Dp = 2.dp,
    cornerRadius: Dp = 16.dp,
    dashLength: Dp = 8.dp,
    gapLength: Dp = 6.dp,
    top: Boolean = true,
    right: Boolean = true,
    bottom: Boolean = true,
    left: Boolean = true
): Modifier = drawBehind {
    val strokeWidth = 4.dp.toPx()
    val radius = 18.dp.toPx()

    val path = Path().apply {
        addRoundRect(
            RoundRect(
                rect = Rect(
                    0f,
                    0f,
                    size.width,
                    size.height
                ),
                topLeft = CornerRadius.Zero,
                topRight = CornerRadius.Zero,
                bottomRight = CornerRadius(radius),
                bottomLeft = CornerRadius(radius)
            )
        )
    }

    clipRect(
        top = strokeWidth
    ) {
        drawPath(
            path = path,
            color = Color.Gray,
            style = Stroke(
                width = strokeWidth,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(
                        8.dp.toPx(),
                        8.dp.toPx()
                    )
                ),
                cap = StrokeCap.Round
            )
        )
    }
}