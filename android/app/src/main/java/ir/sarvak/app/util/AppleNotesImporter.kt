package ir.sarvak.app.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.text.Html
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipInputStream

data class ParsedAppleNote(
    val title: String,
    val body: String,
    val mediaType: String? = null,
    val mediaUuid: String? = null,
    val mediaLocalPath: String? = null,
    val mediaName: String? = null
)

object AppleNotesImporter {

    fun cleanHtmlToText(rawHtml: String): String {
        val withChecks = rawHtml
            .replace(Regex("<input[^>]*checked[^>]*>", RegexOption.IGNORE_CASE), "☑ ")
            .replace(Regex("<input[^>]*type=[\"']?checkbox[\"']?[^>]*>", RegexOption.IGNORE_CASE), "☐ ")
            .replace(Regex("<li[^>]*>", RegexOption.IGNORE_CASE), "• ")
        val stripped = Html.fromHtml(withChecks, Html.FROM_HTML_MODE_LEGACY).toString()
        return stripped
            .replace(Regex("[ \\t]+\\n"), "\n")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    fun getFileName(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (c.moveToFirst() && idx >= 0) c.getString(idx) else null
            } ?: (uri.lastPathSegment ?: "apple_notes.txt")
        } catch (_: Exception) {
            "apple_notes.txt"
        }
    }

    fun parseFromUri(context: Context, uri: Uri): List<ParsedAppleNote> {
        val fileName = getFileName(context, uri)
        val ext = fileName.substringAfterLast('.', "").lowercase()
        val notes = mutableListOf<ParsedAppleNote>()

        when (ext) {
            "zip" -> {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    ZipInputStream(stream).use { zis ->
                        var entry = zis.nextEntry
                        while (entry != null) {
                            val name = entry.name
                            if (!entry.isDirectory && !name.contains("__MACOSX")) {
                                val innerExt = name.substringAfterLast('.', "").lowercase()
                                val baseName = name.substringAfterLast('/').substringBeforeLast('.')
                                val rawName = name.substringAfterLast('/')
                                val bytes = zis.readBytes()
                                when (innerExt) {
                                    "html", "htm" -> {
                                        val clean = cleanHtmlToText(bytes.toString(Charsets.UTF_8))
                                        if (clean.isNotBlank()) {
                                            val text = if (baseName.isNotBlank() && !clean.startsWith(baseName)) {
                                                "$baseName\n$clean"
                                            } else clean
                                            notes.add(ParsedAppleNote(baseName, text))
                                        }
                                    }
                                    "txt", "md" -> {
                                        val clean = bytes.toString(Charsets.UTF_8).trim()
                                        if (clean.isNotBlank()) {
                                            val text = if (baseName.isNotBlank() && !clean.startsWith(baseName)) {
                                                "$baseName\n$clean"
                                            } else clean
                                            notes.add(ParsedAppleNote(baseName, text))
                                        }
                                    }
                                    "jpg", "jpeg", "png", "webp" -> {
                                        val mUuid = UUID.randomUUID().toString()
                                        val outFile = File(MediaUtils.mediaDir(context), "apple_${mUuid}.$innerExt")
                                        FileOutputStream(outFile).use { it.write(bytes) }
                                        notes.add(
                                            ParsedAppleNote(
                                                title = rawName,
                                                body = rawName,
                                                mediaType = "image",
                                                mediaUuid = mUuid,
                                                mediaLocalPath = outFile.absolutePath,
                                                mediaName = rawName
                                            )
                                        )
                                    }
                                    "m4a", "mp3", "aac" -> {
                                        val mUuid = UUID.randomUUID().toString()
                                        val outFile = File(MediaUtils.mediaDir(context), "apple_${mUuid}.$innerExt")
                                        FileOutputStream(outFile).use { it.write(bytes) }
                                        notes.add(
                                            ParsedAppleNote(
                                                title = rawName,
                                                body = rawName,
                                                mediaType = "audio",
                                                mediaUuid = mUuid,
                                                mediaLocalPath = outFile.absolutePath,
                                                mediaName = rawName
                                            )
                                        )
                                    }
                                }
                            }
                            zis.closeEntry()
                            entry = zis.nextEntry
                        }
                    }
                }
            }
            "html", "htm" -> {
                val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
                val clean = cleanHtmlToText(raw)
                if (clean.isNotBlank()) {
                    notes.add(ParsedAppleNote(fileName.substringBeforeLast('.'), clean))
                }
            }
            else -> {
                val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
                notes.addAll(parsePastedText(raw))
            }
        }
        return notes
    }

    fun parsePastedText(raw: String): List<ParsedAppleNote> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()
        val blocks = if (trimmed.contains("\n---")) {
            trimmed.split(Regex("\\n\\s*---+\\s*\\n"))
        } else if (trimmed.contains("\n\n\n")) {
            trimmed.split(Regex("\\n{3,}"))
        } else {
            listOf(trimmed)
        }
        return blocks.mapNotNull { b ->
            val clean = if (b.contains("<div") || b.contains("<p") || b.contains("<br")) {
                cleanHtmlToText(b)
            } else b.trim()
            if (clean.isEmpty()) null else ParsedAppleNote(clean.lineSequence().first().take(60), clean)
        }
    }
}
