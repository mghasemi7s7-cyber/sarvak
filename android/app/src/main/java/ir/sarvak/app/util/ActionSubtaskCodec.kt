package ir.sarvak.app.util

import ir.sarvak.app.data.model.ActionSubtask
import org.json.JSONArray
import org.json.JSONObject

object ActionSubtaskCodec {

    fun decode(json: String?): List<ActionSubtask> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val text = o.optString("text", "").trim()
                    if (text.isEmpty()) continue
                    add(
                        ActionSubtask(
                            id = o.optString("id", "").ifBlank { java.util.UUID.randomUUID().toString() },
                            text = text,
                            done = o.optBoolean("done", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encode(subtasks: List<ActionSubtask>): String? {
        val clean = subtasks.filter { it.text.isNotBlank() }
        if (clean.isEmpty()) return null
        val arr = JSONArray()
        for (s in clean) {
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("text", s.text.trim())
                    put("done", s.done)
                }
            )
        }
        return arr.toString()
    }
}
