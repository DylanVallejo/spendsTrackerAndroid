package com.dylanvallejo.spendstracker.data.remote

import com.google.gson.annotations.SerializedName

data class RatesResponseDto(
    @SerializedName("result") val result: String,
    @SerializedName("base_code") val baseCode: String,
    @SerializedName("time_last_update_unix") val lastUpdateUnix: Long,
    @SerializedName("rates") val rates: Map<String, Double>
)
