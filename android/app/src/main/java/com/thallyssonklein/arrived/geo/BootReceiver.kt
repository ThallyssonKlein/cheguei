package com.thallyssonklein.arrived.geo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/** Rebooting the device or updating the app clears the geofences; register them again. */
class BootReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
      intent.action != Intent.ACTION_MY_PACKAGE_REPLACED
    ) {
      return
    }

    val pending = goAsync()
    Geofences.arm(context, ReminderStore.all(context).filter { it.enabled })
      .addOnCompleteListener { task ->
        task.exception?.let { Log.w("Arrived", "Failed to re-arm: ${Geofences.describe(it)}") }
        pending.finish()
      }
  }
}
