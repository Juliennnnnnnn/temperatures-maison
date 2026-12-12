package fr.julien.tempwidget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Reçoit l'intent "fr.julien.temperatures" envoyé par l'app Home Assistant. */
class TempReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val data = intent.getStringExtra("data") ?: return
        TempStore.save(context, data)
        TempWidget.updateAll(context)
    }
}
