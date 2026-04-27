package com.example.keunangansederhana

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private var transactions: List<Transaction>,
    private val onItemClick: (Transaction) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.tvTransactionTitle)
        val date: TextView = view.findViewById(R.id.tvTransactionDate)
        val amount: TextView = view.findViewById(R.id.tvTransactionAmount)
        val icon: ImageView = view.findViewById(R.id.ivCategoryIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.title.text = transaction.title
        holder.date.text = transaction.date
        
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0
        
        val prefix = if (transaction.type == "Pemasukan") "+" else "-"
        val colorRes = if (transaction.type == "Pemasukan") R.color.income_green else R.color.expense_red
        
        holder.amount.text = "$prefix ${numberFormat.format(transaction.amount)}"
        holder.amount.setTextColor(ContextCompat.getColor(holder.itemView.context, colorRes))

        // Set Icon based on category
        val iconRes = when (transaction.category) {
            "Makan" -> android.R.drawable.ic_menu_today
            "Transportasi" -> android.R.drawable.ic_dialog_map
            "Belanja" -> android.R.drawable.ic_menu_gallery
            "Gaji" -> android.R.drawable.ic_menu_save
            "Hiburan" -> android.R.drawable.ic_menu_slideshow
            else -> android.R.drawable.ic_menu_agenda
        }
        holder.icon.setImageResource(iconRes)
        
        holder.itemView.setOnClickListener { onItemClick(transaction) }
    }

    override fun getItemCount() = transactions.size

    fun updateData(newTransactions: List<Transaction>) {
        transactions = newTransactions
        notifyDataSetChanged()
    }
}