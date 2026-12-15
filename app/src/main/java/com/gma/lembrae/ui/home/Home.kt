package com.gma.lembrae.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.gma.lembrae.R
import com.gma.lembrae.ui.theme.AppTheme

@Composable
fun Home() {
    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = R.drawable.game_background),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.fillMaxSize()
        )

        HomeHeader(
            modifier = Modifier
                .align(Alignment.TopCenter)
        )

        HomeFooter(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                /*.padding(
                    bottom = WindowInsets.safeContent
                        .asPaddingValues()
                        .calculateBottomPadding()
                )*/
        )
    }
}

@Preview(
    //showBackground = true,
    widthDp = 1080,
    heightDp = 2320
)
@Composable
fun GamesScreenPreview() {
    AppTheme {
        Home()
    }
}