package com.carecircle.app.ui.auth

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.ccHairlineBorder
import com.carecircle.app.ui.theme.paperBackground

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit = {},
    onHaveInviteCode: () -> Unit = {}
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .paperBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val minHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Brand Mark & Concentric Emblem
            Column(
                modifier = Modifier.padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(88.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 1.5.dp.toPx()
                        drawCircle(
                            color = CcHairline,
                            radius = (88.dp.toPx() - strokeWidth) / 2f,
                            style = Stroke(width = strokeWidth)
                        )
                        drawCircle(
                            color = CcHearth.copy(alpha = 0.30f),
                            radius = (64.dp.toPx() - strokeWidth) / 2f,
                            style = Stroke(width = strokeWidth)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = "CareCircle emblem",
                        tint = CcHearth,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "CareCircle",
                    style = CareCircleTypography.FamilyHeadingLarge,
                    color = CcInk,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Private, gentle daily connection\nfor aging parents and families.",
                    style = CareCircleTypography.FamilyBody.copy(lineHeight = 23.sp),
                    color = CcInk.copy(alpha = 0.65f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Value pillars: quiet, private, reliable
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(CcLinen.copy(alpha = 0.45f))
                    .ccHairlineBorder(cornerRadius = 18.dp, width = 1.dp)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                PillarRow(
                    icon = Icons.Outlined.CheckCircle,
                    title = "One-tap daily check-in",
                    subtitle = "Zero confusion for parents. One clear button each morning."
                )
                PillarRow(
                    icon = Icons.Outlined.NotificationsActive,
                    title = "Quiet grace period",
                    subtitle = "Subtle 90-minute window before alerting family members."
                )
                PillarRow(
                    icon = Icons.Outlined.Lock,
                    title = "Private & family-only",
                    subtitle = "No social feeds or spam. Strictly your family circle."
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Action Buttons (bottom padding leaves room for floating Skip to Demo pill)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onGetStarted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CcHearth,
                        contentColor = CcPaper
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    Text(
                        text = "Get Started",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                TextButton(
                    onClick = onHaveInviteCode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = CcInk.copy(alpha = 0.75f)
                    )
                ) {
                    Text(
                        text = "I have an invite code",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }
    }
}

@Composable
private fun PillarRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CcHearth,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = CareCircleTypography.FamilyBodyBold,
                color = CcInk
            )
            Text(
                text = subtitle,
                style = CareCircleTypography.FamilyCaption.copy(lineHeight = 18.sp),
                color = CcInk.copy(alpha = 0.60f)
            )
        }
    }
}
