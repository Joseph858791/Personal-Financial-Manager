package com.example.personal_financial_manager.ui.ocr

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.personal_financial_manager.R
import com.example.personal_financial_manager.ui.ViewModelFactory
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.ImageView

class OcrFragment : Fragment() {

    private lateinit var viewModel: OcrViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_ocr, container, false)
        val factory = ViewModelFactory(requireContext())
        viewModel = ViewModelProvider(this, factory)[OcrViewModel::class.java]

        val btnSelect = view.findViewById<Button>(R.id.btnSelectImage)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val layoutResult = view.findViewById<LinearLayout>(R.id.layout_result)
        val etMerchant = view.findViewById<EditText>(R.id.et_merchant)
        val etAmount = view.findViewById<EditText>(R.id.et_amount)
        val btnSave = view.findViewById<Button>(R.id.btn_confirm_save)
        val imgPreview = view.findViewById<ImageView>(R.id.img_preview)

        val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                imgPreview.setImageURI(uri)
                viewModel.scanImage(requireContext(), uri.toString())
            } else {
                Toast.makeText(context, "未选择图片", Toast.LENGTH_SHORT).show()
            }
        }

        btnSelect.setOnClickListener {
            pickImage.launch("image/*")
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            btnSelect.isEnabled = !loading
        }

        viewModel.ocrResult.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                layoutResult.visibility = View.VISIBLE
                etMerchant.setText(result.merchant)
                etAmount.setText(result.amount.toString())
            }
        }

        btnSave.setOnClickListener {
            val amountStr = etAmount.text.toString()
            val merchant = etMerchant.text.toString()
            
            if (amountStr.isNotEmpty()) {
                val amount = amountStr.toDouble()
                viewModel.saveTransaction(amount, "expense", "OCR: $merchant")
                Toast.makeText(context, "Transaction Saved!", Toast.LENGTH_SHORT).show()
                layoutResult.visibility = View.GONE
                etAmount.setText("")
                etMerchant.setText("")
            } else {
                Toast.makeText(context, "Invalid Amount", Toast.LENGTH_SHORT).show()
            }
        }
        
        viewModel.error.observe(viewLifecycleOwner) { err ->
            if (err != null) {
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}
