package com.example.cupcake

import android.app.Application
import com.example.cupcake.data.OrderDatabase
import com.example.cupcake.data.OrderRepository
import com.example.cupcake.data.OfflineOrderRepository

class CupcakeApplication : Application() {
    /**
     * AppContainer instance used by the rest of the classes to get dependencies
     */
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
    }
}

/**
 * Dependency Injection container at the application level.
 */
interface AppContainer {
    val orderRepository: OrderRepository
}

/**
 * [AppContainer] implementation that provides instance of [OfflineOrderRepository]
 */
class AppDataContainer(private val context: android.content.Context) : AppContainer {
    /**
     * Implementation for [OrderRepository]
     */
    override val orderRepository: OrderRepository by lazy {
        OfflineOrderRepository(OrderDatabase.getDatabase(context).orderDao())
    }
}
