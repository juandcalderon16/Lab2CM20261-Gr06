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

package com.example.lab2.model

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

@Immutable
data class SnackCollection(val id: Long, val name: String, val snacks: List<Snack>, val type: CollectionType = CollectionType.Normal)

enum class CollectionType { Normal, Highlight }

private var dynamicShippingCost: Long = 369L
private var dynamicTaxPercentage: Int = 0

/**
 * A fake repo
 */
object SnackRepo {
    fun getSnacks(): List<SnackCollection> = snackCollections
    fun getSnack(snackId: Long) = snacks.find { it.id == snackId }!!
    fun getRelated(@Suppress("UNUSED_PARAMETER") snackId: Long) = related
    fun getInspiredByCart() = inspiredByCart
    fun getFilters() = filters
    fun getPriceFilters() = priceFilters
    fun getCart(): List<OrderLine> = _cartFlow.value
    fun getSortFilters() = sortFilters
    fun getCategoryFilters() = categoryFilters
    fun getSortDefault() = sortDefault
    fun getLifeStyleFilters() = lifeStyleFilters


    // 1. Reemplaza tu lista mutable vieja por este StateFlow reactivo:
    private val _cartFlow = MutableStateFlow<List<OrderLine>>(emptyList())
    val cartFlow: StateFlow<List<OrderLine>> = _cartFlow.asStateFlow()

    // 2. Modifica u organiza tus funciones para que queden así:

    fun addSnackToCart(snackId: Long, quantity: Int = 1) {
        val snack = getSnack(snackId)

        _cartFlow.update { currentCart ->
            val existingLine = currentCart.find { it.snack.id == snackId }
            if (existingLine != null) {
                currentCart.map {
                    // Si ya existe, le sumamos la cantidad seleccionada en lugar de solo 1
                    if (it.snack.id == snackId) it.copy(count = it.count + quantity) else it
                }
            } else {
                // Si es nuevo, lo agregamos con la cantidad seleccionada
                currentCart + OrderLine(snack, count = quantity)
            }
        }
    }

    fun updateQuantity(snackId: Long, newCount: Int) {
        _cartFlow.update { currentCart ->
            currentCart.map {
                if (it.snack.id == snackId) it.copy(count = newCount) else it
            }
        }
    }

    fun removeSnackFromCart(snackId: Long) {
        _cartFlow.update { currentCart ->
            currentCart.filter { it.snack.id != snackId }
        }
    }

    fun clearCart() {
        _cartFlow.value = emptyList()
    }

    // Variable para guardar el costo de envío. Por defecto empieza en 369
    private var shippingCost: Long = 369

    // Esta función la va a llamar tu Worker cuando descargue el dato de tu API REST
    fun updateShippingCostFromApi(newCost: Long) {
        shippingCost = newCost
    }

    fun getShippingCosts(): Long = dynamicShippingCost
    fun getTaxPercentage(): Int = dynamicTaxPercentage

    // 🚀 ESTA FUNCIÓN LA LLAMARÁ EL WORKER DESDE EL SÓTANO:
    fun updateRemoteConfig(newCost: Long, newTax: Int) {
        dynamicShippingCost = newCost
        dynamicTaxPercentage = newTax
        println("--- REPO ACTUALIZADO DESDE INTERNET: Envio: $$newCost, Impuesto: $newTax% ---")

    }

    /**
     * Static data
     */

    private val tastyTreats = SnackCollection(
        id = 1L,
        name = "Android's picks",
        type = CollectionType.Highlight,
        snacks = snacks.subList(0, 13),
    )

    private val popular = SnackCollection(
        id = Random.nextLong(),
        name = "Popular on Jetsnack",
        snacks = snacks.subList(14, 19),
    )

    private val wfhFavs = tastyTreats.copy(
        id = Random.nextLong(),
        name = "WFH favourites",
    )

    private val newlyAdded = popular.copy(
        id = Random.nextLong(),
        name = "Newly Added",
    )

    private val exclusive = tastyTreats.copy(
        id = Random.nextLong(),
        name = "Only on Jetsnack",
    )

    private val also = tastyTreats.copy(
        id = Random.nextLong(),
        name = "Customers also bought",
    )

    private val inspiredByCart = tastyTreats.copy(
        id = Random.nextLong(),
        name = "Inspired by your cart",
    )

    private val snackCollections = listOf(
        tastyTreats,
        popular,
        wfhFavs,
        newlyAdded,
        exclusive,
    )

    private val related = listOf(
        also.copy(id = Random.nextLong()),
        popular.copy(id = Random.nextLong()),
    )

    private val cart = mutableListOf<OrderLine>()
}
    @Immutable
    data class OrderLine(val snack: Snack, val count: Int)
