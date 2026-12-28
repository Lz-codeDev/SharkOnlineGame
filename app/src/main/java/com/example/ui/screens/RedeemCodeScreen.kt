package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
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
import com.example.data.SettingsEntity
import com.example.ui.components.BackPillButton
import com.example.ui.components.CurrencyPill
import com.example.ui.components.GlossyMenuButton
import com.example.ui.theme.GlassPanelBorderBright
import com.example.ui.theme.SharkCyan
import com.example.ui.theme.SharkDisplayFont
import com.example.ui.theme.SharkEmerald
import com.example.ui.theme.SharkEmeraldDark
import com.example.ui.theme.SharkGold
import com.example.ui.theme.SharkHeadingFont
import com.example.ui.theme.SharkRuby
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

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
    var codeText by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_redeem_shark),
            contentDescription = "Redeem Code Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xBB02192F))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("SHARK", color = Color.White, fontFamily = SharkDisplayFont, fontSize = 24.sp)
                    Text("ONLINE", color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 18.sp)
                    com.example.ui.components.AnimatedRoleTagBadge(
                        role = account.role,
                        customTag = account.customTag
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurrencyPill(value = account.coins, isGems = false)
                    CurrencyPill(value = account.gems, isGems = true)
                }
            }

            // Center Glowing Metallic Modal Card (matching Canjear_codigo_2fc1c0f7.jpg!)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(460.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xEE083B66), Color(0xEE02192F))))
                    .border(2.5.dp, GlassPanelBorderBright, RoundedCornerShape(22.dp))
                    .padding(horizontal = 28.dp, vertical = 20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = SharkGold, modifier = Modifier.size(30.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (lang == "EN") "REDEEM " else "CANJEAR ",
                            color = Color.White, fontFamily = SharkDisplayFont, fontSize = 26.sp
                        )
                        Text(
                            if (lang == "EN") "CODE" else "CÓDIGO",
                            color = SharkGold, fontFamily = SharkDisplayFont, fontSize = 26.sp
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (lang == "EN") "Enter your code and claim exclusive rewards"
                        else "Introduce tu código y recibe recompensas exclusivas",
                        color = TextSecondary, fontSize = 12.sp
                    )
                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = codeText,
                        onValueChange = { codeText = it },
                        placeholder = {
                            Text(
                                if (lang == "EN") "Type your code here..." else "Escribe tu código aquí...",
                                color = TextSecondary
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = SharkGold)
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = SharkCyan,
                            unfocusedBorderColor = GlassPanelBorderBright,
                            focusedContainerColor = Color(0xCC031426),
                            unfocusedContainerColor = Color(0xCC031426)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("redeem_code_input")
                    )

                    Spacer(Modifier.height(14.dp))

                    GlossyMenuButton(
                        text = if (lang == "EN") "REDEEM" else "CANJEAR",
                        icon = Icons.Rounded.CardGiftcard,
                        topColor = SharkEmerald,
                        bottomColor = SharkEmeraldDark,
                        borderColor = Color(0xFFB9FFC9),
                        height = 54.dp,
                        fontSize = 20.sp,
                        modifier = Modifier.width(260.dp),
                        testTag = "redeem_submit_button",
                        onClick = { onRedeem(codeText) }
                    )

                    if (!feedbackMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = feedbackMessage,
                            color = if (isError) SharkRuby else SharkEmerald,
                            fontFamily = SharkHeadingFont,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = SharkCyan, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (lang == "EN") "Codes are case-sensitive. Try: SHARK2026"
                            else "Los códigos distinguen mayúsculas. Prueba: SHARK2026",
                            color = TextSecondary, fontSize = 10.sp
                        )
                    }
                }
            }

            // Bottom bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackPillButton(text = if (lang == "EN") "BACK" else "VOLVER", onClick = onBack)
                Text(
                    if (lang == "EN") "Tip: Staff can create unlimited codes in the Creator Panel."
                    else "Consejo: El Staff puede crear códigos en el Panel Creador.",
                    color = TextSecondary, fontSize = 11.sp
                )
            }
        }
    }
}
