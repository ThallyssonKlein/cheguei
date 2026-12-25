package com.thallyssonklein.cheguei.geo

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
import com.thallyssonklein.cheguei.specs.NativeChegueiSpec
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors

class ChegueiModule(reactContext: ReactApplicationContext) : NativeChegueiSpec(reactContext) {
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
        radius = reminder.getDouble("radius"),
        enabled = reminder.getBoolean("enabled"),
        armed = false,
      )
    apply(saved, promise)
  }

  override fun setReminderEnabled(id: String, enabled: Boolean, promise: Promise) {
    val reminder = ReminderStore.find(context, id)
    if (reminder == null) {
      promise.reject("not_found", "Aviso não encontrado.")
      return
    }
    apply(reminder.copy(enabled = enabled, armed = false), promise)
  }

  override fun deleteReminder(id: String, promise: Promise) {
    // Se a remoção no Android falhar, o receiver ignora IDs que não existem mais.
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
        promise.reject("geocoder", "Não foi possível buscar o endereço. Confira a internet.", error)
      }
    }
  }

  @SuppressLint("MissingPermission") // a tela pede a permissão antes de chamar
  override fun getCurrentPlace(promise: Promise) {
    LocationServices.getFusedLocationProviderClient(context)
      .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
      .addOnFailureListener { promise.reject("location", "Não foi possível obter a localização.", it) }
      .addOnSuccessListener { location ->
        if (location == null) {
          promise.reject("location", "Não foi possível obter a localização. O GPS está ligado?")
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
              null // sem internet: fica só com as coordenadas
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
      promise.reject("limit", "O Android permite no máximo ${Geofences.MAX_ACTIVE} avisos ativos.")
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
      putDouble("radius", reminder.radius)
      putBoolean("enabled", reminder.enabled)
      putBoolean("armed", reminder.armed)
    }
}
