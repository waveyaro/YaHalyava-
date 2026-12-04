package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.AdType
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.components.YaHalyavaLogo
import com.example.ui.theme.CoralPrimary
import com.example.ui.theme.EmeraldSecondary

@Composable
fun AdminDashboardScreen(
    language: PortalLanguage,
    adminEmail: String,
    deals: List<DealEntity>,
    ads: List<AdPlacementEntity>,
    onBackToPortal: () -> Unit,
    onLogout: () -> Unit,
    onSetLanguage: (PortalLanguage) -> Unit,
    onSaveDeal: (DealEntity) -> Unit,
    onDeleteDeal: (Long) -> Unit,
    onSaveAd: (AdPlacementEntity) -> Unit,
    onDeleteAd: (Long) -> Unit,
    onChangePassword: (String, String, (Boolean, String?) -> Unit) -> Unit,
    onUpdateEmail: (String, (Boolean, String?) -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingDeal by remember { mutableStateOf<DealEntity?>(null) }
    var showDealDialog by remember { mutableStateOf(false) }

    var editingAd by remember { mutableStateOf<AdPlacementEntity?>(null) }
    var showAdDialog by remember { mutableStateOf(false) }

    var deletingDeal by remember { mutableStateOf<DealEntity?>(null) }
    var deletingAd by remember { mutableStateOf<AdPlacementEntity?>(null) }

    var newEmailInput by remember(adminEmail) { mutableStateOf(adminEmail) }
    var currentPassInput by remember { mutableStateOf("") }
    var newPassInput by remember { mutableStateOf("") }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToPortal,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_back_to_portal")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                    YaHalyavaLogo(showTagline = false)
                }

                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("admin_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(PortalText.tr(language, "Abmelden", "Выйти"))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChipCard(
                    title = PortalText.tr(language, "Aktionen", "Акции"),
                    value = "${deals.size}",
                    accent = CoralPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    title = PortalText.tr(language, "Werbung", "Реклама"),
                    value = "${ads.size}",
                    accent = EmeraldSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatChipCard(
                    title = PortalText.tr(language, "Aufrufe", "Просмотры"),
                    value = "${deals.sumOf { it.viewsCount }}",
                    accent = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(PortalText.tr(language, "Materialien", "Материалы")) },
                    icon = { Icon(Icons.Rounded.LocalOffer, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_deals")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(PortalText.tr(language, "Werbung", "Реклама")) },
                    icon = { Icon(Icons.Rounded.Campaign, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_ads")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(PortalText.tr(language, "Konto", "Настройки")) },
                    icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                    modifier = Modifier.testTag("admin_tab_settings")
                )
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "add_deal_cta") {
                            Button(
                                onClick = {
                                    editingDeal = null
                                    showDealDialog = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("add_deal_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = PortalText.tr(language, "Neues Material hinzufügen", "Добавить материал / акцию"),
                                    color = Color.White
                                )
                            }
                        }

                        items(deals, key = { it.id }) { deal ->
                            AdminDealRow(
                                deal = deal,
                                language = language,
                                onTogglePublish = { onSaveDeal(deal.copy(isPublished = !deal.isPublished)) },
                                onEdit = {
                                    editingDeal = deal
                                    showDealDialog = true
                                },
                                onDelete = { deletingDeal = deal }
                            )
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "add_ad_cta") {
                            Button(
                                onClick = {
                                    editingAd = null
                                    showAdDialog = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("add_ad_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = PortalText.tr(
                                        language,
                                        "Bild- oder HTML-Werbung hinzufügen",
                                        "Добавить баннер (картинка / HTML-код)"
                                    ),
                                    color = Color.White
                                )
                            }
                        }

                        items(ads, key = { it.id }) { ad ->
                            AdminAdRow(
                                ad = ad,
                                language = language,
                                onToggleActive = { onSaveAd(ad.copy(isActive = !ad.isActive)) },
                                onEdit = {
                                    editingAd = ad
                                    showAdDialog = true
                                },
                                onDelete = { deletingAd = ad }
                            )
                        }
                    }
                }

                2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "lang_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = PortalText.tr(language, "Portal-Sprache", "Язык интерфейса"),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedButton(
                                            onClick = { onSetLanguage(PortalLanguage.DE) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Deutsch (DE)")
                                        }
                                        OutlinedButton(
                                            onClick = { onSetLanguage(PortalLanguage.RU) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Русский (RU)")
                                        }
                                    }
                                }
                            }
                        }

                        item(key = "email_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = PortalText.tr(language, "Admin & Recovery E-Mail", "Email администратора и восстановления"),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    OutlinedTextField(
                                        value = newEmailInput,
                                        onValueChange = { newEmailInput = it },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            onUpdateEmail(newEmailInput) { ok, _ ->
                                                onShowMessage(
                                                    if (ok) {
                                                        PortalText.tr(language, "E-Mail aktualisiert", "Email обновлён")
                                                    } else {
                                                        PortalText.tr(language, "Ungültige E-Mail", "Некорректный Email")
                                                    }
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary)
                                    ) {
                                        Text(
                                            PortalText.tr(language, "E-Mail speichern", "Сохранить Email"),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "password_card") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = PortalText.tr(language, "Passwort ändern", "Сменить пароль администратора"),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    OutlinedTextField(
                                        value = currentPassInput,
                                        onValueChange = { currentPassInput = it },
                                        label = { Text(PortalText.tr(language, "Aktuelles Passwort", "Текущий пароль")) },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = newPassInput,
                                        onValueChange = { newPassInput = it },
                                        label = { Text(PortalText.tr(language, "Neues Passwort (min. 6)", "Новый пароль (мин. 6 симв.)")) },
                                        visualTransformation = PasswordVisualTransformation(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Button(
                                        onClick = {
                                            onChangePassword(currentPassInput, newPassInput) { ok, err ->
                                                if (ok) {
                                                    currentPassInput = ""
                                                    newPassInput = ""
                                                    onShowMessage(
                                                        PortalText.tr(language, "Passwort geändert", "Пароль успешно изменён")
                                                    )
                                                } else {
                                                    val msg = when (err) {
                                                        "PASSWORD_TOO_SHORT" -> PortalText.tr(language, "Mindestens 6 Zeichen", "Минимум 6 символов")
                                                        else -> PortalText.tr(language, "Aktuelles Passwort ist falsch", "Неверный текущий пароль")
                                                    }
                                                    onShowMessage(msg)
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
                                    ) {
                                        Text(
                                            PortalText.tr(language, "Passwort aktualisieren", "Обновить пароль"),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDealDialog) {
        AdminDealEditorDialog(
            initialDeal = editingDeal,
            language = language,
            onDismiss = { showDealDialog = false },
            onSave = { deal ->
                onSaveDeal(deal)
                showDealDialog = false
                onShowMessage(PortalText.tr(language, "Material gespeichert", "Материал сохранён"))
            }
        )
    }

    if (showAdDialog) {
        AdminAdEditorDialog(
            initialAd = editingAd,
            language = language,
            onDismiss = { showAdDialog = false },
            onSave = { ad ->
                onSaveAd(ad)
                showAdDialog = false
                onShowMessage(PortalText.tr(language, "Werbung gespeichert", "Реклама сохранена"))
            }
        )
    }

    if (deletingDeal != null) {
        AlertDialog(
            onDismissRequest = { deletingDeal = null },
            title = { Text(PortalText.tr(language, "Material löschen?", "Удалить материал?")) },
            text = { Text(deletingDeal!!.title) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteDeal(deletingDeal!!.id)
                        deletingDeal = null
                    }
                ) {
                    Text(PortalText.tr(language, "Löschen", "Удалить"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingDeal = null }) {
                    Text(PortalText.tr(language, "Abbrechen", "Отмена"))
                }
            }
        )
    }

    if (deletingAd != null) {
        AlertDialog(
            onDismissRequest = { deletingAd = null },
            title = { Text(PortalText.tr(language, "Werbung löschen?", "Удалить рекламу?")) },
            text = { Text(deletingAd!!.title) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteAd(deletingAd!!.id)
                        deletingAd = null
                    }
                ) {
                    Text(PortalText.tr(language, "Löschen", "Удалить"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingAd = null }) {
                    Text(PortalText.tr(language, "Abbrechen", "Отмена"))
                }
            }
        )
    }
}

@Composable
private fun StatChipCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
    }
}

@Composable
private fun AdminDealRow(
    deal: DealEntity,
    language: PortalLanguage,
    onTogglePublish: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val category = DealCategory.fromName(deal.category)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${category.label(language)} • ${deal.brandName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = deal.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${deal.viewsCount} ${PortalText.tr(language, "Aufrufe", "просм.")} • " +
                        if (deal.isPublished) PortalText.tr(language, "Live", "Опубликовано")
                        else PortalText.tr(language, "Entwurf", "Черновик"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = deal.isPublished, onCheckedChange = { onTogglePublish() })
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.cd_edit_item))
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.cd_delete_item),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminAdRow(
    ad: AdPlacementEntity,
    language: PortalLanguage,
    onToggleActive: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val type = AdType.fromName(ad.adType)
    val slot = AdPlacementSlot.fromName(ad.slot)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = type.label(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = CoralPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = ad.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${slot.label(language)} • ${ad.clicksCount} ${PortalText.tr(language, "Klicks", "кликов")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = ad.isActive, onCheckedChange = { onToggleActive() })
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.cd_edit_item))
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.cd_delete_item),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
