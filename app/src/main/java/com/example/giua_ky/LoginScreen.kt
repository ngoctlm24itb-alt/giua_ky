package com.example.giua_ky

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun LoginScreen(onLoginSuccess: (User) -> Unit) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text("ĐĂNG NHẬP", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") })
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") })

        Button(onClick = {
            db.collection("users").get().addOnSuccessListener { result ->
                val user = result.documents.map {
                    User(
                        id = it.id,
                        username = it.getString("username") ?: "",
                        password = it.getString("password") ?: "",
                        role = it.getString("role") ?: "",
                        imageUrl = it.getString("imageUrl") ?: ""
                    )
                }.find { it.username == username && it.password == password }

                if (user != null) {
                    onLoginSuccess(user)
                } else {
                    Toast.makeText(context, "Sai tài khoản!", Toast.LENGTH_SHORT).show()
                }
            }
        }) {
            Text("Đăng nhập")
        }
    }
}