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
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.data.Entry

import androidx.lifecycle.ViewModelProvider
import com.example.personal_financial_manager.ui.ViewModelFactory

import android.widget.Toast
import com.example.personal_financial_manager.data.service.ExcelService
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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
        val btnPieWeek = view.findViewById<Button>(R.id.btnPieWeek)
        val btnPieMonth = view.findViewById<Button>(R.id.btnPieMonth)
        val lineChart = view.findViewById<com.github.mikephil.charting.charts.LineChart>(R.id.lineChart)
        val btnWeek = view.findViewById<Button>(R.id.btnWeek)
        val btnMonth = view.findViewById<Button>(R.id.btnMonth)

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

        fun updatePie(incomeVal: Double, expenseVal: Double, center: String) {
            val entries = listOf(
                com.github.mikephil.charting.data.PieEntry(incomeVal.toFloat(), "Income"),
                com.github.mikephil.charting.data.PieEntry(expenseVal.toFloat(), "Expense")
            )
            val dataSet = com.github.mikephil.charting.data.PieDataSet(entries, "")
            dataSet.colors = mutableListOf(0xFF4CAF50.toInt(), 0xFFF44336.toInt())
            dataSet.valueTextSize = 14f
            dataSet.valueTextColor = 0xFFFFFFFF.toInt()
            pieChart.data = com.github.mikephil.charting.data.PieData(dataSet)
            pieChart.description.isEnabled = false
            pieChart.centerText = center
            pieChart.setCenterTextSize(16f)
            pieChart.invalidate()
        }

        btnPieWeek.setOnClickListener {
            val (start, end) = viewModel.currentWeekRange()
            var wIncome = 0.0
            var wExpense = 0.0
            viewModel.getWeeklyIncomeTotal(start, end).observe(viewLifecycleOwner) {
                wIncome = it ?: 0.0
                updatePie(wIncome, wExpense, "This Week")
            }
            viewModel.getWeeklyExpenseTotal(start, end).observe(viewLifecycleOwner) {
                wExpense = it ?: 0.0
                updatePie(wIncome, wExpense, "This Week")
            }
        }

        btnPieMonth.setOnClickListener {
            viewModel.currentMonth.value?.let { month ->
                viewModel.getMonthlyIncome(month).observe(viewLifecycleOwner) { mIncome ->
                    viewModel.getMonthlyExpense(month).observe(viewLifecycleOwner) { mExpense ->
                        updatePie(mIncome ?: 0.0, mExpense ?: 0.0, month)
                    }
                }
            }
        }
        
        fun updateLineChart(labels: List<String>, incomePoints: Map<String, Double>, expensePoints: Map<String, Double>) {
            val incomeEntries = ArrayList<Entry>()
            val expenseEntries = ArrayList<Entry>()
            for (i in labels.indices) {
                val d = labels[i]
                val inc = incomePoints[d] ?: 0.0
                val exp = expensePoints[d] ?: 0.0
                incomeEntries.add(Entry(i.toFloat(), inc.toFloat()))
                expenseEntries.add(Entry(i.toFloat(), exp.toFloat()))
            }
            val incomeSet = LineDataSet(incomeEntries, "Income")
            incomeSet.color = 0xFF4CAF50.toInt()
            incomeSet.valueTextColor = 0xFF4CAF50.toInt()
            incomeSet.lineWidth = 2f
            incomeSet.circleRadius = 3f
            incomeSet.setCircleColor(0xFF4CAF50.toInt())
            val expenseSet = LineDataSet(expenseEntries, "Expense")
            expenseSet.color = 0xFFF44336.toInt()
            expenseSet.valueTextColor = 0xFFF44336.toInt()
            expenseSet.lineWidth = 2f
            expenseSet.circleRadius = 3f
            expenseSet.setCircleColor(0xFFF44336.toInt())
            val lineData = LineData(incomeSet, expenseSet)
            lineChart.data = lineData
            lineChart.description.isEnabled = false
            lineChart.invalidate()
        }
        
        btnWeek.setOnClickListener {
            val (start, end) = viewModel.currentWeekRange()
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val labels = ArrayList<String>()
            val cal = Calendar.getInstance()
            cal.timeInMillis = start
            for (i in 0..6) {
                labels.add(sdf.format(Date(cal.timeInMillis)))
                cal.add(Calendar.DAY_OF_MONTH, 1)
            }
            var incomePoints: Map<String, Double> = emptyMap()
            var expensePoints: Map<String, Double> = emptyMap()
            viewModel.getDailyIncomeForWeek(start, end).observe(viewLifecycleOwner) { list ->
                incomePoints = list.associate { it.day to (it.total ?: 0.0) }
                updateLineChart(labels, incomePoints, expensePoints)
            }
            viewModel.getDailyExpenseForWeek(start, end).observe(viewLifecycleOwner) { list ->
                expensePoints = list.associate { it.day to (it.total ?: 0.0) }
                updateLineChart(labels, incomePoints, expensePoints)
            }
        }
        
        btnMonth.setOnClickListener {
            viewModel.currentMonth.value?.let { month ->
                val sdfDay = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
                val cal = Calendar.getInstance()
                cal.time = sdf.parse(month) ?: Date()
                cal.set(Calendar.DAY_OF_MONTH, 1)
                val labels = ArrayList<String>()
                val tmpCal = Calendar.getInstance()
                tmpCal.timeInMillis = cal.timeInMillis
                val lastDay = tmpCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                for (d in 1..lastDay) {
                    tmpCal.set(Calendar.DAY_OF_MONTH, d)
                    labels.add(sdfDay.format(Date(tmpCal.timeInMillis)))
                }
                var incomePoints: Map<String, Double> = emptyMap()
                var expensePoints: Map<String, Double> = emptyMap()
                viewModel.getDailyIncomeForMonth(month).observe(viewLifecycleOwner) { list ->
                    incomePoints = list.associate { it.day to (it.total ?: 0.0) }
                    updateLineChart(labels, incomePoints, expensePoints)
                }
                viewModel.getDailyExpenseForMonth(month).observe(viewLifecycleOwner) { list ->
                    expensePoints = list.associate { it.day to (it.total ?: 0.0) }
                    updateLineChart(labels, incomePoints, expensePoints)
                }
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
