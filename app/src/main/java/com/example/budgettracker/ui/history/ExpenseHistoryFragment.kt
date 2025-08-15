package com.example.budgettracker.ui.history

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.budgettracker.databinding.FragmentExpenseHistoryBinding
import com.example.budgettracker.ui.history.adapter.ExpenseAdapter
import com.example.budgettracker.viewmodel.ExpenseViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.datetime.LocalDate
import java.util.Calendar


@AndroidEntryPoint
class ExpenseHistoryFragment : Fragment() {

    private var _binding: FragmentExpenseHistoryBinding? = null
    private val binding get() = _binding!!

    private val expenseViewModel: ExpenseViewModel by viewModels()
    private lateinit var expenseAdapter: ExpenseAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentExpenseHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupRecyclerView()
        setupCategorySpinner()
        setupDatePicker()
        setupClearDateButton()
        observeExpenseList()
    }

    override fun onResume() {
        super.onResume()
        clearFilter()
    }

    private fun setupRecyclerView() {
        expenseAdapter = ExpenseAdapter()
        binding.recyclerViewExpenses.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = expenseAdapter
        }
    }

    private fun setupCategorySpinner() {
        expenseViewModel.allCategories.observe(viewLifecycleOwner) { categories ->
            val categoryList = listOf("All") + categories
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                categoryList
            ).also {
                it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            binding.spinnerCategory.adapter = adapter

            binding.spinnerCategory.onItemSelectedListener =
                object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(
                        parent: AdapterView<*>?,
                        view: View?,
                        position: Int,
                        id: Long,
                    ) {
                        val selectedCategory = categoryList[position]
                        if (selectedCategory == "All") {
                            expenseViewModel.setCategoryFilter(null)
                        } else {
                            expenseViewModel.setCategoryFilter(selectedCategory)
                        }
                    }

                    override fun onNothingSelected(parent: AdapterView<*>?) {
                        expenseViewModel.setCategoryFilter(null)
                    }
                }
        }
    }

    private fun setupDatePicker() {
        binding.btnPickDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    val selectedDate = "%04d-%02d-%02d".format(year, month + 1, day)
                    binding.tvSelectedDate.text = selectedDate
                    expenseViewModel.setDateFilter(LocalDate.parse(selectedDate))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupClearDateButton() {
        binding.btnClearDate.setOnClickListener {
            clearFilter()
        }
    }

    private fun clearFilter(){
        expenseViewModel.setDateFilter(null)
        binding.tvSelectedDate.text = ""
        binding.spinnerCategory.setSelection(0)
    }


    private fun observeExpenseList() {
        // Observe all 3: filters and expense lists
        expenseViewModel.filterCategory.observe(viewLifecycleOwner) {
            updateDisplayedExpenses()
        }

        expenseViewModel.filterDate.observe(viewLifecycleOwner) {
            updateDisplayedExpenses()
        }

        expenseViewModel.allExpenses.observe(viewLifecycleOwner) {
            updateDisplayedExpenses()
        }

        expenseViewModel.filteredExpenses.observe(viewLifecycleOwner) {
            updateDisplayedExpenses()
        }
    }

    private fun updateDisplayedExpenses() {
        val isFiltered =
            expenseViewModel.filterCategory.value != null || expenseViewModel.filterDate.value != null

        val expenses = if (isFiltered) {
            expenseViewModel.filteredExpenses.value.orEmpty()
        } else {
            expenseViewModel.allExpenses.value.orEmpty()
        }

        expenseAdapter.setExpenses(expenses)
        binding.tvNoData.visibility = if (expenses.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


