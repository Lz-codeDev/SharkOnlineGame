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
    return when (role.uppercase()) {
        "CREADOR" -> RoleTagStyle(
            label = cleanTag.ifBlank { "Creador" },
            primary = Color(0xFFFFD700),
            secondary = Color(0xFFFF8F00),
            highlight = Color(0xFFFFFFB3),
            darkBg = Color(0xEE361E00)
        )
        "GM" -> RoleTagStyle(
            label = cleanTag.ifBlank { "GM" },
            primary = Color(0xFF00FFB7),
            secondary = Color(0xFF009688),
            highlight = Color(0xFFB9FFF0),
            darkBg = Color(0xEE002A26)
        )
        "STAFF" -> RoleTagStyle(
            label = cleanTag.ifBlank { "Staff" },
            primary = Color(0xFF00E5FF),
            secondary = Color(0xFF0077B6),
            highlight = Color(0xFFB3FFFF),
            darkBg = Color(0xEE002438)
        )
        "MOD" -> RoleTagStyle(
            label = cleanTag.ifBlank { "MOD" },
            primary = Color(0xFF00E676),
            secondary = Color(0xFF008E46),
            highlight = Color(0xFFB9F6CA),
            darkBg = Color(0xEE002A14)
        )
        "VIP" -> RoleTagStyle(
            label = cleanTag.ifBlank { "VIP" },
            primary = Color(0xFFE040FB),
            secondary = Color(0xFF7B1FA2),
            highlight = Color(0xFFF8BBD0),
            darkBg = Color(0xEE2B0938)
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
    val style = roleTagStyle(role, customTag)
    val isCreator = role.equals("CREADOR", ignoreCase = true)
    val infinite = rememberInfiniteTransition(label = "tag_shimmer_$role")
    val shift by infinite.animateFloat(
        initialValue = -60f,
        targetValue = 180f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isCreator) 1350 else 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isCreator) 700 else 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_pulse"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(style.darkBg, style.secondary.copy(alpha = 0.65f), style.highlight.copy(alpha = 0.35f), style.darkBg),
        start = Offset(shift - 40f, 0f),
        end = Offset(shift + 50f, 36f)
    )
    val borderBrush = Brush.horizontalGradient(
        colors = listOf(
            style.primary.copy(alpha = pulse),
            style.highlight.copy(alpha = pulse),
            style.secondary.copy(alpha = pulse)
        )
    )
    val icon = when (role.uppercase()) {
        "CREADOR" -> Icons.Rounded.AutoAwesome
        "GM" -> Icons.Rounded.Verified
        "STAFF" -> Icons.Rounded.Security
        "MOD" -> Icons.Rounded.Shield
        "VIP" -> Icons.Rounded.Verified
        else -> Icons.Rounded.Person
    }
    val iconSize = if (compact) 11.dp else 13.dp
    val fontSize = if (compact) 9.sp else 10.5.sp

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(shimmerBrush)
            .border(if (isCreator) 1.6.dp else 1.1.dp, borderBrush, RoundedCornerShape(10.dp))
            .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 2.dp else 3.dp)
    ) {
        Icon(icon, contentDescription = role, tint = style.highlight, modifier = Modifier.size(iconSize))
        Spacer(Modifier.width(3.dp))
        Text(
            text = "@${style.label}",
            color = if (isCreator) style.highlight else style.primary,
            fontFamily = SharkHeadingFont,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}
