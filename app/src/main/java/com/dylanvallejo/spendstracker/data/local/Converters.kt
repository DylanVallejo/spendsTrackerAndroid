package com.dylanvallejo.spendstracker.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {

    private val gson = Gson()
    private val mapType = object : TypeToken<Map<String, Double>>() {}.type

    @TypeConverter
    fun fromRatesMap(rates: Map<String, Double>): String = gson.toJson(rates)

    @TypeConverter
    fun toRatesMap(json: String): Map<String, Double> = gson.fromJson(json, mapType)
}
