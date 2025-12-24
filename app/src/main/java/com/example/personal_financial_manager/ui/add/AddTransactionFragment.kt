package com.example.personal_financial_manager.ui.add

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.personal_financial_manager.R
import com.example.personal_financial_manager.ui.ViewModelFactory

class AddTransactionFragment : Fragment() {
    private lateinit var vm: TransactionViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_add_transaction, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        vm = ViewModelProvider(this, ViewModelFactory(requireContext())).get(TransactionViewModel::class.java)
        val etAmount = view.findViewById<EditText>(R.id.etAmount)
        val etNote = view.findViewById<EditText>(R.id.etNote)
        val rbExpense = view.findViewById<RadioButton>(R.id.rbExpense)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        btnSave.setOnClickListener {
            val amount = etAmount.text.toString().toDoubleOrNull() ?: 0.0
            val note = etNote.text.toString()
            val type = if (rbExpense.isChecked) "expense" else "income"
            vm.add(amount, type, null, note, System.currentTimeMillis())
            etAmount.setText("")
            etNote.setText("")
        }
    }
}
