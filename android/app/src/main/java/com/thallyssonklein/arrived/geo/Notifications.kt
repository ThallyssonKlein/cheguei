package com.thallyssonklein.arrived.geo

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import com.thallyssonklein.arrived.R

object Notifications {
  private const val CHANNEL = "arrival"

  private const val TRACKING_CHANNEL = "tracking"

  /** Quiet notification, required while ArrivalService follows the GPS. */
  fun tracking(context: Context, reminders: List<Reminder>): Notification {
    val builder =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context
          .getSystemService(NotificationManager::class.java)
          .createNotificationChannel(
            NotificationChannel(
              TRACKING_CHANNEL,
              "Checking arrival",
              NotificationManager.IMPORTANCE_LOW,
            ),
          )
        Notification.Builder(context, TRACKING_CHANNEL)
      } else {
        @Suppress("DEPRECATION") Notification.Builder(context)
      }

    return builder
      .setSmallIcon(R.drawable.ic_notification)
      .setContentTitle("You're close")
      .setContentText("Checking arrival: ${reminders.joinToString { it.title }}")
      .setOngoing(true)
      .build()
  }

  fun show(context: Context, reminder: Reminder) {
    val manager = context.getSystemService(NotificationManager::class.java)

    val builder =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        manager.createNotificationChannel(
          NotificationChannel(CHANNEL, "Arrival reminders", NotificationManager.IMPORTANCE_HIGH),
        )
        Notification.Builder(context, CHANNEL)
      } else {
        @Suppress("DEPRECATION")
        Notification.Builder(context).setPriority(Notification.PRIORITY_HIGH)
      }

    val open =
      PendingIntent.getActivity(
        context,
        0,
        context.packageManager.getLaunchIntentForPackage(context.packageName),
        PendingIntent.FLAG_IMMUTABLE,
      )

    val text = reminder.message.ifBlank { "You've arrived: ${reminder.address}" }

    manager.notify(
      reminder.id.hashCode(),
      builder
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(reminder.title)
        .setContentText(text)
        .setStyle(Notification.BigTextStyle().bigText(text))
        .setContentIntent(open)
        .setAutoCancel(true)
        .build(),
    )
  }
}
