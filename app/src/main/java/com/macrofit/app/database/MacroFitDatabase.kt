package com.macrofit.app.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MacroFitConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromInsightsList(list: List<String>?): String = gson.toJson(list ?: emptyList<String>())

    @TypeConverter
    fun toInsightsList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson<List<String>>(raw, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }
}

@Database(
    entities = [FoodEntryEntity::class, NutritionGoalEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(MacroFitConverters::class)
abstract class MacroFitDatabase : RoomDatabase() {
    abstract fun foodEntryDao(): FoodEntryDao
    abstract fun nutritionGoalDao(): NutritionGoalDao

    companion object {
        @Volatile
        private var INSTANCE: MacroFitDatabase? = null

        fun getInstance(context: Context): MacroFitDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MacroFitDatabase::class.java,
                    "macrofit.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
