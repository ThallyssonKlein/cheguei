package com.thallyssonklein.arrived.geo

import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Location
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

/**
 * Second stage of arrival. The geofence only says the user is nearby; this service
 * follows the GPS with high accuracy and alerts when they reach the chosen spot.
 */
class ArrivalService : Service() {
  private val targets = mutableSetOf<String>()
  private val handler = Handler(Looper.getMainLooper())
  private val giveUp = Runnable { stopSelf() }
  private val client by lazy { LocationServices.getFusedLocationProviderClient(this) }
  private var listening = false

  private val callback =
    object : LocationCallback() {
      override fun onLocationResult(result: LocationResult) {
        result.lastLocation?.let { check(it) }
      }
    }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onCreate() {
    super.onCreate()
    running = this
  }

  @SuppressLint("MissingPermission") // the geofence is only registered with the permission
  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    targets.addAll(intent?.getStringArrayListExtra(EXTRA_IDS).orEmpty())
    val reminders = targets.mapNotNull { ReminderStore.find(this, it) }

    try {
      val notification = Notifications.tracking(this, reminders)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        startForeground(TRACKING_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
      } else {
        startForeground(TRACKING_ID, notification)
      }
      if (!listening) {
        val request =
          LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, INTERVAL_MS).build()
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        listening = true
      }
    } catch (error: Exception) {
      Log.w("Arrived", "Could not track the arrival", error)
      stopSelf()
      return START_NOT_STICKY
    }

    handler.removeCallbacks(giveUp)
    handler.postDelayed(giveUp, TIMEOUT_MS)
    return START_NOT_STICKY
  }

  override fun onDestroy() {
    handler.removeCallbacks(giveUp)
    client.removeLocationUpdates(callback)
    running = null
    super.onDestroy()
  }

  private fun check(location: Location) {
    // Re-read on every fix: the reminder may have been paused, edited or deleted.
    val pending = targets.mapNotNull { id -> ReminderStore.find(this, id)?.takeIf { it.enabled } }
    targets.retainAll(pending.map { it.id }.toSet())

    if (location.hasAccuracy() && location.accuracy <= MAX_ERROR_METERS) {
      pending
        .filter { distance(location, it) <= ARRIVAL_METERS }
        .forEach {
          Notifications.show(this, it)
          targets.remove(it.id)
        }
    }
    if (targets.isEmpty()) stopSelf()
  }

  private fun distance(location: Location, reminder: Reminder): Float {
    val result = FloatArray(1)
    Location.distanceBetween(
      location.latitude,
      location.longitude,
      reminder.latitude,
      reminder.longitude,
      result,
    )
    return result[0]
  }

  companion object {
    /** Distance from the spot that counts as "arrived"; GPS can't guarantee less than this. */
    private const val ARRIVAL_METERS = 30f
    /** Ignore readings with a larger error margin than this. */
    private const val MAX_ERROR_METERS = 30f
    private const val INTERVAL_MS = 3_000L
    private const val TIMEOUT_MS = 15 * 60_000L
    private const val TRACKING_ID = 1
    private const val EXTRA_IDS = "ids"

    private var running: ArrivalService? = null

    fun start(context: Context, ids: List<String>) {
      val intent =
        Intent(context, ArrivalService::class.java)
          .putStringArrayListExtra(EXTRA_IDS, ArrayList(ids))
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          context.startForegroundService(intent)
        } else {
          context.startService(intent)
        }
      } catch (error: Exception) {
        Log.w("Arrived", "Android did not allow tracking the arrival", error)
      }
    }

    /** The user moved away without reaching the spot. */
    fun leave(ids: List<String>) {
      running?.let {
        it.targets.removeAll(ids.toSet())
        if (it.targets.isEmpty()) it.stopSelf()
      }
    }
  }
}
