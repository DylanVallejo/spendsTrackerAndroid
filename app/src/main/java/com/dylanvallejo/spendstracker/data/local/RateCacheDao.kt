package com.dylanvallejo.spendstracker.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface RateCacheDao {

    @Upsert
    suspend fun upsert(rateCache: RateCacheEntity)

    @Query("SELECT * FROM rate_cache WHERE baseCurrency = :baseCurrency")
    suspend fun get(baseCurrency: String): RateCacheEntity?
}
