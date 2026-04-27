package com.example.keunangansederhana

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AllTransactionsActivity : AppCompatActivity() {

    private lateinit var adapter: TransactionAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_all_transactions)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val rvAllTransactions = findViewById<RecyclerView>(R.id.rvAllTransactions)
        
        adapter = TransactionAdapter(emptyList()) { transaction ->
            val intent = Intent(this, AddTransactionActivity::class.java)
            intent.putExtra("TRANSACTION", transaction)
            startActivity(intent)
        }
        
        rvAllTransactions.layoutManager = LinearLayoutManager(this)
        rvAllTransactions.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        adapter.updateData(TransactionRepository.getAllTransactions())
    }
}