package com.example.gkltdd_hoduongquocthong24ai058

import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.android.gms.common.api.ApiException

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit) {
    val context = LocalContext.current

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            Log.d("LoginDebug", "Google account retrieved: ${account.email}")
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            FirebaseAuth.getInstance().signInWithCredential(credential)
                .addOnCompleteListener { authResult ->
                    if (authResult.isSuccessful) {
                        onLoginSuccess()
                    } else {
                        Log.e("LoginDebug", "Firebase sign-in failed", authResult.exception)
                        Toast.makeText(
                            context,
                            "Login failed: ${authResult.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()                    }
                }
        } catch (e: ApiException) {
            Log.e("LoginDebug", "Google Sign-In failed", e)
            Toast.makeText(
                context,
                "Google Sign-In failed: ${e.statusCode} / ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Log.e("LoginDebug", "Unexpected error during sign-in", e)
            Toast.makeText(context, "Sign in canceled: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Màn hình đăng nhập", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))
        Button(onClick = {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken("936526675963-o4see2nfgefh2rs94kpfug30mcl01fn1.apps.googleusercontent.com")         .requestEmail()
                .build()
            val client = GoogleSignIn.getClient(context, gso)
            client.signOut().addOnCompleteListener {
                launcher.launch(client.signInIntent)
            }
        }) {
            Text("Đăng nhập bằng Google")
        }
    }
}