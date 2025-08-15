package com.example.budgettracker.ui.dialogUtils

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.example.budgettracker.databinding.DialogEditBudgetBinding
import com.example.budgettracker.viewmodel.BudgetViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EditBudgetDialogFragment : DialogFragment() {

    private var _binding: DialogEditBudgetBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BudgetViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogEditBudgetBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel

        observeViewModel()
        return binding.root
    }

    private fun observeViewModel() {
        // Preload budget into text field
        viewModel.currentBudget.observe(viewLifecycleOwner) {
            viewModel.loadExistingBudget(it)
        }

        viewModel.eventSuccess.observe(viewLifecycleOwner) {
            if (it == true) {
                Toast.makeText(requireContext(), "Budget saved", Toast.LENGTH_SHORT).show()
                viewModel.resetEvents()
                dismiss()
            }
        }

        viewModel.eventError.observe(viewLifecycleOwner) {
            it?.let { msg ->
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                viewModel.resetEvents()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}