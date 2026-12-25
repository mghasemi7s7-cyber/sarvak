package ir.sarvak.app.util

import ir.sarvak.app.data.model.ContactBalance
import ir.sarvak.app.data.model.EntryEntity
import ir.sarvak.app.data.model.EntryType
import ir.sarvak.app.data.model.OkrData
import ir.sarvak.app.data.model.OkrKeyResult
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object OkrCodec {

    /** فصل جاری و سه فصل بعد. */
    fun upcomingPeriods(now: Long): List<String> {
        val today = PersianDate.fromMillis(now)
        val start = today.year * 4 + (today.month - 1) / 3
        return (start..start + 3).map { "${listOf("بهار", "تابستان", "پاییز", "زمستان")[it % 4]} ${PersianDate.toPersianDigits((it / 4).toString())}" }
    }

    fun decode(json: String?): OkrData {
        if (json.isNullOrBlank()) return OkrData()
        return runCatching {
            val obj = JSONObject(json)
            val period = obj.optString("period", "").ifBlank { "زمستان ۱۴۰۵" }
            val arr = obj.optJSONArray("krs") ?: JSONArray()
            val krs = buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val title = o.optString("title", "").trim()
                    if (title.isEmpty()) continue
                    add(
                        OkrKeyResult(
                            id = o.optString("id", "").ifBlank { UUID.randomUUID().toString() },
                            title = title,
                            progress = o.optInt("progress", 0).coerceIn(0, 100)
                        )
                    )
                }
            }
            OkrData(period = period, keyResults = krs)
        }.getOrDefault(OkrData())
    }

    fun encode(okr: OkrData): String {
        val arr = JSONArray()
        for (kr in okr.keyResults) {
            if (kr.title.isBlank()) continue
            arr.put(
                JSONObject().apply {
                    put("id", kr.id)
                    put("title", kr.title.trim())
                    put("progress", kr.progress.coerceIn(0, 100))
                }
            )
        }
        return JSONObject().apply {
            put("period", okr.period.ifBlank { "زمستان ۱۴۰۵" })
            put("krs", arr)
        }.toString()
    }
}

object BalanceCalculator {

    fun compute(entries: List<EntryEntity>): ContactBalance {
        var paid = 0L
        var received = 0L
        var count = 0
        for (e in entries) {
            // معامله‌ی تسویه‌شده دیگر طلب یا بدهی نیست
            if (e.type != EntryType.DEAL || e.isDeleted || e.isDone) continue
            val amt = e.amount ?: continue
            if (amt <= 0L) continue
            count++
            val t = e.content.trim()
            val isReceived = t.startsWith("دریافت") || t.startsWith("خرید") || t.contains("بدهی")
            if (isReceived) {
                received += amt
            } else {
                paid += amt
            }
        }
        return ContactBalance(paidTotal = paid, receivedTotal = received, dealCount = count)
    }
}
