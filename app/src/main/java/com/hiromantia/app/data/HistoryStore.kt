package com.hiromantia.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Сохранённый разбор: из опросника ("quiz") или с фото ("photo"). */
data class HistoryEntry(
    val id: Long,
    val kind: String,
    val title: String,
    val text: String,
    val imagePath: String?
)

fun formatDate(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("ru")).format(Date(millis))

object HistoryStore {
    private const val PREFS = "hiromantia_history"
    private const val KEY = "entries"

    fun load(context: Context): List<HistoryEntry> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { i ->
                val o = array.getJSONObject(i)
                HistoryEntry(
                    id = o.getLong("id"),
                    kind = o.optString("kind", "quiz"),
                    title = o.optString("title"),
                    text = o.optString("text"),
                    imagePath = if (o.has("image") && !o.isNull("image")) o.getString("image") else null
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun save(context: Context, entries: List<HistoryEntry>) {
        val array = JSONArray()
        entries.forEach { e ->
            val o = JSONObject()
            o.put("id", e.id)
            o.put("kind", e.kind)
            o.put("title", e.title)
            o.put("text", e.text)
            if (e.imagePath != null) o.put("image", e.imagePath)
            array.put(o)
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY, array.toString())
            .apply()
    }

    fun add(context: Context, entry: HistoryEntry) {
        save(context, listOf(entry) + load(context))
    }

    fun delete(context: Context, id: Long) {
        val all = load(context)
        all.firstOrNull { it.id == id }?.imagePath?.let { File(it).delete() }
        save(context, all.filterNot { it.id == id })
    }

    fun clear(context: Context) {
        load(context).forEach { e -> e.imagePath?.let { File(it).delete() } }
        save(context, emptyList())
    }
}
