package com.example.keunangansederhana

import java.io.Serializable

data class Transaction(
    var id: Long = System.currentTimeMillis(),
    var title: String,
    var amount: Double,
    var type: String, // "Pemasukan" or "Pengeluaran"
    var category: String, // "Makan", "Transportasi", "Belanja", "Gaji", "Hiburan", "Lainnya"
    var date: String
) : Serializable