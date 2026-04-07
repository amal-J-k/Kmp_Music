package org.example.project.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.getPlatform

@Composable
fun adaptiveDp(dp: Dp): Dp {
    return if (isDesktop()) {
        dp * 0.65f // Reduced further for a better desktop density
    } else {
        dp
    }
}

@Composable
fun adaptiveSp(fontSize: TextUnit): TextUnit {
    return if (isDesktop()) {
        (fontSize.value * 0.8f).sp
    } else {
        fontSize
    }
}

@Composable
fun isDesktop(): Boolean {
    val platform = getPlatform().name.lowercase()
    return platform.contains("java") || platform.contains("jvm") || platform.contains("desktop")
}

@Composable
fun isMobile(): Boolean {
    val platform = getPlatform().name.lowercase()
    return platform.contains("android") || platform.contains("ios")
}