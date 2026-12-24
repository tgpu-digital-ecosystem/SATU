package com.example.ui.satu

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerSoft
import com.example.ui.theme.GoldAccent
import com.example.util.DocumentExporter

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

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            onBuildBackupJson().onSuccess { json ->
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                }.onSuccess { onSetBanner("Sandaran JSON v3 berjaya dieksport.") }
                    .onFailure { onSetBanner("Gagal menulis fail sandaran.") }
            }.onFailure { onSetBanner("Gagal menjana sandaran: ${it.message}") }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use {
                    it.write(onBuildSalesCsv().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess { onSetBanner("CSV jualan berjaya dieksport.") }
                .onFailure { onSetBanner("Gagal menulis CSV.") }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            }.onSuccess { raw ->
                onRestoreBackupJson(raw)
                    .onSuccess { onSetBanner("Sandaran berjaya dipulihkan.") }
                    .onFailure { onSetBanner("Sandaran tidak sah: ${it.message}") }
            }
        }
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            title = { Text("Padam rekod SATU tempatan?") },
            text = {
                Text(
                    "Semua nota, dokumen, pelanggan, produk, pesanan & perbelanjaan SATU pada peranti ini akan dipadam. " +
                        "Identiti TGPU kongsi (jika ada pada pelayan) TIDAK disentuh."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onWipeSatuLocalData()
                        confirmWipe = false
                    },
                    modifier = Modifier.testTag("confirm_wipe_satu_button")
                ) { Text("Padam SATU Sahaja", color = DangerRed) }
            },
            dismissButton = {
                TextButton(onClick = { confirmWipe = false }) { Text("Batal") }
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
                title = when (language) { AppLanguage.MS -> "Tetapan & Profil"; AppLanguage.EN -> "Settings & Profile"; AppLanguage.AR -> "الإعدادات والملف" },
                subtitle = "SATU 2.0.0-alpha.1 · Local-first & PDPA-oriented"
            )
        }

        // Theme & Language
        item {
            SatuCard {
                Text("Paparan & Tema", style = MaterialTheme.typography.titleMedium)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size),
                            modifier = Modifier.heightIn(min = 48.dp).testTag("theme_${mode.name.lowercase()}")
                        ) { Text(mode.name) }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Bahasa aplikasi", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = language == lang,
                            onClick = { onLanguageChange(lang) },
                            label = { Text(lang.shortLabel) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("lang_chip_${lang.code}")
                        )
                    }
                }
                Text(
                    "Dirancang (belum aktif): " + AppLanguage.plannedLanguages.joinToString(", "),
                    style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant)
                )
            }
        }

        // Business Profile (with SSM & Address)
        item {
            SatuCard {
                Text("Profil Perniagaan", style = MaterialTheme.typography.titleMedium)
                SatuField("Nama perniagaan", profile.business, { v -> onUpdateProfile { it.copy(business = v) } })
                SatuField("Pemilik", profile.owner, { v -> onUpdateProfile { it.copy(owner = v) } })
                SatuField("Telefon / WhatsApp", profile.phone, { v -> onUpdateProfile { it.copy(phone = v) } })
                SatuField("No. SSM (pilihan)", profile.ssmNumber, { v -> onUpdateProfile { it.copy(ssmNumber = v) } })
                SatuField("Alamat", profile.address, { v -> onUpdateProfile { it.copy(address = v) } }, singleLine = false)
                SatuField("Kaedah bayaran (DuitNow / Bank)", profile.payment, { v -> onUpdateProfile { it.copy(payment = v) } })
            }
        }

        // Backup, Restore & CSV Export
        item {
            SatuCard {
                Text("Sandaran & Eksport", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SatuPrimaryButton(
                        text = "Eksport JSON",
                        icon = Icons.Default.Download,
                        onClick = { exportJsonLauncher.launch("satu-backup-v3.json") },
                        modifier = Modifier.weight(1f).testTag("export_json_button")
                    )
                    SatuSecondaryButton(
                        text = "Pulih JSON",
                        icon = Icons.Default.Upload,
                        onClick = { importJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f).testTag("import_json_button")
                    )
                }
                SatuSecondaryButton(
                    text = "Eksport CSV Jualan",
                    icon = Icons.Default.TableChart,
                    onClick = { exportCsvLauncher.launch("satu-sales-export.csv") },
                    modifier = Modifier.testTag("export_csv_button")
                )
            }
        }

        // Entitlements, Feature Flags & Founder Admin Kill-Switch (all cloud/paid disabled by default)
        item {
            SatuCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = GoldAccent)
                    Text("Kawalan Ciri & Langganan (Alpha)", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    "Pelan semasa: Percuma (Offline-First). Tiada caj automatik. Semua ciri awan/berbayar dinyahaktifkan secara lalai.",
                    style = MaterialTheme.typography.bodySmall.copy(color = cs.onSurfaceVariant)
                )
                FlagSwitchRow(
                    label = "Global AI Kill-Switch (Founder)",
                    checked = flags.globalAiKillSwitch,
                    onCheckedChange = { c -> onUpdateFlags { it.copy(globalAiKillSwitch = c) } },
                    testTag = "flag_kill_switch"
                )
                FlagReadOnlyRow("AWS Bedrock AI Pilot", flags.awsBedrockEnabled, "Menunggu kelulusan")
                FlagReadOnlyRow("Penjanaan Imej Awan", flags.awsImageGenEnabled, "Dinyahaktifkan")
                FlagReadOnlyRow("MyInvois / e-Invois LHDN", flags.myInvoisEnabled, "Dinyahaktifkan")
                FlagReadOnlyRow("SATU Kids (berasingan)", flags.satuKidsEnabled, "Dinyahaktifkan")
                FlagReadOnlyRow("Billing / Play Subscriptions", flags.billingEnabled, "Dinyahaktifkan")
            }
        }

        // PDPA / Privacy & Isolated Wipe
        item {
            SatuCard(containerColor = DangerSoft, borderColor = DangerRed.copy(alpha = 0.35f)) {
                Text("Privasi, PDPA & Padam Data SATU", style = MaterialTheme.typography.titleMedium.copy(color = DangerRed, fontWeight = FontWeight.Bold))
                Text(
                    "Semua data disimpan secara tempatan pada peranti ini (android:allowBackup=false). " +
                        "Memadam data SATU hanya membuang rekod SATU tempatan tanpa menjejaskan identiti TGPU kongsi.",
                    style = MaterialTheme.typography.bodySmall
                )
                SatuPrimaryButton(
                    text = "Padam Data SATU Tempatan Sahaja",
                    icon = Icons.Default.DeleteForever,
                    containerColor = DangerRed,
                    onClick = { confirmWipe = true },
                    modifier = Modifier.testTag("wipe_satu_button")
                )
            }
        }

        // Support
        item {
            SatuCard {
                Text("Bantuan & Maklum Balas", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SatuSecondaryButton(
                        text = "Email TGPU",
                        icon = Icons.Default.Email,
                        onClick = { DocumentExporter.openUrl(context, "mailto:moesaffin@gmail.com?subject=SATU%202.0%20Feedback") },
                        modifier = Modifier.weight(1f)
                    )
                    SatuSecondaryButton(
                        text = "Laman Web",
                        icon = Icons.Default.OpenInNew,
                        onClick = { DocumentExporter.openUrl(context, "https://satu.tgpu.my/") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun FlagSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, testTag: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
    }
}

@Composable
private fun FlagReadOnlyRow(label: String, enabled: Boolean, statusNote: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        StatusPill(text = if (enabled) "AKTIF" else statusNote)
    }
}
