package com.example.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.StaffModeConfig
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby

@Composable
fun StaffModeModal(
    config: StaffModeConfig,
    lang: String,
    inGame: Boolean = false,
    onSaveConfig: (StaffModeConfig) -> Unit,
    onSpawnBoss: (bossLabel: String, count: Int) -> Unit = { _, _ -> },
    onToolAction: (toolId: String) -> Unit = {},
    onDismiss: () -> Unit
) {
    var draft by remember(config) { mutableStateOf(config) }
    var selectedBoss by remember { mutableStateOf("Tiburón Rey") }
    var bossCount by remember { mutableIntStateOf(1) }
    var feedback by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD8010D1B))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        // Decorative translucent underwater art behind the modal
        Image(
            painter = painterResource(id = R.drawable.bg_creator_shark),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.24f,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .widthIn(min = 380.dp, max = 560.dp)
                .fillMaxWidth(0.76f)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xEE082C4D), Color(0xF204192F), Color(0xF5021121))
                    )
                )
                .border(
                    2.dp,
                    Brush.verticalGradient(listOf(SharkCyan, Color(0xAA00B8E6), SharkGold.copy(alpha = 0.7f))),
                    RoundedCornerShape(22.dp)
                )
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("staff_mode_modal"),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF1CC5FF), Color(0xFF00649E))))
                            .border(1.dp, Color(0xFF9DF4FF), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(
                            if (lang == "EN") "STAFF MODE - PROTECTION" else "MODO STAFF - PROTECCIÓN",
                            color = Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = 15.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xAA0B2F4A))
                                .border(0.8.dp, SharkCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 7.dp, vertical = 1.5.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(10.dp))
                            Text(
                                if (lang == "EN") "Only for: GM / Staff / Creator" else "Solo para: GM / Staff / Creador",
                                color = Color(0xFFB3E5FC),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color(0xFFCDE9FF))
                }
            }

            // 4 PROTECTION TOGGLES (compact 2-row or stacked sleek glass list)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StaffToggleRow(
                    icon = Icons.Rounded.HealthAndSafety,
                    iconTint = Color(0xFFFF5252),
                    label = if (lang == "EN") "No Damage" else "No recibir daño",
                    checked = draft.noDamage,
                    testTag = "staff_toggle_nodmg",
                    onToggle = { draft = draft.copy(noDamage = !draft.noDamage) }
                )
                StaffToggleRow(
                    icon = Icons.Rounded.WorkspacePremium,
                    iconTint = SharkGold,
                    label = if (lang == "EN") "God Mode / Immortal" else "Modo Dios / Inmortal",
                    checked = draft.godMode,
                    testTag = "staff_toggle_god",
                    onToggle = { draft = draft.copy(godMode = !draft.godMode) }
                )
                StaffToggleRow(
                    icon = Icons.Rounded.Visibility,
                    iconTint = Color(0xFF90CAF9),
                    label = if (lang == "EN") "See Invisible Players" else "Ver jugadores invisibles",
                    checked = draft.seeInvisible,
                    testTag = "staff_toggle_invisible",
                    onToggle = { draft = draft.copy(seeInvisible = !draft.seeInvisible) }
                )
                StaffToggleRow(
                    icon = Icons.Rounded.Flight,
                    iconTint = Color(0xFFCFD8DC),
                    label = if (lang == "EN") "Fly" else "Volar",
                    checked = draft.flyMode,
                    testTag = "staff_toggle_fly",
                    onToggle = { draft = draft.copy(flyMode = !draft.flyMode) }
                )
            }

            // SCOPE SELECTOR ("Aplica a:")
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (lang == "EN") "Applies to:" else "Aplica a:",
                    color = Color(0xFFCDE9FF),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                listOf(
                    Triple("SOLO_YO", if (lang == "EN") "Only me" else "Solo yo", Icons.Rounded.Person),
                    Triple("STAFF", if (lang == "EN") "All Staff" else "Todo el Staff", Icons.Rounded.Groups),
                    Triple("SERVIDOR", if (lang == "EN") "Whole Server" else "Todo el Servidor", Icons.Rounded.Public)
                ).forEach { (id, label, ico) ->
                    val active = draft.scope == id
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) Color(0xFF135E96) else Color(0xAA041C30))
                            .border(1.2.dp, if (active) SharkCyan else Color(0x5538C8FF), RoundedCornerShape(10.dp))
                            .clickable { draft = draft.copy(scope = id) }
                            .padding(horizontal = 6.dp, vertical = 5.dp)
                    ) {
                        Icon(ico, contentDescription = null, tint = if (active) Color.White else SharkCyan, modifier = Modifier.size(12.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // HERRAMIENTAS GM / STAFF 3x3 COLORFUL GRID
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xAA03172B))
                    .border(1.3.dp, SharkGold.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (lang == "EN") "🛠 GM / STAFF TOOLS" else "🛠 HERRAMIENTAS GM / STAFF",
                            color = SharkGold,
                            fontFamily = SharkDisplayFont,
                            fontSize = 11.sp,
                            letterSpacing = 0.6.sp
                        )
                    }

                    // Row 1
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        ToolPill("SPAWN BOSS", Color(0xFFD92626), Color(0xFF7D0D0D), Icons.Rounded.Dangerous, Modifier.weight(1f)) {
                            onSpawnBoss(selectedBoss, bossCount)
                            feedback = if (inGame) "¡$bossCount× $selectedBoss invocado!" else "Entra a un servidor para invocar."
                        }
                        ToolPill("Spawn Enemigos", Color(0xFFF57C00), Color(0xFF8C3B00), Icons.Rounded.Group, Modifier.weight(1f)) {
                            onToolAction("SPAWN_ENEMIES")
                            feedback = if (inGame) "¡Enemigos invocados!" else "Listo para usar dentro de una sala."
                        }
                        ToolPill("Spawn Items", Color(0xFF00C853), Color(0xFF00642A), Icons.Rounded.Add, Modifier.weight(1f)) {
                            onToolAction("SPAWN_ITEMS")
                            feedback = if (inGame) "¡Items y presas generados!" else "Listo para usar dentro de una sala."
                        }
                    }

                    // Row 2
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        ToolPill("Teletransportar", Color(0xFF0091EA), Color(0xFF004B80), Icons.Rounded.MyLocation, Modifier.weight(1f)) {
                            onToolAction("TP_RANDOM")
                            feedback = if (inGame) "¡Teletransportado!" else "Listo para usar dentro de una sala."
                        }
                        ToolPill("Ir a Jugador", Color(0xFF00B8A9), Color(0xFF00635B), Icons.Rounded.Groups, Modifier.weight(1f)) {
                            onToolAction("TP_PLAYER")
                            feedback = if (inGame) "¡Saltaste junto al jugador!" else "Listo para usar dentro de una sala."
                        }
                        ToolPill("Traer Jugador", Color(0xFF9C27B0), Color(0xFF4A0072), Icons.Rounded.Person, Modifier.weight(1f)) {
                            onToolAction("BRING_PLAYER")
                            feedback = if (inGame) "¡Jugador traído!" else "Listo para usar dentro de una sala."
                        }
                    }

                    // Row 3
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        ToolPill("Curar a Todos", Color(0xFF2ECC71), Color(0xFF146C38), Icons.Rounded.Healing, Modifier.weight(1f)) {
                            onToolAction("HEAL_ALL")
                            feedback = if (inGame) "¡Curación total aplicada!" else "Listo para usar dentro de una sala."
                        }
                        ToolPill("Revivir", Color(0xFFE91E63), Color(0xFF880E4F), Icons.Rounded.Restore, Modifier.weight(1f)) {
                            onToolAction("REVIVE")
                            feedback = if (inGame) "¡Jugador revivido!" else "Listo para usar dentro de una sala."
                        }
                        ToolPill("Limpiar Mapa", Color(0xFF5C4B7D), Color(0xFF2D2047), Icons.Rounded.AutoFixHigh, Modifier.weight(1f)) {
                            onToolAction("CLEAR_MAP")
                            feedback = if (inGame) "¡Mapa limpiado!" else "Listo para usar dentro de una sala."
                        }
                    }

                    // BOSS SELECTOR + QUANTITY STEPPER
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                if (lang == "EN") "👑 Choose Boss:" else "👑 Elige Boss:",
                                color = SharkGold,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("Tiburón Rey", "Kraken", "Megalodón", "Soberano BOSS").forEach { bName ->
                                    val active = selectedBoss == bName
                                    val isSov = bName.startsWith("Soberano")
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (active && isSov) Color(0xFF990020)
                                                else if (active) Color(0xFF145C91)
                                                else if (isSov) Color(0xAA3B0612)
                                                else Color(0xAA062138)
                                            )
                                            .border(
                                                1.dp,
                                                if (active && isSov) Color(0xFFFFEA00)
                                                else if (active) SharkCyan
                                                else if (isSov) Color(0x88FF1744)
                                                else Color(0x4438C8FF),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedBoss = bName }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            if (isSov) "☠ Soberano" else bName,
                                            color = if (isSov) Color(0xFFFFEA00) else Color.White,
                                            fontSize = 8.2.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (lang == "EN") "Amount:" else "Cantidad:",
                                color = Color(0xFFCDE9FF),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xCC062138))
                                    .border(1.dp, SharkCyan.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clickable { if (bossCount > 1) bossCount-- },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = SharkCyan, modifier = Modifier.size(15.dp))
                                }
                                Text(
                                    "$bossCount",
                                    color = Color.White,
                                    fontFamily = SharkDisplayFont,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(28.dp)
                                        .clickable { if (bossCount < 5) bossCount++ },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = SharkCyan, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }

                    // BIG CRIMSON SPAWN BOSS NOW BUTTON
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .shadow(8.dp, RoundedCornerShape(11.dp), ambientColor = SharkRuby, spotColor = SharkRuby)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFFE53935), Color(0xFF910A0A))))
                            .border(1.4.dp, Color(0xFFFF8A80), RoundedCornerShape(11.dp))
                            .clickable {
                                onSpawnBoss(selectedBoss, bossCount)
                                feedback = if (inGame) "☠ ¡$bossCount× $selectedBoss spawneado!" else "Configurado ($bossCount× $selectedBoss). Úsalo en partida."
                            }
                            .testTag("staff_spawn_boss_now"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (lang == "EN") "☠ SPAWN BOSS NOW" else "☠ SPAWNEAR BOSS AHORA",
                            color = Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = 12.5.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }

            if (!feedback.isNullOrBlank()) {
                Text(
                    feedback ?: "",
                    color = SharkGold,
                    fontFamily = SharkHeadingFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // BOTTOM EMERALD SAVE CONFIG BUTTON
            GlossyMenuButton(
                text = if (lang == "EN") "SAVE CONFIGURATION" else "GUARDAR CONFIGURACIÓN",
                icon = Icons.Rounded.Shield,
                topColor = SharkEmerald,
                bottomColor = SharkEmeraldDark,
                borderColor = Color(0xFFA8FFD0),
                height = 44.dp,
                fontSize = 13.5.sp,
                modifier = Modifier.fillMaxWidth(),
                testTag = "staff_save_config",
                onClick = {
                    onSaveConfig(draft)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun StaffToggleRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    checked: Boolean,
    testTag: String,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xAA06243E))
            .border(1.dp, if (checked) SharkEmerald.copy(alpha = 0.65f) else Color(0x3338C8FF), RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            Text(label, color = Color.White, fontFamily = SharkHeadingFont, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
        }
        // Neon pill switch (ON emerald / OFF dark slate)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (checked) Arrangement.End else Arrangement.Start,
            modifier = Modifier
                .width(64.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (checked) Brush.horizontalGradient(listOf(Color(0xFF00C853), Color(0xFF69F0AE)))
                    else Brush.horizontalGradient(listOf(Color(0xFF283E51), Color(0xFF3A5268)))
                )
                .border(1.dp, if (checked) Color(0xFFB9FFC9) else Color(0x6678909C), RoundedCornerShape(12.dp))
                .padding(horizontal = 3.dp)
        ) {
            if (checked) {
                Text("ON", color = Color(0xFF01210E), fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(end = 5.dp))
            }
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(if (checked) Color.White else Color(0xFF90A4AE))
            )
            if (!checked) {
                Text("OFF", color = Color(0xFFCFD8DC), fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp))
            }
        }
    }
}

@Composable
private fun ToolPill(
    label: String,
    topColor: Color,
    bottomColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 5.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(3.dp))
        Text(label, color = Color.White, fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
