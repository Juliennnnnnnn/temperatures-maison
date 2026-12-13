package fr.julien.tempwidget

import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService

/** Fournit au widget une ligne par capteur, quel que soit leur nombre. */
class TempWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory = Factory(applicationContext)

    private class Factory(private val ctx: Context) : RemoteViewsFactory {
        private var items: List<Pair<String, String>> = emptyList()

        override fun onCreate() {}
        override fun onDataSetChanged() { items = TempStore.items(ctx) }
        override fun onDestroy() {}
        override fun getCount(): Int = items.size

        override fun getViewAt(position: Int): RemoteViews {
            val rv = RemoteViews(ctx.packageName, R.layout.widget_item)
            items.getOrNull(position)?.let { (name, value) ->
                rv.setTextViewText(R.id.name, name)
                rv.setTextViewText(R.id.value, value)
            }
            // Toucher une ligne ouvre l'appli (voir setPendingIntentTemplate).
            rv.setOnClickFillInIntent(R.id.item, Intent())
            return rv
        }

        override fun getLoadingView(): RemoteViews? = null
        override fun getViewTypeCount(): Int = 1
        override fun getItemId(position: Int): Long = position.toLong()
        override fun hasStableIds(): Boolean = false
    }
}
