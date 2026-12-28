package com.example.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.ui.theme.SharkDisplayFont
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.security.MessageDigest

const val CREATOR_EMAIL = "hardstylemusic399@gmail.com"
val CREATOR_EMAILS: Set<String> = setOf(
    "hardstylemusic399@gmail.com",
    "sunhnheawyu@gmail.com"
)

@Volatile
private var activeAutoSignInJob: Job? = null

fun isCreatorEmailAddress(email: String?): Boolean =
    email != null && email.trim().lowercase() in CREATOR_EMAILS

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun resolveWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return try {
        context.getString(resId).takeIf { it.isNotBlank() }
    } catch (_: Exception) {
        null
    }
}

fun getAppSha1Fingerprint(context: Context): String? = runCatching {
    val pm = context.packageManager
    val sigBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        info.signingInfo?.apkContentsSigners?.firstOrNull()?.toByteArray()
    } else {
        @Suppress("DEPRECATION")
        val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
        @Suppress("DEPRECATION")
        info.signatures?.firstOrNull()?.toByteArray()
    } ?: return@runCatching null
    val digest = MessageDigest.getInstance("SHA-1").digest(sigBytes)
    digest.joinToString(":") { "%02X".format(it) }
}.getOrNull()

private fun classifyGoogleAuthError(
    context: Context,
    rawDetail: String,
    isCancellation: Boolean = false,
    isNoCredential: Boolean = false
): String {
    val raw = rawDetail.trim()
    val lower = raw.lowercase()
    val isSignatureMismatch = lower.contains("28444") ||
        lower.contains("developer console") ||
        lower.contains("not set up") ||
        lower.contains("misconfig") ||
        lower.contains("developer_error") ||
        Regex("""\b10:\s*\[?28444""").containsMatchIn(lower)
    val isReauthError = lower.contains("16:") ||
        lower.contains("reauth") ||
        lower.contains("cannot find a matching") ||
        lower.contains("disabled")
    val isNetworkError = lower.contains("network") ||
        lower.contains("timeout") ||
        lower.contains("unable to resolve host") ||
        lower.contains("7:")
    val isExplicitUserCancel = isCancellation && (
        lower.contains("cancelled by the user") ||
            lower.contains("canceled by the user") ||
            lower.contains("user cancel") ||
            lower.contains("user dismissed")
        )
    val shaHint = getAppSha1Fingerprint(context)?.let { "\nSHA-1 APK: $it" }.orEmpty()

    return when {
        isSignatureMismatch ->
            "Firma del APK no autorizada en Firebase/Google (error 28444). Instala el APK compilado con el keystore oficial o registra esta huella SHA-1 en Firebase Console.$shaHint"
        isNetworkError ->
            "Sin conexión con Google. Revisa tu internet y vuelve a intentarlo."
        isReauthError ->
            "Google no pudo autorizar esta cuenta ($raw). Prueba con el selector alternativo de abajo.$shaHint"
        isExplicitUserCancel ->
            "Selector cerrado antes de elegir cuenta. Vuelve a pulsar Entrar con Google."
        isNoCredential ->
            if (raw.isNotBlank()) "No se encontró cuenta Google disponible ($raw).$shaHint"
            else "No se encontró una cuenta Google en el dispositivo. Revisa Ajustes → Google.$shaHint"
        isCancellation ->
            if (raw.isNotBlank()) "Google cerró el selector ($raw). Prueba de nuevo o usa el selector alternativo.$shaHint"
            else "Google cerró o canceló el selector. Prueba con el selector alternativo.$shaHint"
        else ->
            "Error Google: ${raw.ifBlank { "desconocido" }}$shaHint"
    }
}

