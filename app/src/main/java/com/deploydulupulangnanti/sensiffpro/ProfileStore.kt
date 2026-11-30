package com.deploydulupulangnanti.sensiffpro

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject

class ProfileStore(context: Context) {
    private val preferences = context.getSharedPreferences("profiles", Context.MODE_PRIVATE)

    fun read(): List<Profile> {
        val json = runCatching { JSONArray(preferences.getString("items", "[]")) }.getOrNull()
            ?: return emptyList()
        return (0 until json.length()).mapNotNull { index ->
            runCatching {
                val item = json.getJSONObject(index)
                val input = TuningInput(
                    ScreenSize.valueOf(item.getString("device")),
                    PlayStyle.valueOf(item.getString("style")),
                    item.getInt("scale")
                )
                require(input.scale == 100 || input.scale == 200)
                val values = item.getJSONArray("values")
                Profile(
                    item.getString("id"),
                    item.getString("name"),
                    TuningResult(input, (0 until values.length()).map(values::getInt))
                )
            }.getOrNull()
        }
    }

    fun write(profiles: List<Profile>) {
        val json = JSONArray()
        profiles.forEach { profile ->
            val result = profile.result
            json.put(JSONObject().apply {
                put("id", profile.id)
                put("name", profile.name)
                put("device", result.input.size.name)
                put("style", result.input.style.name)
                put("scale", result.input.scale)
                put("values", JSONArray(result.values))
            })
        }
        preferences.edit { putString("items", json.toString()) }
    }
}
