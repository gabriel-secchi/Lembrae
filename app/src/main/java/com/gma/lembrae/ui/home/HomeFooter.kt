package com.gma.lembrae.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.gma.lembrae.ui.components.dashedBorder
import com.gma.lembrae.ui.theme.LocalDimensions
import com.gma.lembrae.ui.theme.LocalFontSize

@Composable
fun HomeFooter(
    modifier: Modifier = Modifier
) {
    val dimensions = LocalDimensions.current
    val colors = MaterialTheme.colorScheme
    val fontSize = LocalFontSize.current

    Column(
        modifier = modifier
            .fillMaxWidth(0.9f)
            .height(dimensions.sizeMediumX)
            .background(
                color = colors.primary,
                shape = RoundedCornerShape(
                    topStart = dimensions.spacingStandard,
                    topEnd = dimensions.spacingStandard
                )
            )
            .padding(dimensions.spacingTiny)
    ) {

    }
}