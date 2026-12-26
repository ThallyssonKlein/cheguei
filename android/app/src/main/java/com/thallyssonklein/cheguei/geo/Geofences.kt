package com.thallyssonklein.cheguei.geo

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks

object Geofences {
  /**
   * Raio que acorda o app. Não é onde o aviso dispara (ver ArrivalService): é grande para
   * o Android detectar a aproximação mesmo com poucas leituras em segundo plano.
   */
  private const val APPROACH_METERS = 200f

  /** Limite do Android por aplicativo. */
  const val MAX_ACTIVE = 100

  fun hasPermission(context: Context): Boolean {
    fun granted(permission: String) =
      context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    return granted(Manifest.permission.ACCESS_FINE_LOCATION) &&
      (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
        granted(Manifest.permission.ACCESS_BACKGROUND_LOCATION))
  }

  /** Registra (ou substitui) as geofences e grava em `armed` o resultado. */
  @SuppressLint("MissingPermission") // conferida em hasPermission
  fun arm(context: Context, reminders: List<Reminder>): Task<Void> {
    if (reminders.isEmpty()) return Tasks.forResult(null)
    val ids = reminders.map { it.id }

    if (!hasPermission(context)) {
      ReminderStore.setArmed(context, ids, false)
      return Tasks.forException(
        IllegalStateException("Falta permitir a localização o tempo todo."),
      )
    }

    val geofences =
      reminders.map {
        Geofence.Builder()
          .setRequestId(it.id)
          .setCircularRegion(it.latitude, it.longitude, APPROACH_METERS)
          .setExpirationDuration(Geofence.NEVER_EXPIRE)
          .setTransitionTypes(
            Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT,
          )
          .build()
      }
    // Sem gatilho inicial: só avisa quando a pessoa chega, não se ela já está lá.
    val request = GeofencingRequest.Builder().setInitialTrigger(0).addGeofences(geofences).build()

    return LocationServices.getGeofencingClient(context)
      .addGeofences(request, pendingIntent(context))
      .addOnSuccessListener { ReminderStore.setArmed(context, ids, true) }
      .addOnFailureListener { ReminderStore.setArmed(context, ids, false) }
  }

  fun disarm(context: Context, id: String): Task<Void> =
    LocationServices.getGeofencingClient(context).removeGeofences(listOf(id))

  fun describe(error: Exception): String =
    if (error is ApiException &&
      error.statusCode == GeofenceStatusCodes.GEOFENCE_NOT_AVAILABLE
    ) {
      "Ligue a localização do aparelho e a precisão de localização do Google."
    } else {
      error.message ?: "Não foi possível ativar o aviso."
    }

  private fun pendingIntent(context: Context): PendingIntent {
    // Precisa ser mutável: o Play Services preenche o evento dentro do Intent.
    val mutable =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
    return PendingIntent.getBroadcast(
      context,
      0,
      Intent(context, GeofenceReceiver::class.java),
      PendingIntent.FLAG_UPDATE_CURRENT or mutable,
    )
  }
}
