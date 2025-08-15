package com.example.budgettracker.ui.dialogUtils

import android.view.View
import androidx.databinding.BindingAdapter

@BindingAdapter("noteVisibility")
fun setNoteVisibility(view: View, note: String?) {
    view.visibility = if (!note.isNullOrBlank()) View.VISIBLE else View.GONE
}