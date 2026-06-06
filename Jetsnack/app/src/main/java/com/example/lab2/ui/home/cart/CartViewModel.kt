/*
 * Copyright 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.lab2.ui.home.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.lab2.R
import com.example.lab2.model.OrderLine
import com.example.lab2.model.SnackRepo
import com.example.lab2.model.SnackbarManager
import kotlinx.coroutines.flow.StateFlow

/**
 * Holds the contents of the cart and allows changes to it.
 */
class CartViewModel(
    private val snackbarManager: SnackbarManager,
    private val snackRepository: SnackRepo
) : ViewModel() {

    val orderLines: StateFlow<List<OrderLine>> = snackRepository.cartFlow

    private var requestCount = 0

    private fun shouldRandomlyFail(): Boolean {
        requestCount++
        return requestCount % 5 == 0
    }

    fun increaseSnackCount(snackId: Long) {
        updateSnackQuantity(
            snackId = snackId,
            quantityOperation = { currentQuantity -> currentQuantity + 1 },
            errorMessage = R.string.cart_increase_error
        )
    }

    fun decreaseSnackCount(snackId: Long) {
        updateSnackQuantity(
            snackId = snackId,
            quantityOperation = { currentQuantity -> currentQuantity - 1 },
            errorMessage = R.string.cart_decrease_error
        )
    }

    fun removeSnack(snackId: Long) {
        snackRepository.removeSnackFromCart(snackId)
    }

    fun checkout() {
        snackRepository.clearCart()
        snackbarManager.showMessage(R.string.cart_checkout)
    }

    private fun updateSnackQuantity(
        snackId: Long,
        quantityOperation: (Int) -> Int,
        errorMessage: Int
    ) {
        if (shouldRandomlyFail()) {
            snackbarManager.showMessage(errorMessage)
            return
        }

        val currentOrderLine = findOrderLineBySnackId(snackId) ?: return
        val newQuantity = quantityOperation(currentOrderLine.count)

        if (newQuantity <= 0) {
            removeSnack(snackId)
        } else {
            snackRepository.updateQuantity(snackId, newQuantity)
        }
    }

    private fun findOrderLineBySnackId(snackId: Long): OrderLine? {
        return orderLines.value.firstOrNull { orderLine ->
            orderLine.snack.id == snackId
        }
    }

    /**
     * Factory for CartViewModel that takes SnackbarManager as a dependency.
     */
    companion object {
        fun provideFactory(
            snackbarManager: SnackbarManager = SnackbarManager,
            snackRepository: SnackRepo = SnackRepo,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CartViewModel(snackbarManager, snackRepository) as T
            }
        }
    }
}