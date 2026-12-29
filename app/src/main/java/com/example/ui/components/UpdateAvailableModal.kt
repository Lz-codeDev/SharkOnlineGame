package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.firebase.CloudAppUpdate
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkCyanDark
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.TextSecondary
import com.example.updates.UpdateNotificationManager

@Composable
fun UpdateAvailableModal(
    update: CloudAppUpdate,
    lang: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            UpdateNotificationManager.showUpdateNotification(
                context, update.versionName, update.notes, update.downloadUrl
            )
        }
    }

    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8010A15))
            .clickable { onDismiss() }
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFF0A325A), Color(0xFF03152A))))
                .border(2.2.dp, Brush.horizontalGradient(listOf(SharkEmerald, SharkCyan)), shape)
                .clickable(enabled = false) {}
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.SystemUpdate, contentDescription = null, tint = SharkEmerald, modifier = Modifier.size(28.dp))
                    Text(
                        if (lang == "EN") "NEW UPDATE v${update.versionName}" else "NUEVA ACTUALIZACIÓN v${update.versionName}",
                        color = Color.White, fontFamily = SharkDisplayFont, fontSize = 17.sp
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }
            Text(
                if (lang == "EN") "Download the new available version" else "Descarga la nueva version disponible",
                color = SharkGold,
                fontFamily = SharkDisplayFont,
                fontSize = 14.5.sp
            )
            Text(
                update.notes.ifBlank {
                    if (lang == "EN") "Tap Download to get the latest Shark Online release."
                    else "Nueva Actualizacion Disponible Ve y Descargalo para seguir jugando en línea."
                },
                color = Color(0xFFD6EEFF),
                fontFamily = SharkHeadingFont,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlossyMenuButton(
                    text = if (lang == "EN") "NOTIFY ME" else "ACTIVAR AVISO",
                    icon = Icons.Rounded.NotificationsActive,
                    topColor = SharkCyan,
                    bottomColor = SharkCyanDark,
                    height = 46.dp,
                    fontSize = 11.5.sp,
                    modifier = Modifier.weight(1f),
                    testTag = "btn_update_notify",
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !UpdateNotificationManager.hasPermission(context)
                        ) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            UpdateNotificationManager.showUpdateNotification(
                                context, update.versionName, update.notes, update.downloadUrl
                            )
                        }
                    }
                )
                GlossyMenuButton(
                    text = if (lang == "EN") "DOWNLOAD" else "DESCARGAR",
                    icon = Icons.Rounded.Download,
                    topColor = SharkEmerald,
                    bottomColor = SharkEmeraldDark,
                    borderColor = SharkGold,
                    height = 46.dp,
                    fontSize = 12.5.sp,
                    modifier = Modifier.weight(1f),
                    testTag = "btn_update_download",
                    onClick = {
                        if (update.downloadUrl.isNotBlank()) {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.downloadUrl)))
                            }
                        }
                        onDismiss()
                    }
                )
            }
        }
    }
}
