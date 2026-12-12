package fr.julien.tempwidget

import android.app.Activity
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView

/** Écran minimal : affiche les dernières valeurs reçues et rappelle comment ajouter le widget. */
class MainActivity : Activity() {
    private lateinit var text: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (16 * resources.displayMetrics.density).toInt()
        text = TextView(this).apply {
            textSize = 18f
            setPadding(pad, pad, pad, pad)
        }
        setContentView(ScrollView(this).apply { addView(text) })
    }

    override fun onResume() {
        super.onResume()
        val items = TempStore.items(this)
        val sb = StringBuilder()
        sb.append("Dernière mise à jour : ").append(TempStore.lastUpdate(this)).append("\n\n")
        if (items.isEmpty()) {
            sb.append("Aucune donnée reçue pour l'instant.\n\n")
                .append("Lance l'automatisation dans Home Assistant (« Exécuter ») pour tester.")
        } else {
            items.forEach { (name, value) -> sb.append(name).append(" : ").append(value).append('\n') }
        }
        sb.append("\n\nWidget : appui long sur l'écran d'accueil → Widgets → « ")
            .append(getString(R.string.app_name)).append(" ».")
        text.text = sb.toString()
        TempWidget.updateAll(this)
    }
}
