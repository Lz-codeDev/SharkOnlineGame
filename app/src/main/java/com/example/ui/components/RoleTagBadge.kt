package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SharkHeadingFont

data class RoleTagStyle(
    val label: String,
    val primary: Color,
    val secondary: Color,
    val highlight: Color,
    val darkBg: Color
)

fun isPrivilegedRole(role: String): Boolean {
    return role.uppercase() in setOf("CREADOR", "GM", "STAFF", "MOD")
}

fun roleTagStyle(role: String, customTag: String = ""): RoleTagStyle {
    val cleanTag = customTag.trim().removePrefix("@")
    val upperRole = role.trim().uppercase()
    val hasRealCustom = cleanTag.isNotBlank() &&
        !cleanTag.equals("Jugador", ignoreCase = true) &&
        !cleanTag.equals("Player", ignoreCase = true)
    return when (upperRole) {
        "CREADOR" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "Creador",
            primary = Color(0xFFFFD700),
            secondary = Color(0xFFFF6D00),
            highlight = Color(0xFFFFFFD6),
            darkBg = Color(0xEE3A1D00)
        )
        "GM" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "GM",
            primary = Color(0xFF00FFB7),
            secondary = Color(0xFF00897B),
            highlight = Color(0xFFD6FFF4),
            darkBg = Color(0xEE002F27)
        )
        "STAFF" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "STAFF",
            primary = Color(0xFFFF4081),
            secondary = Color(0xFFD50000),
            highlight = Color(0xFFFFD6E7),
            darkBg = Color(0xEE380416)
        )
        "MOD" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "MOD",
            primary = Color(0xFF40C4FF),
            secondary = Color(0xFF1565C0),
            highlight = Color(0xFFE0F7FA),
            darkBg = Color(0xEE042240)
        )
        "VIP" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "VIP",
            primary = Color(0xFFE040FB),
            secondary = Color(0xFFFFAB00),
            highlight = Color(0xFFFFE6FF),
            darkBg = Color(0xEE2D083D)
        )
        else -> RoleTagStyle(
            label = cleanTag.ifBlank { "Jugador" },
            primary = Color(0xFF90CAF9),
            secondary = Color(0xFF37474F),
            highlight = Color(0xFFE3F2FD),
            darkBg = Color(0xCC0A1C2C)
        )
    }
}

fun formatRoleTagText(role: String, customTag: String = ""): String {
    val style = roleTagStyle(role, customTag)
    return "@${style.label}"
}

@Composable
fun AnimatedRoleTagBadge(
    role: String,
    customTag: String = "",
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val upperRole = role.trim().uppercase()
    val style = roleTagStyle(upperRole, customTag)
    val isSpecial = upperRole in setOf("CREADOR", "GM", "STAFF", "MOD", "VIP")
    val isCreator = upperRole == "CREADOR"
    val infinite = rememberInfiniteTransition(label = "tag_shimmer_$upperRole")
    val shift by infinite.animateFloat(
        initialValue = -70f,
        targetValue = 210f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (upperRole) {
                    "CREADOR" -> 1250
                    "STAFF", "GM" -> 1500
                    "VIP", "MOD" -> 1700
                    else -> 2600
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.58f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isSpecial) 780 else 1300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_pulse"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = if (isSpecial) {
            listOf(
                style.darkBg,
                style.secondary.copy(alpha = 0.72f),
                style.primary.copy(alpha = 0.52f),
                style.highlight.copy(alpha = 0.45f),
                style.darkBg
            )
        } else {
            listOf(style.darkBg, style.secondary.copy(alpha = 0.45f), style.darkBg)
        },
        start = Offset(shift - 45f, 0f),
        end = Offset(shift + 55f, 38f)
    )
    val borderBrush = Brush.horizontalGradient(
        colors = listOf(
            style.primary.copy(alpha = pulse),
            style.highlight.copy(alpha = if (isSpecial) (0.75f + 0.25f * pulse) else pulse),
            style.secondary.copy(alpha = pulse)
        )
    )
    val icon = when (upperRole) {
        "CREADOR" -> Icons.Rounded.AutoAwesome
        "GM" -> Icons.Rounded.AutoAwesome
        "STAFF" -> Icons.Rounded.Security
        "MOD" -> Icons.Rounded.Shield
        "VIP" -> Icons.Rounded.Verified
        else -> Icons.Rounded.Person
    }
    val iconSize = if (compact) 11.5.dp else 13.5.dp
    val fontSize = if (compact) 9.2.sp else 10.8.sp

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(shimmerBrush)
            .border(
                width = when {
                    isCreator -> 1.8.dp
                    isSpecial -> 1.5.dp
                    else -> 1.0.dp
                },
                brush = borderBrush,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = if (compact) 7.dp else 9.dp, vertical = if (compact) 2.5.dp else 3.5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = role,
            tint = if (isSpecial) style.highlight.copy(alpha = 0.78f + 0.22f * pulse) else style.highlight,
            modifier = Modifier.size(iconSize)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = "@${style.label}",
            color = if (isSpecial) style.highlight else style.primary,
            fontFamily = SharkHeadingFont,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = if (isSpecial) 0.4.sp else 0.sp,
            maxLines = 1
        )
    }
}
