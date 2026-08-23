package com.dylanvallejo.spendstracker.data.repository

import com.dylanvallejo.spendstracker.data.local.RateCacheDao
import com.dylanvallejo.spendstracker.data.local.toDomain
import com.dylanvallejo.spendstracker.data.local.toEntity
import com.dylanvallejo.spendstracker.data.remote.RatesApiService
import com.dylanvallejo.spendstracker.domain.model.RatesSnapshot
import com.dylanvallejo.spendstracker.domain.model.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.flow
import java.io.IOException

class RateRepository(
    private val api: RatesApiService,
    private val rateCacheDao: RateCacheDao
) {

    fun observeRates(baseCurrency: String): Flow<Resource<RatesSnapshot>> = flow {
        emit(Resource.Loading)
        try {
            val response = api.getLatestRates(baseCurrency)
            val snapshot = RatesSnapshot(
                baseCurrency = response.baseCode,
                rates = response.rates,
                fetchedAt = response.lastUpdateUnix * 1000,
                isStale = false
            )
            rateCacheDao.upsert(snapshot.toEntity())
            emit(Resource.Success(snapshot))
        } catch (e: IOException) {
            emitCachedOrError(baseCurrency, "Sin conexión a internet")
        } catch (e: Exception) {
            emitCachedOrError(baseCurrency, e.message ?: "No se pudieron obtener las tasas")
        }
    }

    private suspend fun FlowCollector<Resource<RatesSnapshot>>.emitCachedOrError(
        baseCurrency: String,
        errorMessage: String
    ) {
        val cached = rateCacheDao.get(baseCurrency)
        if (cached != null) {
            emit(Resource.Success(cached.toDomain(isStale = true)))
        } else {
            emit(Resource.Error(errorMessage))
        }
    }
}
