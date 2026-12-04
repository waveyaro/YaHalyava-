package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.RecoveryUiState
import com.example.ui.components.YaHalyavaLogo
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminAuthScreen(
    language: PortalLanguage,
    registeredEmail: String,
    authErrorKey: String?,
    recoveryState: RecoveryUiState,
    onLogin: (String, String) -> Unit,
    onClearAuthError: () -> Unit,
    onStartRecovery: (String) -> Unit,
    onConfirmRecovery: (String, String, String) -> Unit,
    onResetRecovery: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isRecoveryMode by rememberSaveable { mutableStateOf(false) }

    var emailInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    var recoveryEmailInput by rememberSaveable { mutableStateOf("") }
    var recoveryCodeInput by rememberSaveable { mutableStateOf("") }
    var newPasswordInput by rememberSaveable { mutableStateOf("") }
    var showLocalCodeHelper by rememberSaveable { mutableStateOf(false) }
    var mailLaunchStatus by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("admin_auth_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
                YaHalyavaLogo(showTagline = false)
                Spacer(modifier = Modifier.width(48.dp))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isRecoveryMode) Icons.Rounded.MarkEmailRead else Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = CoralPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isRecoveryMode) {
                                    PortalText.tr(language, "Passwort per E-Mail zurücksetzen", "Восстановление пароля по Email")
                                } else {
                                    PortalText.tr(language, "Admin-Bereich Anmeldung", "Вход в Админ-панель")
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = if (isRecoveryMode) {
                                    PortalText.tr(
                                        language,
                                        "Wiederherstellungscode an Admin-E-Mail senden",
                                        "Отправка кода восстановления на почту администратора"
                                    )
                                } else {
                                    PortalText.tr(
                                        language,
                                        "Materialien, Deals & deutsche/HTML-Werbung verwalten",
                                        "Управление акциями, материалами и рекламой"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!isRecoveryMode) {
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = {
                                emailInput = it
                                onClearAuthError()
                            },
                            label = { Text(PortalText.tr(language, "Admin E-Mail", "Email администратора")) },
                            placeholder = { Text(registeredEmail) },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_email_input")
                        )

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = {
                                passwordInput = it
                                onClearAuthError()
                            },
                            label = { Text(PortalText.tr(language, "Passwort", "Пароль")) },
                            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(
                                    onClick = { passwordVisible = !passwordVisible },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = null
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_password_input")
                        )

                        if (authErrorKey != null) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    "Ungültige E-Mail oder falsches Passwort.",
                                    "Неверный email или пароль."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = { onLogin(emailInput, passwordInput) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("admin_login_button")
                        ) {
                            Text(
                                text = PortalText.tr(language, "Anmelden", "Войти в админку"),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    recoveryEmailInput = emailInput.ifBlank { registeredEmail }
                                    mailLaunchStatus = null
                                    showLocalCodeHelper = false
                                    onResetRecovery()
                                    isRecoveryMode = true
                                },
                                modifier = Modifier.testTag("forgot_password_button")
                            ) {
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        "Passwort vergessen?",
                                        "Забыли пароль? Восстановить по Email"
                                    ),
                                    color = CoralPrimary
                                )
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = recoveryEmailInput,
                            onValueChange = { recoveryEmailInput = it },
                            label = { Text(PortalText.tr(language, "Registrierte E-Mail", "Email администратора")) },
                            placeholder = { Text(registeredEmail) },
                            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("recovery_email_input")
                        )

                        Button(
                            onClick = {
                                mailLaunchStatus = null
                                onStartRecovery(recoveryEmailInput)
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("send_recovery_code_button")
                        ) {
                            Text(
                                text = PortalText.tr(
                                    language,
                                    "Code generieren & per E-Mail senden",
                                    "Отправить код на почту"
                                ),
                                color = Color.White
                            )
                        }

                        if (recoveryState is RecoveryUiState.Error) {
                            val errText = when (recoveryState.messageKey) {
                                "EMAIL_MISMATCH" -> PortalText.tr(
                                    language,
                                    "Diese E-Mail stimmt nicht mit dem Admin-Konto überein.",
                                    "Указанный email не совпадает с почтой администратора."
                                )
                                "INVALID_CODE" -> PortalText.tr(
                                    language,
                                    "Der Wiederherstellungscode ist falsch.",
                                    "Неверный код восстановления."
                                )
                                "CODE_EXPIRED" -> PortalText.tr(
                                    language,
                                    "Der Code ist abgelaufen. Bitte neu anfordern.",
                                    "Срок кода истёк. Запросите новый код."
                                )
                                "PASSWORD_TOO_SHORT" -> PortalText.tr(
                                    language,
                                    "Neues Passwort muss mindestens 6 Zeichen lang sein.",
                                    "Новый пароль должен содержать минимум 6 символов."
                                )
                                else -> PortalText.tr(language, "Fehler beim Zurücksetzen.", "Ошибка восстановления.")
                            }
                            Text(
                                text = errText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        AnimatedVisibility(visible = recoveryState is RecoveryUiState.CodeGenerated) {
                            val generated = recoveryState as? RecoveryUiState.CodeGenerated
                            if (generated != null) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = PortalText.tr(
                                                    language,
                                                    "Code für ${generated.email} erstellt (15 Min. gültig).",
                                                    "Код создан для ${generated.email} (действует 15 мин.)."
                                                ),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )

                                            OutlinedButton(
                                                onClick = {
                                                    val launched = launchRecoveryEmailIntent(
                                                        context = context,
                                                        toEmail = generated.email,
                                                        code = generated.generatedCode,
                                                        language = language
                                                    )
                                                    mailLaunchStatus = if (launched) {
                                                        PortalText.tr(
                                                            language,
                                                            "E-Mail-App wurde geöffnet.",
                                                            "Почтовый клиент открыт."
                                                        )
                                                    } else {
                                                        showLocalCodeHelper = true
                                                        PortalText.tr(
                                                            language,
                                                            "Keine E-Mail-App auf diesem Gerät gefunden. Code wird unten angezeigt.",
                                                            "На устройстве не найден почтовый клиент. Код показан ниже."
                                                        )
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    PortalText.tr(
                                                        language,
                                                        "E-Mail-App öffnen (mailto)",
                                                        "Открыть почту для отправки"
                                                    )
                                                )
                                            }

                                            if (mailLaunchStatus != null) {
                                                Text(
                                                    text = mailLaunchStatus!!,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                            }

                                            TextButton(
                                                onClick = { showLocalCodeHelper = !showLocalCodeHelper }
                                            ) {
                                                Text(
                                                    text = if (showLocalCodeHelper) {
                                                        PortalText.tr(language, "Code ausblenden", "Скрыть код")
                                                    } else {
                                                        PortalText.tr(
                                                            language,
                                                            "Code direkt anzeigen (falls kein Mail-Client)",
                                                            "Показать код на экране (если почта не настроена)"
                                                        )
                                                    }
                                                )
                                            }

                                            if (showLocalCodeHelper) {
                                                Text(
                                                    text = "Code: ${generated.generatedCode}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = CoralPrimary
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = recoveryCodeInput,
                                        onValueChange = { recoveryCodeInput = it },
                                        label = { Text(PortalText.tr(language, "6-stelliger Code", "6-значный код")) },
                                        leadingIcon = { Icon(Icons.Rounded.Key, contentDescription = null) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("recovery_code_input")
                                    )

                                    OutlinedTextField(
                                        value = newPasswordInput,
                                        onValueChange = { newPasswordInput = it },
                                        label = { Text(PortalText.tr(language, "Neues Passwort (min. 6 Zeichen)", "Новый пароль (мин. 6 символов)")) },
                                        leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("recovery_new_password_input")
                                    )

                                    Button(
                                        onClick = {
                                            onConfirmRecovery(
                                                generated.email,
                                                recoveryCodeInput,
                                                newPasswordInput
                                            )
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("confirm_recovery_button")
                                    ) {
                                        Text(
                                            text = PortalText.tr(
                                                language,
                                                "Passwort speichern & anmelden",
                                                "Сохранить новый пароль и войти"
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        TextButton(
                            onClick = {
                                isRecoveryMode = false
                                onResetRecovery()
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                PortalText.tr(
                                    language,
                                    "Zurück zur Anmeldung",
                                    "Назад ко входу"
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun launchRecoveryEmailIntent(
    context: Context,
    toEmail: String,
    code: String,
    language: PortalLanguage
): Boolean {
    val subject = PortalText.tr(
        language,
        "YaHalyava Admin — Wiederherstellungscode",
        "YaHalyava Admin — Код восстановления пароля"
    )
    val body = PortalText.tr(
        language,
        "Dein Wiederherstellungscode für das YaHalyava Admin-Panel lautet: $code (15 Minuten gültig).",
        "Ваш код восстановления доступа к админ-панели YaHalyava: $code (действует 15 минут)."
    )
    val uri = Uri.parse(
        "mailto:${Uri.encode(toEmail)}?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
    )
    val intent = Intent(Intent.ACTION_SENDTO, uri)
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
