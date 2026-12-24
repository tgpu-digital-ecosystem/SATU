package com.example.ui.satu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.SatuUiState
import com.example.ui.components.SatuCard
import com.example.ui.components.SatuSecondaryButton
import com.example.ui.components.StatusPill
import com.example.ui.theme.*
import com.example.util.DocumentExporter
import com.example.util.Formatters

@Composable
fun SatuHomeScreen(
    state: SatuUiState,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lang = state.language
    val cs = MaterialTheme.colorScheme
    val analytics = state.analytics
    val paidCount = state.invoices.count { it.isPaid }
    val unpaidCount = state.invoices.count { !it.isPaid && it.documentType != com.example.data.DocumentType.QUOTATION }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Brand Hero Banner (using recovered original SATU artwork)
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = EmeraldPrimary,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_satu_banner) else null
                    AsyncImage(
                        model = R.drawable.img_satu_banner,
                        contentDescription = stringResource(R.string.cd_satu_banner),
                        placeholder = preview,
                        error = preview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(22.dp))
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xE8064B31),
                                        Color(0xC90B5D3B),
                                        Color(0x99064B31)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusPill(
                            text = when (lang) {
                                AppLanguage.MS -> "SATU 2.0 · OFFLINE-FIRST"
                                AppLanguage.EN -> "SATU 2.0 · OFFLINE-FIRST"
                                AppLanguage.AR -> "SATU 2.0 · يعمل بدون إنترنت"
                            },
                            containerColor = GoldAccent.copy(alpha = 0.28f),
                            contentColor = GoldBright
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.MS -> "Bisnes kecil. Impian besar.\nSemua dalam SATU."
                                AppLanguage.EN -> "Small business. Big dreams.\nAll in SATU."
                                AppLanguage.AR -> "أعمال صغيرة. أحلام كبيرة.\nكل ذلك في SATU."
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                lineHeight = 26.sp
                            )
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.MS -> "Nota. Kira. Reka. Jual. AI. Rekod anda kekal pada peranti ini."
                                AppLanguage.EN -> "Notes. Calculate. Design. Sell. AI. Your records stay on this device."
                                AppLanguage.AR -> "ملاحظات. حاسبة. تصميم. مبيعات. ذكاء اصطناعي. سجلاتك محفوظة على جهازك."
                            },
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.90f))
                        )
                    }
                }
            }
        }

        // Real-record Analytics KPI Strip (zero fabricated revenue)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = when (lang) {
                        AppLanguage.MS -> "Ringkasan Perniagaan (Rekod Sebenar)"
                        AppLanguage.EN -> "Business Snapshot (Real Records)"
                        AppLanguage.AR -> "ملخص الأعمال (سجلات فعلية)"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(color = cs.onBackground)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = when (lang) { AppLanguage.MS -> "Jualan Dibayar"; AppLanguage.EN -> "Paid Sales"; AppLanguage.AR -> "المدفوعة" },
                        value = Formatters.money(analytics.totalSalesPaid),
                        accent = cs.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = when (lang) { AppLanguage.MS -> "Baki Tertunggak"; AppLanguage.EN -> "Outstanding"; AppLanguage.AR -> "المتبقي" },
                        value = Formatters.money(analytics.outstandingBalance),
                        accent = if (analytics.outstandingBalance > 0) WarningAmber else cs.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricTile(
                        label = when (lang) { AppLanguage.MS -> "Perbelanjaan"; AppLanguage.EN -> "Expenses"; AppLanguage.AR -> "المصروفات" },
                        value = Formatters.money(analytics.totalExpenses),
                        accent = DangerRed,
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = when (lang) { AppLanguage.MS -> "Anggaran Untung"; AppLanguage.EN -> "Est. Gross Profit"; AppLanguage.AR -> "الربح التقديري" },
                        value = Formatters.money(analytics.grossProfitEstimate),
                        accent = if (analytics.grossProfitEstimate >= 0) SuccessGreen else DangerRed,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Compose Canvas Chart — strictly from real documents or empty state
        item {
            SatuCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.MS -> "Carta Dokumen Terkini"
                            AppLanguage.EN -> "Recent Document Amounts"
                            AppLanguage.AR -> "مخطط المستندات الأخيرة"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(color = cs.onSurface)
                    )
                    StatusPill(
                        text = "${analytics.completedOrders}/${analytics.totalOrders} " +
                            when (lang) { AppLanguage.MS -> "selesai"; AppLanguage.EN -> "done"; AppLanguage.AR -> "مكتمل" }
                    )
                }
                if (analytics.recentDocAmounts.isEmpty()) {
                    Text(
                        text = when (lang) {
                            AppLanguage.MS -> "Belum ada rekod jualan. Cipta Nota, Kira, atau Invoice pertama anda — carta ini hanya memaparkan data sebenar."
                            AppLanguage.EN -> "No sales records yet. Create your first Note, Calculation, or Invoice — this chart only displays real records."
                            AppLanguage.AR -> "لا توجد سجلات مبيعات بعد. أنشئ أول مستند ليعرض المخطط بياناتك الحقيقية فقط."
                        },
                        style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant)
                    )
                } else {
                    val primaryCol = cs.primary
                    val barLabels = analytics.recentDocAmounts
                    val maxVal = barLabels.maxOf { it.second }.coerceAtLeast(1.0)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .padding(top = 6.dp)
                    ) {
                        val barCount = barLabels.size
                        val slotW = size.width / barCount
                        val barW = (slotW * 0.56f).coerceAtMost(48f)
                        val baseLine = size.height - 8f
                        drawLine(
                            color = primaryCol.copy(alpha = 0.2f),
                            start = Offset(0f, baseLine),
                            end = Offset(size.width, baseLine),
                            strokeWidth = 2f
                        )
                        barLabels.forEachIndexed { idx, (_, value) ->
                            val frac = (value / maxVal).toFloat().coerceIn(0.05f, 1f)
                            val h = (baseLine - 12f) * frac
                            val x = idx * slotW + (slotW - barW) / 2f
                            drawRoundRect(
                                color = if (idx == barCount - 1) GoldAccent else primaryCol,
                                topLeft = Offset(x, baseLine - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        barLabels.forEach { (code, _) ->
                            Text(
                                text = code.takeLast(4),
                                style = MaterialTheme.typography.labelSmall.copy(color = cs.onSurfaceVariant),
                                maxLines = 1
                            )
                        }
                    }
                }
                if (analytics.topProducts.isNotEmpty()) {
                    HorizontalDivider(color = cs.outlineVariant)
                    Text(
                        text = when (lang) { AppLanguage.MS -> "Produk Paling Kerap"; AppLanguage.EN -> "Top Products"; AppLanguage.AR -> "أبرز المنتجات" },
                        style = MaterialTheme.typography.labelMedium.copy(color = cs.onSurfaceVariant)
                    )
                    analytics.topProducts.forEach { (name, total) ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(name, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            Text(Formatters.money(total), style = MaterialTheme.typography.labelMedium.copy(color = cs.primary))
                        }
                    }
                }
                if (analytics.repeatCustomers > 0) {
                    Text(
                        text = when (lang) {
                            AppLanguage.MS -> "Pelanggan berulang: ${analytics.repeatCustomers}"
                            AppLanguage.EN -> "Repeat customers: ${analytics.repeatCustomers}"
                            AppLanguage.AR -> "العملاء المتكررون: ${analytics.repeatCustomers}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(color = cs.primary)
                    )
                }
            }
        }

        // 5 Core Modules + Documents Quick Actions
        item {
            Text(
                text = when (lang) {
                    AppLanguage.MS -> "Apa nak buat sekarang?"
                    AppLanguage.EN -> "What would you like to do?"
                    AppLanguage.AR -> "ماذا تريد أن تفعل الآن؟"
                },
                style = MaterialTheme.typography.titleMedium.copy(color = cs.onBackground)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionCard(
                        title = when (lang) { AppLanguage.MS -> "Nota"; AppLanguage.EN -> "Notes"; AppLanguage.AR -> "ملاحظات" },
                        subtitle = "${state.notes.count { !it.archived }} aktif",
                        icon = Icons.Default.EditNote,
                        onClick = { onNavigate("notes") },
                        testTag = "home_notes_card",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = when (lang) { AppLanguage.MS -> "Kira"; AppLanguage.EN -> "Calculate"; AppLanguage.AR -> "الحاسبة" },
                        subtitle = when (lang) { AppLanguage.MS -> "Modal & untung"; AppLanguage.EN -> "Cost & profit"; AppLanguage.AR -> "التكلفة والربح" },
                        icon = Icons.Default.Calculate,
                        onClick = { onNavigate("calc") },
                        testTag = "home_calc_card",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionCard(
                        title = when (lang) { AppLanguage.MS -> "Reka"; AppLanguage.EN -> "Design"; AppLanguage.AR -> "التصميم" },
                        subtitle = when (lang) { AppLanguage.MS -> "11 templat promo"; AppLanguage.EN -> "11 promo templates"; AppLanguage.AR -> "11 قالباً" },
                        icon = Icons.Default.Palette,
                        onClick = { onNavigate("design") },
                        testTag = "home_design_card",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = when (lang) { AppLanguage.MS -> "Jual"; AppLanguage.EN -> "Sell"; AppLanguage.AR -> "المبيعات" },
                        subtitle = "${state.orders.size} pesanan · ${state.products.size} produk",
                        icon = Icons.Default.Storefront,
                        onClick = { onNavigate("jual") },
                        testTag = "home_jual_card",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickActionCard(
                        title = "SATU AI",
                        subtitle = when (lang) { AppLanguage.MS -> "Ekstrak & draf balas"; AppLanguage.EN -> "Extract & draft reply"; AppLanguage.AR -> "استخراج ومسودة رد" },
                        icon = Icons.Default.AutoAwesome,
                        accent = GoldAccent,
                        onClick = { onNavigate("ai") },
                        testTag = "home_ai_card",
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = when (lang) { AppLanguage.MS -> "Dokumen"; AppLanguage.EN -> "Documents"; AppLanguage.AR -> "المستندات" },
                        subtitle = "$paidCount resit · $unpaidCount belum",
                        icon = Icons.AutoMirrored.Filled.ReceiptLong,
                        onClick = { onNavigate("docs") },
                        testTag = "home_docs_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Ordinary Document Disclaimer & Share SATU Card
        item {
            SatuCard(containerColor = cs.primaryContainer, borderColor = cs.outline) {
                Text(
                    text = when (lang) {
                        AppLanguage.MS -> "Kongsi SATU dengan rakan peniaga"
                        AppLanguage.EN -> "Share SATU with fellow sellers"
                        AppLanguage.AR -> "شارك SATU مع أصحاب الأعمال"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(color = cs.onPrimaryContainer)
                )
                Text(
                    text = when (lang) {
                        AppLanguage.MS -> "Nota. Kira. Reka. Jual. AI. Semua dalam SATU. Nota & dokumen ialah rekod perniagaan biasa (bukan e-Invois LHDN)."
                        AppLanguage.EN -> "Notes. Calculate. Design. Sell. AI. All in SATU. Generated documents are ordinary records (not LHDN-validated e-Invoices)."
                        AppLanguage.AR -> "ملاحظات. حاسبة. تصميم. مبيعات. ذكاء اصطناعي. المستندات سجلات تجارية عادية."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(color = cs.onPrimaryContainer.copy(alpha = 0.85f))
                )
                SatuSecondaryButton(
                    text = when (lang) { AppLanguage.MS -> "Kongsi SATU"; AppLanguage.EN -> "Share SATU"; AppLanguage.AR -> "مشاركة SATU" },
                    icon = Icons.Default.Share,
                    containerColor = cs.surface,
                    contentColor = cs.primary,
                    onClick = {
                        DocumentExporter.shareText(
                            context,
                            "SATU 2.0 by TGPU",
                            "SATU 2.0 — Nota. Kira. Reka. Jual. AI. Semua dalam SATU. https://satu.tgpu.my/"
                        )
                    },
                    modifier = Modifier.testTag("home_share_satu_button")
                )
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = cs.surface,
        border = BorderStroke(1.dp, cs.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(color = cs.onSurfaceVariant), maxLines = 1)
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(color = accent, fontWeight = FontWeight.ExtraBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cs.surface,
        border = BorderStroke(1.dp, cs.outline),
        shadowElevation = 1.dp,
        modifier = modifier
            .heightIn(min = 96.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium.copy(color = cs.onSurface), maxLines = 1)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
