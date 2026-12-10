package com.macrofit.app.repository

import com.macrofit.app.database.FoodEntryDao
import com.macrofit.app.database.FoodEntryEntity
import com.macrofit.app.domain.NutritionCalculator
import com.macrofit.app.model.FoodEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class FoodRepository(private val dao: FoodEntryDao) {

    fun observeAllEntries(): Flow<List<FoodEntry>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeTodayEntries(): Flow<List<FoodEntry>> {
        val (start, end) = NutritionCalculator.todayBoundsMillis()
        return dao.observeByDateRange(start, end).map { list -> list.map { it.toDomain() } }
    }

    fun observeEntryById(id: Long): Flow<FoodEntry?> =
        dao.observeById(id).map { it?.toDomain() }

    fun searchEntries(query: String): Flow<List<FoodEntry>> {
        val trimmed = query.trim()
        return if (trimmed.isEmpty()) {
            observeAllEntries()
        } else {
            dao.search(trimmed).map { list -> list.map { it.toDomain() } }
        }
    }

    suspend fun insertEntry(entry: FoodEntry): Result<Long> = runCatching {
        val id = dao.insert(FoodEntryEntity.fromDomain(entry))
        if (id <= 0L) error("Database insert returned invalid row ID.")
        id
    }

    suspend fun deleteEntry(id: Long): Result<Unit> = runCatching {
        val existing = dao.getById(id)
        val deleted = dao.deleteById(id)
        if (deleted <= 0) error("Failed to delete entry from database.")
        existing?.imagePath?.takeIf { it.isNotBlank() }?.let { path ->
            runCatching { File(path).takeIf { it.exists() }?.delete() }
        }
    }
}
