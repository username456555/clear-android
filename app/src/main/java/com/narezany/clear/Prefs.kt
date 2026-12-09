package com.narezany.clear

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("clear", Context.MODE_PRIVATE)

    var name: String
        get() = sp.getString("name", "") ?: ""
        set(value) {
            sp.edit().putString("name", value).apply()
        }

    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(value) {
            sp.edit().putBoolean("onboarded", value).apply()
        }

    var dark: Boolean
        get() = sp.getBoolean("dark", true)
        set(value) {
            sp.edit().putBoolean("dark", value).apply()
        }

    var hue: Int
        get() = sp.getInt("hue", 152)
        set(value) {
            sp.edit().putInt("hue", value).apply()
        }

    var musicOn: Boolean
        get() = sp.getBoolean("music", true)
        set(value) {
            sp.edit().putBoolean("music", value).apply()
        }

    var clickOn: Boolean
        get() = sp.getBoolean("click", true)
        set(value) {
            sp.edit().putBoolean("click", value).apply()
        }

    var musicVol: Float
        get() = sp.getFloat("musicVol", 0.55f)
        set(value) {
            sp.edit().putFloat("musicVol", value).apply()
        }

    var clickVol: Float
        get() = sp.getFloat("clickVol", 0.55f)
        set(value) {
            sp.edit().putFloat("clickVol", value).apply()
        }

    var track: Int
        get() = sp.getInt("track", 0)
        set(value) {
            sp.edit().putInt("track", value).apply()
        }

    var clickType: Int
        get() = sp.getInt("clickType", 0)
        set(value) {
            sp.edit().putInt("clickType", value).apply()
        }

    var notifications: Boolean
        get() = sp.getBoolean("notif", false)
        set(value) {
            sp.edit().putBoolean("notif", value).apply()
        }

    var autoClean: Boolean
        get() = sp.getBoolean("auto", true)
        set(value) {
            sp.edit().putBoolean("auto", value).apply()
        }
}
