package io.github.prateekthakur272.paperlite.data.backup

import android.app.Application
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.provider.OpenableColumns
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import io.github.prateekthakur272.paperlite.domain.markdown.NoteMarkdownCodec
import io.github.prateekthakur272.paperlite.domain.markdown.RichBlockType
import io.github.prateekthakur272.paperlite.domain.model.ContentBlock
import io.github.prateekthakur272.paperlite.domain.model.ContentBlockType
import io.github.prateekthakur272.paperlite.domain.model.Document
import io.github.prateekthakur272.paperlite.domain.model.Reminder
import io.github.prateekthakur272.paperlite.domain.reminder.ReminderScheduler
import io.github.prateekthakur272.paperlite.domain.repository.DocumentRepository
import io.github.prateekthakur272.paperlite.domain.repository.ReminderRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

data class TransferResult(
    val success: Boolean,
    val message: String
)

enum class NoteExportFormat(
    val label: String,
    val extension: String,
    val mimeType: String,
    val description: String
) {
    PDF("PDF Document", "pdf", "application/pdf", "Formatted printable document"),
    MARKDOWN("Markdown (Obsidian)", "md", "text/markdown", "Portable .md with YAML frontmatter"),
    HTML("HTML Page", "html", "text/html", "Self-contained styled web page"),
    PLAIN_TEXT("Plain Text", "txt", "text/plain", "Simple readable text file")
}

