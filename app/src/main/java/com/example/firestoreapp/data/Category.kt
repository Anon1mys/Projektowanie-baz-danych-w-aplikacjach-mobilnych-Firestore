package com.example.firestoreapp.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class Category(
    val id: String = "",
    val name: String = "",
    val createdAt: Timestamp = Timestamp.now()
) {
    companion object {
        fun fromDocument(document: DocumentSnapshot): Category {
            return Category(
                id = document.id,
                name = document.getString("name") ?: "",
                createdAt = document.getTimestamp("createdAt") ?: Timestamp.now()
            )
        }
    }
}
