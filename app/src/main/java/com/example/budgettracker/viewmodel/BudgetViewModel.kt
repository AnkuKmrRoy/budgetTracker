package com.example.budgettracker.viewmodel

import androidx.lifecycle.*
import com.example.budgettracker.data.Budget
import com.example.budgettracker.data.BudgetDao

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetDao: BudgetDao
) : ViewModel() {

    val budgetAmount = MutableLiveData<String>()

    // 1. Observe raw Budget from DB
    val currentBudget: LiveData<Budget?> = budgetDao.getBudget()

    // 2. Expose total budget amount as LiveData<Double>
    val totalBudget: LiveData<Double> = currentBudget.map {
        it?.amount ?: 0.0
    }

    // 3. Error and success events
    private val _eventSuccess = MutableLiveData<Boolean>()
    val eventSuccess: LiveData<Boolean> get() = _eventSuccess

    private val _eventError = MutableLiveData<String?>()
    val eventError: LiveData<String?> get() = _eventError

    // 4. Save/update budget
    fun saveBudget() {
        val amountValue = budgetAmount.value?.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            _eventError.value = "Invalid budget amount"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val budget = Budget(amount = amountValue)
            budgetDao.setBudget(budget)
            _eventSuccess.postValue(true)
        }
    }

    // 5. Reset events
    fun resetEvents() {
        _eventSuccess.value = false
        _eventError.value = null
    }

    // 6. Load current budget value into editable field
    fun loadExistingBudget(existing: Budget?) {
        budgetAmount.value = existing?.amount?.toString() ?: ""
    }

    // 7. Calculate remaining budget based on expenses
    fun getRemainingBudget(totalExpenses: LiveData<Double?>): LiveData<Double> {
        return MediatorLiveData<Double>().apply {
            var expenses = 0.0
            var budget = 0.0

            fun update() {
                value = budget - expenses
            }

            addSource(totalExpenses) {
                expenses = it ?: 0.0
                update()
            }

            addSource(totalBudget) {
                budget = it ?: 0.0
                update()
            }
        }
    }
}
