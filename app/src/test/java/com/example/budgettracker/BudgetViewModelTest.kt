package com.example.budgettracker
import androidx.arch.core.executor.ArchTaskExecutor
import androidx.arch.core.executor.TaskExecutor
import com.example.budgettracker.data.BudgetDao
import com.example.budgettracker.viewmodel.BudgetViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.jupiter.api.*
import org.junit.jupiter.api.Assertions.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class BudgetViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var budgetDao: BudgetDao
    private lateinit var viewModel: BudgetViewModel

    @BeforeAll
    fun setupDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterAll
    fun cleanupDispatcher() {
        Dispatchers.resetMain()
    }

    @BeforeEach
    fun setup() {
        ArchTaskExecutor.getInstance().setDelegate(object : TaskExecutor() {
            override fun executeOnDiskIO(runnable: Runnable) = runnable.run()
            override fun postToMainThread(runnable: Runnable) = runnable.run()
            override fun isMainThread(): Boolean = true
        })

        budgetDao = mockk(relaxed = true)
        viewModel = BudgetViewModel(budgetDao)
    }

    @AfterEach
    fun tearDown() {
        ArchTaskExecutor.getInstance().setDelegate(null)
    }

    @Test
    fun `saveBudget with valid amount saves successfully`() = runTest {
        // Arrange
        viewModel.budgetAmount.value = "1500"
        coEvery { budgetDao.setBudget(any()) } just Runs

        // Act
        viewModel.saveBudget()
        advanceUntilIdle()

        // Assert
        assertEquals(true, viewModel.eventSuccess.value)
        coVerify { budgetDao.setBudget(match { it.amount == 1500.0 }) }
    }

    @Test
    fun `saveBudget with invalid amount posts error`() {
        viewModel.budgetAmount.value = "-200"
        viewModel.saveBudget()

        assertEquals("Invalid budget amount", viewModel.eventError.value)
    }
}




