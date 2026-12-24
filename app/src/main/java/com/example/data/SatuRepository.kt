package com.example.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class SatuRepository(context: Context? = null, storageDirectory: File? = null) {

    var backupReadFailed: Boolean = false
        private set

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val appDir: File? = (storageDirectory ?: context?.let { File(it.filesDir, "satu_store") })?.apply { mkdirs() }
    private val satuFile: File? = appDir?.let { File(it, "satu_store_v3.json") }
    private val legacyV2File: File? = appDir?.let { File(it, "satu_v2.json") }
    private val flagsFile: File? = appDir?.let { File(it, "satu_flags.json") }

    companion object {
        const val MAX_BACKUP_BYTES = 5 * 1024 * 1024
        const val MAX_BACKUP_RECORDS = 10_000
    }

    @Synchronized
    fun loadSatuBackup(): BackupPayload {
        return try {
            val source = when {
                satuFile?.exists() == true -> satuFile
                legacyV2File?.exists() == true -> legacyV2File
                else -> { backupReadFailed = false; return BackupPayload() }
            }
            json.decodeFromString<BackupPayload>(source.readText(Charsets.UTF_8)).also { backupReadFailed = false }
        } catch (_: Exception) {
            // Never silently replace unreadable local business records with an empty store.
            backupReadFailed = true
            BackupPayload()
        }
    }

    @Synchronized
    fun saveSatuBackup(payload: BackupPayload) {
        val target = satuFile ?: return
        check(!backupReadFailed) { "Existing SATU records could not be read; choose explicit backup restoration before writing." }
        writeAtomically(target, json.encodeToString(payload))
    }

    fun loadFlags(): FeatureFlags {
        return runCatching {
            val f = flagsFile ?: return FeatureFlags()
            if (!f.exists()) return FeatureFlags()
            json.decodeFromString<FeatureFlags>(f.readText(Charsets.UTF_8))
        }.getOrDefault(FeatureFlags())
    }

    fun saveFlags(flags: FeatureFlags) {
        val target = flagsFile ?: return
        writeAtomically(target, json.encodeToString(flags))
    }

    @Synchronized
    fun clearSatuLocalDataOnly() {
        // Called only after the UI's explicit local-data delete confirmation.
        try {
            // Remove the legacy copy first so a failed deletion cannot revive stale records.
            for (f in listOfNotNull(legacyV2File, satuFile)) {
                if (f.exists() && !f.delete()) throw IOException("Local SATU record deletion could not be verified.")
            }
            backupReadFailed = false
        } catch (e: Exception) {
            backupReadFailed = true
            throw e
        }
    }

    fun exportBackupJson(payload: BackupPayload): Result<String> = runCatching {
        validateBackup(payload)
        val pretty = Json { encodeDefaults = true; prettyPrint = true }
        val encoded = pretty.encodeToString(payload)
        if (encoded.toByteArray(Charsets.UTF_8).size > MAX_BACKUP_BYTES) {
            throw IllegalArgumentException("Backup exceeds the 5 MB limit.")
        }
        encoded
    }

    @Synchronized
    fun importBackupJson(raw: String, persistToDisk: Boolean = true): Result<BackupPayload> = runCatching {
        val byteLen = raw.toByteArray(Charsets.UTF_8).size
        if (byteLen > MAX_BACKUP_BYTES) {
            throw IllegalArgumentException("Backup file exceeds the 5 MB safety limit.")
        }
        val decoded = json.decodeFromString<BackupPayload>(raw)
        validateBackup(decoded)
        val deduplicated = deduplicate(decoded)
        val target = satuFile
        if (persistToDisk && target != null) {
            // Atomic rename preserves the original file if writing fails.
            writeAtomically(target, json.encodeToString(deduplicated))
            backupReadFailed = false
        }
        deduplicated
    }

    fun validateBackup(data: BackupPayload) {
        if (data.version !in 1..3) {
            throw IllegalArgumentException("Unsupported backup version: ${data.version}")
        }
        val totalRecords = listOf(data.notes, data.invoices, data.customers, data.products, data.orders, data.expenses)
            .sumOf { it.size.toLong() } + data.notes.sumOf { it.checklist.size.toLong() } +
            data.invoices.sumOf { it.items.size.toLong() } + data.orders.sumOf { it.items.size.toLong() }
        if (totalRecords > MAX_BACKUP_RECORDS) {
            throw IllegalArgumentException("Backup exceeds maximum record limit ($MAX_BACKUP_RECORDS).")
        }
        fun valid(value: Double) = value.isFinite() && value >= 0.0
        fun validItem(item: InvoiceLineItem) = valid(item.qty) && item.qty >= 1.0 && valid(item.unitPrice)
        require(data.notes.all { valid(it.amount) }) { "Invalid note amount." }
        require(data.invoices.all { inv ->
            listOf(inv.qty, inv.unitPrice, inv.discount, inv.delivery, inv.amount, inv.paidAmount).all(::valid) &&
            inv.status in setOf("Paid", "Unpaid") && inv.items.all(::validItem)
        }) { "Invalid invoice record." }
        require(data.products.all { valid(it.unitPrice) && valid(it.unitCost) && it.stockQty >= 0 && it.lowStockThreshold >= 0 }) {
            "Invalid product record."
        }
        require(data.orders.all { valid(it.totalAmount) && it.items.all(::validItem) }) { "Invalid order record." }
        require(data.expenses.all { valid(it.amount) }) { "Invalid expense amount." }
        if (data.lang !in AppLanguage.supportedCodes) {
            throw IllegalArgumentException("Invalid language code: ${data.lang}")
        }
    }

    private fun deduplicate(data: BackupPayload): BackupPayload = data.copy(
        notes = data.notes.distinctBy { it.id },
        invoices = data.invoices.distinctBy { it.id },
        customers = data.customers.distinctBy { it.id },
        products = data.products.distinctBy { it.id },
        orders = data.orders.distinctBy { it.id },
        expenses = data.expenses.distinctBy { it.id }
    )

    fun exportSalesCsv(payload: BackupPayload): String {
        val header = "Type,Reference,Customer,Status,Date,AmountMYR,BalanceDueMYR"
        fun csvText(value: String): String {
            // Prevent spreadsheet formulas in exported free-text fields.
            val leading = value.trimStart()
            val safe = if (leading.firstOrNull() in listOf('=', '+', '-', '@') ||
                value.firstOrNull() in listOf('\t', '\r', '\n')) "'$value" else value
            return "\"" + safe.replace("\"", "\"\"") + "\""
        }
        val rows = payload.invoices.map { inv ->
            listOf(csvText(inv.documentType.name), csvText(inv.displayCode()), csvText(inv.customer),
                csvText(inv.status), csvText(inv.date), MoneyMath.bd(inv.amount).toPlainString(),
                MoneyMath.bd(inv.balanceDue).toPlainString()).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    private fun writeAtomically(target: File, content: String) {
        val parent = target.parentFile ?: throw IOException("Missing SATU storage directory.")
        val temp = File.createTempFile("satu-", ".tmp", parent)
        try {
            FileOutputStream(temp).use { stream ->
                stream.write(content.toByteArray(Charsets.UTF_8))
                stream.flush()
                stream.fd.sync()
            }
            // Same-directory POSIX rename is atomic on Android; on failure keep original bytes.
            if (!temp.renameTo(target)) throw IOException("SATU safe-write failed; original file preserved.")
        } finally {
            temp.delete()
        }
    }
}
