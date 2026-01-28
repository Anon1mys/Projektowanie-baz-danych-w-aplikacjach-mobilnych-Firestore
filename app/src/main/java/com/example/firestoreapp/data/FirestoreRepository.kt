package com.example.firestoreapp.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository {
    private val db = FirebaseFirestore.getInstance()

    // Categories
    fun observeCategories(): Flow<List<Category>> = callbackFlow {
        val listenerRegistration = db.collection("categories")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val categories = snapshot?.documents?.map { Category.fromDocument(it) } ?: emptyList()
                trySend(categories)
            }
        awaitClose { listenerRegistration.remove() }
    }

    suspend fun addCategory(name: String): Result<String> {
        return try {
            val data = mapOf(
                "name" to name,
                "createdAt" to Timestamp.now()
            )
            val docRef = db.collection("categories").add(data).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        return try {
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCategory(categoryId: String, newName: String): Result<Unit> {
        return try {
            db.collection("categories").document(categoryId)
                .update(
                    "name", newName,
                    "updatedAt", Timestamp.now()
                )
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Products
    fun observeProducts(categoryId: String): Flow<List<Product>> = callbackFlow {
        val listenerRegistration = db.collection("products")
            .whereEqualTo("categoryId", categoryId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val products = snapshot?.documents?.map { Product.fromDocument(it) } ?: emptyList()
                trySend(products)
            }
        awaitClose { listenerRegistration.remove() }
    }

    suspend fun addProduct(name: String, price: Double, categoryId: String): Result<String> {
        return try {
            val data = mapOf(
                "name" to name,
                "price" to price,
                "categoryId" to categoryId,
                "createdAt" to Timestamp.now()
            )
            val docRef = db.collection("products").add(data).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProduct(productId: String, newName: String, newPrice: Double): Result<Unit> {
        return try {
            db.collection("products").document(productId)
                .update(
                    "name", newName,
                    "price", newPrice,
                    "updatedAt", Timestamp.now()
                )
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProduct(productId: String): Result<Product> {
        return try {
            val document = db.collection("products").document(productId).get().await()
            if (document.exists()) {
                Result.success(Product.fromDocument(document))
            } else {
                Result.failure(Exception("Product not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Cart Items
    fun observeCartItems(): Flow<List<CartItem>> = callbackFlow {
        val listenerRegistration = db.collection("cartItems")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val cartItems = snapshot?.documents?.map { CartItem.fromDocument(it) } ?: emptyList()
                trySend(cartItems)
            }
        awaitClose { listenerRegistration.remove() }
    }

    suspend fun addToCart(productId: String): Result<Unit> {
        return try {
            // Check if cart item already exists
            val existingQuery = db.collection("cartItems")
                .whereEqualTo("productId", productId)
                .get()
                .await()

            if (existingQuery.documents.isNotEmpty()) {
                // Increment quantity
                val existingDoc = existingQuery.documents.first()
                val currentQty = (existingDoc.getLong("qty") ?: 0L).toInt()
                existingDoc.reference.update("qty", currentQty + 1).await()
            } else {
                // Create new cart item
                val data = mapOf(
                    "productId" to productId,
                    "qty" to 1,
                    "createdAt" to Timestamp.now()
                )
                db.collection("cartItems").add(data).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearCart(): Result<Unit> {
        return try {
            val cartItems = db.collection("cartItems").get().await()
            val batch = db.batch()
            cartItems.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCartItemQuantity(cartItemId: String, newQty: Int): Result<Unit> {
        return try {
            if (newQty <= 0) {
                // Remove item if quantity becomes 0 or less
                db.collection("cartItems").document(cartItemId).delete().await()
            } else {
                // Update quantity
                db.collection("cartItems").document(cartItemId)
                    .update("qty", newQty)
                    .await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeCartItem(cartItemId: String): Result<Unit> {
        return try {
            db.collection("cartItems").document(cartItemId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // JSON Import functions
    suspend fun getCategoryByName(name: String): Result<Category?> {
        return try {
            val query = db.collection("categories")
                .whereEqualTo("name", name)
                .limit(1)
                .get()
                .await()
            
            val category = if (query.documents.isNotEmpty()) {
                Category.fromDocument(query.documents.first())
            } else {
                null
            }
            Result.success(category)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getOrCreateCategory(name: String): Result<String> {
        return try {
            // Check if category exists
            val existingCategory = getCategoryByName(name).getOrNull()
            if (existingCategory != null) {
                return Result.success(existingCategory.id)
            }
            
            // Create new category
            addCategory(name)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun productExists(name: String, categoryId: String): Result<Boolean> {
        return try {
            val query = db.collection("products")
                .whereEqualTo("name", name)
                .whereEqualTo("categoryId", categoryId)
                .limit(1)
                .get()
                .await()
            
            Result.success(query.documents.isNotEmpty())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun importProductsFromJson(jsonProducts: List<JsonProduct>): Result<ImportResult> {
        return try {
            var categoriesCreated = 0
            var productsCreated = 0
            var productsSkipped = 0
            val processedCategories = mutableSetOf<String>()
            
            for (jsonProduct in jsonProducts) {
                // Parse price using the new method
                val price = jsonProduct.parsedPrice()
                if (price == null || price <= 0.0) {
                    productsSkipped++
                    continue
                }
                
                // Get category name using the new method
                val categoryNameValue = jsonProduct.categoryName() ?: "uncategorized"
                
                // Skip if product name is null or empty
                val productName = jsonProduct.name
                if (productName == null || productName.isEmpty()) {
                    productsSkipped++
                    continue
                }
                
                // Check if category exists before creating
                val categoryExistedBefore = getCategoryByName(categoryNameValue).getOrNull() != null
                
                // Get or create category
                val categoryIdResult = getOrCreateCategory(categoryNameValue)
                val categoryId = categoryIdResult.getOrElse {
                    productsSkipped++
                    continue
                }
                
                // Track new categories
                if (!processedCategories.contains(categoryNameValue)) {
                    if (!categoryExistedBefore) {
                        categoriesCreated++
                    }
                    processedCategories.add(categoryNameValue)
                }
                
                // Check if product already exists
                val existsResult = productExists(productName, categoryId)
                val exists = existsResult.getOrElse { false }
                
                if (exists) {
                    productsSkipped++
                    continue
                }
                
                // Create product
                val addResult = addProduct(productName, price, categoryId)
                if (addResult.isSuccess) {
                    productsCreated++
                } else {
                    productsSkipped++
                }
            }
            
            Result.success(ImportResult(categoriesCreated, productsCreated, productsSkipped))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

data class ImportResult(
    val categoriesCreated: Int,
    val productsCreated: Int,
    val productsSkipped: Int
)
