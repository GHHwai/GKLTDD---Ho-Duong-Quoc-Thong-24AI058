package com.example.gkltdd_hoduongquocthong24ai058

import android.util.Log
import androidx.compose.runtime.*
import com.google.firebase.auth.FirebaseAuth

@Composable
fun AppEntry(productViewModel: ProductViewModel) {
    var isLoggedIn by remember { mutableStateOf(FirebaseAuth.getInstance().currentUser != null) }
    DisposableEffect(Unit) {
        val authStateListener = FirebaseAuth.AuthStateListener { auth ->
            val user = auth.currentUser
            isLoggedIn = user != null
            Log.d("AuthDebug", "AuthStateListener: User is ${if (isLoggedIn) "logged in" else "logged out"}")
        }
        FirebaseAuth.getInstance().addAuthStateListener(authStateListener)
        onDispose {
            FirebaseAuth.getInstance().removeAuthStateListener(authStateListener)
        }
    }
    if (isLoggedIn) {
        ProductScreen(productViewModel)
    } else {
        LoginScreen(onLoginSuccess = { isLoggedIn = true })
    }
}