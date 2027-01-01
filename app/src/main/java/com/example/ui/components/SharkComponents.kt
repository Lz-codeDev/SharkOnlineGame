package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GlassPanelBg
import com.example.ui.theme.GlassPanelBorder
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGemBlue
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.TextPrimary
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.sin

fun formatNumber(value: Int): String = NumberFormat.getNumberInstance(Locale.US).format(value)

@Composable
fun GlossyMenuButton(
    text: String,
    icon: ImageVector? = null,
    topColor: Color,
    bottomColor: Color,
    borderColor: Color = Color.White.copy(alpha = 0.72f),
    height: Dp = 48.dp,
    fontSize: TextUnit = 15.sp,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    testTag: String = "",
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(height)
            .shadow(8.dp, shape, ambientColor = topColor, spotColor = bottomColor)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.8.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        // Glossy top highlight strip
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(bottom = height * 0.52f)
                .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.36f), Color.Transparent)))
        )
        val compact = fontSize <= 12.sp
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = if (compact) 8.dp else 12.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(if (compact) 17.dp else 20.dp))
                Spacer(Modifier.width(if (compact) 5.dp else 8.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = fontSize,
                maxLines = 1,
                softWrap = false,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Spacer(Modifier.width(5.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFFE0F7FA),
                    fontFamily = SharkHeadingFont,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun CurrencyPill(
    value: Int,
    isGems: Boolean,
    onAddClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GlassPanelBg)
            .border(1.5.dp, if (isGems) SharkCyan else SharkGold, RoundedCornerShape(20.dp))
            .padding(start = 6.dp, end = if (onAddClick != null) 4.dp else 12.dp)
    ) {
        Icon(
            imageVector = if (isGems) Icons.Rounded.Diamond else Icons.Rounded.MonetizationOn,
            contentDescription = if (isGems) "Gems" else "Coins",
            tint = if (isGems) SharkGemBlue else SharkGold,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = formatNumber(value),
            color = TextPrimary,
            fontFamily = SharkDisplayFont,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        if (onAddClick != null) {
            Spacer(Modifier.width(6.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(SharkEmerald)
                    .border(1.dp, Color.White, CircleShape)
                    .clickable(onClick = onAddClick)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun BackPillButton(
    text: String,
    testTag: String = "back_button",
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(GlassPanelBg)
            .border(1.5.dp, GlassPanelBorder, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(SharkCyan, Color(0xFF005B8F))))
                .border(1.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.ArrowBack, contentDescription = text, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text(text, color = TextPrimary, fontFamily = SharkDisplayFont, fontSize = 13.sp)
    }
}

@Composable
fun AmbientBubblesOverlay(timeSec: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        for (i in 0..18) {
            val speed = 0.08f + (i % 5) * 0.025f
            val yRatio = 1f - ((timeSec * speed + i * 0.17f) % 1.15f)
            val xRatio = ((i * 0.057f + sin(timeSec * 0.9f + i) * 0.015f) % 1f + 1f) % 1f
            val radius = (3f + (i % 4) * 2.8f)
            val center = Offset(xRatio * size.width, yRatio * size.height)
            drawCircle(Color.White.copy(alpha = 0.16f), radius, center)
            drawCircle(Color.White.copy(alpha = 0.35f), radius * 0.32f, Offset(center.x - radius * 0.3f, center.y - radius * 0.3f))
        }
    }
}
