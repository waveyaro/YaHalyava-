package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AdPlacementEntity
import com.example.data.model.AdPlacementSlot
import com.example.data.model.DealCategory
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.components.AdPlacementBlock
import com.example.ui.components.DealFeedCard
import com.example.ui.components.HeroSpotlightCard
import com.example.ui.components.YaHalyavaLogo
import com.example.ui.theme.CoralPrimary

@Composable
fun PortalHomeScreen(
    language: PortalLanguage,
    selectedCategory: DealCategory,
    searchQuery: String,
    deals: List<DealEntity>,
    featuredDeals: List<DealEntity>,
    activeAds: List<AdPlacementEntity>,
    onToggleLanguage: () -> Unit,
    onCategorySelected: (DealCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDealClick: (DealEntity) -> Unit,
    onBookmarkClick: (DealEntity) -> Unit,
    onAdClick: (AdPlacementEntity) -> Unit,
    onOpenAdmin: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    val headerAds = activeAds.filter { it.slot == AdPlacementSlot.HEADER_BANNER.name }
    val feedAds = activeAds.filter { it.slot == AdPlacementSlot.FEED_INLINE.name }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header") {
                PortalTopBar(
                    language = language,
                    onToggleLanguage = onToggleLanguage,
                    onOpenAdmin = onOpenAdmin,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            item(key = "search_bar") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            PortalText.tr(
                                language,
                                "Aktionen, Gratisproben, Gutscheine suchen...",
                                "Поиск акций, пробников, промокодов..."
                            )
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = CoralPrimary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("search_deals_input")
                )
            }

            item(key = "categories") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(DealCategory.entries) { category ->
                        val selected = category == selectedCategory
                        FilterChip(
                            selected = selected,
                            onClick = { onCategorySelected(category) },
                            label = {
                                Text(
                                    text = category.label(language),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralPrimary,
                                selectedLabelColor = androidx.compose.ui.graphics.Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("category_chip_${category.name}")
                        )
                    }
                }
            }

            if (headerAds.isNotEmpty()) {
                items(headerAds, key = { "header_ad_${it.id}" }) { ad ->
                    AdPlacementBlock(
                        ad = ad,
                        language = language,
                        onAdClicked = onAdClick,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            if (searchQuery.isBlank() && selectedCategory == DealCategory.ALL && featuredDeals.isNotEmpty()) {
                item(key = "featured_section_title") {
                    Text(
                        text = PortalText.tr(language, "Top-Empfehlungen", "Главные акции"),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                item(key = "featured_carousel") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(featuredDeals, key = { "hero_${it.id}" }) { deal ->
                            HeroSpotlightCard(
                                deal = deal,
                                language = language,
                                onClick = { onDealClick(deal) },
                                modifier = Modifier.width(310.dp)
                            )
                        }
                    }
                }
            }

            item(key = "feed_title") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategory == DealCategory.ALL) {
                            PortalText.tr(language, "Aktuelle Aktionen & Gratis-Deals", "Свежие акции и халява")
                        } else {
                            selectedCategory.label(language)
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "${deals.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = CoralPrimary
                    )
                }
            }

            if (deals.isEmpty()) {
                item(key = "empty_deals") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    "Keine passenden Aktionen gefunden",
                                    "Подходящих акций пока нет"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    "Suchbegriff ändern oder neue Materialien im Admin-Bereich hinzufügen.",
                                    "Измените фильтр или добавьте новые материалы через админ-панель."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(deals, key = { _, item -> "deal_${item.id}" }) { index, deal ->
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DealFeedCard(
                            deal = deal,
                            language = language,
                            onCardClick = { onDealClick(deal) },
                            onBookmarkClick = { onBookmarkClick(deal) },
                            onCopyPromoCode = { code ->
                                clipboard.setText(AnnotatedString(code))
                                onShowMessage(
                                    PortalText.tr(
                                        language,
                                        "Code kopiert: $code",
                                        "Промокод скопирован: $code"
                                    )
                                )
                            }
                        )

                        if (feedAds.isNotEmpty() && (index + 1) % 2 == 0) {
                            val ad = feedAds[((index + 1) / 2 - 1) % feedAds.size]
                            AdPlacementBlock(
                                ad = ad,
                                language = language,
                                onAdClicked = onAdClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PortalTopBar(
    language: PortalLanguage,
    onToggleLanguage: () -> Unit,
    onOpenAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        YaHalyavaLogo()

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onToggleLanguage)
                    .testTag("language_toggle_button")
            ) {
                Text(
                    text = language.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.3f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenAdmin)
                    .testTag("open_admin_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = stringResource(R.string.cd_admin_panel),
                        tint = CoralPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Admin",
                        style = MaterialTheme.typography.labelLarge,
                        color = CoralPrimary
                    )
                }
            }
        }
    }
}
