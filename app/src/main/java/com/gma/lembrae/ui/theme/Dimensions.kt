package com.gma.lembrae.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun providerDimensions(): Dimensions = Dimensions()

data class Dimensions(
    val spacingNone: Dp = 0.dp,
    val spacingNano: Dp = 2.dp,
    val spacingMicro: Dp = 4.dp,
    val spacingTiny: Dp = 8.dp,
    val spacingSmall: Dp = 16.dp,
    val spacingStandard: Dp = 24.dp,
    val spacingSemi: Dp = 32.dp,
    val spacingSemiX: Dp = 40.dp,
    val spacingMedium: Dp = 38.dp,

    val sizeNone: Dp = 0.dp,
    val sizeNano: Dp = 2.dp,
    val sizeMicro: Dp = 4.dp,
    val sizeTiny: Dp = 8.dp,
    val sizeSmall: Dp = 16.dp,
    val sizeStandard: Dp = 24.dp,
    val sizeSemi: Dp = 32.dp,
    val sizeSemiX: Dp = 40.dp,
    val sizeMedium: Dp = 48.dp,
    val sizeMediumX: Dp = 56.dp,
)