private fun formatFirebaseAuthError(e: FirebaseAuthException): String = when (e.errorCode) {
    "ERROR_NETWORK_REQUEST_FAILED" -> "Sin conexión con Firebase. Revisa tu internet y reintenta."
    "ERROR_USER_DISABLED" -> "Esta cuenta de Google fue deshabilitada."
    "ERROR_OPERATION_NOT_ALLOWED" -> "El acceso con Google está desactivado en Firebase Console."
    "ERROR_INVALID_CREDENTIAL", "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ->
        "La credencial de Google no es válida o ya existe con otro método."
    else -> "Error de autenticación (${e.errorCode}): ${e.localizedMessage ?: "reintenta"}"
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    activeAutoSignInJob?.cancel()
    activeAutoSignInJob = scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {},
    useAccountPickerFallback: Boolean = false
) {
    activeAutoSignInJob?.cancel()
    activeAutoSignInJob = null

    val activity = context.findActivity() ?: run {
        onAuthError("No se pudo iniciar Google Sign-In sin una Activity.")
        return
    }
    val clientId = resolveWebClientId(context) ?: run {
        onAuthError("Falta configuración de Google Sign-In (google-services.json).")
        return
    }
    val request = if (useAccountPickerFallback) {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(false)
            .build()
        GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    } else {
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
    }
    val activeManager = CredentialManager.create(activity)
    scope.launch {
        try {
            if (useAccountPickerFallback) {
                runCatching {
                    activeManager.clearCredentialState(ClearCredentialStateRequest())
                }
            }
            val cred = activeManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                withTimeout(15_000L) {
                    Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                }
                onAuthSuccess()
            } else {
                onAuthError("Tipo de credencial inesperado.")
            }
        } catch (e: GetCredentialCancellationException) {
            val raw = (e.errorMessage?.toString() ?: e.message.orEmpty()).trim()
            Log.w("Auth", "Google Sign-In cancelled/dismissed (fallback=$useAccountPickerFallback, type=${e.type}): $raw", e)
            onAuthCancelled()
            onAuthError(classifyGoogleAuthError(context, raw, isCancellation = true))
        } catch (e: NoCredentialException) {
            val raw = (e.errorMessage?.toString() ?: e.message.orEmpty()).trim()
            Log.w("Auth", "Google Sign-In no credential (fallback=$useAccountPickerFallback): $raw", e)
            onAuthError(classifyGoogleAuthError(context, raw, isNoCredential = true))
        } catch (e: GetCredentialException) {
            val raw = (e.errorMessage?.toString() ?: e.message.orEmpty()).trim().ifBlank { e.type }
            Log.e("Auth", "Google Sign-In credential error (type=${e.type}): $raw", e)
            onAuthError(classifyGoogleAuthError(context, raw))
        } catch (e: FirebaseAuthException) {
            Log.e("Auth", "Firebase Auth error (${e.errorCode})", e)
            onAuthError(formatFirebaseAuthError(e))
        } catch (e: FirebaseNetworkException) {
            Log.e("Auth", "Firebase network error", e)
            onAuthError("Sin conexión con Firebase. Revisa tu internet y reintenta.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(classifyGoogleAuthError(context, e.localizedMessage ?: e.javaClass.simpleName))
        }
    }
}

fun signOutFromGoogle(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onComplete: () -> Unit = {}
) {
    activeAutoSignInJob?.cancel()
    activeAutoSignInJob = null
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onComplete()
            }
        }
    }
}

@Composable
fun GoogleSignInButton(
    text: String,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(activity, context) { CredentialManager.create(activity ?: context) }
    var isLoading by remember { mutableStateOf(false) }

    Button(
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false },
                useAccountPickerFallback = false
            )
        },
        enabled = !isLoading,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF041A33),
            disabledContainerColor = Color(0xFFE0F2FE),
            disabledContentColor = Color(0xFF041A33)
        ),
        border = BorderStroke(2.2.dp, Color(0xFF29D4FF)),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp, pressedElevation = 2.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(14.dp), ambientColor = Color(0xFF29D4FF), spotColor = Color(0xFF29D4FF))
            .testTag("btn_google_sign_in")
    ) {
        if (isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color(0xFF041A33),
                    strokeWidth = 2.5.dp
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "CONECTANDO...",
                    color = Color(0xFF041A33),
                    fontFamily = SharkDisplayFont,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1A73E8))
                ) {
                    Text(
                        text = "G",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = text,
                    color = Color(0xFF041A33),
                    fontFamily = SharkDisplayFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun GoogleFallbackSignInButton(
    text: String,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(activity, context) { CredentialManager.create(activity ?: context) }
    var isLoading by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = {
            isLoading = true
            onGoogleSignInClicked(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    onAuthError(msg)
                },
                scope = scope,
                onAuthCancelled = { isLoading = false },
                useAccountPickerFallback = true
            )
        },
        enabled = !isLoading,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color(0xCC062848),
            contentColor = Color(0xFFE0F7FF)
        ),
        border = BorderStroke(1.4.dp, Color(0xFF29D4FF)),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.testTag("btn_google_fallback_sign_in")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = Color(0xFF29D4FF),
                strokeWidth = 2.dp
            )
            Spacer(Modifier.width(8.dp))
            Text("ABRIENDO...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        } else {
            Text(
                text = text,
                fontFamily = SharkDisplayFont,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
