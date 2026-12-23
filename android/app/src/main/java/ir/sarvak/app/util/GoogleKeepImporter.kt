package ir.sarvak.app.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipInputStream

data class ParsedImportedNote(
    val title: String,
    val body: String,
    val createdAt: Long? = null,
    val mediaType: String? = null,
    val mediaUuid: String? = null,
    val mediaLocalPath: String? = null,
    val mediaName: String? = null
)

object GoogleKeepImporter {

    private fun getFileName(context: Context, uri: Uri): String {
        return try {
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (c.moveToFirst() && idx >= 0) c.getString(idx) else null
            } ?: (uri.lastPathSegment ?: "google_keep.json")
        } catch (_: Exception) {
            "google_keep.json"
        }
    }

    /**
     * پارس فایل JSON رسمی Google Keep Takeout (title / textContent / listContent / labels / timestamps)
     */
    fun parseKeepJson(rawJson: String, fallbackName: String = ""): ParsedImportedNote? {
        return try {
            val obj = JSONObject(rawJson)
            if (obj.optBoolean("isTrashed", false)) return null

            val title = obj.optString("title", "").trim()
            val textContent = obj.optString("textContent", "").trim()
            val listContent = obj.optJSONArray("listContent") ?: JSONArray()
            val labels = obj.optJSONArray("labels") ?: JSONArray()

            val sb = StringBuilder()
            if (title.isNotEmpty()) sb.append(title)

            if (textContent.isNotEmpty()) {
                if (sb.isNotEmpty()) sb.append("\n")
                sb.append(textContent)
            }

            if (listContent.length() > 0) {
                if (sb.isNotEmpty()) sb.append("\n")
                for (i in 0 until listContent.length()) {
                    val item = listContent.optJSONObject(i) ?: continue
                    val line = item.optString("text", "").trim()
                    if (line.isEmpty()) continue
                    val mark = if (item.optBoolean("isChecked", false)) "☑" else "☐"
                    sb.append("$mark $line")
                    if (i < listContent.length() - 1) sb.append("\n")
                }
            }

            if (labels.length() > 0) {
                val tagList = mutableListOf<String>()
                for (i in 0 until labels.length()) {
                    val lbl = labels.optJSONObject(i)?.optString("name", "")?.trim().orEmpty()
                    if (lbl.isNotEmpty()) tagList.add("#${lbl.replace(" ", "_")}")
                }
                if (tagList.isNotEmpty()) {
                    if (sb.isNotEmpty()) sb.append("\n\n")
                    sb.append(tagList.joinToString(" "))
                }
            }

            val body = sb.toString().trim()
            if (body.isEmpty()) return null

            val editUsec = obj.optLong("userEditedTimestampUsec", 0L)
            val createUsec = obj.optLong("createdTimestampUsec", 0L)
            val tsMs = when {
                editUsec > 0L -> editUsec / 1000L
                createUsec > 0L -> createUsec / 1000L
                else -> null
            }

            ParsedImportedNote(
                title = title.ifEmpty { fallbackName.ifEmpty { body.lineSequence().first().take(60) } },
                body = body,
                createdAt = tsMs
            )
        } catch (_: Exception) {
            null
        }
    }

    fun parseFromUri(context: Context, uri: Uri): List<ParsedImportedNote> {
        val fileName = getFileName(context, uri)
        val ext = fileName.substringAfterLast('.', "").lowercase()
        val notes = mutableListOf<ParsedImportedNote>()

        when (ext) {
            "zip" -> {
                val jsonBaseNames = mutableSetOf<String>()
                val htmlFallbacks = mutableListOf<Pair<String, String>>()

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
                                    "json" -> {
                                        val parsed = parseKeepJson(bytes.toString(Charsets.UTF_8), baseName)
                                        if (parsed != null) {
                                            notes.add(parsed)
                                            jsonBaseNames.add(baseName)
                                        }
                                    }
                                    "html", "htm" -> {
                                        htmlFallbacks.add(baseName to bytes.toString(Charsets.UTF_8))
                                    }
                                    "txt", "md" -> {
                                        val txt = bytes.toString(Charsets.UTF_8).trim()
                                        if (txt.isNotEmpty()) {
                                            notes.add(ParsedImportedNote(baseName, if (baseName.isNotEmpty() && !txt.startsWith(baseName)) "$baseName\n$txt" else txt))
                                        }
                                    }
                                    "jpg", "jpeg", "png", "webp" -> {
                                        val mUuid = UUID.randomUUID().toString()
                                        val outFile = File(MediaUtils.mediaDir(context), "keep_${mUuid}.$innerExt")
                                        FileOutputStream(outFile).use { it.write(bytes) }
                                        notes.add(
                                            ParsedImportedNote(
                                                title = rawName,
                                                body = rawName,
                                                mediaType = "image",
                                                mediaUuid = mUuid,
                                                mediaLocalPath = outFile.absolutePath,
                                                mediaName = rawName
                                            )
                                        )
                                    }
                                    "m4a", "mp3", "aac", "3gp" -> {
                                        val mUuid = UUID.randomUUID().toString()
                                        val outFile = File(MediaUtils.mediaDir(context), "keep_${mUuid}.$innerExt")
                                        FileOutputStream(outFile).use { it.write(bytes) }
                                        notes.add(
                                            ParsedImportedNote(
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

                // فایل‌های HTML گوگل کیپ فقط وقتی JSON هم‌نام نداشته باشند ایمپورت می‌شوند تا تکراری نشوند
                for ((baseName, html) in htmlFallbacks) {
                    if (baseName !in jsonBaseNames) {
                        val clean = AppleNotesImporter.cleanHtmlToText(html)
                        if (clean.isNotBlank()) {
                            notes.add(
                                ParsedImportedNote(
                                    title = baseName,
                                    body = if (baseName.isNotEmpty() && !clean.startsWith(baseName)) "$baseName\n$clean" else clean
                                )
                            )
                        }
                    }
                }
            }
            "json" -> {
                val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
                parseKeepJson(raw, fileName.substringBeforeLast('.'))?.let { notes.add(it) }
            }
            "html", "htm" -> {
                val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
                val clean = AppleNotesImporter.cleanHtmlToText(raw)
                if (clean.isNotBlank()) {
                    notes.add(ParsedImportedNote(fileName.substringBeforeLast('.'), clean))
                }
            }
            else -> {
                val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }.orEmpty()
                notes.addAll(parsePastedText(raw))
            }
        }

        return notes
    }

    fun parsePastedText(raw: String): List<ParsedImportedNote> {
        return AppleNotesImporter.parsePastedText(raw).map {
            ParsedImportedNote(title = it.title, body = it.body)
        }
    }
}
