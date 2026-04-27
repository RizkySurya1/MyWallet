package com.example.keunangansederhana

object TransactionRepository {
    private val transactions = mutableListOf<Transaction>()

    fun addTransaction(transaction: Transaction) {
        transactions.add(0, transaction)
    }

    fun updateTransaction(updated: Transaction) {
        val index = transactions.indexOfFirst { it.id == updated.id }
        if (index != -1) {
            transactions[index] = updated
        }
    }

    fun deleteTransaction(id: Long) {
        transactions.removeAll { it.id == id }
    }

    fun getAllTransactions(): List<Transaction> = transactions

    fun getTotalIncome(): Double = transactions.filter { it.type == "Pemasukan" }.sumOf { it.amount }

    fun getTotalExpense(): Double = transactions.filter { it.type == "Pengeluaran" }.sumOf { it.amount }

    fun getBalance(): Double = getTotalIncome() - getTotalExpense()

    fun getExpenseByCategory(): Map<String, Double> {
        return transactions.filter { it.type == "Pengeluaran" }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
    }
}