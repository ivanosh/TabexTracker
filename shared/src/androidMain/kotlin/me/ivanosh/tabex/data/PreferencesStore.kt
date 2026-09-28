package me.ivanosh.tabex.data

import android.content.Context

class PreferencesStore(context: Context) : KeyValueStore {
    private val prefs = context.getSharedPreferences("tabex", Context.MODE_PRIVATE)

    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String?) {
        prefs.edit().apply { if (value == null) remove(key) else putString(key, value) }.apply()
    }
}
