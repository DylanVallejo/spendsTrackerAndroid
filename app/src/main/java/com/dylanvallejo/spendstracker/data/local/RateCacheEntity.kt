package com.dylanvallejo.spendstracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dylanvallejo.spendstracker.domain.model.RatesSnapshot

@Entity(tableName = "rate_cache")
data class RateCacheEntity(
    @PrimaryKey val baseCurrency: String,
    val rates: Map<String, Double>,
    val fetchedAt: Long
)

fun RateCacheEntity.toDomain(isStale: Boolean): RatesSnapshot = RatesSnapshot(
    baseCurrency = baseCurrency,
    rates = rates,
    fetchedAt = fetchedAt,
    isStale = isStale
)

fun RatesSnapshot.toEntity(): RateCacheEntity = RateCacheEntity(
    baseCurrency = baseCurrency,
    rates = rates,
    fetchedAt = fetchedAt
)
