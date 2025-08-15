package com.example.budgettracker.viewmodel

import androidx.lifecycle.*
import com.example.budgettracker.data.CategoryExpense
import com.example.budgettracker.data.Expense
import com.example.budgettracker.data.ExpenseDao

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import javax.inject.Inject

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val expenseDao: ExpenseDao
) : ViewModel() {

    // Add Expense Fields
    val amount = MutableLiveData<String>()
    val category = MutableLiveData<String>()
    val note = MutableLiveData<String>()
    val dateText = MutableLiveData<String>()
    val categoryExpenses: LiveData<List<CategoryExpense>> = expenseDao.getExpenseTotalPerCategory()

    val totalExpenses: LiveData<Double?> = expenseDao.getTotalExpenses() as LiveData<Double?>

    private val _eventSuccess = MutableLiveData<Boolean>()
    val eventSuccess: LiveData<Boolean> get() = _eventSuccess

    private val _eventError = MutableLiveData<String?>()
    val eventError: LiveData<String?> get() = _eventError


    fun addExpense() {
        val amountValue = amount.value?.toDoubleOrNull()
        if (amountValue == null || amountValue <= 0) {
            _eventError.value = "Invalid amount"
            return
        }

        val categoryValue = category.value ?: ""
        val noteValue = note.value ?: ""
        val dateValue = dateText.value ?: ""

        if (categoryValue.isBlank() || categoryValue == "Expense Type" || dateValue.isBlank()) {
            _eventError.value = "Category and date are required"
            return
        }

        val expense = Expense(
            amount = amountValue,
            category = categoryValue,
            date = dateValue,
            note = noteValue
        )

        viewModelScope.launch(Dispatchers.IO) {
            expenseDao.insertExpense(expense)
            _eventSuccess.postValue(true)
        }
    }

    fun resetEvents() {
        _eventSuccess.value = false
        _eventError.value = null
    }

    // ---------------------------
    // Expense History Support
    // ---------------------------

    // Filters
    val _filterCategory = MutableLiveData<String?>(null)
    val filterCategory: LiveData<String?> get() = _filterCategory
    val _filterDate = MutableLiveData<String?>(null)
    val filterDate: LiveData<String?> get() = _filterDate

    fun setCategoryFilter(category: String?) {
        _filterCategory.value = category
    }

    fun setDateFilter(date: LocalDate?) {
        _filterDate.value = date?.toString()
    }

    fun clearFilters() {
        _filterCategory.value = null
        _filterDate.value = null
    }

    // All expenses from DB (LiveData)
    internal val allExpenses: LiveData<List<Expense>> = expenseDao.getAllExpenses()

    // Filtered expenses
    val filteredExpenses: LiveData<List<Expense>> = MediatorLiveData<List<Expense>>().apply {
        var sourceList: List<Expense> = emptyList()
        var category: String? = null
        var date: String? = null

        fun update() {
            value = sourceList.filter {
                (category == null || it.category == category) &&
                        (date == null || it.date == date)
            }
        }

        addSource(allExpenses) {
            sourceList = it
            update()
        }

        addSource(_filterCategory) {
            category = it
            update()
        }

        addSource(_filterDate) {
            date = it
            update()
        }
    }

    // Category list for spinner
    val allCategories: LiveData<List<String>> = expenseDao.getDistinctCategories()
}
