package com.bhairava.arc.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhairava.arc.data.ArcTier

val ArcBg = Color(0xFF070B14)
val ArcCardBg = Color(0xFF0E1626)

@Composable
fun HudStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(64.dp)
            .background(ArcCardBg, RoundedCornerShape(10.dp))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val cut = 14f
            val borderPath = Path().apply {
                moveTo(cut, 0f)
                lineTo(w - cut, 0f)
                lineTo(w, cut)
                lineTo(w, h - cut)
                lineTo(w - cut, h)
                lineTo(cut, h)
                lineTo(0f, h - cut)
                lineTo(0f, cut)
                close()
            }
            drawPath(borderPath, color = accent.copy(alpha = 0.45f), style = Stroke(width = 2f))
            // Glowing corner brackets matching your screenshot
            drawLine(accent, Offset(0f, cut), Offset(cut, 0f), strokeWidth = 5f)
            drawLine(accent, Offset(w - cut, h), Offset(w, h - cut), strokeWidth = 5f)
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = Color(0xFF94A3B8), fontSize = 11.sp, letterSpacing = 1.sp)
            Text(
                value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun TierProgressBar(totalXp: Int, tier: ArcTier) {
    val span = (tier.maxXp - tier.minXp).coerceAtLeast(1)
    val fraction = ((totalXp - tier.minXp).toFloat() / span).coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "xpBar"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = tier.getSubRank(totalXp).uppercase(),
                color = tier.accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Text(
                text = "$totalXp / ${tier.maxXp} XP",
                color = Color(0xFFCBD5E1),
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF1E293B))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFill)
                    .fillMaxHeight()
                    .background(tier.accentColor)
            )
        }
    }
}

@Composable
fun BossCard(
    tier: ArcTier,
    onPickImage: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ArcCardBg, RoundedCornerShape(12.dp))
            .border(1.dp, tier.accentColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color(0xFF1E293B))
                .border(2.dp, tier.accentColor, CircleShape)
                .clickable { onPickImage() },
            contentAlignment = Alignment.Center
        ) {
            Text("+", color = tier.accentColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text("CURRENT BOSS", color = Color(0xFF94A3B8), fontSize = 10.sp, letterSpacing = 1.2.sp)
            Text(tier.bossName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Tap avatar to add photo", color = tier.accentColor.copy(alpha = 0.8f), fontSize = 11.sp)
        }
    }
}
