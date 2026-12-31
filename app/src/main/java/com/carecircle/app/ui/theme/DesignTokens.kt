package com.carecircle.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// CareCircle Surface & Card Modifiers (mirror of iOS DesignSystem/DesignTokens.swift)
// - No shadows, no gradients, no glassmorphism anywhere in the app.
// - Flat, warm, high-contrast, calm.
// - One hairline border style only: ink at 10% opacity.

fun Modifier.linenCard(
    cornerRadius: Dp = 16.dp,
    padding: Dp = 16.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(CcLinen, shape)
        .border(width = 1.dp, color = CcHairline, shape = shape)
        .padding(padding)
}

fun Modifier.ccHairlineBorder(
    cornerRadius: Dp = 12.dp,
    width: Dp = 1.dp
): Modifier = this.border(
    width = width,
    color = CcHairline,
    shape = RoundedCornerShape(cornerRadius)
)

fun Modifier.paperBackground(): Modifier = this.background(CcPaper)
