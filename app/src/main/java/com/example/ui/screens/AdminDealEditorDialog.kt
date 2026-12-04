package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.DealBadge
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.components.DealMediaImage
import com.example.ui.theme.CoralPrimary

@Composable
fun AdminDealEditorDialog(
    initialDeal: DealEntity?,
    language: PortalLanguage,
    onDismiss: () -> Unit,
    onSave: (DealEntity) -> Unit
) {
    val context = LocalContext.current

    var title by remember { mutableStateOf(initialDeal?.title.orEmpty()) }
    var brandName by remember { mutableStateOf(initialDeal?.brandName.orEmpty()) }
    var summary by remember { mutableStateOf(initialDeal?.summary.orEmpty()) }
    var description by remember { mutableStateOf(initialDeal?.description.orEmpty()) }
    var category by remember {
        mutableStateOf(
            DealCategory.fromName(initialDeal?.category ?: DealCategory.GRATISPROBEN.name)
                .let { if (it == DealCategory.ALL) DealCategory.GRATISPROBEN else it }
        )
    }
    var badge by remember {
        mutableStateOf(DealBadge.fromName(initialDeal?.badge ?: DealBadge.GRATIS.name))
    }
    var promoCode by remember { mutableStateOf(initialDeal?.promoCode.orEmpty()) }
    var targetUrl by remember { mutableStateOf(initialDeal?.targetUrl.orEmpty()) }
    var expiresAtLabel by remember { mutableStateOf(initialDeal?.expiresAtLabel.orEmpty()) }
    var imageUri by remember { mutableStateOf(initialDeal?.imageUri ?: "drawable:img_deal_samples") }
    var isFeatured by remember { mutableStateOf(initialDeal?.isFeatured ?: false) }
    var isPublished by remember { mutableStateOf(initialDeal?.isPublished ?: true) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            imageUri = uri.toString()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialDeal == null) {
                            PortalText.tr(language, "Neues Material hinzufügen", "Добавить материал / акцию")
                        } else {
                            PortalText.tr(language, "Material bearbeiten", "Редактировать материал")
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_back))
                    }
                }

                DealMediaImage(
                    imageUri = imageUri,
                    contentDescription = stringResource(R.string.cd_deal_image),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(14.dp)),
                    contentScale = ContentScale.Crop
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(PortalText.tr(language, "Bild wählen", "Из галереи"))
                    }
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "drawable:img_deal_samples" to PortalText.tr(language, "Proben", "Пробники"),
                        "drawable:img_deal_prizes" to PortalText.tr(language, "Gewinne", "Призы"),
                        "drawable:img_hero_promo" to PortalText.tr(language, "Promo", "Промо"),
                        "drawable:img_ad_banner_de" to PortalText.tr(language, "Spar-Banner", "Баннер")
                    ).forEach { (presetUri, label) ->
                        FilterChip(
                            selected = imageUri == presetUri,
                            onClick = { imageUri = presetUri },
                            label = { Text(label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = imageUri,
                    onValueChange = { imageUri = it },
                    label = { Text(PortalText.tr(language, "Bild-URL oder Preset", "URL картинки или пресет")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        validationError = null
                    },
                    label = { Text(PortalText.tr(language, "Titel *", "Заголовок *")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_deal_title")
                )

                OutlinedTextField(
                    value = brandName,
                    onValueChange = { brandName = it },
                    label = { Text(PortalText.tr(language, "Marke / Anbieter", "Бренд / Магазин")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = PortalText.tr(language, "Kategorie", "Категория"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DealCategory.editableCategories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label(language)) }
                        )
                    }
                }

                Text(
                    text = PortalText.tr(language, "Badge", "Бейдж"),
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DealBadge.entries.forEach { b ->
                        FilterChip(
                            selected = badge == b,
                            onClick = { badge = b },
                            label = {
                                Text(
                                    if (b == DealBadge.NONE) PortalText.tr(language, "Ohne", "Без") else b.label(language)
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text(PortalText.tr(language, "Kurzbeschreibung *", "Краткое описание *")) },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_deal_summary")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(PortalText.tr(language, "Vollständiger Text & Schritte", "Полный текст и условия участия")) },
                    minLines = 4,
                    maxLines = 7,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it },
                        label = { Text(PortalText.tr(language, "Gutscheincode", "Промокод")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = expiresAtLabel,
                        onValueChange = { expiresAtLabel = it },
                        label = { Text(PortalText.tr(language, "Gültig bis", "Срок действия")) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = targetUrl,
                    onValueChange = { targetUrl = it },
                    label = { Text(PortalText.tr(language, "Aktions-Link (https://...)", "Ссылка на акцию (https://...)")) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(PortalText.tr(language, "Veröffentlicht", "Опубликовано"))
                            Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(PortalText.tr(language, "Als Top-Deal hervorheben", "Закрепить в главных акциях"))
                            Switch(checked = isFeatured, onCheckedChange = { isFeatured = it })
                        }
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        if (title.isBlank() || summary.isBlank()) {
                            validationError = PortalText.tr(
                                language,
                                "Bitte Titel und Kurzbeschreibung ausfüllen.",
                                "Заполните заголовок и краткое описание."
                            )
                            return@Button
                        }
                        onSave(
                            DealEntity(
                                id = initialDeal?.id ?: 0L,
                                title = title.trim(),
                                summary = summary.trim(),
                                description = description.trim().ifBlank { summary.trim() },
                                category = category.name,
                                badge = badge.name,
                                brandName = brandName.trim().ifBlank { "YaHalyava" },
                                promoCode = promoCode.trim(),
                                targetUrl = targetUrl.trim(),
                                imageUri = imageUri.trim(),
                                expiresAtLabel = expiresAtLabel.trim(),
                                isFeatured = isFeatured,
                                isPublished = isPublished,
                                isBookmarked = initialDeal?.isBookmarked ?: false,
                                viewsCount = initialDeal?.viewsCount ?: 0,
                                createdAt = initialDeal?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_deal_button")
                ) {
                    Text(
                        text = PortalText.tr(language, "Material speichern", "Сохранить материал"),
                        color = Color.White
                    )
                }
            }
        }
    }
}
