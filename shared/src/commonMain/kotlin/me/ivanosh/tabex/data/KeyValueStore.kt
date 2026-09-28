package me.ivanosh.tabex.data

/** Платформенное хранилище: SharedPreferences на Android, NSUserDefaults на iOS. */
interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String?)
}
