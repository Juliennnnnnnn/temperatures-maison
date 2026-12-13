package fr.julien.tempwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews

class TempWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { manager.updateAppWidget(it, build(context, it)) }
        manager.notifyAppWidgetViewDataChanged(ids, R.id.grid)
    }

    companion object {

        @Suppress("DEPRECATION")
        fun build(context: Context, widgetId: Int): RemoteViews {
            val rv = RemoteViews(context.packageName, R.layout.widget_temp)
            rv.setTextViewText(R.id.maj, TempStore.lastUpdate(context))

            // Liste des capteurs : autant de lignes que reçues de HA, défilable si besoin.
            val svc = Intent(context, TempWidgetService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
            }
            rv.setRemoteAdapter(R.id.grid, svc)
            rv.setEmptyView(R.id.grid, R.id.empty)

            // Toucher le widget (en-tête ou une ligne) ouvre l'appli.
            val open = Intent(context, MainActivity::class.java)
            rv.setOnClickPendingIntent(
                R.id.header,
                PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE)
            )
            rv.setPendingIntentTemplate(
                R.id.grid,
                PendingIntent.getActivity(
                    context, 1, open,
                    PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
            return rv
        }

        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, TempWidget::class.java))
            if (ids.isEmpty()) return
            ids.forEach { manager.updateAppWidget(it, build(context, it)) }
            manager.notifyAppWidgetViewDataChanged(ids, R.id.grid)
        }
    }
}
