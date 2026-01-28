package com.example.firestoreapp.data

import org.json.JSONArray
import org.json.JSONObject

// Helper functions to parse JSON products
object JsonProductParser {
    fun parseJsonProduct(jsonString: String): JsonProduct? {
        return try {
            val json = JSONObject(jsonString)
            val name = json.optString("name", null)
            if (name == null || name.isEmpty()) return null
            
            // Get price as Any (could be Number, String, or null)
            val price = json.opt("price")
            val monthlyPrice = json.opt("monthly_price")
            
            // Get type as Any (could be String, JSONArray, or null)
            val type = json.opt("type")
            
            JsonProduct(
                name = name,
                price = price ?: monthlyPrice, // Use price if available, otherwise monthlyPrice
                type = type
            )
        } catch (e: Exception) {
            null
        }
    }
    
    fun parseJsonLines(jsonContent: String): List<JsonProduct> {
        return jsonContent.lines()
            .mapNotNull { line -> 
                line.trim().takeIf { it.isNotEmpty() }?.let { parseJsonProduct(it) }
            }
    }
}

data class JsonProduct(
    val name: String?,
    val price: Any?,
    val type: Any?
) {
    /**
     * Parses the price field to Double.
     * - If price is Number → toDouble()
     * - If price is String → replace "," with "." and toDoubleOrNull()
     * - Else → null
     */
    fun parsedPrice(): Double? {
        return when (val p = price) {
            is Number -> p.toDouble()
            is String -> {
                val normalized = p.replace(",", ".")
                normalized.toDoubleOrNull()
            }
            else -> null
        }
    }
    
    /**
     * Extracts category name from type field.
     * - If type is String → return it
     * - If type is List → return first element as String
     * - Else → null
     */
    fun categoryName(): String? {
        return when (val t = type) {
            is String -> t
            is List<*> -> {
                val first = t.firstOrNull()
                when (first) {
                    is String -> first
                    else -> first?.toString()
                }
            }
            is JSONArray -> {
                if (t.length() > 0) {
                    t.optString(0, null)
                } else {
                    null
                }
            }
            else -> null
        }
    }
}
