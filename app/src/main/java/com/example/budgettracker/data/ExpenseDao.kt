package com.example.budgettracker.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)

    @Query("SELECT * FROM Expense ORDER BY date DESC")
    fun getAllExpenses(): LiveData<List<Expense>>

    @Query("SELECT SUM(amount) FROM Expense")
    fun getTotalExpenses(): LiveData<Double>

    @Query("SELECT * FROM Expense WHERE category = :category")
    fun getExpensesByCategory(category: String): LiveData<List<Expense>>

    @Query("SELECT * FROM Expense WHERE date = :date")
    fun getExpensesByDate(date: String): LiveData<List<Expense>>

    @Delete
    suspend fun deleteExpense(expense: Expense)

    @Query("SELECT DISTINCT category FROM Expense")
    fun getDistinctCategories(): LiveData<List<String>>

    @Query("SELECT category, SUM(amount) as total FROM expense GROUP BY category")
    fun getExpenseTotalPerCategory(): LiveData<List<CategoryExpense>>
}