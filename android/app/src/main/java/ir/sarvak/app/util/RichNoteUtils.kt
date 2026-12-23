package ir.sarvak.app.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import ir.sarvak.app.data.model.EntryEntity

object RichNoteUtils {

    private val HASHTAG_REGEX = Regex("#([\\p{L}\\p{N}_]+)")

    fun extractHashtags(text: String): List<String> {
        return HASHTAG_REGEX.findAll(text)
            .map { it.groupValues[1] }
            .distinct()
            .take(20)
            .toList()
    }

    fun extractTitleAndPreview(entry: EntryEntity): Pair<String, String> {
        val rawTitle = entry.title.trim()
        val bodyLines = entry.content.lines().map { it.trim() }.filter { it.isNotEmpty() }

        val title = when {
            rawTitle.isNotEmpty() -> stripInlineMarkers(rawTitle)
            bodyLines.isNotEmpty() -> stripInlineMarkers(bodyLines.first().removePrefix("# ").removePrefix("## "))
            entry.mediaType == "audio" -> "یادداشت صوتی"
            entry.mediaType == "image" -> "تصویر پیوست‌شده"
            else -> "یادداشت بدون عنوان"
        }

        val previewLines = when {
            rawTitle.isNotEmpty() -> bodyLines
            bodyLines.size > 1 -> bodyLines.drop(1)
            else -> emptyList()
        }

        val preview = previewLines
            .take(3)
            .joinToString("\n") { stripInlineMarkers(it) }
            .ifBlank {
                when {
                    entry.amount != null -> PersianDate.formatMoney(entry.amount)
                    entry.mediaType == "audio" -> "ویس · ${MediaUtils.formatDuration(entry.mediaDurationMs)}"
                    entry.mediaType == "image" -> "حاوی تصویر"
                    else -> "بدون متن اضافی"
                }
            }

        return title to preview
    }

    fun stripInlineMarkers(line: String): String {
        return line
            .trimStart()
            .removePrefix("### ")
            .removePrefix("## ")
            .removePrefix("# ")
            .removePrefix("> ")
            .replace("**", "")
            .replace("__", "")
            .replace("~~", "")
            .replace("==", "")
            .replace(Regex("(?<!\\*)\\*(?!\\*)"), "")
            .trim()
    }

    fun formatRichText(
        raw: String,
        accentColor: Color,
        highlightBg: Color
    ): AnnotatedString {
        return buildAnnotatedString {
            val lines = raw.split("\n")
            lines.forEachIndexed { lineIdx, line ->
                val isH1 = line.startsWith("# ")
                val isH2 = line.startsWith("## ")
                val cleanLine = when {
                    isH1 -> line.removePrefix("# ")
                    isH2 -> line.removePrefix("## ")
                    else -> line
                }
                val lineStart = length
                appendInlineFormatted(this, cleanLine, accentColor, highlightBg)
                val lineEnd = length
                if (isH1 && lineEnd > lineStart) {
                    addStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 19.sp), lineStart, lineEnd)
                } else if (isH2 && lineEnd > lineStart) {
                    addStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = 16.5.sp), lineStart, lineEnd)
                }
                if (lineIdx < lines.lastIndex) append("\n")
            }
        }
    }

    private fun appendInlineFormatted(
        builder: AnnotatedString.Builder,
        text: String,
        accentColor: Color,
        highlightBg: Color
    ) {
        var i = 0
        val n = text.length
        while (i < n) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end > i + 2) {
                        val s = builder.length
                        builder.append(text.substring(i + 2, end))
                        builder.addStyle(SpanStyle(fontWeight = FontWeight.Bold), s, builder.length)
                        i = end + 2
                    } else { builder.append(text[i]); i++ }
                }
                text.startsWith("__", i) -> {
                    val end = text.indexOf("__", i + 2)
                    if (end > i + 2) {
                        val s = builder.length
                        builder.append(text.substring(i + 2, end))
                        builder.addStyle(SpanStyle(textDecoration = TextDecoration.Underline), s, builder.length)
                        i = end + 2
                    } else { builder.append(text[i]); i++ }
                }
                text.startsWith("~~", i) -> {
                    val end = text.indexOf("~~", i + 2)
                    if (end > i + 2) {
                        val s = builder.length
                        builder.append(text.substring(i + 2, end))
                        builder.addStyle(SpanStyle(textDecoration = TextDecoration.LineThrough), s, builder.length)
                        i = end + 2
                    } else { builder.append(text[i]); i++ }
                }
                text.startsWith("==", i) -> {
                    val end = text.indexOf("==", i + 2)
                    if (end > i + 2) {
                        val s = builder.length
                        builder.append(text.substring(i + 2, end))
                        builder.addStyle(SpanStyle(background = highlightBg), s, builder.length)
                        i = end + 2
                    } else { builder.append(text[i]); i++ }
                }
                text[i] == '*' && !text.startsWith("**", i) -> {
                    val end = text.indexOf('*', i + 1)
                    if (end > i + 1) {
                        val s = builder.length
                        builder.append(text.substring(i + 1, end))
                        builder.addStyle(SpanStyle(fontStyle = FontStyle.Italic), s, builder.length)
                        i = end + 1
                    } else { builder.append(text[i]); i++ }
                }
                text[i] == '#' -> {
                    val match = HASHTAG_REGEX.matchAt(text, i)
                    if (match != null) {
                        val s = builder.length
                        builder.append(match.value)
                        builder.addStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Medium), s, builder.length)
                        i += match.value.length
                    } else { builder.append(text[i]); i++ }
                }
                else -> {
                    builder.append(text[i])
                    i++
                }
            }
        }
    }

    fun toggleChecklistLine(content: String, lineIndex: Int): String {
        val lines = content.split("\n").toMutableList()
        if (lineIndex !in lines.indices) return content
        val line = lines[lineIndex]
        lines[lineIndex] = when {
            line.trimStart().startsWith("☐ ") -> line.replaceFirst("☐ ", "☑ ")
            line.trimStart().startsWith("☑ ") -> line.replaceFirst("☑ ", "☐ ")
            else -> line
        }
        return lines.joinToString("\n")
    }

    fun checklistStats(content: String): Pair<Int, Int> {
        var total = 0
        var done = 0
        for (line in content.lineSequence()) {
            val t = line.trimStart()
            if (t.startsWith("☐ ")) total++
            else if (t.startsWith("☑ ")) { total++; done++ }
        }
        return done to total
    }
}
