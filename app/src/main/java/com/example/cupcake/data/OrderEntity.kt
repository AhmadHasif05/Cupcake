package com.example.cupcake.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey
    val id: Int = 1,
    val quantity: Int,
    val flavor: String,
    val date: String,
    val price: String
)
