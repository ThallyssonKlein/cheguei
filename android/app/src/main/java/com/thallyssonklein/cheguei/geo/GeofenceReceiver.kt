package com.thallyssonklein.cheguei.geo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent

class GeofenceReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val event = GeofencingEvent.fromIntent(intent) ?: return

    if (event.hasError()) {
      Log.w("Cheguei", "Erro de geofence: ${event.errorCode}")
      // Localização desligada: o Android descarta as geofences registradas.
      if (event.errorCode == GeofenceStatusCodes.GEOFENCE_NOT_AVAILABLE) {
        ReminderStore.setArmed(context, ReminderStore.all(context).map { it.id }, false)
      }
      return
    }

    if (event.geofenceTransition != Geofence.GEOFENCE_TRANSITION_ENTER) return

    event.triggeringGeofences.orEmpty().forEach { geofence ->
      ReminderStore.find(context, geofence.requestId)
        ?.takeIf { it.enabled }
        ?.let { Notifications.show(context, it) }
    }
  }
}
