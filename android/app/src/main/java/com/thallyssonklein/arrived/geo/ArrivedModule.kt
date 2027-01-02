package com.thallyssonklein.arrived.geo

import android.annotation.SuppressLint
import android.location.Address
import android.location.Geocoder
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReadableMap
import com.facebook.react.bridge.WritableMap
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.Task
import com.thallyssonklein.arrived.specs.NativeArrivedSpec
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors

class ArrivedModule(reactContext: ReactApplicationContext) : NativeArrivedSpec(reactContext) {
  private val context = reactContext.applicationContext
  private val background = Executors.newSingleThreadExecutor()

  override fun listReminders(promise: Promise) {
    val array = Arguments.createArray()
    ReminderStore.all(context).forEach { array.pushMap(toMap(it)) }
    promise.resolve(array)
  }

  override fun saveReminder(reminder: ReadableMap, promise: Promise) {
    val id = reminder.getString("id").orEmpty().ifEmpty { UUID.randomUUID().toString() }
    val saved =
      Reminder(
        id = id,
        title = reminder.getString("title").orEmpty(),
        message = reminder.getString("message").orEmpty(),
        address = reminder.getString("address").orEmpty(),
        latitude = reminder.getDouble("latitude"),
        longitude = reminder.getDouble("longitude"),
        enabled = reminder.getBoolean("enabled"),
        armed = false,
      )
    apply(saved, promise)
  }

  override fun setReminderEnabled(id: String, enabled: Boolean, promise: Promise) {
    val reminder = ReminderStore.find(context, id)
    if (reminder == null) {
      promise.reject("not_found", "Reminder not found.")
      return
    }
    apply(reminder.copy(enabled = enabled, armed = false), promise)
  }

  override fun deleteReminder(id: String, promise: Promise) {
    // If removal on Android fails, the receiver ignores IDs that no longer exist.
    Geofences.disarm(context, id)
    ReminderStore.remove(context, id)
    promise.resolve(null)
  }

  override fun sync(all: Boolean, promise: Promise) {
    val targets = ReminderStore.all(context).filter { it.enabled && (all || !it.armed) }
    settle(Geofences.arm(context, targets), promise)
  }

  override fun searchAddress(query: String, promise: Promise) {
    background.execute {
      try {
        @Suppress("DEPRECATION")
        val found = geocoder().getFromLocationName(query, 5).orEmpty()
        val array = Arguments.createArray()
        found.forEach { array.pushMap(toPlace(it.latitude, it.longitude, format(it))) }
        promise.resolve(array)
      } catch (error: Exception) {
        promise.reject("geocoder", "Could not search for the address. Check your internet connection.", error)
      }
    }
  }

  @SuppressLint("MissingPermission") // the screen asks for the permission before calling
  override fun getCurrentPlace(promise: Promise) {
    LocationServices.getFusedLocationProviderClient(context)
      .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
      .addOnFailureListener { promise.reject("location", "Could not get your location.", it) }
      .addOnSuccessListener { location ->
        if (location == null) {
          promise.reject("location", "Could not get your location. Is GPS on?")
          return@addOnSuccessListener
        }
        background.execute {
          val address =
            try {
              @Suppress("DEPRECATION")
              geocoder().getFromLocation(location.latitude, location.longitude, 1)
                ?.firstOrNull()
                ?.let { format(it) }
            } catch (error: Exception) {
              null // no internet: keep only the coordinates
            }
          promise.resolve(
            toPlace(
              location.latitude,
              location.longitude,
              address
                ?: String.format(Locale.US, "%.5f, %.5f", location.latitude, location.longitude),
            ),
          )
        }
      }
  }

  override fun invalidate() {
    background.shutdown()
    super.invalidate()
  }

  private fun apply(reminder: Reminder, promise: Promise) {
    val otherActive =
      ReminderStore.all(context).count { it.enabled && it.id != reminder.id }
    if (reminder.enabled && otherActive >= Geofences.MAX_ACTIVE) {
      promise.reject("limit", "Android allows at most ${Geofences.MAX_ACTIVE} active reminders.")
      return
    }

    ReminderStore.put(context, reminder)
    if (reminder.enabled) {
      settle(Geofences.arm(context, listOf(reminder)), promise)
    } else {
      settle(Geofences.disarm(context, reminder.id), promise)
    }
  }

  private fun settle(task: Task<Void>, promise: Promise) {
    task
      .addOnSuccessListener { promise.resolve(null) }
      .addOnFailureListener { promise.reject("geofence", Geofences.describe(it), it) }
  }

  private fun geocoder() = Geocoder(context, Locale.getDefault())

  private fun format(address: Address): String =
    address.getAddressLine(0) ?: listOfNotNull(address.featureName, address.locality).joinToString()

  private fun toPlace(latitude: Double, longitude: Double, address: String): WritableMap =
    Arguments.createMap().apply {
      putString("address", address)
      putDouble("latitude", latitude)
      putDouble("longitude", longitude)
    }

  private fun toMap(reminder: Reminder): WritableMap =
    toPlace(reminder.latitude, reminder.longitude, reminder.address).apply {
      putString("id", reminder.id)
      putString("title", reminder.title)
      putString("message", reminder.message)
      putBoolean("enabled", reminder.enabled)
      putBoolean("armed", reminder.armed)
    }
}
