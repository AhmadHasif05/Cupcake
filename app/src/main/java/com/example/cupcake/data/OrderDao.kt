package com.example.cupcake.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: OrderEntity)

    @Query("SELECT * FROM orders WHERE id = 1")
    fun getOrder(): Flow<OrderEntity?>

    @Query("DELETE FROM orders")
    suspend fun deleteAll()
}
