package fr.julien.tempwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews

class TempWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val views = build(context)
        ids.forEach { manager.updateAppWidget(it, views) }
    }

    companion object {
        private val ROWS = intArrayOf(
            R.id.row1, R.id.row2, R.id.row3, R.id.row4,
            R.id.row5, R.id.row6, R.id.row7, R.id.row8
        )
        private val NAMES = intArrayOf(
            R.id.name1, R.id.name2, R.id.name3, R.id.name4,
            R.id.name5, R.id.name6, R.id.name7, R.id.name8
        )
        private val VALUES = intArrayOf(
            R.id.value1, R.id.value2, R.id.value3, R.id.value4,
            R.id.value5, R.id.value6, R.id.value7, R.id.value8
        )

        fun build(context: Context): RemoteViews {
            val rv = RemoteViews(context.packageName, R.layout.widget_temp)
            val items = TempStore.items(context)

            for (i in 0 until TempStore.MAX_ROWS) {
                if (i < items.size) {
                    rv.setViewVisibility(ROWS[i], View.VISIBLE)
                    rv.setTextViewText(NAMES[i], items[i].first)
                    rv.setTextViewText(VALUES[i], items[i].second)
                } else {
                    rv.setViewVisibility(ROWS[i], View.GONE)
                }
            }
            rv.setViewVisibility(R.id.empty, if (items.isEmpty()) View.VISIBLE else View.GONE)
            rv.setTextViewText(R.id.maj, TempStore.lastUpdate(context))

            // Toucher le widget ouvre l'appli.
            val pi = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            rv.setOnClickPendingIntent(R.id.root, pi)
            return rv
        }

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, TempWidget::class.java))
            if (ids.isEmpty()) return
            val views = build(context)
            ids.forEach { manager.updateAppWidget(it, views) }
        }
    }
}
