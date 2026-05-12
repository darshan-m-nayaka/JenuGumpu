package com.jenugumpu.app.domain.usecase.batch

import com.jenugumpu.app.domain.model.HoneyBatch
import com.jenugumpu.app.domain.repository.BatchRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllBatchesUseCase @Inject constructor(
    private val repository: BatchRepository
) {
    operator fun invoke(): Flow<List<HoneyBatch>> = repository.getAllBatches()
}

class CreateBatchUseCase @Inject constructor(
    private val repository: BatchRepository
) {
    suspend operator fun invoke(batch: HoneyBatch): Result<HoneyBatch> {
        return try {
            val code = repository.generateBatchCode()
            val batchWithCode = batch.copy(batchCode = code)
            val id = repository.insertBatch(batchWithCode)
            Result.success(batchWithCode.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class GetBatchByCodeUseCase @Inject constructor(
    private val repository: BatchRepository
) {
    suspend operator fun invoke(code: String): HoneyBatch? = repository.getBatchByCode(code)
}

class DeleteBatchUseCase @Inject constructor(
    private val repository: BatchRepository
) {
    suspend operator fun invoke(batch: HoneyBatch): Result<Unit> {
        return try {
            repository.deleteBatch(batch)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
