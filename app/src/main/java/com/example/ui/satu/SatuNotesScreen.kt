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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GoldAccent
import com.example.util.Formatters

@Composable
fun SatuNotesScreen(
    language: AppLanguage,
    notes: List<OrderNote>,
    onAddNote: (NoteCategory) -> Unit,
    onUpdateNote: (Long, (OrderNote) -> OrderNote) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onCreateInvoice: (OrderNote) -> Unit,
    onAiAnalyzeNote: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = MaterialTheme.colorScheme
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<NoteCategory?>(null) }
    var showArchived by remember { mutableStateOf(false) }

    val filtered = remember(notes, search, selectedCategory, showArchived) {
        notes.filter { n ->
            n.archived == showArchived &&
                (selectedCategory == null || n.category == selectedCategory) &&
                (search.isBlank() ||
                    n.name.contains(search, true) ||
                    n.detail.contains(search, true) ||
                    n.tags.any { it.contains(search, true) })
        }.sortedWith(compareByDescending<OrderNote> { it.pinned }.thenByDescending { it.createdAtMillis })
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
                title = when (language) { AppLanguage.MS -> "Nota"; AppLanguage.EN -> "Notes"; AppLanguage.AR -> "ملاحظات" },
                subtitle = when (language) {
                    AppLanguage.MS -> "Kategori, tag, pin, arkib, senarai semak & ringkasan AI tanpa ubah nota asal."
                    AppLanguage.EN -> "Categories, tags, pin, archive, checklists & AI summaries preserving original notes."
                    AppLanguage.AR -> "تصنيفات ووسوم وتثبيت وأرشفة وقوائم تحقق وملخصات ذكية دون تغيير الأصل."
                }
            )
            SatuField(
                label = when (language) { AppLanguage.MS -> "Cari nota atau tag"; AppLanguage.EN -> "Search notes or tags"; AppLanguage.AR -> "ابحث في الملاحظات" },
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.testTag("notes_search_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                SatuPrimaryButton(
                    text = when (language) { AppLanguage.MS -> "Nota baharu"; AppLanguage.EN -> "New note"; AppLanguage.AR -> "ملاحظة جديدة" },
                    icon = Icons.Default.Add,
                    onClick = { onAddNote(selectedCategory ?: NoteCategory.ORDER) },
                    modifier = Modifier.weight(1f).testTag("add_note_button")
                )
                FilterChip(
                    selected = showArchived,
                    onClick = { showArchived = !showArchived },
                    label = { Text(if (showArchived) "Arkib" else "Aktif") },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("notes_archive_toggle")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(when (language) { AppLanguage.MS -> "Semua"; AppLanguage.EN -> "All"; AppLanguage.AR -> "الكل" }) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                items(NoteCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label(language)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                SatuCard {
                    Text(
                        text = when (language) {
                            AppLanguage.MS -> "Tiada nota ditemui. Tekan 'Nota baharu' untuk mula merekod pesanan atau idea."
                            AppLanguage.EN -> "No notes found. Tap 'New note' to start recording orders or ideas."
                            AppLanguage.AR -> "لا توجد ملاحظات. اضغط 'ملاحظة جديدة' للبدء."
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurfaceVariant)
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { note ->
            NoteEditorCard(
                note = note,
                language = language,
                onUpdate = { fn -> onUpdateNote(note.id, fn) },
                onDelete = { onDeleteNote(note.id) },
                onCreateInvoice = { onCreateInvoice(note) },
                onAiAnalyze = {
                    val prompt = "${note.name} ${note.detail} ${if (note.amount > 0) "RM${note.amount}" else ""}".trim()
                    onAiAnalyzeNote(prompt)
                }
            )
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun NoteEditorCard(
    note: OrderNote,
    language: AppLanguage,
    onUpdate: ((OrderNote) -> OrderNote) -> Unit,
    onDelete: () -> Unit,
    onCreateInvoice: () -> Unit,
    onAiAnalyze: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var amountText by remember(note.id) { mutableStateOf(if (note.amount > 0) note.amount.toString() else "") }
    var tagInput by remember(note.id) { mutableStateOf("") }
    var checkInput by remember(note.id) { mutableStateOf("") }
    var expanded by remember(note.id) { mutableStateOf(false) }

    SatuCard(
        borderColor = if (note.pinned) GoldAccent else cs.outline
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusPill(text = note.category.label(language))
                if (note.pinned) {
                    StatusPill(text = "PIN", containerColor = GoldAccent.copy(alpha = 0.2f), contentColor = GoldAccent)
                }
            }
            Row {
                IconButton(onClick = { onUpdate { it.copy(pinned = !it.pinned) } }, modifier = Modifier.testTag("pin_note_${note.id}")) {
                    Icon(Icons.Default.PushPin, contentDescription = "Pin", tint = if (note.pinned) GoldAccent else cs.onSurfaceVariant)
                }
                IconButton(onClick = { onUpdate { it.copy(archived = !it.archived) } }, modifier = Modifier.testTag("archive_note_${note.id}")) {
                    Icon(if (note.archived) Icons.Default.Unarchive else Icons.Default.Archive, contentDescription = "Archive", tint = cs.onSurfaceVariant)
                }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = "Toggle details")
                }
            }
        }

        SatuField(
            label = when (language) { AppLanguage.MS -> "Tajuk / Pelanggan"; AppLanguage.EN -> "Title / Customer"; AppLanguage.AR -> "العنوان / العميل" },
            value = note.name,
            onValueChange = { v -> onUpdate { it.copy(name = v) } }
        )
        SatuField(
            label = when (language) { AppLanguage.MS -> "Butiran nota"; AppLanguage.EN -> "Note details"; AppLanguage.AR -> "التفاصيل" },
            value = note.detail,
            onValueChange = { v -> onUpdate { it.copy(detail = v) } },
            singleLine = false
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SatuField(
                label = "RM",
                value = amountText,
                onValueChange = { v ->
                    amountText = v
                    onUpdate { it.copy(amount = MoneyMath.toDouble(MoneyMath.bd(v))) }
                },
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
            SatuField(
                label = when (language) { AppLanguage.MS -> "Peringatan"; AppLanguage.EN -> "Reminder"; AppLanguage.AR -> "تذكير" },
                value = note.reminderLabel,
                onValueChange = { v -> onUpdate { it.copy(reminderLabel = v) } },
                placeholder = "Sabtu 9AM",
                modifier = Modifier.weight(1f)
            )
        }

        if (expanded) {
            SatuField(
                label = when (language) { AppLanguage.MS -> "Telefon"; AppLanguage.EN -> "Phone"; AppLanguage.AR -> "الهاتف" },
                value = note.phone,
                onValueChange = { v -> onUpdate { it.copy(phone = v) } },
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone
            )
            // Category selector
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(NoteCategory.entries) { cat ->
                    FilterChip(
                        selected = note.category == cat,
                        onClick = { onUpdate { it.copy(category = cat) } },
                        label = { Text(cat.label(language)) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
            // Tags
            if (note.tags.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(note.tags) { tag ->
                        AssistChip(
                            onClick = { onUpdate { it.copy(tags = it.tags - tag) } },
                            label = { Text("#$tag ×") },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                SatuField(label = "Tag", value = tagInput, onValueChange = { tagInput = it }, modifier = Modifier.weight(1f))
                FilledTonalButton(
                    onClick = {
                        val cleaned = tagInput.trim().removePrefix("#")
                        if (cleaned.isNotBlank() && cleaned !in note.tags) {
                            onUpdate { it.copy(tags = it.tags + cleaned) }
                        }
                        tagInput = ""
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("+") }
            }
            // Checklist items
            Text("Checklist", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            note.checklist.forEach { entry ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Checkbox(
                        checked = entry.done,
                        onCheckedChange = { checked ->
                            onUpdate { n -> n.copy(checklist = n.checklist.map { if (it.id == entry.id) it.copy(done = checked) else it }) }
                        }
                    )
                    Text(entry.text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    IconButton(onClick = {
                        onUpdate { n -> n.copy(checklist = n.checklist.filterNot { it.id == entry.id }) }
                    }) { Icon(Icons.Default.Close, contentDescription = "Remove item") }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                SatuField(label = "Item semak", value = checkInput, onValueChange = { checkInput = it }, modifier = Modifier.weight(1f))
                FilledTonalButton(
                    onClick = {
                        if (checkInput.isNotBlank()) {
                            onUpdate { it.copy(checklist = it.checklist + ChecklistEntry(System.currentTimeMillis(), checkInput.trim())) }
                            checkInput = ""
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("+") }
            }
        }

        if (note.amount > 0) {
            Text(
                text = Formatters.money(note.amount),
                style = MaterialTheme.typography.titleMedium.copy(color = cs.primary, fontWeight = FontWeight.Bold)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            SatuSecondaryButton(
                text = when (language) { AppLanguage.MS -> "Ke Invoice"; AppLanguage.EN -> "To Invoice"; AppLanguage.AR -> "لفاتورة" },
                icon = Icons.Default.Receipt,
                onClick = onCreateInvoice,
                modifier = Modifier.weight(1f).testTag("note_to_invoice_${note.id}")
            )
            OutlinedButton(
                onClick = onAiAnalyze,
                modifier = Modifier.heightIn(min = 48.dp).testTag("note_ai_summary_${note.id}")
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "AI Summarize", tint = GoldAccent)
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_note_${note.id}")
            ) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = DangerRed)
            }
        }
    }
}
