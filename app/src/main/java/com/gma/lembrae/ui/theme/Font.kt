package com.gma.lembrae.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.gma.lembrae.R

val Baloo2 = FontFamily(
    Font(
        R.font.baloo2_regular,
        FontWeight.Normal
    ),
    Font(
        R.font.baloo2_medium,
        FontWeight.Medium
    ),
    Font(
        R.font.baloo2_bold,
        FontWeight.Bold
    ),
    Font(
        R.font.baloo2_extrabold,
        FontWeight.ExtraBold
    )
)

val Nunito = FontFamily(
    Font(
        R.font.nunito_regular,
        FontWeight.Normal
    ),
    Font(
        R.font.nunito_medium,
        FontWeight.Medium
    ),
    Font(
        R.font.nunito_semibold,
        FontWeight.SemiBold
    )
)

@Composable
fun providerFontSize(): FontSize = FontSize()

data class FontSize(
    val tiny: TextUnit = 10.sp,
    val small: TextUnit = 14.sp,
    val large: TextUnit = 56.sp
)