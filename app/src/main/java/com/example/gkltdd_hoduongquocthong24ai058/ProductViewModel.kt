package com.example.gkltdd_hoduongquocthong24ai058

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ProductViewModel : ViewModel() {

    private val repo = ProductRepository()

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products

    fun loadProducts(isAdmin: Boolean) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        repo.getProducts(user.uid, isAdmin) {
            _products.value = it
        }
    }

    fun addProduct(name: String, category: String, price: Double, imageUri: String) {
        val user = FirebaseAuth.getInstance().currentUser ?: return

        val product = Product(
            name = name,
            category = category,
            price = price,
            imageUri = imageUri,
            userId = user.uid
        )

        repo.add(product)
    }

    fun updateProduct(product: Product) {
        repo.update(product)
    }

    fun deleteProduct(id: String) {
        repo.delete(id)
    }
}