package ir.sarvak.app.util

/** خط‌ها را به بلوک درست یادداشت می‌سپارد، طوری که متن از جایش تکان نخورد. */
object InkLayer {
    private fun filled(b: RichBlock) = when (b.type) {
        RichBlockType.DRAWING -> !b.isOverlay
        RichBlockType.TABLE -> true
        else -> b.text.isNotBlank()
    }

    /**
     * [span] جای هر بلوک است (بالا و پایین، در کاغذ ۱۰۰۰تایی).
     * زیر همه‌ی نوشته‌ها دست‌نوشته جای خودش را باز می‌کند؛ روی نوشته‌ها فقط روی متن می‌نشیند.
     * دست‌نوشته‌ی روی متن پیش از همان پاراگراف می‌ماند تا با بلند شدن پاراگراف جابه‌جا نشود؛ فقط برای عنوان بعد از آن است.
     */
    fun draw(blocks: List<RichBlock>, stroke: InkStroke, span: (RichBlock) -> IntRange?): List<RichBlock> {
        val y = stroke.y(0)
        val last = blocks.indexOfLast(::filled).coerceAtLeast(0)
        val end = span(blocks[last])?.last ?: 0
        val over = blocks.indices.lastOrNull { i -> (span(blocks[i])?.first ?: Int.MAX_VALUE) <= y } ?: 0
        val below = y >= end || over > last
        val spot: Int // جای دست‌نوشته‌ی تازه، اگر لازم شود
        val top: Int
        val here = when {
            !below && blocks[over].type == RichBlockType.DRAWING -> over
            below && blocks[last].type == RichBlockType.DRAWING -> last
            else -> null
        }
        if (here != null) return add(blocks, here, stroke, span(blocks[here])?.first ?: 0)
        if (below || over == 0) { spot = (if (below) last else 0) + 1; top = span(blocks[spot - 1])?.last ?: 0 }
        else { spot = over; top = span(blocks[over])?.first ?: 0 }
        val near = if (below || over == 0) spot else spot - 1
        blocks.getOrNull(near)?.takeIf { it.type == RichBlockType.DRAWING }?.let { return add(blocks, near, stroke, span(it)?.first ?: top) }
        val list = blocks.toMutableList()
        list.add(spot, RichBlock(type = RichBlockType.DRAWING, inkHeight = 0))
        if (spot == list.lastIndex) list.add(RichBlock())
        return add(list, spot, stroke, top)
    }

    private fun add(blocks: List<RichBlock>, at: Int, stroke: InkStroke, top: Int): List<RichBlock> {
        val old = blocks[at]
        val strokes = Ink.decode(old.ink) + Ink.moved(stroke, -top)
        val bottom = Ink.bottom(strokes)
        val space = if (old.ink.isEmpty()) 0 else Ink.space(old)
        val grown = if (bottom > 0 && blocks.drop(at + 1).none(::filled)) maxOf(space, bottom + Ink.MARGIN) else space
        return blocks.toMutableList().also { it[at] = old.copy(ink = Ink.encode(strokes), inkHeight = grown) }
    }

    fun erase(blocks: List<RichBlock>, x: Int, y: Int, span: (RichBlock) -> IntRange?): List<RichBlock> {
        var changed = false
        val list = blocks.mapNotNull { b ->
            val top = if (b.type == RichBlockType.DRAWING) span(b)?.first else null
            if (top == null) return@mapNotNull b
            val strokes = Ink.decode(b.ink)
            val left = strokes.filterNot { it.touches(x.toFloat(), (y - top).toFloat(), 20f) }
            if (left.size == strokes.size) return@mapNotNull b
            changed = true
            // جای خالی همان‌قدر می‌ماند تا بقیه‌ی صفحه زیر پاک‌کن بالا نپرد
            if (left.isEmpty()) null else b.copy(ink = Ink.encode(left), inkHeight = Ink.space(b))
        }
        return if (changed) list.ifEmpty { listOf(RichBlock()) } else blocks
    }

    /** خط روی متن هنگام Enter کنار همان پاراگراف می‌ماند: خط تازه بعد از آن می‌رود. */
    fun afterSplit(blocks: List<RichBlock>, fresh: Int): List<RichBlock> =
        if (fresh == 1 && blocks.getOrNull(2)?.isOverlay == true) blocks.toMutableList().also { it[1] = blocks[2]; it[2] = blocks[1] } else blocks

    /** خط‌خطیِ روی متن نباید جلوی Backspace را بگیرد: برای لحظه‌ی چسباندن کنار می‌رود و به خط بالایی می‌رسد. */
    fun beforeMerge(blocks: List<RichBlock>, at: Int): Pair<List<RichBlock>, Int> {
        if (at < 2 || !blocks[at - 1].isOverlay || blocks[at - 2].type.isObject) return blocks to at
        return blocks.toMutableList().also { it[at - 1] = blocks[at]; it[at] = blocks[at - 1] } to at - 1
    }
}
