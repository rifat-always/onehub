package com.example.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.theme.OneHubTheme

/**
 * Custom geometric ONEHUB emblem symbolizing connected accounts around a unified core.
 */
@Composable
fun OneHubBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    ringColor: Color = MaterialTheme.colorScheme.onBackground,
    coreColor: Color = MaterialTheme.colorScheme.primary,
    accentColor: Color = OneHubTheme.colors.accent,
    secondaryColor: Color = MaterialTheme.colorScheme.secondary
) {
    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val minDim = this.size.minDimension
        val ringRadius = minDim * 0.36f
        val strokeWidth = minDim * 0.095f

        drawCircle(
            color = ringColor,
            radius = ringRadius,
            center = center,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        drawCircle(
            color = coreColor,
            radius = minDim * 0.145f,
            center = center
        )
        drawCircle(
            color = accentColor,
            radius = minDim * 0.085f,
            center = Offset(center.x + ringRadius, center.y)
        )
        drawCircle(
            color = secondaryColor,
            radius = minDim * 0.085f,
            center = Offset(center.x - ringRadius, center.y)
        )
        drawCircle(
            color = ringColor,
            radius = minDim * 0.08f,
            center = Offset(center.x, center.y + ringRadius)
        )
    }
}
