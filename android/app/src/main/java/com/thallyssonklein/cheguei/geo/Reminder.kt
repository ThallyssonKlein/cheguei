package com.thallyssonklein.cheguei.geo

import org.json.JSONObject

data class Reminder(
  val id: String,
  val title: String,
  val message: String,
  val address: String,
  val latitude: Double,
  val longitude: Double,
  val radius: Double,
  val enabled: Boolean,
  val armed: Boolean,
) {
  fun toJson(): JSONObject =
    JSONObject()
      .put("id", id)
      .put("title", title)
      .put("message", message)
      .put("address", address)
      .put("latitude", latitude)
      .put("longitude", longitude)
      .put("radius", radius)
      .put("enabled", enabled)
      .put("armed", armed)

  companion object {
    fun fromJson(json: JSONObject) =
      Reminder(
        id = json.getString("id"),
        title = json.getString("title"),
        message = json.getString("message"),
        address = json.getString("address"),
        latitude = json.getDouble("latitude"),
        longitude = json.getDouble("longitude"),
        radius = json.getDouble("radius"),
        enabled = json.getBoolean("enabled"),
        armed = json.getBoolean("armed"),
      )
  }
}
