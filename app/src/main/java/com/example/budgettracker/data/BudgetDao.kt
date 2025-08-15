package com.example.budgettracker.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setBudget(budget: Budget) // Make this suspend

    @Query("SELECT * FROM Budget WHERE id = 1")
    fun getBudget(): LiveData<Budget?> // LiveData is OK if you're observing
}