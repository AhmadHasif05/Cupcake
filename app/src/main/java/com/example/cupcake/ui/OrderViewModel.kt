/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.cupcake.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cupcake.CupcakeApplication
import com.example.cupcake.data.OrderEntity
import com.example.cupcake.data.OrderRepository
import com.example.cupcake.data.OrderUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** Price for a single cupcake */
private const val PRICE_PER_CUPCAKE = 2.00

/** Additional cost for same day pickup of an order */
private const val PRICE_FOR_SAME_DAY_PICKUP = 3.00

/**
 * [OrderViewModel] holds information about a cupcake order in terms of quantity, flavor, and
 * pickup date. It also knows how to calculate the total price based on these order details.
 */
class OrderViewModel(private val orderRepository: OrderRepository) : ViewModel() {

    // Internal state for options that don't need to be in the DB (like pickup dates which change daily)
    private val _pickupOptions = MutableStateFlow(calculatePickupOptions())

    /**
     * Cupcake state for this order, derived from the database.
     */
    val uiState: StateFlow<OrderUiState> = orderRepository.getLatestOrderStream()
        .combine(_pickupOptions) { order, options ->
            if (order == null) {
                OrderUiState(pickupOptions = options)
            } else {
                OrderUiState(
                    quantity = order.quantity,
                    flavor = order.flavor,
                    date = order.date,
                    price = order.price,
                    pickupOptions = options
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = OrderUiState(pickupOptions = calculatePickupOptions())
        )

    /**
     * Set the quantity [numberCupcakes] of cupcakes for this order's state and update the price
     */
    fun setQuantity(numberCupcakes: Int) {
        saveOrder(uiState.value.copy(
            quantity = numberCupcakes,
            price = calculatePrice(quantity = numberCupcakes)
        ))
    }

    /**
     * Set the [desiredFlavor] of cupcakes for this order's state.
     * Only 1 flavor can be selected for the whole order.
     */
    fun setFlavor(desiredFlavor: String) {
        saveOrder(uiState.value.copy(flavor = desiredFlavor))
    }

    /**
     * Set the [pickupDate] for this order's state and update the price
     */
    fun setDate(pickupDate: String) {
        saveOrder(uiState.value.copy(
            date = pickupDate,
            price = calculatePrice(pickupDate = pickupDate)
        ))
    }

    /**
     * Reset the order state
     */
    fun resetOrder() {
        viewModelScope.launch {
            orderRepository.resetOrder()
        }
    }

    private fun saveOrder(currentState: OrderUiState) {
        viewModelScope.launch {
            orderRepository.insertOrder(
                OrderEntity(
                    id = 1, // Use a fixed ID to always update the "current" order
                    quantity = currentState.quantity,
                    flavor = currentState.flavor,
                    date = currentState.date,
                    price = currentState.price
                )
            )
        }
    }

    /**
     * Returns the calculated price based on the order details.
     */
    private fun calculatePrice(
        quantity: Int = uiState.value.quantity,
        pickupDate: String = uiState.value.date
    ): String {
        var calculatedPrice = quantity * PRICE_PER_CUPCAKE
        val options = _pickupOptions.value
        // If the user selected the first option (today) for pickup, add the surcharge
        if (options.isNotEmpty() && options[0] == pickupDate) {
            calculatedPrice += PRICE_FOR_SAME_DAY_PICKUP
        }
        val formattedPrice = NumberFormat.getCurrencyInstance().format(calculatedPrice)
        return formattedPrice
    }

    /**
     * Returns a list of date options starting with the current date and the following 3 dates.
     */
    private fun calculatePickupOptions(): List<String> {
        val dateOptions = mutableListOf<String>()
        val formatter = SimpleDateFormat("E MMM d", Locale.getDefault())
        val calendar = Calendar.getInstance()
        // add current date and the following 3 dates.
        repeat(4) {
            dateOptions.add(formatter.format(calendar.time))
            calendar.add(Calendar.DATE, 1)
        }
        return dateOptions
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as CupcakeApplication)
                OrderViewModel(application.container.orderRepository)
            }
        }
    }
}
