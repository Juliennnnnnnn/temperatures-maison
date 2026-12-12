package fr.julien.tempwidget

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Stocke la dernière trame reçue de Home Assistant.
 * Format attendu : "Extérieur=8.2|Salon=19.8|Cuisine=20.4" (8 pièces max).
 */
object TempStore {
    const val MAX_ROWS = 8
    private const val PREFS = "temps"
    private const val KEY_DATA = "data"
    private const val KEY_TS = "ts"

    fun save(ctx: Context, data: String) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_DATA, data)
            .putLong(KEY_TS, System.currentTimeMillis())
            .commit()
    }

    /** Liste (nom de pièce, température formatée), au plus 8 éléments. */
    fun items(ctx: Context): List<Pair<String, String>> {
        val data = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DATA, null) ?: return emptyList()
        return data.split('|').mapNotNull { part ->
            val i = part.indexOf('=')
            if (i <= 0) null
            else part.substring(0, i).trim() to format(part.substring(i + 1).trim())
        }.take(MAX_ROWS)
    }

    /** Heure de la dernière réception : "14h30", ou "12/12 14h30" si ce n'est pas aujourd'hui. */
    fun lastUpdate(ctx: Context): String {
        val ts = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_TS, 0L)
        if (ts == 0L) return "en attente"
        val now = Calendar.getInstance()
        val then = Calendar.getInstance().apply { timeInMillis = ts }
        val sameDay = now.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
            now.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
        val pattern = if (sameDay) "HH'h'mm" else "dd/MM HH'h'mm"
        return SimpleDateFormat(pattern, Locale.FRANCE).format(Date(ts))
    }

    /** "19.8" -> "19,8°" ; "unavailable" / "unknown" -> "—". */
    private fun format(raw: String): String =
        raw.toDoubleOrNull()?.let { String.format(Locale.FRANCE, "%.1f°", it) } ?: "—"
}
