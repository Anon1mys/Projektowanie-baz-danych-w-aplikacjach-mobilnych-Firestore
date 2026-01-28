package com.example.firestoreapp.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class Product(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val categoryId: String = "",
    val createdAt: Timestamp = Timestamp.now()
) {
    companion object {
        fun fromDocument(document: DocumentSnapshot): Product {
            return Product(
                id = document.id,
                name = document.getString("name") ?: "",
                price = document.getDouble("price") ?: 0.0,
                categoryId = document.getString("categoryId") ?: "",
                createdAt = document.getTimestamp("createdAt") ?: Timestamp.now()
            )
        }
    }
}
