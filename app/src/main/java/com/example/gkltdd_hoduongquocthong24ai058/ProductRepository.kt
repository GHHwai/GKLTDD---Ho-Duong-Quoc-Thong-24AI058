package com.example.gkltdd_hoduongquocthong24ai058

import com.google.firebase.firestore.FirebaseFirestore

class ProductRepository {

    private val db = FirebaseFirestore.getInstance()

    fun add(product: Product) {
        db.collection("products").add(product)
    }

    fun getProducts(userId: String, isAdmin: Boolean, onResult: (List<Product>) -> Unit) {
        val query = if (isAdmin) {
            db.collection("products")
        } else {
            db.collection("products").whereEqualTo("userId", userId)
        }

        query.addSnapshotListener { value, _ ->
            val list = value?.documents?.mapNotNull {
                it.toObject(Product::class.java)?.copy(id = it.id)
            } ?: emptyList()
            onResult(list)
        }
    }

    fun update(product: Product) {
        db.collection("products").document(product.id).set(product)
    }

    fun delete(id: String) {
        db.collection("products").document(id).delete()
    }
}