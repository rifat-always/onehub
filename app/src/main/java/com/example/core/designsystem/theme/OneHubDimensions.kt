package com.example.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Consistent 4dp spacing scale (Section 4.4)
object OneHubSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val compactRow = 12.dp
    val cardPadding = 16.dp
    val screenHorizontal = 20.dp
    val section = 24.dp
    val largeSection = 28.dp
    val xxl = 36.dp
    val minTouchTarget = 48.dp
}

// Consistent shape scale (Section 4.4)
object OneHubCorners {
    val smallControl = RoundedCornerShape(10.dp)
    val standardCard = RoundedCornerShape(16.dp)
    val featureCard = RoundedCornerShape(20.dp)
    val sheetDialog = RoundedCornerShape(24.dp)
    val pill = RoundedCornerShape(50)
}

val OneHubShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = OneHubCorners.smallControl,
    medium = OneHubCorners.standardCard,
    large = OneHubCorners.featureCard,
    extraLarge = OneHubCorners.sheetDialog
)
