package com.example.ui.satu

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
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
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.GoldAccent
import com.example.util.DocumentExporter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SatuSettingsScreen(
    language: AppLanguage,
    themeMode: ThemeMode,
    profile: BusinessProfile,
    flags: FeatureFlags,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onUpdateProfile: ((BusinessProfile) -> BusinessProfile) -> Unit,
    onUpdateFlags: ((FeatureFlags) -> FeatureFlags) -> Unit,
    onBuildBackupJson: () -> Result<String>,
    onBuildSalesCsv: () -> String,
    onRestoreBackupJson: (String) -> Result<Unit>,
    onWipeSatuLocalData: () -> Unit,
    onSetBanner: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var confirmWipe by remember { mutableStateOf(false) }
    var pendingRestore by remember { mutableStateOf<String?>(null) }

    fun exportError() = onSetBanner(SatuStrings.get("banner_export_failed", language))
    val exportJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            onBuildBackupJson().onSuccess { json ->
                runCatching {
                    requireNotNull(context.contentResolver.openOutputStream(uri)).use { it.write(json.toByteArray(Charsets.UTF_8)) }
                }.onSuccess { onSetBanner(SatuStrings.get("banner_backup_exported", language)) }
                    .onFailure { exportError() }
            }.onFailure { exportError() }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            runCatching {
                requireNotNull(context.contentResolver.openOutputStream(uri)).use { it.write(onBuildSalesCsv().toByteArray(Charsets.UTF_8)) }
            }.onSuccess { onSetBanner(SatuStrings.get("banner_csv_exported", language)) }
                .onFailure { exportError() }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                requireNotNull(context.contentResolver.openInputStream(uri)).use { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        if (read == 0) continue
                        total += read
                        require(total <= com.example.data.SatuRepository.MAX_BACKUP_BYTES) { "Backup exceeds safety limit." }
                        output.write(buffer, 0, read)
                    }
                    output.toString(Charsets.UTF_8.name())
                }
            }.onSuccess { raw -> pendingRestore = raw }
                .onFailure { onSetBanner(SatuStrings.get("banner_storage_blocked", language)) }
        }
    }

    pendingRestore?.let { raw ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { SatuText(SatuStrings.get("settings_restore_confirm_title", language)) },
            text = { SatuText(SatuStrings.get("settings_restore_confirm_body", language)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingRestore = null
                    onRestoreBackupJson(raw)
                        .onSuccess { onSetBanner(SatuStrings.get("banner_backup_restored", language)) }
                        .onFailure { onSetBanner(SatuStrings.get("banner_storage_blocked", language)) }
                }) { SatuText(SatuStrings.get("settings_import_json", language)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) { SatuText(SatuStrings.get("action_cancel", language)) }
            }
        )
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            title = { SatuText(SatuStrings.get("settings_wipe_confirm_title", language)) },
            text = { SatuText(SatuStrings.get("settings_wipe_confirm_body", language)) },
            confirmButton = {
                TextButton(
                    onClick = { onWipeSatuLocalData(); confirmWipe = false },
                    modifier = Modifier.testTag("confirm_wipe_satu_button")
                ) { SatuText(SatuStrings.get("action_delete", language), style = MaterialTheme.typography.labelLarge.copy(color = DangerRed)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmWipe = false }) { SatuText(SatuStrings.get("action_cancel", language)) }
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
                title = SatuStrings.get("nav_settings", language),
                subtitle = SatuStrings.get("settings_subtitle", language)
            )
        }

        // Theme & ALL 6 ACTIVE LANGUAGES (Zero Planned labels!)
        item {
            SatuCard {
                SatuText(SatuStrings.get("settings_theme_title", language), style = MaterialTheme.typography.titleMedium)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val modes = listOf(
                        ThemeMode.SYSTEM to "settings_theme_system",
                        ThemeMode.LIGHT to "settings_theme_light",
                        ThemeMode.DARK to "settings_theme_dark"
                    )
                    modes.forEachIndexed { idx, (mode, key) ->
                        SegmentedButton(
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(idx, modes.size),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("theme_${mode.name.lowercase()}")
                        ) { SatuText(SatuStrings.get(key, language)) }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                SatuText(SatuStrings.get("settings_lang_title", language), style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { SatuText(lang.displayName) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("lang_chip_${lang.code}")
                        )
                    }
                }
                SatuText(SatuStrings.get("settings_fonts_note", language), style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
            }
        }

        item {
            SatuCard {
                SatuText(SatuStrings.get("settings_profile_title", language), style = MaterialTheme.typography.titleMedium)
                SatuField(SatuStrings.get("settings_biz_name", language), profile.business, { v -> onUpdateProfile { it.copy(business = v) } })
                SatuField(SatuStrings.get("settings_owner", language), profile.owner, { v -> onUpdateProfile { it.copy(owner = v) } })
                SatuField(SatuStrings.get("notes_phone_field", language), profile.phone, { v -> onUpdateProfile { it.copy(phone = v) } })
                SatuField(SatuStrings.get("settings_ssm", language), profile.ssmNumber, { v -> onUpdateProfile { it.copy(ssmNumber = v) } })
                SatuField(SatuStrings.get("jual_address", language), profile.address, { v -> onUpdateProfile { it.copy(address = v) } }, singleLine = false)
                SatuField(SatuStrings.get("settings_payment", language), profile.payment, { v -> onUpdateProfile { it.copy(payment = v) } })
            }
        }

        item {
            SatuCard {
                SatuText(SatuStrings.get("settings_backup_title", language), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SatuPrimaryButton(SatuStrings.get("settings_export_json", language), icon = Icons.Default.Download, onClick = { exportJsonLauncher.launch("satu-backup-v3.json") }, modifier = Modifier.weight(1f).testTag("export_json_button"))
                    SatuSecondaryButton(SatuStrings.get("settings_import_json", language), icon = Icons.Default.Upload, onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) }, modifier = Modifier.weight(1f).testTag("import_json_button"))
                }
                SatuSecondaryButton(SatuStrings.get("settings_export_csv", language), icon = Icons.Default.TableChart, onClick = { exportCsvLauncher.launch("satu-sales-export.csv") }, modifier = Modifier.testTag("export_csv_button"))
            }
        }

        item {
            SatuCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = GoldAccent)
                    SatuText(SatuStrings.get("settings_flags_title", language), style = MaterialTheme.typography.titleMedium)
                }
                SatuText(SatuStrings.get("settings_flags_desc", language), style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    SatuText(SatuStrings.get("settings_kill_switch", language), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Switch(checked = flags.globalAiKillSwitch, onCheckedChange = { c -> onUpdateFlags { it.copy(globalAiKillSwitch = c) } }, modifier = Modifier.testTag("flag_kill_switch"))
                }
                FlagStatusRow("AWS Bedrock AI Pilot", flags.awsBedrockEnabled, language, "settings_status_pending")
                FlagStatusRow("Cloud Image Gen", flags.awsImageGenEnabled, language, "settings_status_off")
                FlagStatusRow("MyInvois / e-Invois", flags.myInvoisEnabled, language, "settings_status_off")
                FlagStatusRow("SATU Kids", flags.satuKidsEnabled, language, "settings_status_off")
                FlagStatusRow("Play Billing", flags.billingEnabled, language, "settings_status_off")
            }
        }

        item {
            SatuCard(containerColor = DangerSoft, borderColor = DangerRed.copy(alpha = 0.35f)) {
                SatuText(SatuStrings.get("settings_privacy_title", language), style = MaterialTheme.typography.titleMedium.copy(color = DangerRed, fontWeight = FontWeight.Bold))
                SatuText(SatuStrings.get("settings_privacy_desc", language), style = MaterialTheme.typography.bodySmall)
                SatuPrimaryButton(SatuStrings.get("settings_wipe_btn", language), icon = Icons.Default.DeleteForever, containerColor = DangerRed, onClick = { confirmWipe = true }, modifier = Modifier.testTag("wipe_satu_button"))
            }
        }

        item {
            SatuCard {
                SatuText(SatuStrings.get("settings_support_title", language), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SatuSecondaryButton(SatuStrings.get("settings_email_btn", language), icon = Icons.Default.Email, onClick = { DocumentExporter.openUrl(context, "mailto:moesaffin@gmail.com?subject=SATU%202.0%20Feedback") }, modifier = Modifier.weight(1f))
                    SatuSecondaryButton(SatuStrings.get("settings_web_btn", language), icon = androidx.compose.material.icons.Icons.AutoMirrored.Filled.OpenInNew, onClick = { DocumentExporter.openUrl(context, "https://satu.tgpu.my/") }, modifier = Modifier.weight(1f))
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun FlagStatusRow(label: String, enabled: Boolean, lang: AppLanguage, disabledKey: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        SatuText(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        StatusPill(SatuStrings.get(if (enabled) "settings_status_on" else disabledKey, lang))
    }
}
