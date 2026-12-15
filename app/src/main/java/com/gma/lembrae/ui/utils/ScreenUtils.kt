package com.gma.lembrae.ui.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private tailrec fun Context.findActivity(): Activity?  {
    return when(this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun getGridColumnsSize(): GridCells {
    val context = LocalContext.current
    context.findActivity()?.let { act ->
        val windowSizeClass = calculateWindowSizeClass(
            activity = act
        )

        // Utiliza as categorias oficiais de largura (widthSizeClass)
        return when (windowSizeClass.widthSizeClass) {
            WindowWidthSizeClass.Compact -> GridCells.Fixed(2)  // Celulares em retrato
            WindowWidthSizeClass.Medium -> GridCells.Fixed(3)   // Tablets pequenos ou Foldables
            else -> GridCells.Adaptive(
                minSize = GRID_CELL_ADAPTATIVE_MIN_SIZE.dp
            ) // Celulares muito pequenos, Tablets grandes ou Desktop
        }
    }

    return GridCells.Adaptive(
        minSize = GRID_CELL_ADAPTATIVE_MIN_SIZE.dp
    )
}