@Singleton
class NoteTransferManager @Inject constructor(
    private val context: Application,
    private val documentRepository: DocumentRepository,
    private val reminderRepository: ReminderRepository,
    private val reminderScheduler: ReminderScheduler
) {

    // ---------------------------------------------------------------------------
    // Export: Full Paperlite Archive (.paperlite.zip)
    // ---------------------------------------------------------------------------

    suspend fun exportPaperliteArchive(targetUri: Uri): TransferResult = withContext(Dispatchers.IO) {
        runCatching {
            val docs = documentRepository.getDocuments().first()
            val reminders = reminderRepository.getReminders().first()

            val manifest = JSONObject().apply {
                put("format", "paperlite-backup")
                put("schemaVersion", 1)
                put("exportedAt", System.currentTimeMillis())

                val docsArr = JSONArray()
                val attachmentsToPack = linkedMapOf<String, File>()

                docs.forEach { doc ->
                    val dObj = JSONObject().apply {
                        put("id", doc.id)
                        put("title", doc.title)
                        put("isPinned", doc.isPinned)
                        put("colorKey", doc.colorKey ?: JSONObject.NULL)
                        put("reminderAt", doc.reminderAt ?: JSONObject.NULL)
                        put("reminderTitle", doc.reminderTitle ?: JSONObject.NULL)
                        put("reminderDescription", doc.reminderDescription ?: JSONObject.NULL)
                        put("createdAt", doc.createdAt)
                        put("updatedAt", doc.updatedAt)

                        val blocksArr = JSONArray()
                        doc.blocks.forEachIndexed { idx, block ->
                            var storedData = block.data
                            if (block.type == ContentBlockType.IMAGE) {
                                val srcFile = File(block.data)
                                if (srcFile.exists()) {
                                    val entryName = "attachments/${srcFile.name}"
                                    attachmentsToPack[entryName] = srcFile
                                    storedData = entryName
                                }
                            }
                            blocksArr.put(
                                JSONObject().apply {
                                    put("id", block.id)
                                    put("type", block.type.name)
                                    put("data", storedData)
                                    put("orderIndex", idx)
                                    put("createdAt", block.createdAt)
                                    put("updatedAt", block.updatedAt)
                                }
                            )
                        }
                        put("blocks", blocksArr)
                    }
                    docsArr.put(dObj)
                }
                put("documents", docsArr)

                val remArr = JSONArray()
                reminders.forEach { r ->
                    remArr.put(
                        JSONObject().apply {
                            put("id", r.id)
                            put("title", r.title)
                            put("description", r.description ?: JSONObject.NULL)
                            put("triggerAt", r.triggerAt)
                            put("isCompleted", r.isCompleted)
                            put("documentId", r.documentId ?: JSONObject.NULL)
                            put("createdAt", r.createdAt)
                            put("updatedAt", r.updatedAt)
                        }
                    )
                }
                put("reminders", remArr)

                val output = context.contentResolver.openOutputStream(targetUri)
                    ?: error("Unable to open output stream")
                ZipOutputStream(output.buffered()).use { zip ->
                    zip.putNextEntry(ZipEntry("manifest.json"))
                    zip.write(toString(2).toByteArray(Charsets.UTF_8))
                    zip.closeEntry()

                    attachmentsToPack.forEach { (entryName, file) ->
                        zip.putNextEntry(ZipEntry(entryName))
                        FileInputStream(file).use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                }
            }

            TransferResult(
                success = true,
                message = "Exported ${docs.size} note(s) and ${reminders.size} reminder(s)"
            )
        }.getOrElse { e ->
            TransferResult(false, "Export failed: ${e.message ?: "Unknown error"}")
        }
    }

    // ---------------------------------------------------------------------------
    // Export: Single Note (PDF / Markdown / HTML / Plain Text)
    // ---------------------------------------------------------------------------

    suspend fun exportNote(
        document: Document,
        format: NoteExportFormat,
        targetUri: Uri
    ): TransferResult = withContext(Dispatchers.IO) {
        runCatching {
            val out = context.contentResolver.openOutputStream(targetUri)
                ?: error("Unable to open output stream")
            out.use { stream ->
                when (format) {
                    NoteExportFormat.MARKDOWN -> {
                        stream.write(buildMarkdownWithFrontmatter(document).toByteArray(Charsets.UTF_8))
                    }
                    NoteExportFormat.PLAIN_TEXT -> {
                        stream.write(buildPlainText(document).toByteArray(Charsets.UTF_8))
                    }
                    NoteExportFormat.HTML -> {
                        stream.write(buildHtml(document).toByteArray(Charsets.UTF_8))
                    }
                    NoteExportFormat.PDF -> {
                        writePdf(document, stream)
                    }
                }
            }
            TransferResult(true, "Exported as ${format.label}")
        }.getOrElse { e ->
            TransferResult(false, "Export failed: ${e.message ?: "Unknown error"}")
        }
    }

    private fun buildMarkdownWithFrontmatter(doc: Document): String = buildString {
        appendLine("---")
        appendLine("title: \"${doc.title.replace("\"", "\\\"")}\"")
        appendLine("pinned: ${doc.isPinned}")
        doc.colorKey?.let { appendLine("color: $it") }
        val tags = doc.tags
        if (tags.isNotEmpty()) {
            appendLine("tags: [${tags.joinToString(", ") { it.removePrefix("#") }}]")
        }
        appendLine("created: ${isoDate(doc.createdAt)}")
        appendLine("updated: ${isoDate(doc.updatedAt)}")
        doc.reminderAt?.let { appendLine("reminder: ${isoDate(it)}") }
        appendLine("---")
        appendLine()
        if (doc.title.isNotBlank()) {
            appendLine("# ${doc.title}")
            appendLine()
        }
        append(doc.combinedMarkdown.trim())
        appendLine()
    }

    private fun buildPlainText(doc: Document): String = buildString {
        if (doc.title.isNotBlank()) {
            appendLine(doc.title)
            appendLine("=".repeat(doc.title.length.coerceAtMost(40)))
            appendLine()
        }
        val parsed = NoteMarkdownCodec.parse(doc.combinedMarkdown)
        parsed.forEach { block ->
            val indent = "  ".repeat(block.indent)
            when (block.type) {
                RichBlockType.TODO -> appendLine("$indent[${if (block.checked) "x" else " "}] ${block.text}")
                RichBlockType.BULLET -> appendLine("$indent• ${block.text}")
                RichBlockType.NUMBER -> appendLine("$indent- ${block.text}")
                RichBlockType.QUOTE -> appendLine("> ${block.text}")
                RichBlockType.CODE -> {
                    appendLine("---")
                    appendLine(block.text)
                    appendLine("---")
                }
                else -> appendLine(block.text)
            }
        }
    }.trimEnd()

    private fun buildHtml(doc: Document): String = buildString {
        fun esc(s: String) = s
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")

        appendLine("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">")
        appendLine("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
        appendLine("<title>${esc(doc.title.ifBlank { "Untitled" })}</title>")
        appendLine(
            "<style>body{font-family:system-ui,-apple-system,sans-serif;max-width:720px;margin:2rem auto;padding:0 1rem;line-height:1.6;color:#1c1b1b;background:#fcf8f8}" +
                "h1{color:#316736}blockquote{border-left:4px solid #316736;margin:1rem 0;padding:.25rem 1rem;color:#444748;font-style:italic}" +
                "pre{background:#eef1ec;padding:1rem;border-radius:8px;overflow-x:auto}ul{padding-left:1.5rem}.done{text-decoration:line-through;color:#666}</style>"
        )
        appendLine("</head><body>")
        if (doc.title.isNotBlank()) appendLine("<h1>${esc(doc.title)}</h1>")
        val blocks = NoteMarkdownCodec.parse(doc.combinedMarkdown)
        blocks.forEach { b ->
            when (b.type) {
                RichBlockType.H1 -> appendLine("<h1>${esc(b.text)}</h1>")
                RichBlockType.H2 -> appendLine("<h2>${esc(b.text)}</h2>")
                RichBlockType.QUOTE -> appendLine("<blockquote>${esc(b.text)}</blockquote>")
                RichBlockType.CODE -> appendLine("<pre><code>${esc(b.text)}</code></pre>")
                RichBlockType.TODO -> {
                    val cls = if (b.checked) " class=\"done\"" else ""
                    val check = if (b.checked) "☑" else "☐"
                    appendLine("<p$cls>$check ${esc(b.text)}</p>")
                }
                RichBlockType.BULLET -> appendLine("<p>• ${esc(b.text)}</p>")
                RichBlockType.NUMBER -> appendLine("<p>1. ${esc(b.text)}</p>")
                RichBlockType.PARAGRAPH -> {
                    if (b.text.isBlank()) appendLine("<br>")
                    else appendLine("<p>${esc(b.text)}</p>")
                }
            }
        }
        appendLine("</body></html>")
    }

    private fun writePdf(doc: Document, stream: java.io.OutputStream) {
        val pageWidth = 595 // A4 width in pt
        val pageHeight = 842 // A4 height in pt
        val margin = 48
        val contentWidth = pageWidth - (margin * 2)

        val pdf = PdfDocument()
        var pageNumber = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
        var y = margin.toFloat()

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - margin) {
                pdf.finishPage(page)
                pageNumber++
                page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                y = margin.toFloat()
            }
        }

        fun drawWrapped(text: String, paint: TextPaint, extraSpace: Float, indent: Int = 0) {
            if (text.isEmpty()) {
                y += 10f
                return
            }
            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, paint, (contentWidth - indent).coerceAtLeast(100))
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(4f, 1.0f)
                .build()
            ensureSpace(layout.height.toFloat() + extraSpace)
            page.canvas.save()
            page.canvas.translate(margin.toFloat() + indent, y)
            layout.draw(page.canvas)
            page.canvas.restore()
            y += layout.height + extraSpace
        }

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.rgb(0x31, 0x67, 0x36)
        }
        val h1Paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.BLACK
        }
        val h2Paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.DKGRAY
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 11.5f
            color = android.graphics.Color.rgb(0x22, 0x22, 0x22)
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9.5f
            color = android.graphics.Color.GRAY
        }
        val codePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 10f
            typeface = Typeface.MONOSPACE
            color = android.graphics.Color.rgb(0x24, 0x29, 0x2F)
        }

        drawWrapped(doc.title.ifBlank { "Untitled" }, titlePaint, 6f)
        drawWrapped(
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(doc.updatedAt)),
            metaPaint,
            16f
        )

        val blocks = NoteMarkdownCodec.parse(doc.combinedMarkdown)
        var numIdx = 0
        blocks.forEach { b ->
            val indentPx = b.indent * 18
            when (b.type) {
                RichBlockType.H1 -> { numIdx = 0; drawWrapped(b.text, h1Paint, 8f) }
                RichBlockType.H2 -> { numIdx = 0; drawWrapped(b.text, h2Paint, 6f) }
                RichBlockType.BULLET -> { numIdx = 0; drawWrapped("• ${b.text}", bodyPaint, 4f, indentPx) }
                RichBlockType.NUMBER -> {
                    numIdx++
                    drawWrapped("$numIdx. ${b.text}", bodyPaint, 4f, indentPx)
                }
                RichBlockType.TODO -> {
                    numIdx = 0
                    val prefix = if (b.checked) "[x] " else "[ ] "
                    drawWrapped(prefix + b.text, bodyPaint, 4f, indentPx)
                }
                RichBlockType.QUOTE -> { numIdx = 0; drawWrapped("| ${b.text}", h2Paint, 6f, 12) }
                RichBlockType.CODE -> { numIdx = 0; drawWrapped(b.text, codePaint, 8f, 12) }
                RichBlockType.PARAGRAPH -> { numIdx = 0; drawWrapped(b.text, bodyPaint, 5f) }
            }
        }

        pdf.finishPage(page)
        pdf.writeTo(stream)
        pdf.close()
    }

    // ---------------------------------------------------------------------------
    // Import: Paperlite Archive (.paperlite.zip)
    // ---------------------------------------------------------------------------

    suspend fun importPaperliteArchive(sourceUri: Uri): TransferResult = withContext(Dispatchers.IO) {
        runCatching {
            val tempDir = File(context.cacheDir, "paperlite_import_${UUID.randomUUID()}").apply { mkdirs() }
            try {
                val input = context.contentResolver.openInputStream(sourceUri)
                    ?: error("Unable to open backup file")
                var manifestJson: String? = null
                val extractedFiles = mutableMapOf<String, File>()

                ZipInputStream(input.buffered()).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        if (!entry.isDirectory) {
                            val name = entry.name
                            if (name == "manifest.json") {
                                manifestJson = zip.bufferedReader(Charsets.UTF_8).readText()
                            } else if (name.startsWith("attachments/")) {
                                val safeName = File(name).name
                                val outFile = File(tempDir, safeName)
                                FileOutputStream(outFile).use { zip.copyTo(it) }
                                extractedFiles[name] = outFile
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }

                val manifestText = manifestJson ?: error("Invalid backup: missing manifest.json")
                val root = JSONObject(manifestText)
                val docsArr = root.optJSONArray("documents") ?: JSONArray()
                val remArr = root.optJSONArray("reminders") ?: JSONArray()

                // Copy attachments into app-private filesDir
                val restoredPaths = mutableMapOf<String, String>()
                extractedFiles.forEach { (entryName, tempFile) ->
                    val dest = File(context.filesDir, "${UUID.randomUUID()}_${tempFile.name}")
                    tempFile.copyTo(dest, overwrite = true)
                    restoredPaths[entryName] = dest.absolutePath
                }

                var importedDocs = 0
                val now = System.currentTimeMillis()
                for (i in 0 until docsArr.length()) {
                    val dObj = docsArr.getJSONObject(i)
                    val docId = dObj.optString("id").ifBlank { UUID.randomUUID().toString() }
                    val blocksArr = dObj.optJSONArray("blocks") ?: JSONArray()
                    val blocks = mutableListOf<ContentBlock>()
                    for (j in 0 until blocksArr.length()) {
                        val bObj = blocksArr.getJSONObject(j)
                        val typeStr = bObj.optString("type", ContentBlockType.TEXT.name)
                        val type = ContentBlockType.entries.firstOrNull { it.name == typeStr }
                            ?: ContentBlockType.TEXT
                        val rawData = bObj.optString("data")
                        val resolvedData = if (type == ContentBlockType.IMAGE) {
                            restoredPaths[rawData] ?: rawData
                        } else {
                            rawData
                        }
                        blocks.add(
                            ContentBlock(
                                id = bObj.optString("id").ifBlank { UUID.randomUUID().toString() },
                                type = type,
                                data = resolvedData,
                                orderIndex = bObj.optInt("orderIndex", j),
                                createdAt = bObj.optLong("createdAt", now),
                                updatedAt = bObj.optLong("updatedAt", now)
                            )
                        )
                    }
                    val doc = Document(
                        id = docId,
                        title = dObj.optString("title"),
                        blocks = blocks,
                        isPinned = dObj.optBoolean("isPinned", false),
                        colorKey = if (dObj.isNull("colorKey")) null else dObj.optString("colorKey"),
                        reminderAt = if (dObj.isNull("reminderAt")) null else dObj.optLong("reminderAt"),
                        reminderTitle = if (dObj.isNull("reminderTitle")) null else dObj.optString("reminderTitle"),
                        reminderDescription = if (dObj.isNull("reminderDescription")) null else dObj.optString("reminderDescription"),
                        createdAt = dObj.optLong("createdAt", now),
                        updatedAt = dObj.optLong("updatedAt", now)
                    )
                    documentRepository.saveDocumentWithBlocks(doc)
                    if (doc.reminderAt != null && doc.reminderAt > now) {
                        reminderScheduler.schedule(
                            alarmId = "note_${doc.id}",
                            title = doc.reminderTitle ?: doc.title,
                            preview = doc.reminderDescription ?: doc.plainPreview,
                            triggerAtMillis = doc.reminderAt,
                            targetDocumentId = doc.id
                        )
                    }
                    importedDocs++
                }

                var importedReminders = 0
                for (i in 0 until remArr.length()) {
                    val rObj = remArr.getJSONObject(i)
                    val rem = Reminder(
                        id = rObj.optString("id").ifBlank { UUID.randomUUID().toString() },
                        title = rObj.optString("title").ifBlank { "Reminder" },
                        description = if (rObj.isNull("description")) null else rObj.optString("description"),
                        triggerAt = rObj.optLong("triggerAt", now),
                        isCompleted = rObj.optBoolean("isCompleted", false),
                        documentId = if (rObj.isNull("documentId")) null else rObj.optString("documentId"),
                        createdAt = rObj.optLong("createdAt", now),
                        updatedAt = rObj.optLong("updatedAt", now)
                    )
                    reminderRepository.upsertReminder(rem)
                    if (!rem.isCompleted && rem.triggerAt > now) {
                        reminderScheduler.schedule(
                            alarmId = "rem_${rem.id}",
                            title = rem.title,
                            preview = rem.description.orEmpty(),
                            triggerAtMillis = rem.triggerAt,
                            targetDocumentId = rem.documentId
                        )
                    }
                    importedReminders++
                }

                TransferResult(
                    success = true,
                    message = "Restored $importedDocs note(s) and $importedReminders reminder(s)"
                )
            } finally {
                tempDir.deleteRecursively()
            }
        }.getOrElse { e ->
            TransferResult(false, "Import failed: ${e.message ?: "Invalid backup file"}")
        }
    }

    // ---------------------------------------------------------------------------
    // Import: Obsidian / Markdown (.md) & Plain Text (.txt)
    // ---------------------------------------------------------------------------

    suspend fun importMarkdownFiles(uris: List<Uri>): TransferResult = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext TransferResult(false, "No files selected")
        var imported = 0
        uris.forEach { uri ->
            runCatching {
                val displayName = resolveDisplayName(uri)
                val fallbackTitle = displayName
                    .substringBeforeLast('.')
                    .replace('_', ' ')
                    .trim()
                val raw = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.readText()
                    ?: return@runCatching

                val (meta, body) = splitFrontmatter(raw)
                val title = meta["title"]?.trim()?.trim('"')?.ifBlank { null }
                    ?: fallbackTitle.ifBlank { "Imported note" }
                val pinned = meta["pinned"]?.equals("true", ignoreCase = true) ?: false
                val colorKey = meta["color"]?.trim()?.takeIf { it.isNotBlank() }

                val cleanedBody = body.trimStart().let { b ->
                    if (b.startsWith("# $title\n")) b.removePrefix("# $title\n").trimStart()
                    else b
                }

                val now = System.currentTimeMillis()
                val doc = Document(
                    id = UUID.randomUUID().toString(),
                    title = title,
                    blocks = listOf(ContentBlock(type = ContentBlockType.TEXT, data = cleanedBody)),
                    isPinned = pinned,
                    colorKey = colorKey,
                    createdAt = now,
                    updatedAt = now
                )
                documentRepository.saveDocumentWithBlocks(doc)
                imported++
            }
        }
        if (imported > 0) {
            TransferResult(true, "Imported $imported note(s)")
        } else {
            TransferResult(false, "Could not import selected file(s)")
        }
    }

    private fun splitFrontmatter(raw: String): Pair<Map<String, String>, String> {
        val normalized = raw.replace("\r\n", "\n")
        if (!normalized.startsWith("---\n")) return emptyMap<String, String>() to normalized
        val endIdx = normalized.indexOf("\n---\n", startIndex = 4)
        if (endIdx < 0) return emptyMap<String, String>() to normalized

        val yaml = normalized.substring(4, endIdx)
        val body = normalized.substring(endIdx + 5)
        val map = mutableMapOf<String, String>()
        yaml.lines().forEach { line ->
            val colon = line.indexOf(':')
            if (colon > 0) {
                val key = line.substring(0, colon).trim().lowercase()
                val value = line.substring(colon + 1).trim()
                map[key] = value
            }
        }
        return map to body
    }

    private fun resolveDisplayName(uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx) ?: "note.md"
                }
            }
        return uri.lastPathSegment ?: "note.md"
    }

    private fun isoDate(ms: Long): String =
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date(ms))
}
