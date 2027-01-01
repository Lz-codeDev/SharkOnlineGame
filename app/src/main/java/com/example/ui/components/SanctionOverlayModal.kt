package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SanctionRecord
import com.example.ui.theme.SharkAmber
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby

@Composable
fun SanctionOverlayModal(
    record: SanctionRecord,
    isBlockingBan: Boolean = false,
    onDismiss: () -> Unit
) {
    val accent = when (record.type.uppercase()) {
        "BAN" -> SharkRuby
        "MUTE" -> Color(0xFFBA68C8)
        "WARN" -> SharkAmber
        else -> Color(0xFFFF7043)
    }
    val icon = when (record.type.uppercase()) {
        "BAN" -> Icons.Rounded.Block
        "MUTE" -> Icons.Rounded.VolumeOff
        "WARN" -> Icons.Rounded.Warning
        else -> Icons.Rounded.Gavel
    }
    val headline = when (record.type.uppercase()) {
        "BAN" -> "FUISTE BANEADO"
        "MUTE" -> "FUISTE SILENCIADO"
        "KICK" -> "FUISTE EXPULSADO"
        "WARN" -> "RECIBISTE ADVERTENCIA"
        else -> "FUISTE SANCIONADO"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE6060208))
            .clickable(enabled = !isBlockingBan) { onDismiss() }
            .testTag("sanction_overlay_modal"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .widthIn(min = 360.dp, max = 560.dp)
                .fillMaxWidth(0.84f)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xF52A0610), Color(0xF813040A), Color(0xFA090205))
                    )
                )
                .border(2.5.dp, Brush.horizontalGradient(listOf(accent, SharkGold, accent)), RoundedCornerShape(22.dp))
                .clickable(enabled = false) {}
                .padding(horizontal = 22.dp, vertical = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accent.copy(alpha = 0.22f))
                    .border(2.dp, accent, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(32.dp))
            }

            Text(
                text = headline,
                color = Color.White,
                fontFamily = SharkDisplayFont,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )

            // Exact formatted message requested by user
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xAA000000))
                    .border(1.2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SanctionFieldRow("Motivo:", record.reason, Color.White)
                SanctionFieldRow("Duración:", record.durationLabel, SharkGold)
                if (record.expiresAtMs > 0L) {
                    SanctionFieldRow("Vuelve en:", record.remainingText(), SharkCyan)
                }
                SanctionFieldRow("Quien:", "${record.actorName}  •  Rango: ${record.actorRole}", accent)
                SanctionFieldRow("Fecha:", record.dateStr, Color(0xFFCFD8DC))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(16.dp))
                Text(
                    text = "Si es un error, contacta soporte.",
                    color = Color(0xFFB3E5FC),
                    fontFamily = SharkHeadingFont,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(2.dp))
            GlossyMenuButton(
                text = if (isBlockingBan) "ENTENDIDO" else "CERRAR",
                topColor = accent,
                bottomColor = accent.copy(alpha = 0.55f),
                borderColor = Color.White,
                height = 48.dp,
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth(0.6f),
                testTag = "sanction_modal_close",
                onClick = onDismiss
            )
        }
    }
}

@Composable
private fun SanctionFieldRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = Color(0xFFB0BEC5),
            fontFamily = SharkHeadingFont,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            color = valueColor,
            fontFamily = SharkHeadingFont,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.weight(1f)
        )
    }
}
