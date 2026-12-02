package com.shadowbrowser.app.browser

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray

data class Site(val title: String, val url: String)

/** Simple local storage. NOTE: not encrypted yet; the encrypted Data Vault is planned for v1.1. */
object Store {
    private lateinit var sp: SharedPreferences

    fun init(c: Context) {
        sp = c.getSharedPreferences("shadow_prefs", Context.MODE_PRIVATE)
    }

    fun bool(key: String, default: Boolean): Boolean = sp.getBoolean(key, default)

    fun putBool(key: String, value: Boolean) {
        sp.edit().putBoolean(key, value).apply()
    }

    fun sites(key: String): List<Site> = try {
        val a = JSONArray(sp.getString(key, "[]"))
        List(a.length()) { i -> a.getJSONArray(i).let { Site(it.getString(0), it.getString(1)) } }
    } catch (e: Exception) {
        emptyList()
    }

    fun putSites(key: String, list: List<Site>) {
        val a = JSONArray()
        list.forEach { a.put(JSONArray().put(it.title).put(it.url)) }
        sp.edit().putString(key, a.toString()).apply()
    }
}
