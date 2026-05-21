package com.example.cupcake.data

import kotlinx.coroutines.flow.Flow

interface OrderRepository {
    fun getLatestOrderStream(): Flow<OrderEntity?>
    suspend fun insertOrder(order: OrderEntity)
    suspend fun resetOrder()
}

class OfflineOrderRepository(private val orderDao: OrderDao) : OrderRepository {
    override fun getLatestOrderStream(): Flow<OrderEntity?> = orderDao.getOrder()
    override suspend fun insertOrder(order: OrderEntity) = orderDao.insert(order)
    override suspend fun resetOrder() = orderDao.deleteAll()
}
