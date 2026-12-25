package com.thallyssonklein.cheguei.geo

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/** Reiniciar o aparelho ou atualizar o app apaga as geofences; registra de novo. */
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
        task.exception?.let { Log.w("Cheguei", "Falha ao rearmar: ${Geofences.describe(it)}") }
        pending.finish()
      }
  }
}
