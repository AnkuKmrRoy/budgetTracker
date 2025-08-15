package com.example.budgettracker.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.budgettracker.databinding.FragmentHomeBinding
import com.example.budgettracker.ui.dialogUtils.EditBudgetDialogFragment
import com.example.budgettracker.viewmodel.BudgetViewModel
import com.example.budgettracker.viewmodel.ExpenseViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val budgetViewModel: BudgetViewModel by viewModels()
    private val expenseViewModel: ExpenseViewModel by viewModels()

    private var currentBudgetAmount: Double = 0.0
    private var currentExpenses: Double = 0.0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner

        // Observe budget
        budgetViewModel.currentBudget.observe(viewLifecycleOwner) { budget ->
            currentBudgetAmount = budget?.amount ?: 0.0
            binding.tvMonthlyBudget.text = "₹%.2f".format(currentBudgetAmount)
            updateRemaining()
        }

        // Observe expenses
        expenseViewModel.totalExpenses.observe(viewLifecycleOwner) { total ->
            currentExpenses = total ?: 0.0
            binding.tvTotalExpense.text = "₹%.2f".format(currentExpenses)
            updateRemaining()
        }

        binding.btnEditBudget.setOnClickListener {
            EditBudgetDialogFragment().show(parentFragmentManager, "EditBudgetDialog")
        }

        return binding.root
    }

    private fun updateRemaining() {
        val remaining = currentBudgetAmount - currentExpenses
        binding.tvRemaining.text = "₹%.2f".format(remaining)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}