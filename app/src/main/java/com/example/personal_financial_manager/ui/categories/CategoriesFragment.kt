package com.example.personal_financial_manager.ui.categories

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.personal_financial_manager.R
import com.example.personal_financial_manager.ui.ViewModelFactory

class CategoriesFragment : Fragment() {

    private lateinit var viewModel: CategoriesViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_categories, container, false)
        val factory = ViewModelFactory(requireContext())
        viewModel = ViewModelProvider(this, factory)[CategoriesViewModel::class.java]

        val etNewCategory = view.findViewById<EditText>(R.id.etNewCategory)
        val btnAdd = view.findViewById<Button>(R.id.btnAddCategory)
        val containerCategories = view.findViewById<LinearLayout>(R.id.containerCategories)

        btnAdd.setOnClickListener {
            val name = etNewCategory.text.toString()
            if (name.isNotEmpty()) {
                viewModel.addCategory(name)
                etNewCategory.setText("")
                Toast.makeText(context, "Category Added", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.categories.observe(viewLifecycleOwner) { categories ->
            containerCategories.removeAllViews()
            for (cat in categories) {
                val tv = TextView(context)
                tv.text = cat.name
                tv.textSize = 18f
                tv.setPadding(16, 16, 16, 16)
                containerCategories.addView(tv)
            }
        }

        return view
    }
}
