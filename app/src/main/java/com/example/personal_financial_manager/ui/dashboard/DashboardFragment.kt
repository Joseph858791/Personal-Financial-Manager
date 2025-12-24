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

import androidx.lifecycle.ViewModelProvider
import com.example.personal_financial_manager.ui.ViewModelFactory

import android.widget.Toast
import com.example.personal_financial_manager.data.service.ExcelService

class DashboardFragment : Fragment() {

    private lateinit var viewModel: DashboardViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val factory = ViewModelFactory(requireContext())
        viewModel = ViewModelProvider(this, factory)[DashboardViewModel::class.java]

        val pieChart = view.findViewById<PieChart>(R.id.pieChart)
        val tvSummary = view.findViewById<TextView>(R.id.tvSummary)

        viewModel.currentMonth.observe(viewLifecycleOwner) { month ->
            var income = 0.0
            var expense = 0.0

            fun updateChart() {
                // 空值保护：避免空指针
                val safeIncome = income ?: 0.0
                val safeExpense = expense ?: 0.0
                val safeMonth = month ?: "Unknown Month"

                val entries = listOf(
                    PieEntry(safeIncome.toFloat(), "Income"),
                    PieEntry(safeExpense.toFloat(), "Expense")
                )
                val dataSet = PieDataSet(entries, "")

                // 核心修复：绕过资源解析，直接设置颜色（PieChart 推荐写法）
                // 方式1：为每个 Entry 单独设置颜色（最稳定）
                dataSet.colors = mutableListOf(
                    0xFF4CAF50.toInt(), // 绿色（Income）
                    0xFFF44336.toInt()  // 红色（Expense）
                )

                // 方式2（备选）：用 addColor 逐个添加（效果同上）
                // dataSet.addColor(0xFF4CAF50.toInt())
                // dataSet.addColor(0xFFF44336.toInt())

                dataSet.valueTextSize = 14f
                dataSet.valueTextColor = 0xFFFFFFFF.toInt() // 白色文本

                pieChart.data = PieData(dataSet)
                pieChart.description.isEnabled = false
                pieChart.centerText = safeMonth
                pieChart.setCenterTextSize(16f)
                pieChart.invalidate() // 刷新图表

                // 格式化汇总文本
                tvSummary.text = String.format(
                    "Month: %s | Income: %.2f | Expense: %.2f",
                    safeMonth, safeIncome, safeExpense
                )
            }

            viewModel.getMonthlyIncome(month).observe(viewLifecycleOwner) { 
                income = it ?: 0.0
                updateChart()
            }
            
            viewModel.getMonthlyExpense(month).observe(viewLifecycleOwner) {
                expense = it ?: 0.0
                updateChart()
            }
        }
        
        // Export handling
        viewModel.exportResult.observe(viewLifecycleOwner) { transactions ->
            if (transactions != null) {
                val excelService = ExcelService(requireContext())
                val file = excelService.exportTransactions(transactions)
                if (file != null) {
                    Toast.makeText(requireContext(), "Exported to: ${file.absolutePath}", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(requireContext(), "Export Failed", Toast.LENGTH_SHORT).show()
                }
                viewModel.clearExportResult()
            }
        }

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
        
        view.findViewById<Button>(R.id.btnExport).setOnClickListener {
            viewModel.requestExportData()
        }
    }
}
