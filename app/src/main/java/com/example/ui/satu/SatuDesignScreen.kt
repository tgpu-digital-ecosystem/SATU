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
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.DocumentExporter

private data class RekaTemplate(
    val id: String,
    val label: String,
    val defaultTitle: String,
    val defaultSubtitle: String,
    val defaultPrice: String
)

private val REKA_TEMPLATES = listOf(
    RekaTemplate("menu", "Food Menu", "Menu Harian", "Segar dari dapur kami", "RM12.00"),
    RekaTemplate("catalogue", "Product Catalogue", "Katalog Produk", "Pilihan terbaik minggu ini", "Dari RM15"),
    RekaTemplate("promo", "Promo Poster", "PROMO HEBAT!", "Tawaran terhad hari ini", "Diskaun 20%"),
    RekaTemplate("pricelist", "Price List", "Senarai Harga", "Hubungi untuk tempahan pukal", "RM10 - RM50"),
    RekaTemplate("festive", "Festive Campaign", "Salam Raya / Festif", "Tempahan awal dibuka sekarang", "Set RM45"),
    RekaTemplate("launch", "Product Launch", "PRODUK BAHARU", "Stok terhad · Tempah awal", "RM29.90"),
    RekaTemplate("ig", "Instagram Post", "Kongsi IG", "Tag kawan yang suka!", "RM18.00"),
    RekaTemplate("wa", "WhatsApp Status", "Status WhatsApp", "COD kawasan berdekatan", "RM15 / pek"),
    RekaTemplate("fb", "Facebook Post", "Hantaran FB", "Sesuai untuk majlis & kenduri", "RM120 / set"),
    RekaTemplate("announce", "Announcement", "Pengumuman", "Waktu operasi minggu ini", "Buka 9AM-6PM"),
    RekaTemplate("thanks", "Thank-You Card", "Terima Kasih!", "Sokongan anda amat dihargai", "")
)

private val REKA_PALETTES = listOf(
    Triple("Emerald", EmeraldPrimary, GoldAccent),
    Triple("Midnight", Color(0xFF102A43), Color(0xFFF0B429)),
    Triple("Terracotta", Color(0xFF8C2D19), Color(0xFFF6C667)),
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
    var selected by remember { mutableStateOf(REKA_TEMPLATES.first()) }
    var paletteIdx by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf(selected.defaultTitle) }
    var subtitle by remember { mutableStateOf(selected.defaultSubtitle) }
    var price by remember { mutableStateOf(selected.defaultPrice) }

    val (_, bgCol, accentCol) = REKA_PALETTES[paletteIdx]

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(
                title = when (language) { AppLanguage.MS -> "Reka"; AppLanguage.EN -> "Design"; AppLanguage.AR -> "التصميم" },
                subtitle = when (language) {
                    AppLanguage.MS -> "11 templat promo boleh ubah dengan eksport PNG/JPEG 1080×1080."
                    AppLanguage.EN -> "11 editable promo templates with 1080×1080 PNG/JPEG export."
                    AppLanguage.AR -> "11 قالباً ترويجياً قابلاً للتعديل والتصدير."
                }
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(REKA_TEMPLATES) { tpl ->
                    FilterChip(
                        selected = selected.id == tpl.id,
                        onClick = {
                            selected = tpl
                            title = tpl.defaultTitle
                            subtitle = tpl.defaultSubtitle
                            price = tpl.defaultPrice
                        },
                        label = { Text(tpl.label) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("reka_tpl_${tpl.id}")
                    )
                }
            }
        }

        // Live Preview Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = bgCol,
                border = BorderStroke(3.dp, accentCol),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 230.dp)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = profile.business.ifBlank { "SATU" },
                        style = MaterialTheme.typography.labelLarge.copy(color = accentCol)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = title.ifBlank { selected.defaultTitle },
                        style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.ExtraBold)
                    )
                    Text(
                        text = subtitle.ifBlank { selected.defaultSubtitle },
                        style = MaterialTheme.typography.bodyLarge.copy(color = Color.White.copy(alpha = 0.9f))
                    )
                    if (price.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = accentCol) {
                            Text(
                                text = price,
                                style = MaterialTheme.typography.titleLarge.copy(color = bgCol, fontWeight = FontWeight.ExtraBold),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (profile.phone.isNotBlank()) "WhatsApp: ${profile.phone}" else "WhatsApp",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.85f))
                        )
                        Text(
                            text = "SATU",
                            style = MaterialTheme.typography.labelSmall.copy(color = accentCol)
                        )
                    }
                }
            }
        }

        // Color Palette Picker
        item {
            SatuCard {
                Text(
                    when (language) { AppLanguage.MS -> "Tema warna"; AppLanguage.EN -> "Color theme"; AppLanguage.AR -> "الألوان" },
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    REKA_PALETTES.forEachIndexed { idx, (name, bg, acc) ->
                        Surface(
                            shape = CircleShape,
                            color = bg,
                            border = BorderStroke(if (idx == paletteIdx) 3.dp else 1.dp, if (idx == paletteIdx) acc else cs.outline),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { paletteIdx = idx }
                                .testTag("reka_palette_$name")
                        ) {}
                    }
                }
                SatuField(label = "Tajuk", value = title, onValueChange = { title = it })
                SatuField(label = "Subtajuk", value = subtitle, onValueChange = { subtitle = it })
                SatuField(label = "Harga / CTA", value = price, onValueChange = { price = it })

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    SatuPrimaryButton(
                        text = "PNG 1080px",
                        icon = Icons.Default.Image,
                        onClick = {
                            val file = DocumentExporter.exportPromoCardImage(
                                context, title, subtitle, price, profile.business, profile.phone,
                                bgCol.toArgb(), accentCol.toArgb(), Color.White.toArgb(), asJpeg = false
                            )
                            DocumentExporter.shareFile(context, file, "image/png")
                            onSetBanner("PNG dieksport.")
                        },
                        modifier = Modifier.weight(1f).testTag("reka_export_png")
                    )
                    SatuSecondaryButton(
                        text = "JPEG",
                        icon = Icons.Default.Share,
                        onClick = {
                            val file = DocumentExporter.exportPromoCardImage(
                                context, title, subtitle, price, profile.business, profile.phone,
                                bgCol.toArgb(), accentCol.toArgb(), Color.White.toArgb(), asJpeg = true
                            )
                            DocumentExporter.shareFile(context, file, "image/jpeg")
                            onSetBanner("JPEG dieksport.")
                        },
                        modifier = Modifier.weight(1f).testTag("reka_export_jpg")
                    )
                }
                SatuSecondaryButton(
                    text = "Kongsi Teks Promo",
                    icon = Icons.Default.Chat,
                    onClick = {
                        val copy = "$title\n$subtitle\n${if (price.isNotBlank()) "Harga: $price\n" else ""}Order: ${profile.business.ifBlank { "SATU" }} ${profile.phone}"
                        DocumentExporter.shareViaWhatsApp(context, copy)
                    },
                    modifier = Modifier.testTag("reka_share_wa")
                )
            }
        }

        // Disabled-by-default AWS Image Gen Notice
        if (!flags.awsImageGenEnabled) {
            item {
                SatuCard(containerColor = cs.surfaceVariant) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = cs.onSurfaceVariant)
                        Text(
                            text = "Penjanaan imej AI awan (AWS) dinyahaktifkan secara lalai sehingga diluluskan.",
                            style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
