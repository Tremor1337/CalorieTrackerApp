package com.example.calorietrackerapp.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DatabaseHelper(context: Context) {

    private val database = FoodDatabase.getDatabase(context)
    private val db = database.openHelper.writableDatabase

    suspend fun insertFoodEntry(foodEntry: FoodEntry) = withContext(Dispatchers.IO) {
        val sql = "INSERT INTO food_entries (foodName, calories, servingSize, servingUnit, timestamp) VALUES (?, ?, ?, ?, ?)"
        val stmt = db.compileStatement(sql)
        stmt.bindString(1, foodEntry.foodName)
        stmt.bindDouble(2, foodEntry.calories)
        stmt.bindDouble(3, foodEntry.servingSize)
        stmt.bindString(4, foodEntry.servingUnit)
        stmt.bindLong(5, foodEntry.timestamp)
        stmt.executeInsert()
    }

    suspend fun getAllFoodEntries(): List<FoodEntry> = withContext(Dispatchers.IO) {
        val cursor = db.query("SELECT * FROM food_entries ORDER BY timestamp DESC", emptyArray())
        val entries = mutableListOf<FoodEntry>()

        while (cursor.moveToNext()) {
            val id = cursor.getInt(0)
            val foodName = cursor.getString(1)
            val calories = cursor.getDouble(2)
            val servingSize = cursor.getDouble(3)
            val servingUnit = cursor.getString(4) ?: "g"
            val timestamp = cursor.getLong(5)

            entries.add(FoodEntry(id, foodName, calories, servingSize, servingUnit, timestamp))
        }
        cursor.close()
        return@withContext entries
    }

    suspend fun updateFoodEntry(foodEntry: FoodEntry) = withContext(Dispatchers.IO) {
        val sql = "UPDATE food_entries SET foodName = ?, calories = ?, servingSize = ?, servingUnit = ? WHERE id = ?"
        val stmt = db.compileStatement(sql)
        stmt.bindString(1, foodEntry.foodName)
        stmt.bindDouble(2, foodEntry.calories)
        stmt.bindDouble(3, foodEntry.servingSize)
        stmt.bindString(4, foodEntry.servingUnit)
        stmt.bindLong(5, foodEntry.id.toLong())
        stmt.executeUpdateDelete()
    }

    suspend fun deleteFoodEntry(foodId: Int) = withContext(Dispatchers.IO) {
        val sql = "DELETE FROM food_entries WHERE id = ?"
        val stmt = db.compileStatement(sql)
        stmt.bindLong(1, foodId.toLong())
        stmt.executeUpdateDelete()
    }
}
