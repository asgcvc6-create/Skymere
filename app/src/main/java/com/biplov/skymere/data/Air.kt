package com.biplov.skymere.data

import org.json.JSONObject

/** Air quality on the United States scale, hour by hour, as Open-Meteo sent it. It reaches fewer days ahead than the weather. */
class Air(text: String, val fetchedAt: Long) {
    private val index = HashMap<Long, Int>().apply {
        val h = JSONObject(text).getJSONObject("hourly"); val time = h.getJSONArray("time"); val aqi = h.getJSONArray("us_aqi")
        for (i in 0 until minOf(time.length(), aqi.length())) if (!aqi.isNull(i)) put(slot(time.getLong(i)), aqi.getInt(i))
    }
    fun at(seconds: Long): Int? = index[slot(seconds)]
    private fun slot(seconds: Long) = Math.floorDiv(seconds, 3600L)

    companion object {
        fun band(aqi: Int) = when { aqi <= 50 -> "جيدة"; aqi <= 100 -> "متوسطة"; aqi <= 150 -> "غير صحية للفئات الحساسة"; aqi <= 200 -> "غير صحية"; aqi <= 300 -> "غير صحية جدًا"; else -> "خطرة" }
    }
}
