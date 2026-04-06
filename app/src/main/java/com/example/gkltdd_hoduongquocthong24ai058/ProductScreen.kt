package com.example.gkltdd_hoduongquocthong24ai058

import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth

@Composable
fun ProductScreen(viewModel: ProductViewModel) {
    val context = LocalContext.current
    val user = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
    val isAdminUser = isAdmin(user?.email)

    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var editingProduct by remember { mutableStateOf<Product?>(null) }

    val products by viewModel.products.collectAsState()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri?.toString() ?: ""
    }

    LaunchedEffect(Unit) {
        viewModel.loadProducts(isAdminUser)
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Button(onClick = {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(context, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            context.startActivity(intent)
        }) {
            Text("Đăng xuất")
        }
        Text(
            text = "Note sản phẩm",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        TextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Tìm sản phẩm...") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextField(
            value = name,
            onValueChange = { name = it },
            placeholder = { Text("Tên sản phẩm") },
            modifier = Modifier.fillMaxWidth()
        )

        TextField(
            value = category,
            onValueChange = { category = it },
            placeholder = { Text("Danh mục") },
            modifier = Modifier.fillMaxWidth()
        )

        TextField(
            value = price,
            onValueChange = { price = it },
            placeholder = { Text("Giá (VND)") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Column {
            Button(onClick = { launcher.launch("image/*") }) {
                Text(if (imageUri.isEmpty()) "Chọn ảnh" else "Đã chọn ảnh")
            }

            if (imageUri.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                AsyncImage(
                    model = imageUri,
                    contentDescription = "Product Image",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = {
            val p = price.toDoubleOrNull() ?: 0.0

            if (editingProduct == null) {
                viewModel.addProduct(name, category, p, imageUri)
            } else {
                viewModel.updateProduct(
                    editingProduct!!.copy(
                        name = name,
                        category = category,
                        price = p,
                        imageUri = imageUri
                    )
                )
                editingProduct = null
            }

            name = ""
            category = ""
            price = ""
            imageUri = ""
        }) {
            Text(if (editingProduct == null) "Thêm" else "Cập nhật")
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(products.filter { it.name.contains(search, true) }) { product ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {

                        Text(product.name)
                        Text(product.category)
                        Text(product.price.toString())

                        AsyncImage(
                            model = product.imageUri,
                            contentDescription = null
                        )

                        Row {
                            Button(onClick = { viewModel.deleteProduct(product.id) }) {
                                Text("Xóa")
                            }

                            Button(onClick = {
                                editingProduct = product
                                name = product.name
                                category = product.category
                                price = product.price.toString()
                                imageUri = product.imageUri
                            }) {
                                Text("Sửa")
                            }
                        }
                    }
                }
            }
        }
    }
}