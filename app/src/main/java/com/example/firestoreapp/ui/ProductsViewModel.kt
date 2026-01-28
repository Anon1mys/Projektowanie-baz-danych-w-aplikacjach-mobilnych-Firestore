package com.example.firestoreapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firestoreapp.data.FirestoreRepository
import com.example.firestoreapp.data.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ProductsViewModel(
    private val repository: FirestoreRepository = FirestoreRepository(),
    val categoryId: String
) : ViewModel() {

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            repository.observeProducts(categoryId)
                .catch { e ->
                    _errorMessage.value = "Error loading products: ${e.message}"
                }
                .collect { products ->
                    _products.value = products
                }
        }
    }

    fun addProduct(name: String, price: Double) {
        if (name.isBlank()) {
            _errorMessage.value = "Product name cannot be empty"
            return
        }
        if (price <= 0) {
            _errorMessage.value = "Price must be greater than 0"
            return
        }
        viewModelScope.launch {
            repository.addProduct(name, price, categoryId)
                .onSuccess {
                    // Success - products will update automatically via listener
                }
                .onFailure { e ->
                    _errorMessage.value = "Error adding product: ${e.message}"
                }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
                .onSuccess {
                    // Success - products will update automatically via listener
                }
                .onFailure { e ->
                    _errorMessage.value = "Error deleting product: ${e.message}"
                }
        }
    }

    fun addToCart(productId: String) {
        viewModelScope.launch {
            repository.addToCart(productId)
                .onSuccess {
                    // Success
                }
                .onFailure { e ->
                    _errorMessage.value = "Error adding to cart: ${e.message}"
                }
        }
    }

    fun updateProduct(productId: String, newName: String, newPrice: Double) {
        if (newName.isBlank()) {
            _errorMessage.value = "Product name cannot be empty"
            return
        }
        if (newPrice <= 0) {
            _errorMessage.value = "Price must be greater than 0"
            return
        }
        viewModelScope.launch {
            repository.updateProduct(productId, newName, newPrice)
                .onSuccess {
                    // Success - products will update automatically via listener
                }
                .onFailure { e ->
                    _errorMessage.value = "Error updating product: ${e.message}"
                }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
