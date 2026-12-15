package com.gma.lembrae.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gma.lembrae.R
import com.gma.lembrae.ui.components.dashedBorder
import com.gma.lembrae.ui.theme.AppTheme
import com.gma.lembrae.ui.theme.Baloo2
import com.gma.lembrae.ui.theme.Dimensions
import com.gma.lembrae.ui.theme.FontSize
import com.gma.lembrae.ui.theme.LocalDimensions
import com.gma.lembrae.ui.theme.LocalFontSize

@Composable
fun HomeHeader(
    modifier: Modifier = Modifier
) {
    val dimensions = LocalDimensions.current
    val colors = MaterialTheme.colorScheme
    val fontSize = LocalFontSize.current

    val safePadding = WindowInsets.safeContent.asPaddingValues()
    val safeTopPadding = safePadding.calculateTopPadding()

    Column(
        modifier = modifier
            .fillMaxWidth(0.9f)
            .background(
                color = colors.primary,
                shape = RoundedCornerShape(
                    bottomStart = dimensions.spacingStandard,
                    bottomEnd = dimensions.spacingStandard
                )
            )
            .padding(dimensions.spacingTiny)
            .dashedBorder(
                color = Color(0xFFC58AF5),
                top = false
            )
    ) {
        if (safeTopPadding > 0.dp) {
            Spacer(
                modifier = Modifier
                    .height(16.dp)
            )
        }
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dimensions.spacingTiny),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                StarIcon(dimensions)
                Spacer(modifier = Modifier.width(dimensions.spacingSmall))
                CurvedTitle(colors, fontSize)
                Spacer(modifier = Modifier.width(dimensions.spacingSmall))
                StarIcon(dimensions, reverse = true)
            }
            Subtitle(
                colors,
                fontSize,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
        Spacer(modifier = Modifier.height(dimensions.spacingTiny))
    }
}

@Composable
fun CurvedTitle(
    colors: ColorScheme,
    fontSize: FontSize
) {
    val text = stringResource(R.string.home_title)

    Row(
        modifier = Modifier.wrapContentWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        text.forEachIndexed { index, char ->
            val offsetY = when (index) {
                0, 6 -> 4.dp
                1, 5 -> 2.dp
                2, 4 -> 1.dp
                else -> 0.dp
            }
            val rotation = when (index) {
                0 -> -5f
                1 -> -3f
                2 -> -2f
                3 -> 0f
                4 -> 2f
                5 -> 3f
                6 -> 5f
                else -> 0f
            }

            Text(
                text = char.toString(),
                fontFamily = Baloo2,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize.large,
                color = colors.onPrimary,
                modifier = Modifier
                    .offset(y = offsetY)
                    .graphicsLayer {
                        rotationZ = rotation
                    }
            )
        }
    }
}

@Composable
private fun Subtitle(
    colors: ColorScheme,
    fontSize: FontSize,
    modifier: Modifier = Modifier
) {
    Text(
        modifier = modifier
            .fillMaxWidth(),
        fontFamily = Baloo2,
        fontWeight = FontWeight.Bold,
        fontSize = fontSize.small,
        color = colors.onPrimary,
        text = stringResource(R.string.home_subtitle),
        textAlign = TextAlign.Center,

        )
}

@Composable
private fun StarIcon(dimen: Dimensions, reverse: Boolean = false) {
    val iconScaleX = if (reverse) -1f else 1f
    Column(
        modifier = Modifier
            .padding(bottom = dimen.spacingSmall)
    ) {
        Image(
            painter = painterResource(R.drawable.star),
            contentDescription = null,
            modifier = Modifier
                .size(20.dp)
                .graphicsLayer {
                    scaleX = iconScaleX
                }
        )
    }
}

@Preview(
    showBackground = true
)
@Composable
fun HomeHeaderPreview() {
    AppTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            HomeHeader(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
            )
        }
    }
}