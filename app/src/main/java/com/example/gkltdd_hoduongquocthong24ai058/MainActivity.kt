package com.example.gkltdd_hoduongquocthong24ai058

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gkltdd_hoduongquocthong24ai058.ui.theme.AppTheme
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                val productViewModel: ProductViewModel = viewModel()
                AppEntry(productViewModel)
            }
        }
    }
}