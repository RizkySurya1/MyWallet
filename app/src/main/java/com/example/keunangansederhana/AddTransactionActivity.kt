package com.example.keunangansederhana

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddTransactionActivity : AppCompatActivity() {

    private var existingTransaction: Transaction? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_transaction)

        existingTransaction = intent.getSerializableExtra("TRANSACTION") as? Transaction

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        if (existingTransaction != null) {
            supportActionBar?.title = getString(R.string.detail_transaksi)
        }

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etAmount = findViewById<EditText>(R.id.etAmount)
        val rgType = findViewById<RadioGroup>(R.id.rgType)
        val spCategory = findViewById<Spinner>(R.id.spCategory)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnDelete = findViewById<Button>(R.id.btnDelete)

        val categories = arrayOf("Makan", "Transportasi", "Belanja", "Gaji", "Hiburan", "Lainnya")
        
        // Custom adapter to fix text color in Spinner
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, categories) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setTextColor(Color.BLACK) // Selected item color
                return view
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent) as TextView
                view.setTextColor(Color.BLACK) // Dropdown list color
                view.setBackgroundColor(Color.WHITE) // Dropdown background
                return view
            }
        }
        
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spCategory.adapter = adapter

        // Fill data if editing
        existingTransaction?.let {
            etTitle.setText(it.title)
            etAmount.setText(it.amount.toLong().toString())
            if (it.type == "Pemasukan") {
                rgType.check(R.id.rbIncome)
            } else {
                rgType.check(R.id.rbExpense)
            }
            val catIndex = categories.indexOf(it.category)
            if (catIndex != -1) spCategory.setSelection(catIndex)
            
            btnSave.text = getString(R.string.update)
            btnDelete.visibility = View.VISIBLE
        }

        btnSave.setOnClickListener {
            val title = etTitle.text.toString()
            val amountStr = etAmount.text.toString()
            
            if (title.isEmpty() || amountStr.isEmpty()) {
                Toast.makeText(this, getString(R.string.isi_semua), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val amount = amountStr.toDoubleOrNull() ?: 0.0
            val selectedTypeId = rgType.checkedRadioButtonId
            val type = if (selectedTypeId == R.id.rbIncome) "Pemasukan" else "Pengeluaran"
            val category = spCategory.selectedItem.toString()
            
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val currentDate = sdf.format(Date())

            if (existingTransaction != null) {
                val updated = existingTransaction!!.copy(
                    title = title,
                    amount = amount,
                    type = type,
                    category = category
                )
                TransactionRepository.updateTransaction(updated)
                Toast.makeText(this, "Berhasil diperbarui", Toast.LENGTH_SHORT).show()
            } else {
                val transaction = Transaction(
                    title = title,
                    amount = amount,
                    type = type,
                    category = category,
                    date = currentDate
                )
                TransactionRepository.addTransaction(transaction)
                Toast.makeText(this, getString(R.string.tersimpan), Toast.LENGTH_SHORT).show()
            }
            finish()
        }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.hapus)
                .setMessage(R.string.konfirmasi_hapus)
                .setPositiveButton(R.string.ya) { _, _ ->
                    existingTransaction?.let { TransactionRepository.deleteTransaction(it.id) }
                    finish()
                }
                .setNegativeButton(R.string.tidak, null)
                .show()
        }
    }
}