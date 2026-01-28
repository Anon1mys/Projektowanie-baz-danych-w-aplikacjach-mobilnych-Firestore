package com.example.firestoreapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firestoreapp.data.CartItem
import com.example.firestoreapp.data.CartItemWithProduct
import com.example.firestoreapp.data.FirestoreRepository
import com.example.firestoreapp.data.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class CartViewModel(
    private val repository: FirestoreRepository = FirestoreRepository()
) : ViewModel() {

    private val _cartItemsWithProducts = MutableStateFlow<List<CartItemWithProduct>>(emptyList())
    val cartItemsWithProducts: StateFlow<List<CartItemWithProduct>> = _cartItemsWithProducts.asStateFlow()

    private val _totalPrice = MutableStateFlow(0.0)
    val totalPrice: StateFlow<Double> = _totalPrice.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadCartItems()
    }

    private fun loadCartItems() {
        viewModelScope.launch {
            repository.observeCartItems()
                .catch { e ->
                    _errorMessage.value = "Error loading cart: ${e.message}"
                }
                .collect { cartItems ->
                    loadCartItemsWithProducts(cartItems)
                }
        }
    }

    private suspend fun loadCartItemsWithProducts(cartItems: List<CartItem>) {
        val itemsWithProducts = cartItems.mapNotNull { cartItem ->
            val productResult = repository.getProduct(cartItem.productId)
            productResult.getOrNull()?.let { product ->
                CartItemWithProduct(cartItem, product)
            }
        }
        _cartItemsWithProducts.value = itemsWithProducts
        _totalPrice.value = itemsWithProducts.sumOf { it.subtotal }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
                .onSuccess {
                    // Success - cart will update automatically via listener
                }
                .onFailure { e ->
                    _errorMessage.value = "Error clearing cart: ${e.message}"
                }
        }
    }

    fun increaseQuantity(cartItemId: String) {
        viewModelScope.launch {
            val currentItem = _cartItemsWithProducts.value.find { it.cartItem.id == cartItemId }
            if (currentItem != null) {
                val newQty = currentItem.cartItem.qty + 1
                repository.updateCartItemQuantity(cartItemId, newQty)
                    .onSuccess {
                        // Success - cart will update automatically via listener
                    }
                    .onFailure { e ->
                        _errorMessage.value = "Error updating quantity: ${e.message}"
                    }
            }
        }
    }

    fun decreaseQuantity(cartItemId: String) {
        viewModelScope.launch {
            val currentItem = _cartItemsWithProducts.value.find { it.cartItem.id == cartItemId }
            if (currentItem != null) {
                val newQty = currentItem.cartItem.qty - 1
                repository.updateCartItemQuantity(cartItemId, newQty)
                    .onSuccess {
                        // Success - cart will update automatically via listener
                        // If qty becomes 0, item will be removed by repository
                    }
                    .onFailure { e ->
                        _errorMessage.value = "Error updating quantity: ${e.message}"
                    }
            }
        }
    }

    fun removeItem(cartItemId: String) {
        viewModelScope.launch {
            repository.removeCartItem(cartItemId)
                .onSuccess {
                    // Success - cart will update automatically via listener
                }
                .onFailure { e ->
                    _errorMessage.value = "Error removing item: ${e.message}"
                }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
