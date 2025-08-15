package com.example.budgettracker

import androidx.arch.core.executor.ArchTaskExecutor
import androidx.arch.core.executor.TaskExecutor
import androidx.lifecycle.MutableLiveData
import com.example.budgettracker.data.ExpenseDao
import com.example.budgettracker.viewmodel.ExpenseViewModel
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import kotlinx.datetime.toKotlinLocalDate
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import java.time.LocalDate


@OptIn(ExperimentalCoroutinesApi::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ExpenseViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var expenseDao: ExpenseDao
    private lateinit var viewModel: ExpenseViewModel

    @BeforeAll
    fun setUpDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterAll
    fun resetDispatcher() {
        Dispatchers.resetMain()
    }

    @BeforeEach
    fun setup() {
        // Allow LiveData to work on JVM thread
        ArchTaskExecutor.getInstance().setDelegate(object : TaskExecutor() {
            override fun executeOnDiskIO(runnable: Runnable) = runnable.run()
            override fun postToMainThread(runnable: Runnable) = runnable.run()
            override fun isMainThread() = true
        })

        // Mock DAO responses
        expenseDao = mockk(relaxed = true)
        every { expenseDao.getAllExpenses() } returns MutableLiveData(emptyList())
        every { expenseDao.getDistinctCategories() } returns MutableLiveData(emptyList())

        viewModel = ExpenseViewModel(expenseDao)
    }

    @AfterEach
    fun tearDown() {
        ArchTaskExecutor.getInstance().setDelegate(null)
    }

    @Test
    fun `addExpense with valid input saves and triggers success`() = runTest(testDispatcher) {
        // Arrange
        viewModel.amount.value = "250"
        viewModel.category.value = "Food"
        viewModel.note.value = "Lunch"
        viewModel.dateText.value = "2025-07-26"

        coEvery { expenseDao.insertExpense(any()) } just Runs

        // Act
        viewModel.addExpense()
        advanceUntilIdle()

        // Assert
        assertEquals(true, viewModel.eventSuccess.value)
        coVerify {
            expenseDao.insertExpense(
                match {
                    it.amount == 250.0 &&
                            it.category == "Food" &&
                            it.date == "2025-07-26" &&
                            it.note == "Lunch"
                }
            )
        }
    }

    @Test
    fun `addExpense with invalid amount triggers error`() {
        viewModel.amount.value = "-100"
        viewModel.category.value = "Transport"
        viewModel.dateText.value = "2025-07-26"

        viewModel.addExpense()

        assertEquals("Invalid amount", viewModel.eventError.value)
    }

    @Test
    fun `addExpense with blank category triggers error`() {
        viewModel.amount.value = "100"
        viewModel.category.value = ""
        viewModel.dateText.value = "2025-07-26"

        viewModel.addExpense()

        assertEquals("Category and date are required", viewModel.eventError.value)
    }

    @Test
    fun `setCategoryFilter updates filter correctly`() {
        viewModel.setCategoryFilter("Bills")
        assertEquals("Bills", viewModel._filterCategory.value)
    }

    @Test
    fun `setDateFilter updates filter correctly`() {
        val date = LocalDate.of(2025, 7, 26)
        viewModel.setDateFilter(date.toKotlinLocalDate())
        assertEquals("2025-07-26", viewModel._filterDate.value)
    }

    @Test
    fun `clearFilters resets both filters`() {
        viewModel.setCategoryFilter("Bills")
        viewModel.setDateFilter(LocalDate.of(2025, 7, 26).toKotlinLocalDate())

        viewModel.clearFilters()

        assertNull(viewModel._filterCategory.value)
        assertNull(viewModel._filterDate.value)
    }
}

