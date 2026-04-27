package com.example.keunangansederhana

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var adapter: TransactionAdapter
    private lateinit var tvTotalBalance: TextView
    private lateinit var tvTotalIncome: TextView
    private lateinit var tvTotalExpense: TextView
    private lateinit var pieChart: PieChart

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        setupViews()
        setupRecyclerView()
        
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddTransactionActivity::class.java))
        }

        findViewById<TextView>(R.id.btnSeeAll).setOnClickListener {
            startActivity(Intent(this, AllTransactionsActivity::class.java))
        }
    }

    private fun setupViews() {
        tvTotalBalance = findViewById(R.id.tvTotalBalance)
        tvTotalIncome = findViewById(R.id.tvTotalIncome)
        tvTotalExpense = findViewById(R.id.tvTotalExpense)
        pieChart = findViewById(R.id.pieChart)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupRecyclerView() {
        val rvTransactions = findViewById<RecyclerView>(R.id.rvTransactions)
        adapter = TransactionAdapter(emptyList()) { transaction ->
            val intent = Intent(this, AddTransactionActivity::class.java)
            intent.putExtra("TRANSACTION", transaction)
            startActivity(intent)
        }
        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        updateDashboard()
    }

    private fun updateDashboard() {
        val transactions = TransactionRepository.getAllTransactions()
        adapter.updateData(transactions.take(5))
        
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0
        
        tvTotalBalance.text = numberFormat.format(TransactionRepository.getBalance())
        tvTotalIncome.text = numberFormat.format(TransactionRepository.getTotalIncome())
        tvTotalExpense.text = numberFormat.format(TransactionRepository.getTotalExpense())
        
        updatePieChart()
    }

    private fun updatePieChart() {
        val totalIncome = TransactionRepository.getTotalIncome()
        val totalExpense = TransactionRepository.getTotalExpense()
        val balance = TransactionRepository.getBalance()
        
        if (totalIncome <= 0.0 && totalExpense <= 0.0) {
            pieChart.clear()
            pieChart.setNoDataText("Belum ada data transaksi")
            pieChart.invalidate()
            return
        }

        val entries = ArrayList<PieEntry>()
        val colors = mutableListOf<Int>()

        if (totalExpense > 0) {
            entries.add(PieEntry(totalExpense.toFloat(), "Keluar"))
            colors.add(ContextCompat.getColor(this, R.color.expense_red))
        }

        if (balance > 0) {
            entries.add(PieEntry(balance.toFloat(), "Sisa"))
            colors.add(ContextCompat.getColor(this, R.color.income_green))
        }

        val dataSet = PieDataSet(entries, "")
        dataSet.colors = colors
        dataSet.valueTextColor = Color.WHITE
        dataSet.valueTextSize = 14f
        dataSet.setSliceSpace(3f)

        val data = PieData(dataSet)
        data.setValueFormatter(PercentFormatter(pieChart))
        
        pieChart.data = data
        pieChart.description.isEnabled = false
        pieChart.centerText = "Arus Kas"
        pieChart.setCenterTextColor(Color.WHITE)
        pieChart.setCenterTextSize(16f)
        pieChart.setHoleColor(Color.TRANSPARENT)
        pieChart.setEntryLabelColor(Color.WHITE)
        pieChart.setEntryLabelTextSize(12f)
        pieChart.animateY(1000)
        
        pieChart.setUsePercentValues(true)
        pieChart.setDrawEntryLabels(true)
        pieChart.legend.isEnabled = false
        pieChart.invalidate()
    }
}