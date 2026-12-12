package com.ezanvakti.app.data.local

import android.content.Context
import com.ezanvakti.app.R
import com.ezanvakti.app.data.model.Province
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object TurkeyCityLoader {
    @Volatile
    private var cachedProvinces: List<Province>? = null

    fun loadAll(context: Context): List<Province> {
        cachedProvinces?.let { return it }
        val json = context.resources.openRawResource(R.raw.turkey_cities)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val listType = object : TypeToken<List<Province>>() {}.type
        val parsed: List<Province> = Gson().fromJson(json, listType)
        cachedProvinces = parsed
        return parsed
    }
}
