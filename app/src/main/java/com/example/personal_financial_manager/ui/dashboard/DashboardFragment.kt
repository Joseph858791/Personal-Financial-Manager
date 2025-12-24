package com.example.personal_financial_manager.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.personal_financial_manager.R
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

class DashboardFragment : Fragment() {
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val pieChart = view.findViewById<PieChart>(R.id.pieChart)
        val entries = listOf(
            PieEntry(0f, "收入"),
            PieEntry(0f, "支出")
        )
        val dataSet = PieDataSet(entries, "")
        dataSet.setColors(intArrayOf(0xFF4CAF50.toInt(), 0xFFF44336.toInt()), requireContext())
        pieChart.data = PieData(dataSet)
        pieChart.invalidate()

        view.findViewById<Button>(R.id.btnAdd).setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_add)
        }
        view.findViewById<Button>(R.id.btnBudget).setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_budget)
        }
        view.findViewById<Button>(R.id.btnCategories).setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_categories)
        }
        view.findViewById<Button>(R.id.btnOcr).setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_ocr)
        }
        val tvSummary = view.findViewById<TextView>(R.id.tvSummary)
        tvSummary.text = "本月收入 0 | 支出 0"
    }
}
