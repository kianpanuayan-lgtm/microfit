package com.macrofit.app.repository

import com.macrofit.app.database.NutritionGoalDao
import com.macrofit.app.database.NutritionGoalEntity
import com.macrofit.app.model.NutritionGoal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NutritionGoalRepository(private val dao: NutritionGoalDao) {

    fun observeGoal(): Flow<NutritionGoal> =
        dao.observeGoal().map { it?.toDomain() ?: NutritionGoal() }

    suspend fun saveGoal(goal: NutritionGoal): Result<Unit> = runCatching {
        require(goal.dailyCalorieGoal in 500..10000) { "Calorie goal must be between 500 and 10,000 kcal." }
        require(goal.dailyProteinGoal in 10..600) { "Protein goal must be between 10 and 600 g." }
        require(goal.dailyCarbohydrateGoal in 10..1200) { "Carbohydrate goal must be between 10 and 1,200 g." }
        require(goal.dailyFatGoal in 10..400) { "Fat goal must be between 10 and 400 g." }
        dao.upsert(NutritionGoalEntity.fromDomain(goal.copy(id = 1, updatedAt = System.currentTimeMillis())))
    }
}
