package com.example.ui.satu

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.DocumentType
import com.example.data.SatuStrings
import com.example.ui.SatuUiState
import com.example.ui.components.SatuCard
import com.example.ui.components.SatuSecondaryButton
import com.example.ui.components.SatuText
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
    val displayName = state.profile.owner.ifBlank {
        state.profile.business.ifBlank { SatuStrings.get("home_greeting_default", lang) }
    }
    val recentDocs = state.invoices.sortedByDescending { it.createdAtMillis }.take(4)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
    ) {
        val isWide = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Compact Personalized Welcome Header (ZERO promotional banner or ad poster)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SatuText(
                            text = SatuStrings.get("home_greeting", lang),
                            style = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurfaceVariant)
                        )
                        SatuText(
                            text = displayName,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = cs.onBackground,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    StatusPill(
                        text = SatuStrings.get("home_offline_badge", lang),
                        containerColor = cs.primaryContainer,
                        contentColor = cs.onPrimaryContainer
                    )
                }
            }

            // 2. Clean Fintech Business Overview Card (Emerald + Restrained Champagne-Gold)
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = EmeraldDeep,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(EmeraldDeep, EmeraldPrimary)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SatuText(
                                    text = SatuStrings.get("home_overview_label", lang),
                                    style = MaterialTheme.typography.labelLarge.copy(color = GoldBright)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(GoldBright)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                SatuText(
                                    text = SatuStrings.get("home_paid_sales", lang),
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.78f))
                                )
                                SatuText(
                                    text = Formatters.money(analytics.totalSalesPaid),
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }

                            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OverviewStat(
                                    label = SatuStrings.get("home_outstanding", lang),
                                    value = Formatters.money(analytics.outstandingBalance),
                                    valueColor = GoldBright,
                                    modifier = Modifier.weight(1f)
                                )
                                OverviewStat(
                                    label = SatuStrings.get("home_expenses", lang),
                                    value = Formatters.money(analytics.totalExpenses),
                                    valueColor = Color.White.copy(alpha = 0.94f),
                                    modifier = Modifier.weight(1f)
                                )
                                OverviewStat(
                                    label = SatuStrings.get("home_profit", lang),
                                    value = Formatters.money(analytics.grossProfitEstimate),
                                    valueColor = if (analytics.grossProfitEstimate >= 0) Color(0xFF8EF0BA) else Color(0xFFFFB4AB),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Quick Actions (5 core modules + Documents) — responsive 3-col on tablet, 2-col on phone
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SatuText(
                        text = SatuStrings.get("home_quick_actions", lang),
                        style = MaterialTheme.typography.titleLarge.copy(color = cs.onBackground)
                    )
                    val actions = listOf(
                        Triple("notes", SatuStrings.get("nav_notes", lang), "${state.notes.count { !it.archived }} ${SatuStrings.get("home_sub_notes", lang)}") to Icons.Default.EditNote,
                        Triple("calc", SatuStrings.get("nav_calc", lang), SatuStrings.get("home_sub_calc", lang)) to Icons.Default.Calculate,
                        Triple("design", SatuStrings.get("nav_design", lang), SatuStrings.get("home_sub_design", lang)) to Icons.Default.Palette,
                        Triple("jual", SatuStrings.get("nav_jual", lang), "${state.orders.size} ${SatuStrings.get("home_sub_jual", lang)}") to Icons.Default.Storefront,
                        Triple("ai", SatuStrings.get("nav_ai", lang), SatuStrings.get("home_sub_ai", lang)) to Icons.Default.AutoAwesome,
                        Triple("docs", SatuStrings.get("nav_docs", lang), SatuStrings.get("home_sub_docs", lang)) to Icons.AutoMirrored.Filled.ReceiptLong
                    )
                    val cols = if (isWide) 3 else 2
                    actions.chunked(cols).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { (meta, icon) ->
                                val (route, title, sub) = meta
                                QuickActionTile(
                                    title = title,
                                    subtitle = sub,
                                    icon = icon,
                                    accent = if (route == "ai") GoldAccent else cs.primary,
                                    onClick = { onNavigate(route) },
                                    testTag = "home_${route}_card",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(cols - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 4. Document Trend Chart + Recent Activity (side-by-side on tablets, stacked on phones)
            item {
                if (isWide) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        TrendCard(state, Modifier.weight(1f))
                        RecentActivityCard(lang, recentDocs, onNavigate, Modifier.weight(1f))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        TrendCard(state, Modifier.fillMaxWidth())
                        RecentActivityCard(lang, recentDocs, onNavigate, Modifier.fillMaxWidth())
                    }
                }
            }

            // 5. Restrained Disclaimer & Share Row
            item {
                SatuCard(containerColor = cs.surfaceVariant, borderColor = cs.outlineVariant) {
                    SatuText(
                        text = SatuStrings.get("home_share_desc", lang),
                        style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant)
                    )
                    SatuSecondaryButton(
                        text = SatuStrings.get("home_share_title", lang),
                        icon = Icons.Default.Share,
                        containerColor = cs.surface,
                        contentColor = cs.primary,
                        border = BorderStroke(1.dp, cs.outline),
                        onClick = {
                            DocumentExporter.shareText(
                                context,
                                "SATU 2.0",
                                "SATU 2.0 — ${SatuStrings.get("tagline", lang)} https://satu.tgpu.my/"
                            )
                        },
                        modifier = Modifier.testTag("home_share_satu_button")
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun OverviewStat(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        SatuText(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.72f)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        SatuText(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(color = valueColor, fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cs.surface,
        border = BorderStroke(1.dp, cs.outline),
        modifier = modifier
            .heightIn(min = 104.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                SatuText(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(color = cs.onSurface),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                SatuText(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TrendCard(state: SatuUiState, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val lang = state.language
    val analytics = state.analytics
    SatuCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SatuText(
                text = SatuStrings.get("home_chart_title", lang),
                style = MaterialTheme.typography.titleMedium.copy(color = cs.onSurface)
            )
            StatusPill(text = "${analytics.completedOrders}/${analytics.totalOrders} ${SatuStrings.get("home_completed_orders", lang)}")
        }
        if (analytics.recentDocAmounts.isEmpty()) {
            SatuText(
                text = SatuStrings.get("home_empty_activity", lang),
                style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant)
            )
        } else {
            val primaryCol = cs.primary
            val bars = analytics.recentDocAmounts
            val maxVal = bars.maxOf { it.second }.coerceAtLeast(1.0)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(top = 6.dp)
            ) {
                val count = bars.size
                val slotW = size.width / count
                val barW = (slotW * 0.54f).coerceAtMost(48f)
                val base = size.height - 8f
                drawLine(primaryCol.copy(alpha = 0.18f), Offset(0f, base), Offset(size.width, base), 2f)
                bars.forEachIndexed { idx, (_, value) ->
                    val h = ((value / maxVal).toFloat().coerceIn(0.06f, 1f)) * (base - 12f)
                    val x = idx * slotW + (slotW - barW) / 2f
                    drawRoundRect(
                        color = if (idx == count - 1) GoldAccent else primaryCol,
                        topLeft = Offset(x, base - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                bars.forEach { (code, _) ->
                    SatuText(code.takeLast(4), style = MaterialTheme.typography.labelSmall.copy(color = cs.onSurfaceVariant))
                }
            }
        }
        if (analytics.topProducts.isNotEmpty()) {
            HorizontalDivider(color = cs.outlineVariant)
            SatuText(
                text = SatuStrings.get("home_top_products", lang),
                style = MaterialTheme.typography.labelMedium.copy(color = cs.onSurfaceVariant)
            )
            analytics.topProducts.forEach { (name, total) ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    SatuText(name, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    SatuText(Formatters.money(total), style = MaterialTheme.typography.labelMedium.copy(color = cs.primary))
                }
            }
        }
        if (analytics.repeatCustomers > 0) {
            SatuText(
                text = "${SatuStrings.get("home_repeat_customers", lang)}: ${analytics.repeatCustomers}",
                style = MaterialTheme.typography.labelSmall.copy(color = cs.primary)
            )
        }
    }
}

@Composable
private fun RecentActivityCard(
    lang: AppLanguage,
    recentDocs: List<com.example.data.Invoice>,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    SatuCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SatuText(
                text = SatuStrings.get("home_recent_title", lang),
                style = MaterialTheme.typography.titleMedium.copy(color = cs.onSurface)
            )
            TextButton(
                onClick = { onNavigate("docs") },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                SatuText(
                    text = SatuStrings.get("action_view_all", lang),
                    style = MaterialTheme.typography.labelMedium.copy(color = cs.primary)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = cs.primary)
            }
        }
        if (recentDocs.isEmpty()) {
            SatuText(
                text = SatuStrings.get("home_empty_activity", lang),
                style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant)
            )
        } else {
            recentDocs.forEachIndexed { idx, doc ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigate("docs") }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SatuText(
                            text = doc.customer.ifBlank { SatuStrings.get("docs_customer", lang) },
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        SatuText(
                            text = "${doc.displayCode()} · ${doc.date}",
                            style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        SatuText(
                            text = Formatters.money(doc.amount),
                            style = MaterialTheme.typography.labelLarge.copy(color = cs.primary)
                        )
                        StatusPill(
                            text = doc.documentType.label(lang),
                            containerColor = when (doc.documentType) {
                                DocumentType.RECEIPT -> cs.primaryContainer
                                DocumentType.QUOTATION -> GoldSoft
                                DocumentType.INVOICE -> cs.surfaceVariant
                            },
                            contentColor = when (doc.documentType) {
                                DocumentType.RECEIPT -> cs.primary
                                DocumentType.QUOTATION -> GoldText
                                DocumentType.INVOICE -> cs.onSurfaceVariant
                            }
                        )
                    }
                }
                if (idx < recentDocs.lastIndex) HorizontalDivider(color = cs.outlineVariant)
            }
        }
    }
}
