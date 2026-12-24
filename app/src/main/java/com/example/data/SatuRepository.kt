package com.example.data

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class SatuRepository(context: Context? = null) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val appDir: File? = context?.let { File(it.filesDir, "satu_store").apply { mkdirs() } }
    private val satuFile: File? = appDir?.let { File(it, "satu_store_v3.json") }
    private val legacyV2File: File? = appDir?.let { File(it, "satu_v2.json") }
    private val flagsFile: File? = appDir?.let { File(it, "satu_flags.json") }

    companion object {
        const val MAX_BACKUP_BYTES = 5 * 1024 * 1024
        const val MAX_BACKUP_RECORDS = 10_000
    }

    fun loadSatuBackup(): BackupPayload {
        return runCatching {
            val source = when {
                satuFile?.exists() == true -> satuFile
                legacyV2File?.exists() == true -> legacyV2File
                else -> return BackupPayload()
            }
            json.decodeFromString<BackupPayload>(source.readText(Charsets.UTF_8))
        }.getOrDefault(BackupPayload())
    }

    fun saveSatuBackup(payload: BackupPayload) {
        val target = satuFile ?: return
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

    fun clearSatuLocalDataOnly() {
        satuFile?.delete()
        legacyV2File?.delete()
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
            val previous = if (target.exists()) target.readText(Charsets.UTF_8) else null
            try {
                writeAtomically(target, json.encodeToString(deduplicated))
            } catch (e: Exception) {
                if (previous != null) runCatching { writeAtomically(target, previous) }
                throw e
            }
        }
        deduplicated
    }

    fun validateBackup(data: BackupPayload) {
        if (data.version !in 1..3) {
            throw IllegalArgumentException("Unsupported backup version: ${data.version}")
        }
        val totalRecords = data.notes.size + data.invoices.size + data.customers.size + data.products.size + data.orders.size + data.expenses.size
        if (totalRecords > MAX_BACKUP_RECORDS) {
            throw IllegalArgumentException("Backup exceeds maximum record limit ($MAX_BACKUP_RECORDS).")
        }
        if (data.notes.any { !it.amount.isFinite() }) {
            throw IllegalArgumentException("Invalid note amount.")
        }
        if (data.invoices.any { inv ->
                !inv.amount.isFinite() ||
                    (inv.status != "Paid" && inv.status != "Unpaid") ||
                    inv.items.any { !it.qty.isFinite() || it.qty < 1.0 || !it.unitPrice.isFinite() || it.unitPrice < 0.0 }
            }
        ) {
            throw IllegalArgumentException("Invalid invoice record.")
        }
        if (data.lang != "ms" && data.lang != "en" && data.lang != "ar") {
            throw IllegalArgumentException("Invalid language code.")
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
        val rows = payload.invoices.map { inv ->
            val safeCustomer = inv.customer.replace("\"", "\"\"")
            "${inv.documentType.name},${inv.displayCode()},\"$safeCustomer\",${inv.status},${inv.date},${"%.2f".format(inv.amount)},${"%.2f".format(inv.balanceDue)}"
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    private fun writeAtomically(target: File, content: String) {
        val temp = File(target.parentFile, "${target.name}.tmp")
        temp.writeText(content, Charsets.UTF_8)
        if (!temp.renameTo(target)) {
            target.writeText(content, Charsets.UTF_8)
            temp.delete()
        }
    }
}
