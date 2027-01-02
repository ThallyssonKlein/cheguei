package com.thallyssonklein.arrived.geo

import android.content.Context
import org.json.JSONArray

/**
 * Single source of truth for reminders. It lives on the native side because the receivers
 * need to read the data when JavaScript isn't running.
 */
object ReminderStore {
  private const val PREFS = "arrived"
  private const val KEY = "reminders"

  @Synchronized
  fun all(context: Context): List<Reminder> {
    val array = JSONArray(prefs(context).getString(KEY, "[]"))
    return List(array.length()) { Reminder.fromJson(array.getJSONObject(it)) }
  }

  fun find(context: Context, id: String): Reminder? = all(context).find { it.id == id }

  @Synchronized
  fun put(context: Context, reminder: Reminder) {
    val list = all(context)
    val updated =
      if (list.any { it.id == reminder.id }) {
        list.map { if (it.id == reminder.id) reminder else it }
      } else {
        list + reminder
      }
    write(context, updated)
  }

  @Synchronized
  fun remove(context: Context, id: String) = write(context, all(context).filter { it.id != id })

  @Synchronized
  fun setArmed(context: Context, ids: Collection<String>, armed: Boolean) =
    write(context, all(context).map { if (it.id in ids) it.copy(armed = armed) else it })

  private fun write(context: Context, reminders: List<Reminder>) {
    val array = JSONArray()
    reminders.forEach { array.put(it.toJson()) }
    prefs(context).edit().putString(KEY, array.toString()).apply()
  }

  private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
