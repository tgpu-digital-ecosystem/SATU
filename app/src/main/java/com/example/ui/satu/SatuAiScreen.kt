package com.example.ui.satu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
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

private val AI_TASKS = listOf(
    "order_extract" to "Ekstrak Pesanan",
    "reply_draft" to "Draf Balas",
    "note_summary" to "Ringkas Nota",
    "caption" to "Kapsyen Promo"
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
            title = { Text("Simpan sebagai draf pesanan?") },
            text = {
                Text(
                    "Produk: ${draft.product}\nKuantiti: ${draft.quantity ?: 1}\n" +
                        "Sila semak nama pelanggan & tarikh penghantaran di tab Jual sebelum pengesahan."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveDraftOrder(draft)
                        confirmSaveDraft = null
                    },
                    modifier = Modifier.testTag("ai_confirm_save_draft")
                ) { Text("Simpan Draf") }
            },
            dismissButton = {
                TextButton(onClick = { confirmSaveDraft = null }) { Text("Batal") }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScreenTitle(
                title = "SATU AI",
                subtitle = when (language) {
                    AppLanguage.MS -> "Pembantu bisnes offline-first dengan kiraan BigDecimal tepat & kawalan keselamatan."
                    AppLanguage.EN -> "Offline-first business assistant with deterministic BigDecimal math & safety guards."
                    AppLanguage.AR -> "مساعد أعمال يعمل دون إنترنت مع حسابات دقيقة وحماية أمان."
                }
            )
            // Provider Status & Budget Guard Card
            SatuCard(containerColor = cs.surfaceVariant) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(
                        text = if (flags.globalAiKillSwitch) "KILL-SWITCH AKTIF"
                        else if (flags.awsBedrockEnabled) "BEDROCK GATEWAY"
                        else "OFFLINE ASSISTANT",
                        containerColor = if (flags.globalAiKillSwitch) DangerSoft else cs.primaryContainer,
                        contentColor = if (flags.globalAiKillSwitch) DangerRed else cs.primary
                    )
                    Text(
                        "${usage.requestsThisMonth}/${usage.monthlyAllowanceFree} awan/bln",
                        style = MaterialTheme.typography.labelSmall.copy(color = cs.onSurfaceVariant)
                    )
                }
                Text(
                    text = if (flags.awsBedrockEnabled)
                        "AWS Bedrock diaktifkan (had percubaan USD ${usage.pilotCapUsd})."
                    else
                        "AWS Bedrock dinyahaktifkan sementara menunggu kelulusan & penyediaan API Gateway. Mod offline aktif tanpa kos.",
                    style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant)
                )
            }
        }

        // Task Selector & Prompt Input
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AI_TASKS) { (id, label) ->
                    FilterChip(
                        selected = selectedTask == id,
                        onClick = { selectedTask = id },
                        label = { Text(label) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("ai_task_$id")
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            SatuCard {
                SatuField(
                    label = when (language) {
                        AppLanguage.MS -> "Mesej pelanggan atau arahan"
                        AppLanguage.EN -> "Customer message or prompt"
                        AppLanguage.AR -> "رسالة العميل أو الطلب"
                    },
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = "Customer nak 30 kotak brownies hari Sabtu. Modal RM8 sekotak, jual RM15.",
                    singleLine = false,
                    modifier = Modifier.testTag("ai_prompt_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TextButton(
                        onClick = {
                            selectedTask = "order_extract"
                            prompt = "Customer nak 30 kotak brownies hari Sabtu. Modal RM8 sekotak, jual RM15."
                        },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("ai_demo_brownies_button")
                    ) { Text("Cuba contoh Brownies") }
                }
                SatuPrimaryButton(
                    text = if (aiBusy) "Memproses..." else "Jalankan SATU AI",
                    icon = Icons.Default.AutoAwesome,
                    enabled = !aiBusy,
                    onClick = { onRunAi(prompt, selectedTask) },
                    modifier = Modifier.testTag("ai_run_button")
                )
            }
        }

        // Output Card
        lastResponse?.let { resp ->
            item {
                SatuCard(borderColor = if (resp.mode == "blocked") DangerRed else GoldAccent) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Keputusan (${resp.providerId})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        StatusPill(text = resp.mode.uppercase())
                    }
                    Text(resp.message, style = MaterialTheme.typography.bodyMedium)

                    resp.warnings.forEach { warn ->
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.WarningAmber, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                            Text(warn, style = MaterialTheme.typography.bodySmall.copy(color = WarningAmber))
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        resp.extractedOrder?.let { draft ->
                            SatuPrimaryButton(
                                text = "Simpan Draf ke Jual",
                                icon = Icons.Default.AddShoppingCart,
                                onClick = { confirmSaveDraft = draft },
                                modifier = Modifier.weight(1f).testTag("ai_save_draft_button")
                            )
                        }
                        SatuSecondaryButton(
                            text = "Kongsi",
                            icon = Icons.Default.Chat,
                            onClick = { DocumentExporter.shareViaWhatsApp(context, resp.message) },
                            modifier = Modifier.weight(if (resp.extractedOrder != null) 0.5f else 1f)
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
