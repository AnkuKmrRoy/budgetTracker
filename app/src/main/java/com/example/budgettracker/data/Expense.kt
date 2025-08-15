package com.example.budgettracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Expense(@PrimaryKey(autoGenerate = true) val id: Int =0,
                   val amount: Double,
                   val category: String,
                   val date: String,
                   val note: String?
)
