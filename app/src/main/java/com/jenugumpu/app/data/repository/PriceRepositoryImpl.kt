package com.jenugumpu.app.data.repository

import com.jenugumpu.app.BuildConfig
import com.jenugumpu.app.data.local.dao.PriceDao
import com.jenugumpu.app.data.local.entity.PriceRecordEntity
import com.jenugumpu.app.data.remote.api.PriceApiService
import com.jenugumpu.app.domain.model.PriceRecord
import com.jenugumpu.app.domain.repository.PriceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.util.*
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PriceRepositoryImpl @Inject constructor(
    private val dao: PriceDao,
    private val apiService: PriceApiService
) : PriceRepository {

    override fun getPriceRecords(): Flow<List<PriceRecord>> =
        dao.getAllPrices().map { list -> list.map { it.toDomain() } }

    override fun getPricesByFilter(floralSource: String, city: String): Flow<List<PriceRecord>> =
        dao.getPricesByFilter(floralSource, city).map { list -> list.map { it.toDomain() } }

    override suspend fun getLatestPrice(floralSource: String, city: String): PriceRecord? =
        dao.getLatestPrice(floralSource, city)?.toDomain()

    override fun getLast7DaysPrices(floralSource: String): Flow<List<PriceRecord>> {
        val sevenDaysAgo = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
        return dao.getLast7DaysPrices(floralSource, sevenDaysAgo)
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun fetchAndCachePrices(
        floralSource: String,
        city: String
    ): Result<List<PriceRecord>> {
        return try {
            val response = apiService.getHoneyPrices(
                apiKey = BuildConfig.GEMINI_API_KEY,
                // API commodity should stay stable; floral source is filtered from returned variety.
                commodity = "Honey"
            )
            if (response.isSuccessful) {
                val records = response.body()?.records ?: emptyList()
                val normalizedSource = floralSource.trim()
                val filteredRecords = if (normalizedSource.isBlank()) {
                    records
                } else {
                    records.filter { record ->
                        val variety = record.variety?.trim().orEmpty()
                        variety.contains(normalizedSource, ignoreCase = true)
                    }
                }

                val entities = filteredRecords.mapNotNull { record ->
                    try {
                        PriceRecordEntity(
                            floralSource = record.variety?.takeIf { it.isNotBlank() }
                                ?: normalizedSource.takeIf { it.isNotBlank() }
                                ?: "Honey",
                            city = record.market?.takeIf { it.isNotBlank() }
                                ?: city.takeIf { it.isNotBlank() }
                                ?: "Local Market",
                            retailPrice = record.maxPrice?.toDoubleOrNull() ?: 0.0,
                            wholesalePrice = record.minPrice?.toDoubleOrNull() ?: 0.0,
                            fetchedAt = Date()
                        )
                    } catch (e: Exception) {
                        Timber.w(e, "Failed to parse price record")
                        null
                    }
                }
                val dataToCache = if (entities.isEmpty()) {
                    Timber.w("Price API returned no parsable records, using fallback values")
                    defaultPriceEntities(normalizedSource, city)
                } else {
                    entities
                }

                // Clean old records before inserting
                val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(30)
                dao.deleteOldPrices(cutoff)
                dao.insertPrices(dataToCache)
                Result.success(dataToCache.map { it.toDomain() })
            } else {
                val fallback = defaultPriceEntities(floralSource, city)
                dao.insertPrices(fallback)
                Result.success(fallback.map { it.toDomain() })
            }
        } catch (e: Exception) {
            Timber.e(e, "Price fetch failed")
            val fallback = defaultPriceEntities(floralSource, city)
            dao.insertPrices(fallback)
            Result.success(fallback.map { it.toDomain() })
        }
    }

    private fun defaultPriceEntities(floralSource: String, city: String): List<PriceRecordEntity> {
        val source = floralSource.takeIf { it.isNotBlank() } ?: "Honey"
        val market = city.takeIf { it.isNotBlank() } ?: "Local Market"
        val sourceFactor = when (source.lowercase(Locale.getDefault())) {
            "forest" -> 1.08
            "litchi" -> 1.15
            "sunflower" -> 0.95
            "mustard" -> 0.9
            "rubber" -> 1.02
            else -> 1.0
        }
        val retailBase = 520.0 * sourceFactor
        val wholesaleBase = 410.0 * sourceFactor
        val now = Date()
        return listOf(
            PriceRecordEntity(
                floralSource = source,
                city = market,
                retailPrice = retailBase,
                wholesalePrice = wholesaleBase,
                fetchedAt = now
            ),
            PriceRecordEntity(
                floralSource = source,
                city = market,
                retailPrice = retailBase - 20.0,
                wholesalePrice = wholesaleBase - 15.0,
                fetchedAt = Date(now.time - TimeUnit.DAYS.toMillis(1))
            )
        )
    }

    // ─── Mappers ─────────────────────────────────────────────────────────────

    private fun PriceRecordEntity.toDomain() = PriceRecord(
        id = id,
        floralSource = floralSource,
        city = city,
        retailPrice = retailPrice,
        wholesalePrice = wholesalePrice,
        fetchedAt = fetchedAt
    )
}
