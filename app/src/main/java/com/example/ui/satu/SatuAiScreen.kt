package com.example.ui.satu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.DocumentExporter
import com.example.util.Formatters

private val AI_TASK_KEYS = listOf(
    "order_extract" to "ai_task_extract",
    "reply_draft" to "ai_task_reply",
    "note_summary" to "ai_task_summary",
    "caption" to "ai_task_caption"
)

@Composable
fun SatuAiScreen(
    language: AppLanguage,
    flags: FeatureFlags,
    usage: AiUsageState,
    aiBusy: Boolean,
    lastResponse: SatuAiResponse?,
    initialPrompt: String = "",
    onRunAi: (String, String) -> Unit,
    onSaveDraftOrder: (ExtractedOrderDraft) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var selectedTask by remember { mutableStateOf("order_extract") }
    var prompt by remember(initialPrompt) { mutableStateOf(initialPrompt) }
    var confirmSaveDraft by remember { mutableStateOf<ExtractedOrderDraft?>(null) }

    confirmSaveDraft?.let { draft ->
        AlertDialog(
            onDismissRequest = { confirmSaveDraft = null },
            title = { SatuText(SatuStrings.get("ai_confirm_draft_title", language)) },
            text = { SatuText("${SatuStrings.get("docs_item", language)}: ${draft.product}\n${SatuStrings.get("docs_qty", language)}: ${draft.quantity ?: "—"}\n${SatuStrings.get("docs_price", language)}: ${draft.unitPriceRm?.let { Formatters.money(it) } ?: "—"}") },
            confirmButton = {
                TextButton(
                    onClick = { onSaveDraftOrder(draft); confirmSaveDraft = null },
                    enabled = AiSafetyGuard.canSaveDraft(draft),
                    modifier = Modifier.testTag("ai_confirm_save_draft")
                ) { SatuText(SatuStrings.get("action_save", language)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmSaveDraft = null }) { SatuText(SatuStrings.get("action_cancel", language)) }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().background(cs.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(
                title = SatuStrings.get("nav_ai", language),
                subtitle = SatuStrings.get("ai_subtitle", language)
            )
            SatuCard(containerColor = cs.surfaceVariant) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                        text = SatuStrings.get(if (flags.globalAiKillSwitch) "ai_kill_badge" else "ai_offline_badge", language),
                        containerColor = if (flags.globalAiKillSwitch) DangerSoft else cs.primaryContainer,
                        contentColor = if (flags.globalAiKillSwitch) DangerRed else cs.primary
                    )
                    SatuText("${usage.requestsThisMonth}/${usage.monthlyAllowanceFree}", style = MaterialTheme.typography.labelSmall.copy(color = cs.onSurfaceVariant))
                }
                SatuText(SatuStrings.get("ai_bedrock_notice", language), style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AI_TASK_KEYS) { (id, key) ->
                    FilterChip(
                        selected = selectedTask == id,
                        onClick = { selectedTask = id },
                        label = { SatuText(SatuStrings.get(key, language)) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("ai_task_$id")
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            SatuCard {
                SatuField(
                    label = SatuStrings.get("ai_prompt_label", language),
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = when (language) {
                        AppLanguage.AR -> "يريد العميل 30 علبة براوني يوم السبت. التكلفة 8، البيع 15."
                        AppLanguage.ZH -> "顾客要订30盒布朗尼，星期六取货。成本RM8，售价RM15。"
                        AppLanguage.TA -> "வாடிக்கையாளர் 30 பெட்டி பிரவுனி சனிக்கிழமை. செலவு RM8, விலை RM15."
                        AppLanguage.ID -> "Pelanggan pesan 30 kotak brownies Sabtu. Modal RM8, jual RM15."
                        else -> "Customer nak 30 kotak brownies hari Sabtu. Modal RM8 sekotak, jual RM15."
                    },
                    singleLine = false,
                    modifier = Modifier.testTag("ai_prompt_input")
                )
                TextButton(
                    onClick = {
                        selectedTask = "order_extract"
                        prompt = when (language) {
                            AppLanguage.AR -> "يريد العميل 30 علبة براوني يوم السبت. التكلفة 8، البيع 15."
                            AppLanguage.ZH -> "顾客要订30盒布朗尼，星期六取货。成本RM8，售价RM15。"
                            AppLanguage.TA -> "வாடிக்கையாளர் 30 பெட்டி பிரவுனி சனிக்கிழமை. செலவு RM8, விலை RM15."
                            AppLanguage.ID -> "Pelanggan pesan 30 kotak brownies Sabtu. Modal RM8, jual RM15."
                            else -> "Customer nak 30 kotak brownies hari Sabtu. Modal RM8 sekotak, jual RM15."
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("ai_demo_brownies_button")
                ) { SatuText(SatuStrings.get("ai_demo_btn", language)) }
                SatuPrimaryButton(
                    text = SatuStrings.get(if (aiBusy) "ai_busy" else "ai_run_btn", language),
                    icon = Icons.Default.AutoAwesome,
                    enabled = !aiBusy,
                    onClick = { onRunAi(prompt, selectedTask) },
                    modifier = Modifier.testTag("ai_run_button")
                )
            }
        }

        lastResponse?.let { resp ->
            item {
                SatuCard(borderColor = if (resp.mode == "blocked") DangerRed else GoldAccent) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        SatuText("${SatuStrings.get("ai_result_title", language)} (${resp.providerId})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        StatusPill(resp.mode.uppercase())
                    }
                    SatuText(resp.message, style = MaterialTheme.typography.bodyLarge)
                    resp.warnings.forEach { warn ->
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                            SatuText(warn, style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        resp.extractedOrder?.let { draft ->
                            SatuPrimaryButton(
                                text = SatuStrings.get("ai_save_draft", language),
                                icon = Icons.Default.AddShoppingCart,
                                onClick = { confirmSaveDraft = draft },
                                enabled = AiSafetyGuard.canSaveDraft(draft),
                                modifier = Modifier.weight(1f).testTag("ai_save_draft_button")
                            )
                        }
                        SatuSecondaryButton(
                            text = SatuStrings.get("action_share", language),
                            icon = androidx.compose.material.icons.Icons.AutoMirrored.Filled.Chat,
                            onClick = { DocumentExporter.shareViaWhatsApp(context, resp.message) },
                            modifier = Modifier.weight(if (resp.extractedOrder != null) 0.55f else 1f)
                        )
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
