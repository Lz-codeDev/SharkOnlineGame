package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccountEntity
import com.example.data.GameCatalog
import com.example.data.SettingsEntity
import com.example.ui.components.BackPillButton
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby

@Composable
fun RedeemCodeScreen(
    account: AccountEntity,
    settings: SettingsEntity,
    feedbackMessage: String?,
    isError: Boolean,
    onRedeem: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val lang = settings.language
    val server = GameCatalog.serverById(settings.activeServerId)
    var codeText by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed icy crystalline underwater shark background
        Image(
            painter = painterResource(id = R.drawable.bg_redeem_shark),
            contentDescription = "Redeem Code Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x88011428), Color(0x6602192F), Color(0xB8010D1B))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar matching Nuevo_Canjeador_c997ec70.jpg
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BackPillButton(text = if (lang == "EN") "MENU" else "MENÚ", onClick = onBack)
                    Icon(
                        Icons.Rounded.ConfirmationNumber,
                        contentDescription = null,
                        tint = SharkCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        if (lang == "EN") "REDEEM CODE" else "CANJEAR CÓDIGO",
                        color = SharkCyan,
                        fontFamily = SharkDisplayFont,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp
                    )
                }

                // Server pill top-right
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xCC041B30))
                        .border(1.2.dp, SharkCyan.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(SharkEmerald))
                    Text(server.name, color = Color.White, fontFamily = SharkHeadingFont, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Center Neon-Glass Redeem Card
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .widthIn(min = 320.dp, max = 430.dp)
                    .fillMaxWidth(0.56f)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = SharkCyan, spotColor = SharkCyan)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xDD062C4F), Color(0xE8041A33), Color(0xEE021122))
                            )
                        )
                        .border(
                            2.dp,
                            Brush.verticalGradient(listOf(Color(0xFF66E8FF), SharkCyan, Color(0xFF0088CC))),
                            RoundedCornerShape(22.dp)
                        )
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    // Glowing golden gift icon emblem
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .shadow(14.dp, CircleShape, ambientColor = SharkGold, spotColor = SharkGold)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFFFD54F).copy(alpha = 0.35f), Color(0xAA402600))
                                )
                            )
                            .border(2.dp, SharkGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.CardGiftcard,
                            contentDescription = "Gift",
                            tint = Color(0xFFFFE57F),
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        if (lang == "EN") "REDEEM CODE" else "CANJEAR CÓDIGO",
                        color = Color(0xFFFFD54F),
                        fontFamily = SharkDisplayFont,
                        fontSize = 24.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        if (lang == "EN") "Enter your creator code" else "Coloca el código de creador",
                        color = Color(0xFFD6EEFF),
                        fontFamily = SharkHeadingFont,
                        fontSize = 12.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (lang == "EN") "Enter creator code:" else "Coloca el código de creador:",
                            color = Color(0xFFCDE9FF),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                        )
                        OutlinedTextField(
                            value = codeText,
                            onValueChange = { codeText = it },
                            placeholder = {
                                Text("Ej: SHARK-1234", color = Color(0xFF7FA6C4), fontSize = 13.sp)
                            },
                            leadingIcon = {
                                Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = SharkCyan)
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF66E8FF),
                                unfocusedBorderColor = SharkCyan.copy(alpha = 0.72f),
                                focusedContainerColor = Color(0xCC031426),
                                unfocusedContainerColor = Color(0xCC031426),
                                cursorColor = SharkGold
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("redeem_code_input")
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Bright orange-gold glossy CANJEAR button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .shadow(10.dp, RoundedCornerShape(14.dp), ambientColor = Color(0xFFFF9100), spotColor = Color(0xFFFF9100))
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFFC13D), Color(0xFFFF8800), Color(0xFFD65600))
                                )
                            )
                            .border(1.8.dp, Color(0xFFFFE7A3), RoundedCornerShape(14.dp))
                            .clickable { onRedeem(codeText) }
                            .testTag("redeem_submit_button")
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (lang == "EN") "REDEEM" else "CANJEAR",
                            color = Color.White,
                            fontFamily = SharkDisplayFont,
                            fontSize = 18.sp,
                            letterSpacing = 1.sp
                        )
                    }

                    if (!feedbackMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = feedbackMessage,
                            color = if (isError) SharkRuby else SharkEmerald,
                            fontFamily = SharkHeadingFont,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        if (lang == "EN") "• You will receive your reward instantly •"
                        else "• Recibirás tu recompensa al instante •",
                        color = Color(0xFFB3D9F2),
                        fontSize = 10.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    // Bottom close pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xCC06253E))
                            .border(1.dp, SharkCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onBack)
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                            .testTag("redeem_close_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (lang == "EN") "Close" else "Cerrar", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Floating top-right circular X close button on the card corner
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xDD083254))
                            .border(1.2.dp, Color(0xAA8FE9FF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }
    }
}
