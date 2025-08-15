package com.example.budgettracker.ui.piechart

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.budgettracker.viewmodel.BudgetViewModel
import com.example.budgettracker.viewmodel.ExpenseViewModel
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.utils.ColorTemplate
import dagger.hilt.android.AndroidEntryPoint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import com.example.budgettracker.databinding.FragmentExpenseChartBinding
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet

@AndroidEntryPoint
class ExpenseChartFragment : Fragment() {

    private var _binding: FragmentExpenseChartBinding? = null
    private val binding get() = _binding!!

    private val expenseViewModel: ExpenseViewModel by viewModels()
    private val budgetViewModel: BudgetViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentExpenseChartBinding.inflate(inflater, container, false)
        binding.expenseViewModel = expenseViewModel
        binding.budgetViewModel = budgetViewModel
        binding.lifecycleOwner = viewLifecycleOwner
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observePieChartData()
    }

    private fun observePieChartData() {
        val pieChart = binding.pieChart

        // Combine both budget and category expense
        expenseViewModel.categoryExpenses.observe(viewLifecycleOwner) { categoryExpenses ->
            expenseViewModel.totalExpenses.observe(viewLifecycleOwner) { totalExpenses ->
                budgetViewModel.totalBudget.observe(viewLifecycleOwner) { totalBudget ->

                    val entries = mutableListOf<PieEntry>()
                    val colors = mutableListOf<Int>()

                    // Add categories
                    categoryExpenses.forEach {
                        entries.add(PieEntry(it.total.toFloat(), it.category))
                        colors.add(ColorTemplate.MATERIAL_COLORS.random())
                    }

                    // Remaining budget
                    val remaining = (totalBudget ?: 0.0) - (totalExpenses ?: 0.0)
                    if (remaining > 0) {
                        entries.add(PieEntry(remaining.toFloat(), "Remaining"))
                        colors.add(Color.GRAY)
                    }

                    val dataSet = PieDataSet(entries, "")
                    dataSet.colors = colors

                    val pieData = PieData(dataSet)
                    pieData.setValueTextSize(12f)
                    pieData.setValueTextColor(Color.WHITE)

                    pieChart.data = pieData
                    pieChart.description.isEnabled = false
                    pieChart.setUsePercentValues(true)
                    pieChart.setEntryLabelColor(Color.BLACK)
                    pieChart.invalidate()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
