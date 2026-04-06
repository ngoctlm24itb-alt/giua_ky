/*package com.example.giua_ky

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.*

@Composable
fun AdminScreen(onLogout: () -> Unit) {

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val storage = FirebaseStorage.getInstance()

    var users by remember { mutableStateOf(listOf<User>()) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("user") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var editing by remember { mutableStateOf<User?>(null) }

    // FIX ID FIRESTORE
    LaunchedEffect(Unit) {
        db.collection("users").addSnapshotListener { value, _ ->
            users = value?.documents?.map { doc ->
                User(
                    id = doc.id,
                    username = doc.getString("username") ?: "",
                    password = doc.getString("password") ?: "",
                    role = doc.getString("role") ?: "user",
                    imageUrl = doc.getString("imageUrl") ?: ""
                )
            } ?: listOf()
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { imageUri = it }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        // ✅ LOGOUT BUTTON
        Button(onClick = onLogout) {
            Text("Đăng xuất")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") }
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") }
        )

        Row {
            RadioButton(selected = role == "user", onClick = { role = "user" })
            Text("User")

            RadioButton(selected = role == "admin", onClick = { role = "admin" })
            Text("Admin")
        }

        Button(onClick = { launcher.launch("image/*") }) {
            Text("Chọn ảnh")
        }

        Button(onClick = {
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Nhập đủ!", Toast.LENGTH_SHORT).show()
                return@Button
            }

            val id = editing?.id ?: db.collection("users").document().id

            if (imageUri != null) {
                val ref = storage.reference.child("images/${UUID.randomUUID()}")
                ref.putFile(imageUri!!).addOnSuccessListener {
                    ref.downloadUrl.addOnSuccessListener { url ->
                        val user = User(id, username, password, role, url.toString())
                        db.collection("users").document(id).set(user)
                    }
                }
            } else {
                val user = User(id, username, password, role, editing?.imageUrl ?: "")
                db.collection("users").document(id).set(user)
            }

            // reset
            username = ""
            password = ""
            imageUri = null
            editing = null

        }) {
            Text(if (editing == null) "Thêm" else "Cập nhật")
        }

        LazyColumn {
            items(users) { user ->
                Row(modifier = Modifier.padding(8.dp)) {

                    AsyncImage(
                        model = user.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.size(60.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.username)
                        Text(user.role)
                    }

                    TextButton(onClick = {
                        username = user.username
                        password = user.password
                        role = user.role
                        editing = user
                    }) {
                        Text("Sửa")
                    }

                    TextButton(onClick = {
                        db.collection("users").document(user.id).delete()
                    }) {
                        Text("Xóa")
                    }
                }
            }
        }
    }
} */