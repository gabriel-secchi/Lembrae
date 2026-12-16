package com.gma.lembrae.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import com.gma.lembrae.ui.theme.SelectedYellow

@Composable
fun HomeFooter(
    selectedPage: Int,
    onPageSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = SelectedYellow,
        selectedTextColor = SelectedYellow,
        unselectedIconColor = Color.White,
        unselectedTextColor = Color.White,
        indicatorColor = Color.Transparent
    )

    val shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)

    NavigationBar(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 12.dp, shape = shape)
            .background(color = colors.primary, shape = shape)
            .border(width = 2.dp, color = colors.secondary, shape = shape),
        containerColor = Color.Transparent,
        contentColor = Color.White
    ) {
        NavigationBarItem(
            selected = selectedPage == 0,
            onClick = { onPageSelected(0) },
            colors = itemColors,
            icon = { Icon(Icons.Default.SportsEsports, contentDescription = null) },
            label = { Text("Meus jogos", fontWeight = FontWeight.Bold) }
        )
        NavigationBarItem(
            selected = selectedPage == 1,
            onClick = { onPageSelected(1) },
            colors = itemColors,
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text("Configurações", fontWeight = FontWeight.Bold) }
        )
    }
}