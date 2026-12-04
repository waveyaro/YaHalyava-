package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.DealEntity
import com.example.data.model.PortalLanguage
import com.example.ui.PortalText
import com.example.ui.components.DealFeedCard
import com.example.ui.theme.CoralPrimary

@Composable
fun SavedDealsScreen(
    language: PortalLanguage,
    bookmarkedDeals: List<DealEntity>,
    onDealClick: (DealEntity) -> Unit,
    onBookmarkClick: (DealEntity) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "saved_header") {
                Text(
                    text = PortalText.tr(language, "Gespeicherte Aktionen", "Избранные акции"),
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            if (bookmarkedDeals.isEmpty()) {
                item(key = "saved_empty") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkBorder,
                                contentDescription = null,
                                tint = CoralPrimary,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    "Noch keine Favoriten gespeichert",
                                    "Пока нет сохранённых акций"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = PortalText.tr(
                                    language,
                                    "Tippe auf das Lesezeichen-Symbol, um spannende Gratisproben oder Gewinnspiele zu merken.",
                                    "Нажмите на значок закладки на любой карточке, чтобы сохранить её здесь."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(bookmarkedDeals, key = { it.id }) { deal ->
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
                }
            }
        }
    }
}
