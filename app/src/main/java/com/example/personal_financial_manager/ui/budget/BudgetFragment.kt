package com.example.personal_financial_manager.ui.budget

import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.res.ColorStateList
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.personal_financial_manager.R
import com.example.personal_financial_manager.ui.ViewModelFactory

class BudgetFragment : Fragment() {

    private lateinit var viewModel: BudgetViewModel
    private var currentBudgetId: Long = 0
    private var overspendAlertShown: Boolean = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_budget, container, false)
        val factory = ViewModelFactory(requireContext())
        viewModel = ViewModelProvider(this, factory)[BudgetViewModel::class.java]

        val textMonth: TextView = view.findViewById(R.id.text_month)
        val editBudget: EditText = view.findViewById(R.id.edit_budget_amount)
        val btnSave: Button = view.findViewById(R.id.btn_save_budget)
        val textSpent: TextView = view.findViewById(R.id.text_spent)
        val textRemaining: TextView = view.findViewById(R.id.text_remaining)
        val progressBar: ProgressBar = view.findViewById(R.id.progress_budget)

        viewModel.currentMonth.observe(viewLifecycleOwner) { month ->
            textMonth.text = "Budget for $month"
            overspendAlertShown = false

            viewModel.getBudget(month).observe(viewLifecycleOwner) { budget ->
                if (budget != null) {
                    currentBudgetId = budget.id
                    editBudget.setText(budget.amount.toString())
                    updateOverview(budget.amount, textSpent, textRemaining, progressBar, month)
                } else {
                    currentBudgetId = 0
                    editBudget.setText("")
                    updateOverview(0.0, textSpent, textRemaining, progressBar, month)
                }
            }
        }

        btnSave.setOnClickListener {
            val amountStr = editBudget.text.toString()
            if (amountStr.isNotEmpty()) {
                val amount = amountStr.toDouble()
                viewModel.saveBudget(currentBudgetId, amount)
                Toast.makeText(context, "Budget Saved", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }

    private fun updateOverview(
        limit: Double,
        textSpent: TextView,
        textRemaining: TextView,
        progressBar: ProgressBar,
        month: String
    ) {
        viewModel.getMonthlyExpense(month).observe(viewLifecycleOwner) { expense ->
            val spent = expense ?: 0.0
            textSpent.text = String.format("$%.2f", spent)
            
            val remaining = limit - spent
            textRemaining.text = String.format("$%.2f", remaining)

            if (limit > 0) {
                val progress = ((spent / limit) * 100).toInt()
                progressBar.progress = progress
                if (spent > limit) {
                    textRemaining.setTextColor(Color.parseColor("#F44336"))
                    progressBar.progressTintList = ColorStateList.valueOf(Color.parseColor("#F44336"))
                    if (!overspendAlertShown) {
                        overspendAlertShown = true
                        AlertDialog.Builder(requireContext())
                            .setTitle("超支提醒")
                            .setMessage(String.format("本月已超支 %.2f 元", spent - limit))
                            .setPositiveButton("知道了", null)
                            .show()
                        val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            vibrator.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator.vibrate(300)
                        }
                    }
                } else {
                    textRemaining.setTextColor(Color.parseColor("#0E9F6E"))
                    progressBar.progressTintList = ColorStateList.valueOf(Color.parseColor("#4CAF50"))
                }
            } else {
                progressBar.progress = 0
                textRemaining.setTextColor(Color.parseColor("#0E9F6E"))
                progressBar.progressTintList = ColorStateList.valueOf(Color.parseColor("#4CAF50"))
            }
        }
    }
}
