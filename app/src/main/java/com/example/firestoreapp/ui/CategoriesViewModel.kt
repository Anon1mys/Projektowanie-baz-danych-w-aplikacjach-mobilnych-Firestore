package com.example.firestoreapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.firestoreapp.data.Category
import com.example.firestoreapp.data.FirestoreRepository
import com.example.firestoreapp.data.ImportResult
import com.example.firestoreapp.data.JsonProduct
import com.example.firestoreapp.data.JsonProductParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class CategoriesViewModel(
    private val repository: FirestoreRepository = FirestoreRepository()
) : ViewModel() {

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _importSuccessMessage = MutableStateFlow<String?>(null)
    val importSuccessMessage: StateFlow<String?> = _importSuccessMessage.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            repository.observeCategories()
                .catch { e ->
                    _errorMessage.value = "Error loading categories: ${e.message}"
                }
                .collect { categories ->
                    _categories.value = categories
                }
        }
    }

    fun addCategory(name: String) {
        if (name.isBlank()) {
            _errorMessage.value = "Category name cannot be empty"
            return
        }
        viewModelScope.launch {
            repository.addCategory(name)
                .onSuccess {
                    // Success - categories will update automatically via listener
                }
                .onFailure { e ->
                    _errorMessage.value = "Error adding category: ${e.message}"
                }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            repository.deleteCategory(categoryId)
                .onSuccess {
                    // Success - categories will update automatically via listener
                }
                .onFailure { e ->
                    _errorMessage.value = "Error deleting category: ${e.message}"
                }
        }
    }

    fun updateCategory(categoryId: String, newName: String) {
        if (newName.isBlank()) {
            _errorMessage.value = "Category name cannot be empty"
            return
        }
        viewModelScope.launch {
            repository.updateCategory(categoryId, newName)
                .onSuccess {
                    // Success - categories will update automatically via listener
                }
                .onFailure { e ->
                    _errorMessage.value = "Error updating category: ${e.message}"
                }
        }
    }

    fun importJson(jsonContent: String) {
        viewModelScope.launch {
            try {
                val jsonProducts = JsonProductParser.parseJsonLines(jsonContent)
                if (jsonProducts.isEmpty()) {
                    _errorMessage.value = "No valid products found in JSON"
                    return@launch
                }

                repository.importProductsFromJson(jsonProducts)
                    .onSuccess { result ->
                        _importSuccessMessage.value = "JSON import completed"
                    }
                    .onFailure { e ->
                        _errorMessage.value = "Error importing JSON: ${e.message}"
                    }
            } catch (e: Exception) {
                _errorMessage.value = "Error parsing JSON: ${e.message}"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearImportSuccess() {
        _importSuccessMessage.value = null
    }
}
