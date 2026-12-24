package com.example.ui.satu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.BusinessProfile
import com.example.data.FeatureFlags
import com.example.data.SatuStrings
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.DocumentExporter

private val TEMPLATE_KEYS = listOf(
    "menu" to "tpl_menu",
    "catalogue" to "tpl_catalogue",
    "promo" to "tpl_promo",
    "pricelist" to "tpl_pricelist",
    "festive" to "tpl_festive",
    "launch" to "tpl_launch",
    "ig" to "tpl_ig",
    "wa" to "tpl_wa",
    "fb" to "tpl_fb",
    "announce" to "tpl_announce",
    "thanks" to "tpl_thanks"
)

private val REKA_PALETTES = listOf(
    Triple("Emerald", EmeraldDeep, GoldAccent),
    Triple("Midnight", Color(0xFF102A43), Color(0xFFD9B25F)),
    Triple("Terracotta", Color(0xFF7B2B1B), Color(0xFFEAC273)),
    Triple("Forest", Color(0xFF1B4332), Color(0xFFD8F3DC))
)

@Composable
fun SatuDesignScreen(
    language: AppLanguage,
    profile: BusinessProfile,
    flags: FeatureFlags,
    onSetBanner: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var selectedId by remember { mutableStateOf("menu") }
    var paletteIdx by remember { mutableIntStateOf(0) }
    val selectedKey = TEMPLATE_KEYS.firstOrNull { it.first == selectedId }?.second ?: "tpl_menu"
    var title by remember(language, selectedId) { mutableStateOf(SatuStrings.get(selectedKey, language)) }
    var subtitle by remember(language, selectedId) { mutableStateOf(SatuStrings.get("tagline", language)) }
    var price by remember { mutableStateOf("RM 15.00") }

    val (_, bgCol, accentCol) = REKA_PALETTES[paletteIdx]

    LazyColumn(
        modifier = modifier.fillMaxSize().background(cs.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(
                title = SatuStrings.get("nav_design", language),
                subtitle = SatuStrings.get("reka_subtitle", language)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TEMPLATE_KEYS) { (id, key) ->
                    FilterChip(
                        selected = selectedId == id,
                        onClick = { selectedId = id },
                        label = { SatuText(SatuStrings.get(key, language)) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("reka_tpl_$id")
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = bgCol,
                border = BorderStroke(2.dp, accentCol),
                modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.SpaceBetween) {
                    SatuText(profile.business.ifBlank { "SATU" }, style = MaterialTheme.typography.labelLarge.copy(color = accentCol))
                    Spacer(modifier = Modifier.height(14.dp))
                    SatuText(title, style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
                    SatuText(subtitle, style = MaterialTheme.typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.9f)))
                    if (price.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = accentCol) {
                            SatuText(
                                price,
                                style = MaterialTheme.typography.titleLarge.copy(color = bgCol, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        SatuText(
                            if (profile.phone.isNotBlank()) "${SatuStrings.get("action_whatsapp", language)}: ${profile.phone}" else SatuStrings.get("action_whatsapp", language),
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.85f))
                        )
                        Text("SATU", style = MaterialTheme.typography.labelSmall.copy(color = accentCol))
                    }
                }
            }
        }

        item {
            SatuCard {
                SatuText(SatuStrings.get("reka_palette", language), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    REKA_PALETTES.forEachIndexed { idx, (name, bg, acc) ->
                        Surface(
                            shape = CircleShape,
                            color = bg,
                            border = BorderStroke(if (idx == paletteIdx) 3.dp else 1.dp, if (idx == paletteIdx) acc else cs.outline),
                            modifier = Modifier.size(48.dp).clip(CircleShape).clickable { paletteIdx = idx }.testTag("reka_palette_$name")
                        ) {}
                    }
                }
                SatuField(SatuStrings.get("reka_title", language), title, { title = it })
                SatuField(SatuStrings.get("reka_sub", language), subtitle, { subtitle = it })
                SatuField(SatuStrings.get("reka_price", language), price, { price = it })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SatuPrimaryButton(
                        text = "PNG 1080px",
                        icon = Icons.Default.Image,
                        onClick = {
                            val file = DocumentExporter.exportPromoCardImage(
                                context, title, subtitle, price, profile.business, profile.phone,
                                language, bgCol.toArgb(), accentCol.toArgb(), Color.White.toArgb(), asJpeg = false
                            )
                            DocumentExporter.shareFile(context, file, "image/png")
                            onSetBanner(SatuStrings.get("reka_png_saved", language))
                        },
                        modifier = Modifier.weight(1f).testTag("reka_export_png")
                    )
                    SatuSecondaryButton(
                        text = "JPEG",
                        icon = Icons.Default.Share,
                        onClick = {
                            val file = DocumentExporter.exportPromoCardImage(
                                context, title, subtitle, price, profile.business, profile.phone,
                                language, bgCol.toArgb(), accentCol.toArgb(), Color.White.toArgb(), asJpeg = true
                            )
                            DocumentExporter.shareFile(context, file, "image/jpeg")
                            onSetBanner(SatuStrings.get("reka_jpg_saved", language))
                        },
                        modifier = Modifier.weight(1f).testTag("reka_export_jpg")
                    )
                }
                SatuSecondaryButton(
                    text = SatuStrings.get("reka_share_copy", language),
                    icon = androidx.compose.material.icons.Icons.AutoMirrored.Filled.Chat,
                    onClick = { DocumentExporter.shareViaWhatsApp(context, "$title\n$subtitle\n$price\n${profile.business} ${profile.phone}".trim()) },
                    modifier = Modifier.testTag("reka_share_wa")
                )
            }
        }

        if (!flags.awsImageGenEnabled) {
            item {
                SatuCard(containerColor = cs.surfaceVariant) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = cs.onSurfaceVariant)
                        SatuText(SatuStrings.get("reka_cloud_disabled", language), style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
