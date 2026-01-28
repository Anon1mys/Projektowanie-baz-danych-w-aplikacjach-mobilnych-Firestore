package com.example.firestoreapp.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class CartItem(
    val id: String = "",
    val productId: String = "",
    val qty: Int = 0,
    val createdAt: Timestamp = Timestamp.now()
) {
    companion object {
        fun fromDocument(document: DocumentSnapshot): CartItem {
            return CartItem(
                id = document.id,
                productId = document.getString("productId") ?: "",
                qty = (document.getLong("qty") ?: 0L).toInt(),
                createdAt = document.getTimestamp("createdAt") ?: Timestamp.now()
            )
        }
    }
}

data class CartItemWithProduct(
    val cartItem: CartItem,
    val product: Product
) {
    val subtotal: Double
        get() = cartItem.qty * product.price
}
