package com.example.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object OneHubSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val compactRow = 12.dp
    val cardPadding = 16.dp
    val screenHorizontal = 18.dp
    val section = 22.dp
    val largeSection = 28.dp
    val xxl = 36.dp
    val minTouchTarget = 48.dp
}

object OneHubCorners {
    val smallControl = RoundedCornerShape(12.dp)
    val standardCard = RoundedCornerShape(20.dp)
    val featureCard = RoundedCornerShape(26.dp)
    val sheetDialog = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(50)
}

val OneHubShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = OneHubCorners.smallControl,
    medium = OneHubCorners.standardCard,
    large = OneHubCorners.featureCard,
    extraLarge = OneHubCorners.sheetDialog
)
