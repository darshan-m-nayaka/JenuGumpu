package com.jenugumpu.app.domain.usecase.harvest

import com.jenugumpu.app.domain.model.HarvestEntry
import com.jenugumpu.app.domain.repository.HarvestRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllHarvestsUseCase @Inject constructor(
    private val repository: HarvestRepository
) {
    operator fun invoke(): Flow<List<HarvestEntry>> = repository.getAllHarvests()
}

class AddHarvestUseCase @Inject constructor(
    private val repository: HarvestRepository
) {
    suspend operator fun invoke(entry: HarvestEntry): Result<Long> {
        return try {
            require(entry.quantityKg > 0) { "Quantity must be positive" }
            require(entry.floralSource.isNotBlank()) { "Floral source is required" }
            val id = repository.insertHarvest(entry)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class UpdateHarvestUseCase @Inject constructor(
    private val repository: HarvestRepository
) {
    suspend operator fun invoke(entry: HarvestEntry): Result<Unit> {
        return try {
            require(entry.id > 0) { "Invalid harvest ID" }
            require(entry.quantityKg > 0) { "Quantity must be positive" }
            repository.updateHarvest(entry)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class DeleteHarvestUseCase @Inject constructor(
    private val repository: HarvestRepository
) {
    suspend operator fun invoke(entry: HarvestEntry): Result<Unit> {
        return try {
            repository.deleteHarvest(entry)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class GetHarvestByIdUseCase @Inject constructor(
    private val repository: HarvestRepository
) {
    suspend operator fun invoke(id: Long): HarvestEntry? = repository.getHarvestById(id)
}
