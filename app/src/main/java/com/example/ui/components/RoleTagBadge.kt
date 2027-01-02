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
    return com.example.data.staffTierOf(role).level >= com.example.data.StaffTier.HELPER.level
}

fun roleTagStyle(role: String, customTag: String = ""): RoleTagStyle {
    val cleanTag = customTag.trim().removePrefix("@")
    val code = com.example.data.normalizeRoleCode(role)
    val hasRealCustom = cleanTag.isNotBlank() &&
        !cleanTag.equals("Jugador", ignoreCase = true) &&
        !cleanTag.equals("Player", ignoreCase = true)
    return when (code) {
        "OWNER" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "OWNER",
            primary = Color(0xFFFFD54F), // Rojo dorado
            secondary = Color(0xFFE53935),
            highlight = Color(0xFFFFF8E1),
            darkBg = Color(0xEE3B0B0B)
        )
        "CO_OWNER" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "CO-OWNER",
            primary = Color(0xFFFFCA28), // Rojo dorado
            secondary = Color(0xFFC62828),
            highlight = Color(0xFFFFF3CD),
            darkBg = Color(0xEE350C0C)
        )
        "ADMIN" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "ADMIN",
            primary = Color(0xFFFF3B30), // Rojo
            secondary = Color(0xFFB71C1C),
            highlight = Color(0xFFFFD6D6),
            darkBg = Color(0xEE3A080D)
        )
        "HEAD_GM" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "HEAD GM",
            primary = Color(0xFFFFAB40), // Naranja
            secondary = Color(0xFFE65100),
            highlight = Color(0xFFFFE9CC),
            darkBg = Color(0xEE3B1B00)
        )
        "GM" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "GM",
            primary = Color(0xFFFF9100), // Naranja
            secondary = Color(0xFFEF6C00),
            highlight = Color(0xFFFFE0B2),
            darkBg = Color(0xEE361700)
        )
        "SENIOR_STAFF" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "SR.STAFF",
            primary = Color(0xFF40C4FF), // Azul
            secondary = Color(0xFF0D47A1),
            highlight = Color(0xFFE1F5FE),
            darkBg = Color(0xEE042040)
        )
        "STAFF" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "STAFF",
            primary = Color(0xFF448AFF), // Azul
            secondary = Color(0xFF1565C0),
            highlight = Color(0xFFE3F2FD),
            darkBg = Color(0xEE061E3D)
        )
        "HELPER" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "HELPER",
            primary = Color(0xFF00E676), // Verde
            secondary = Color(0xFF1B5E20),
            highlight = Color(0xFFD9FFE8),
            darkBg = Color(0xEE052E18)
        )
        "VIP_PLUS" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "VIP+",
            primary = Color(0xFFE040FB), // Morado
            secondary = Color(0xFFFFD54F),
            highlight = Color(0xFFFFE6FF),
            darkBg = Color(0xEE2B073A)
        )
        "VIP" -> RoleTagStyle(
            label = if (hasRealCustom) cleanTag else "VIP",
            primary = Color(0xFFCE93D8), // Morado
            secondary = Color(0xFF7B1FA2),
            highlight = Color(0xFFF3E5F5),
            darkBg = Color(0xEE260A33)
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
    val code = com.example.data.normalizeRoleCode(role)
    val style = roleTagStyle(code, customTag)
    val isSpecial = code != "JUGADOR"
    val isCreator = code == "OWNER" || code == "CO_OWNER"
    val infinite = rememberInfiniteTransition(label = "tag_shimmer_$code")
    val shift by infinite.animateFloat(
        initialValue = -70f,
        targetValue = 210f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (code) {
                    "OWNER", "CO_OWNER" -> 1250
                    "ADMIN", "HEAD_GM", "GM" -> 1450
                    "SENIOR_STAFF", "STAFF", "HELPER" -> 1650
                    "VIP_PLUS", "VIP" -> 1700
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
    val icon = when (code) {
        "OWNER", "CO_OWNER" -> Icons.Rounded.AutoAwesome
        "ADMIN" -> Icons.Rounded.Security
        "HEAD_GM", "GM" -> Icons.Rounded.AutoAwesome
        "SENIOR_STAFF", "STAFF" -> Icons.Rounded.Shield
        "HELPER" -> Icons.Rounded.Verified
        "VIP_PLUS", "VIP" -> Icons.Rounded.Verified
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
