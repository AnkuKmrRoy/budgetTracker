package com.example.budgettracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity
data class Budget(@PrimaryKey val id:Int =1,val amount:Double)
