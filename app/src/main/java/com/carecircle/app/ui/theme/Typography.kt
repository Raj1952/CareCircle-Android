package com.carecircle.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// CareCircle Typography Tokens (1:1 mirror of iOS DesignSystem/Typography.swift)
// Parent Mode: Clean bold sans-serif rounded feel, generous legibility.
// Family Mode Headings: Serif (light optical feel).
// Family Mode Body: Clean sans-serif.
// Family Mode Numerals: Monospace with tabular numerals ("tnum").

object CareCircleTypography {
    // Parent Mode Fonts
    val ParentHero = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    )

    val ParentTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.25).sp
    )

    val ParentHeadline = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    )

    val ParentBody = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 24.sp
    )

    val ParentCallout = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )

    val ParentButton = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    )

    // Family Mode Fonts
    val FamilyHeadingLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Light,
        fontSize = 28.sp,
        lineHeight = 34.sp
    )

    val FamilyHeadingMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Light,
        fontSize = 22.sp,
        lineHeight = 28.sp
    )

    val FamilyHeadingSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 24.sp
    )

    val FamilyBody = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )

    val FamilyBodyBold = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )

    val FamilyCaption = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )

    fun familyNumeral(sizeSp: Float = 13f): TextStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = sizeSp.sp,
        lineHeight = (sizeSp * 1.35f).sp,
        fontFeatureSettings = "tnum"
    )
}

internal val CareCircleMaterialTypography = Typography(
    displaySmall = CareCircleTypography.ParentHero,
    headlineMedium = CareCircleTypography.FamilyHeadingLarge,
    headlineSmall = CareCircleTypography.FamilyHeadingMedium,
    titleLarge = CareCircleTypography.ParentHeadline,
    titleMedium = CareCircleTypography.FamilyHeadingSmall,
    bodyLarge = CareCircleTypography.FamilyBody,
    bodyMedium = CareCircleTypography.FamilyBody,
    bodySmall = CareCircleTypography.FamilyCaption,
    labelLarge = CareCircleTypography.FamilyBodyBold,
    labelMedium = CareCircleTypography.FamilyCaption,
    labelSmall = CareCircleTypography.familyNumeral(11f)
)
