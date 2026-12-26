package ir.sarvak.app.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * انواع بلاک واقعی ویرایشگر شبیه Apple Notes (بدون هیچ علامت مارک‌داون مثل ** یا #)
 */
enum class RichBlockType(val key: String, val label: String) {
    TITLE("title", "عنوان"),
    HEADING("heading", "تیتر"),
    SUBHEADING("subheading", "زیرتیتر"),
    BODY("body", "متن"),
    CHECKLIST("checklist", "چک‌لیست"),
    BULLET("bullet", "فهرست نقطه‌ای"),
    NUMBERED("numbered", "فهرست شماره‌دار"),
    QUOTE("quote", "نقل‌قول"),
    TABLE("table", "جدول"),
    DRAWING("drawing", "دست‌نوشته");

    /** جدول و دست‌نوشته متن و سبک خط ندارند. */
    val isObject: Boolean get() = this == TABLE || this == DRAWING

    companion object {
        fun fromKey(key: String?): RichBlockType =
            entries.firstOrNull { it.key == key } ?: BODY
    }
}

/**
 * استایل‌های درون‌خطی واقعی (بدون درج کاراکترهای * یا _ یا ~)
 */
enum class InlineStyleKind(val key: String) {
    BOLD("b"),
    ITALIC("i"),
    UNDERLINE("u"),
    STRIKE("s"),
    HIGHLIGHT("hl");

    companion object {
        fun fromKey(key: String?): InlineStyleKind? =
            entries.firstOrNull { it.key == key }
    }
}

data class InlineSpan(
    val start: Int,
    val end: Int,
    val kind: InlineStyleKind
)

data class RichBlock(
    val id: String = UUID.randomUUID().toString(),
    val type: RichBlockType = RichBlockType.BODY,
    val text: String = "",
    val checked: Boolean = false,
    val spans: List<InlineSpan> = emptyList(),
    val rows: List<List<String>> = emptyList(),
    val indent: Int = 0,
    val highlightColorIndex: Int = 0,
    val ink: String = "",
    /** جایی که دست‌نوشته در صفحه می‌گیرد (در کاغذ ۱۰۰۰تایی)؛ صفر یعنی روی نوشته‌ها کشیده شده و منفی یعنی به اندازه‌ی خودش. */
    val inkHeight: Int = -1
) {
    /** خطی که روی متن کشیده شده و خودش جایی نمی‌گیرد. */
    val isOverlay: Boolean get() = type == RichBlockType.DRAWING && inkHeight == 0
}

data class RichDocument(
    val blocks: List<RichBlock>
) {
    companion object {
        fun empty(): RichDocument = RichDocument(
            blocks = listOf(
                RichBlock(type = RichBlockType.TITLE, text = "")
            )
        )
    }
}

/**
 * موتور کامل تبدیل، ویرایش، تاریخچه Undo/Redo و ذخیره‌سازی بدون‌اتلاف سند WYSIWYG.
 * خروجی JSON داخل فیلد rich_json ذخیره می‌شود و فیلدهای title و content همیشه متن تمیز باقی می‌مانند.
 */
object RichDocumentEngine {

    private val HASHTAG_REGEX = Regex("#([\\p{L}\\p{N}_]+)")

    /**
     * تشخیص خودکار جهت هر پاراگراف بر اساس اولین کاراکتر قوی یونیکد (BiDi First Strong Character)
     * پاراگراف‌های فارسی/عربی -> RTL (true) | پاراگراف‌های انگلیسی -> LTR (false)
     */
    fun detectParagraphIsRtl(text: String, defaultRtl: Boolean = true): Boolean {
        for (ch in text) {
            val code = ch.code
            // حروف فارسی/عربی/عبری
            if (code in 0x0590..0x08FF || code in 0xFB1D..0xFDFF || code in 0xFE70..0xFEFF) {
                return true
            }
            // حروف لاتین
            if (code in 0x0041..0x005A || code in 0x0061..0x007A || code in 0x00C0..0x02AF) {
                return false
            }
        }
        return defaultRtl
    }

    /**
     * مرتب‌سازی خودکار آیتم‌های تیک‌خورده به انتهای بخش چک‌لیست پیوسته
     */
    fun sortChecklistSection(blocks: List<RichBlock>, anchorIndex: Int): List<RichBlock> {
        if (anchorIndex !in blocks.indices || blocks[anchorIndex].type != RichBlockType.CHECKLIST) {
            return blocks
        }
        var start = anchorIndex
        while (start > 0 && blocks[start - 1].type == RichBlockType.CHECKLIST) start--
        var end = anchorIndex
        while (end < blocks.lastIndex && blocks[end + 1].type == RichBlockType.CHECKLIST) end++

        val segment = blocks.subList(start, end + 1)
        val sorted = segment.filter { !it.checked } + segment.filter { it.checked }
        if (sorted == segment) return blocks
        return blocks.toMutableList().apply {
            for (i in sorted.indices) set(start + i, sorted[i])
        }
    }

    /**
     * ادغام و مرتب‌سازی spanهای هم‌پوشان از یک نوع و حذف بازه‌های نامعتبر
     */
    fun normalizeSpans(spans: List<InlineSpan>, textLength: Int): List<InlineSpan> {
        if (textLength <= 0 || spans.isEmpty()) return emptyList()
        val result = mutableListOf<InlineSpan>()
        for (kind in InlineStyleKind.entries) {
            val filtered = spans
                .filter { it.kind == kind }
                .mapNotNull {
                    val s = it.start.coerceIn(0, textLength)
                    val e = it.end.coerceIn(0, textLength)
                    if (e > s) s to e else null
                }
                .sortedWith(compareBy({ it.first }, { it.second }))

            if (filtered.isEmpty()) continue
            var curS = filtered[0].first
            var curE = filtered[0].second
            for (i in 1 until filtered.size) {
                val (s, e) = filtered[i]
                if (s <= curE) {
                    curE = maxOf(curE, e)
                } else {
                    result.add(InlineSpan(curS, curE, kind))
                    curS = s
                    curE = e
                }
            }
            result.add(InlineSpan(curS, curE, kind))
        }
        return result
    }

    /**
     * بررسی فعال بودن یک استایل در بازه انتخاب یا مکان مکان‌نما
     */
    fun isStyleActiveAt(block: RichBlock, kind: InlineStyleKind, selection: TextRange): Boolean {
        val len = block.text.length
        if (len == 0) return false
        val s = minOf(selection.start, selection.end).coerceIn(0, len)
        val e = maxOf(selection.start, selection.end).coerceIn(0, len)
        return if (e > s) {
            // کل بازه انتخاب‌شده باید با آن استایل پوشش داده شده باشد
            val covered = block.spans.filter { it.kind == kind }.sortedBy { it.start }
            var pos = s
            for (sp in covered) {
                if (sp.end <= pos) continue
                if (sp.start > pos) return false
                pos = maxOf(pos, sp.end)
                if (pos >= e) return true
            }
            pos >= e
        } else {
            // در حالت مکان‌نما: اگر داخل یا دقیقاً انتهای یک span باشد
            block.spans.any { it.kind == kind && ((s > it.start && s <= it.end) || (s == 0 && it.start == 0)) }
        }
    }

    /**
     * تغییر وضعیت (Toggle) یک استایل روی بازه انتخاب‌شده
     */
    fun toggleStyleOnRange(
        block: RichBlock,
        kind: InlineStyleKind,
        selection: TextRange
    ): RichBlock {
        val len = block.text.length
        val s = minOf(selection.start, selection.end).coerceIn(0, len)
        val e = maxOf(selection.start, selection.end).coerceIn(0, len)
        if (e <= s) return block

        val alreadyActive = isStyleActiveAt(block, kind, TextRange(s, e))
        val updated = if (alreadyActive) {
            // حذف این استایل از بازه [s, e)
            block.spans.flatMap { sp ->
                if (sp.kind != kind || sp.end <= s || sp.start >= e) {
                    listOf(sp)
                } else {
                    buildList {
                        if (sp.start < s) add(InlineSpan(sp.start, s, kind))
                        if (sp.end > e) add(InlineSpan(e, sp.end, kind))
                    }
                }
            }
        } else {
            block.spans + InlineSpan(s, e, kind)
        }
        return block.copy(spans = normalizeSpans(updated, len))
    }

    /**
     * به‌روزرسانی دقیق متن و جابه‌جایی هوشمند spanها هنگام تایپ یا حذف کاراکتر
     */
    fun applyTextEdit(
        block: RichBlock,
        newText: String,
        activeTypingStyles: Set<InlineStyleKind>
    ): RichBlock {
        val oldText = block.text
        if (oldText == newText) return block

        // پیدا کردن پیشوند و پسوند مشترک برای تشخیص دقیق بازه تغییرکرده
        val minLen = minOf(oldText.length, newText.length)
        var prefix = 0
        while (prefix < minLen && oldText[prefix] == newText[prefix]) {
            prefix++
        }
        var suffix = 0
        while (suffix < (minLen - prefix) &&
            oldText[oldText.length - 1 - suffix] == newText[newText.length - 1 - suffix]
        ) {
            suffix++
        }

        val oldEnd = oldText.length - suffix
        val newEnd = newText.length - suffix
        val removedLen = oldEnd - prefix
        val insertedLen = newEnd - prefix
        val delta = insertedLen - removedLen

        val shifted = mutableListOf<InlineSpan>()
        for (sp in block.spans) {
            when {
                sp.end <= prefix -> shifted.add(sp)
                sp.start >= oldEnd -> shifted.add(InlineSpan(sp.start + delta, sp.end + delta, sp.kind))
                else -> {
                    // تداخل با ناحیه ویرایش
                    val ns = if (sp.start <= prefix) sp.start else prefix + insertedLen
                    val ne = if (sp.end >= oldEnd) sp.end + delta else prefix
                    if (ne > ns) shifted.add(InlineSpan(ns, ne, sp.kind))
                }
            }
        }

        // اعمال استایل‌های فعال هنگام تایپ روی متن جدیداً درج‌شده
        if (insertedLen > 0) {
            for (kind in activeTypingStyles) {
                shifted.add(InlineSpan(prefix, prefix + insertedLen, kind))
            }
        }

        return block.copy(
            text = newText,
            spans = normalizeSpans(shifted, newText.length)
        )
    }

    /**
     * تبدیل یک بلاک به سبک دیگر (بدون درج هیچ کاراکتر اضافی مثل * یا #!)
     */
    fun changeBlockType(block: RichBlock, newType: RichBlockType): RichBlock {
        if (block.type == newType) return block
        if (block.type.isObject) return block
        return when (newType) {
            RichBlockType.TABLE -> RichBlock(
                id = block.id,
                type = RichBlockType.TABLE,
                rows = listOf(listOf("", ""), listOf("", ""))
            )
            RichBlockType.CHECKLIST -> block.copy(type = newType, checked = block.checked)
            else -> block.copy(type = newType, checked = false)
        }
    }

    /**
     * تقسیم بلاک هنگام زدن کلید Enter دقیقاً مشابه رفتار Apple Notes
     */
    fun splitBlockOnEnter(
        blocks: List<RichBlock>,
        index: Int,
        cursorPos: Int
    ): Pair<List<RichBlock>, Pair<Int, Int>> {
        if (index !in blocks.indices) return blocks to (index to cursorPos)
        val cur = blocks[index]
        if (cur.type.isObject) {
            val nextBlock = RichBlock(type = RichBlockType.BODY, text = "")
            val updated = blocks.toMutableList().apply { add(index + 1, nextBlock) }
            return updated to (index + 1 to 0)
        }

        // اگر روی یک آیتم خالی لیست/چک‌لیست/نقل‌قول Enter زده شود -> تبدیل به متن معمولی
        if (cur.text.isEmpty() && cur.type in setOf(
                RichBlockType.CHECKLIST,
                RichBlockType.BULLET,
                RichBlockType.NUMBERED,
                RichBlockType.QUOTE
            )
        ) {
            val updated = blocks.toMutableList()
            updated[index] = cur.copy(type = RichBlockType.BODY, checked = false)
            return updated to (index to 0)
        }

        val pos = cursorPos.coerceIn(0, cur.text.length)
        val leftText = cur.text.substring(0, pos)
        val rightText = cur.text.substring(pos)

        val leftSpans = cur.spans.mapNotNull { sp ->
            if (sp.start >= pos) null else InlineSpan(sp.start, minOf(sp.end, pos), sp.kind)
        }
        val rightSpans = cur.spans.mapNotNull { sp ->
            if (sp.end <= pos) null else InlineSpan(maxOf(0, sp.start - pos), sp.end - pos, sp.kind)
        }

        val nextType = when (cur.type) {
            RichBlockType.CHECKLIST -> RichBlockType.CHECKLIST
            RichBlockType.BULLET -> RichBlockType.BULLET
            RichBlockType.NUMBERED -> RichBlockType.NUMBERED
            else -> RichBlockType.BODY
        }

        val updated = blocks.toMutableList()
        updated[index] = cur.copy(text = leftText, spans = normalizeSpans(leftSpans, leftText.length))
        updated.add(
            index + 1,
            RichBlock(
                type = nextType,
                text = rightText,
                checked = false,
                spans = normalizeSpans(rightSpans, rightText.length)
            )
        )
        return updated to (index + 1 to 0)
    }

    /**
     * ادغام بلاک با بلاک قبلی هنگام زدن Backspace در ابتدای خط
     */
    fun mergeWithPreviousOnBackspace(
        blocks: List<RichBlock>,
        index: Int
    ): Pair<List<RichBlock>, Pair<Int, Int>> {
        if (index !in blocks.indices) return blocks to (0 to 0)
        val cur = blocks[index]

        // اول اگر لیست/چک‌لیست/نقل‌قول باشد و خالی باشد -> به متن معمولی تبدیل شود
        if (cur.type in setOf(
                RichBlockType.CHECKLIST,
                RichBlockType.BULLET,
                RichBlockType.NUMBERED,
                RichBlockType.QUOTE
            ) && cur.text.isEmpty()
        ) {
            val updated = blocks.toMutableList()
            updated[index] = cur.copy(type = RichBlockType.BODY, checked = false)
            return updated to (index to 0)
        }

        if (index == 0) return blocks to (0 to 0)
        val prev = blocks[index - 1]
        if (prev.type.isObject) {
            return if (cur.text.isEmpty() && blocks.size > 1) {
                val updated = blocks.toMutableList().apply { removeAt(index) }
                updated to (index - 1 to 0)
            } else {
                blocks to (index to 0)
            }
        }

        val joinPos = prev.text.length
        val mergedText = prev.text + cur.text
        val shiftedCurSpans = cur.spans.map { InlineSpan(it.start + joinPos, it.end + joinPos, it.kind) }
        val mergedSpans = normalizeSpans(prev.spans + shiftedCurSpans, mergedText.length)

        val updated = blocks.toMutableList()
        updated[index - 1] = prev.copy(text = mergedText, spans = mergedSpans)
        updated.removeAt(index)
        return updated to (index - 1 to joinPos)
    }

    /**
     * تولید AnnotatedString برای نمایش زنده درون BasicTextField (بدون هیچ علامت اضافی)
     */
    fun buildStyledAnnotatedString(
        block: RichBlock,
        accentColor: Color,
        highlightBg: Color
    ): AnnotatedString {
        return buildAnnotatedString {
            append(block.text)
            for (sp in block.spans) {
                val s = sp.start.coerceIn(0, block.text.length)
                val e = sp.end.coerceIn(0, block.text.length)
                if (e <= s) continue
                val style = when (sp.kind) {
                    InlineStyleKind.BOLD -> SpanStyle(fontWeight = FontWeight.Bold)
                    InlineStyleKind.ITALIC -> SpanStyle(fontStyle = FontStyle.Italic)
                    InlineStyleKind.UNDERLINE -> SpanStyle(textDecoration = TextDecoration.Underline)
                    InlineStyleKind.STRIKE -> SpanStyle(textDecoration = TextDecoration.LineThrough)
                    InlineStyleKind.HIGHLIGHT -> SpanStyle(background = highlightBg)
                }
                addStyle(style, s, e)
            }
            // رنگ‌آمیزی هوشمند هشتگ‌ها مثل Apple Notes
            HASHTAG_REGEX.findAll(block.text).forEach { m ->
                addStyle(
                    SpanStyle(color = accentColor, fontWeight = FontWeight.Medium),
                    m.range.first,
                    m.range.last + 1
                )
            }
        }
    }

    /**
     * تبدیل سند به JSON بدون‌اتلاف برای ذخیره در rich_json
     */
    fun toJson(doc: RichDocument): String {
        val arr = JSONArray()
        for (b in doc.blocks) {
            val obj = JSONObject()
            obj.put("id", b.id)
            obj.put("type", b.type.key)
            if (b.type == RichBlockType.TABLE) {
                val rArr = JSONArray()
                for (row in b.rows) {
                    val cArr = JSONArray()
                    for (cell in row) cArr.put(cell)
                    rArr.put(cArr)
                }
                obj.put("rows", rArr)
            } else if (b.type == RichBlockType.DRAWING) {
                obj.put("ink", b.ink)
                if (b.inkHeight >= 0) obj.put("h", b.inkHeight)
            } else {
                obj.put("text", b.text)
                if (b.type == RichBlockType.CHECKLIST && b.checked) {
                    obj.put("checked", true)
                }
                if (b.indent > 0) {
                    obj.put("indent", b.indent.coerceIn(0, 4))
                }
                if (b.highlightColorIndex > 0) {
                    obj.put("hlc", b.highlightColorIndex.coerceIn(0, 5))
                }
                if (b.spans.isNotEmpty()) {
                    val sArr = JSONArray()
                    for (sp in b.spans) {
                        sArr.put(JSONObject().apply {
                            put("s", sp.start)
                            put("e", sp.end)
                            put("k", sp.kind.key)
                        })
                    }
                    obj.put("spans", sArr)
                }
            }
            arr.put(obj)
        }
        return JSONObject().apply {
            put("v", 1)
            put("blocks", arr)
        }.toString()
    }

    /**
     * بازیابی سند از rich_json یا تبدیل تمیز یادداشت‌های قدیمی / ایمپورت‌شده گوگل کیپ و اپل نوت
     */
    fun loadDocument(title: String, content: String, richJson: String?): RichDocument {
        if (!richJson.isNullOrBlank()) {
            val parsed = parseJson(richJson)
            if (parsed != null && parsed.blocks.isNotEmpty()) return parsed
        }
        return parseLegacyToDocument(title, content)
    }

    /** یادداشت بی‌عنوان هم جای خالی عنوان را بالای خودش دارد تا هر وقت خواستند بنویسند. */
    fun withTitleSlot(doc: RichDocument): RichDocument =
        if (doc.blocks.firstOrNull()?.type == RichBlockType.TITLE) doc
        else RichDocument(listOf(RichBlock(type = RichBlockType.TITLE, text = "")) + doc.blocks)

    private fun parseJson(jsonStr: String): RichDocument? {
        return try {
            val root = JSONObject(jsonStr)
            val arr = root.optJSONArray("blocks") ?: return null
            val blocks = mutableListOf<RichBlock>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val type = RichBlockType.fromKey(o.optString("type", "body"))
                val id = o.optString("id", "").ifBlank { UUID.randomUUID().toString() }
                if (type == RichBlockType.DRAWING) {
                    blocks.add(RichBlock(id = id, type = type, ink = o.optString("ink", ""), inkHeight = o.optInt("h", -1)))
                } else if (type == RichBlockType.TABLE) {
                    val rArr = o.optJSONArray("rows") ?: JSONArray()
                    val rows = mutableListOf<List<String>>()
                    for (r in 0 until rArr.length()) {
                        val cArr = rArr.getJSONArray(r)
                        val row = mutableListOf<String>()
                        for (c in 0 until cArr.length()) row.add(cArr.optString(c, ""))
                        rows.add(row)
                    }
                    blocks.add(
                        RichBlock(
                            id = id,
                            type = RichBlockType.TABLE,
                            rows = if (rows.isEmpty()) listOf(listOf("", ""), listOf("", "")) else rows
                        )
                    )
                } else {
                    val text = o.optString("text", "")
                    val checked = o.optBoolean("checked", false)
                    val indent = o.optInt("indent", 0).coerceIn(0, 4)
                    val hlc = o.optInt("hlc", 0).coerceIn(0, 5)
                    val sArr = o.optJSONArray("spans")
                    val spans = mutableListOf<InlineSpan>()
                    if (sArr != null) {
                        for (j in 0 until sArr.length()) {
                            val so = sArr.getJSONObject(j)
                            val kind = InlineStyleKind.fromKey(so.optString("k")) ?: continue
                            spans.add(InlineSpan(so.optInt("s", 0), so.optInt("e", 0), kind))
                        }
                    }
                    blocks.add(
                        RichBlock(
                            id = id,
                            type = type,
                            text = text,
                            checked = checked,
                            spans = normalizeSpans(spans, text.length),
                            indent = indent,
                            highlightColorIndex = hlc
                        )
                    )
                }
            }
            RichDocument(blocks)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * تبدیل خودکار متن ساده یا مارک‌داون‌های قدیمی (#, **, ☐, ☑, •) به بلاک‌های واقعی بدون نمایش ستاره/شارپ
     */
    fun parseLegacyToDocument(title: String, content: String): RichDocument {
        val blocks = mutableListOf<RichBlock>()
        val cleanTitle = title.trim()
        if (cleanTitle.isNotEmpty()) {
            val (tText, tSpans) = parseInlineMarkdown(cleanTitle)
            blocks.add(RichBlock(type = RichBlockType.TITLE, text = tText, spans = tSpans))
        }

        val lines = content.split("\n")
        for (rawLine in lines) {
            val trimmedStart = rawLine.trimStart()
            val (type, checked, payload) = when {
                trimmedStart.startsWith("☐ ") -> Triple(RichBlockType.CHECKLIST, false, trimmedStart.removePrefix("☐ "))
                trimmedStart.startsWith("☑ ") -> Triple(RichBlockType.CHECKLIST, true, trimmedStart.removePrefix("☑ "))
                trimmedStart.startsWith("- [ ] ") -> Triple(RichBlockType.CHECKLIST, false, trimmedStart.removePrefix("- [ ] "))
                trimmedStart.startsWith("- [x] ", ignoreCase = true) -> Triple(RichBlockType.CHECKLIST, true, trimmedStart.substring(6))
                trimmedStart.startsWith("### ") -> Triple(RichBlockType.SUBHEADING, false, trimmedStart.removePrefix("### "))
                trimmedStart.startsWith("## ") -> Triple(RichBlockType.HEADING, false, trimmedStart.removePrefix("## "))
                trimmedStart.startsWith("# ") -> Triple(RichBlockType.TITLE, false, trimmedStart.removePrefix("# "))
                trimmedStart.startsWith("• ") -> Triple(RichBlockType.BULLET, false, trimmedStart.removePrefix("• "))
                trimmedStart.startsWith("- ") -> Triple(RichBlockType.BULLET, false, trimmedStart.removePrefix("- "))
                trimmedStart.startsWith("> ") -> Triple(RichBlockType.QUOTE, false, trimmedStart.removePrefix("> "))
                else -> Triple(RichBlockType.BODY, false, rawLine)
            }
            val numberedMatch = if (type == RichBlockType.BODY) {
                Regex("^([0-9۰-۹]+)\\.\\s+(.*)$").matchEntire(trimmedStart)
            } else null

            if (numberedMatch != null) {
                val (pText, pSpans) = parseInlineMarkdown(numberedMatch.groupValues[2])
                blocks.add(RichBlock(type = RichBlockType.NUMBERED, text = pText, spans = pSpans))
            } else {
                val (pText, pSpans) = parseInlineMarkdown(payload)
                blocks.add(RichBlock(type = type, text = pText, checked = checked, spans = pSpans))
            }
        }

        // اگر خالی است، یک خط عنوان خالی بگذار
        if (blocks.isEmpty()) return RichDocument.empty()

        // اگر اولین بلاک خالی و تک خط است و عنوان هم خالی بود، تبدیل به TITLE کن
        if (blocks.size == 1 && blocks[0].text.isBlank() && blocks[0].type == RichBlockType.BODY) {
            return RichDocument(listOf(blocks[0].copy(type = RichBlockType.TITLE)))
        }
        return RichDocument(blocks)
    }

    /**
     * استخراج استایل‌های درون‌خطی از مارک‌داون‌های قدیمی و حذف کامل کاراکترهای **, __, ~~, ==, *
     */
    fun parseInlineMarkdown(raw: String): Pair<String, List<InlineSpan>> {
        val sb = StringBuilder()
        val spans = mutableListOf<InlineSpan>()
        var i = 0
        val n = raw.length
        while (i < n) {
            when {
                raw.startsWith("**", i) -> {
                    val end = raw.indexOf("**", i + 2)
                    if (end > i + 2) {
                        val s = sb.length
                        sb.append(raw.substring(i + 2, end))
                        spans.add(InlineSpan(s, sb.length, InlineStyleKind.BOLD))
                        i = end + 2
                    } else { sb.append(raw[i]); i++ }
                }
                raw.startsWith("__", i) -> {
                    val end = raw.indexOf("__", i + 2)
                    if (end > i + 2) {
                        val s = sb.length
                        sb.append(raw.substring(i + 2, end))
                        spans.add(InlineSpan(s, sb.length, InlineStyleKind.UNDERLINE))
                        i = end + 2
                    } else { sb.append(raw[i]); i++ }
                }
                raw.startsWith("~~", i) -> {
                    val end = raw.indexOf("~~", i + 2)
                    if (end > i + 2) {
                        val s = sb.length
                        sb.append(raw.substring(i + 2, end))
                        spans.add(InlineSpan(s, sb.length, InlineStyleKind.STRIKE))
                        i = end + 2
                    } else { sb.append(raw[i]); i++ }
                }
                raw.startsWith("==", i) -> {
                    val end = raw.indexOf("==", i + 2)
                    if (end > i + 2) {
                        val s = sb.length
                        sb.append(raw.substring(i + 2, end))
                        spans.add(InlineSpan(s, sb.length, InlineStyleKind.HIGHLIGHT))
                        i = end + 2
                    } else { sb.append(raw[i]); i++ }
                }
                raw[i] == '*' && !raw.startsWith("**", i) -> {
                    val end = raw.indexOf('*', i + 1)
                    if (end > i + 1 && !raw.substring(i + 1, end).contains('\n')) {
                        val s = sb.length
                        sb.append(raw.substring(i + 1, end))
                        spans.add(InlineSpan(s, sb.length, InlineStyleKind.ITALIC))
                        i = end + 1
                    } else { sb.append(raw[i]); i++ }
                }
                else -> {
                    sb.append(raw[i])
                    i++
                }
            }
        }
        val text = sb.toString()
        return text to normalizeSpans(spans, text.length)
    }

    /**
     * استخراج عنوان تمیز و متن ساده قابل استفاده در جستجو، پیش‌نمایش لیست، پیامک و پنل PHP
     */
    fun extractTitleAndPlainContent(doc: RichDocument): Pair<String, String> {
        // خط کشیدن روی متن، خود متن را در پیام و جست‌وجو عوض نمی‌کند
        val written = doc.blocks.any { !it.isOverlay && (it.type.isObject || it.text.isNotBlank()) }
        val blocks = if (written) doc.blocks.filterNot { it.isOverlay } else doc.blocks
        val firstNonEmptyIdx = blocks.indexOfFirst {
            (!it.type.isObject && it.text.isNotBlank()) || (it.type == RichBlockType.DRAWING && it.ink.isNotBlank()) ||
                (it.type == RichBlockType.TABLE && it.rows.any { r -> r.any { c -> c.isNotBlank() } })
        }
        if (firstNonEmptyIdx < 0) return "" to ""

        val firstBlock = blocks[firstNonEmptyIdx]
        val hasExplicitTitle = firstBlock.type == RichBlockType.TITLE && firstBlock.text.isNotBlank()
        val title = if (hasExplicitTitle) firstBlock.text.trim() else ""
        val bodyBlocks = if (hasExplicitTitle) blocks.drop(firstNonEmptyIdx + 1) else blocks

        var numCounter = 0
        val plainLines = mutableListOf<String>()
        for (b in bodyBlocks) {
            if (b.type == RichBlockType.NUMBERED) numCounter++ else numCounter = 0
            val line = when (b.type) {
                RichBlockType.CHECKLIST -> (if (b.checked) "☑ " else "☐ ") + b.text
                RichBlockType.BULLET -> "• " + b.text
                RichBlockType.NUMBERED -> "$numCounter. " + b.text
                RichBlockType.QUOTE -> b.text
                RichBlockType.DRAWING -> b.type.label
                RichBlockType.TABLE -> b.rows.joinToString("\n") { row -> row.joinToString(" | ") }
                else -> b.text
            }
            plainLines.add(line)
        }
        // حذف خطوط خالی ابتدایی و انتهایی اضافی
        while (plainLines.isNotEmpty() && plainLines.first().isBlank()) plainLines.removeAt(0)
        while (plainLines.isNotEmpty() && plainLines.last().isBlank()) plainLines.removeAt(plainLines.lastIndex)

        return title to plainLines.joinToString("\n")
    }

    /**
     * متن کاملاً تمیز برای کپی/اشتراک‌گذاری/پیامک (بدون علامت‌های داخلی)
     */
    fun toShareableText(doc: RichDocument): String {
        val (t, c) = extractTitleAndPlainContent(doc)
        return listOf(t, c).filter { it.isNotBlank() }.joinToString("\n")
    }
}
