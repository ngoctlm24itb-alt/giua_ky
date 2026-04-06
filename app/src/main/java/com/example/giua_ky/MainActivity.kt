package com.example.giua_ky

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.firestore.FirebaseFirestore
import java.util.*

// 1. DATA MODEL
data class User(
    val id: String = "",
    val username: String = "",
    val password: String = "",
    val role: String = "user",
    val imageUrl: String = ""
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                var currentUser by remember { mutableStateOf<User?>(null) }
                var isRegistering by remember { mutableStateOf(false) }
                val db = FirebaseFirestore.getInstance()

                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFFAFAFA)) {
                    if (currentUser == null) {
                        if (isRegistering) {
                            RegisterScreen(db, onBackToLogin = { isRegistering = false })
                        } else {
                            LoginScreen(db,
                                onLoginSuccess = { user -> currentUser = user },
                                onGoToRegister = { isRegistering = true }
                            )
                        }
                    } else {
                        if (currentUser!!.role == "admin") {
                            AdminDashboard(onLogout = { currentUser = null })
                        } else {
                            UserDashboard(currentUser!!, onLogout = { currentUser = null })
                        }
                    }
                }
            }
        }
    }
}

// --- MÀN HÌNH ĐĂNG NHẬP ---
@Composable
fun LoginScreen(db: FirebaseFirestore, onLoginSuccess: (User) -> Unit, onGoToRegister: () -> Unit) {
    var userInp by remember { mutableStateOf("") }
    var passInp by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("user") }
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.35f)
                .clip(RoundedCornerShape(bottomStart = 50.dp, bottomEnd = 50.dp))
        ) {
            AsyncImage(
                model = "https://sp-ao.shortpixel.ai/client/to_webp,q_glossy,ret_img,w_1204,h_621/https://vku.udn.vn/wp-content/uploads/2023/07/Rectangle-19765.png",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(0.4f)))
            ))
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 25.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("AdminHub", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
                Text("MỸ NGỌC SYSTEMS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Light, letterSpacing = 2.sp)
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(35.dp))
            OutlinedTextField(
                value = userInp, onValueChange = { userInp = it },
                label = { Text("Tên đăng nhập") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF00B894)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = passInp, onValueChange = { passInp = it },
                label = { Text("Mật khẩu") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF00B894)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                visualTransformation = PasswordVisualTransformation()
            )
            Row(modifier = Modifier.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = selectedRole == "user", onClick = { selectedRole = "user" }, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00B894)))
                Text("User", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(20.dp))
                RadioButton(selected = selectedRole == "admin", onClick = { selectedRole = "admin" }, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00B894)))
                Text("Admin", fontSize = 14.sp)
            }
            Button(
                onClick = {
                    db.collection("users").whereEqualTo("username", userInp).get().addOnSuccessListener { res ->
                        val user = res.toObjects(User::class.java).firstOrNull { it.password == passInp && it.role == selectedRole }
                        if (user != null) onLoginSuccess(user)
                        else Toast.makeText(context, "Thông tin hoặc quyền không đúng!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B894)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("ĐĂNG NHẬP", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onGoToRegister) {
                Text("Chưa có tài khoản? Đăng ký ngay", color = Color(0xFF636E72))
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// --- ADMIN DASHBOARD (ĐÃ ĐỔI SANG DÙNG LINK ẢNH) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(onLogout: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    var userList by remember { mutableStateOf(listOf<User>()) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var imageUrlInp by remember { mutableStateOf("") } // DÙNG LINK ẢNH
    var role by remember { mutableStateOf("user") }
    var editId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        db.collection("users").addSnapshotListener { v, _ -> userList = v?.toObjects(User::class.java) ?: listOf() }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("QUẢN TRỊ HỆ THỐNG", fontWeight = FontWeight.Bold, color = Color(0xFF2D3436)) },
                actions = { IconButton(onClick = onLogout) { Icon(Icons.Default.ExitToApp, contentDescription = null, tint = Color.Red) } },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color(0xFFFAFAFA)
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(horizontal = 20.dp)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(modifier = Modifier.height(8.dp))

                    // Ô NHẬP LINK ẢNH
                    OutlinedTextField(
                        value = imageUrlInp,
                        onValueChange = { imageUrlInp = it },
                        label = { Text("Link hình ảnh (URL)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, tint = Color.Gray) },
                        placeholder = { Text("Dán link ảnh từ internet vào đây") }
                    )

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                        RadioButton(selected = role == "user", onClick = { role = "user" }, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00B894))); Text("User")
                        Spacer(modifier = Modifier.width(16.dp))
                        RadioButton(selected = role == "admin", onClick = { role = "admin" }, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF00B894))); Text("Admin")
                    }

                    Button(
                        onClick = {
                            if (username.isEmpty() || password.isEmpty()) {
                                Toast.makeText(context, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val id = editId ?: db.collection("users").document().id
                            // Nếu không nhập link, dùng ảnh mặc định
                            val finalUrl = if (imageUrlInp.isEmpty()) "https://cdn-icons-png.flaticon.com/512/149/149071.png" else imageUrlInp

                            db.collection("users").document(id).set(User(id, username, password, role, finalUrl))
                                .addOnSuccessListener {
                                    username = ""; password = ""; imageUrlInp = ""; editId = null
                                    Toast.makeText(context, "Đã lưu dữ liệu thành công!", Toast.LENGTH_SHORT).show()
                                }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B894)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (editId == null) "THÊM DỮ LIỆU" else "LƯU CẬP NHẬT", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text("Danh sách tài khoản", fontWeight = FontWeight.Bold, color = Color(0xFF636E72), modifier = Modifier.padding(vertical = 10.dp))

            LazyColumn {
                items(userList) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = item.imageUrl.ifEmpty { "https://cdn-icons-png.flaticon.com/512/149/149071.png" },
                                contentDescription = null,
                                modifier = Modifier.size(50.dp).clip(CircleShape).border(1.dp, Color(0xFFF1F2F6), CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(item.username, fontWeight = FontWeight.Bold, color = Color(0xFF2D3436))
                                Text(item.role.uppercase(), fontSize = 10.sp, color = Color(0xFF00B894), fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = {
                                editId = item.id; username = item.username; password = item.password; role = item.role; imageUrlInp = item.imageUrl
                            }) { Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF0984E3)) }
                            IconButton(onClick = { db.collection("users").document(item.id).delete() }) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF4757))
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- MÀN HÌNH ĐĂNG KÝ & USER DASHBOARD ---
@Composable
fun RegisterScreen(db: FirebaseFirestore, onBackToLogin: () -> Unit) {
    var userInp by remember { mutableStateOf("") }
    var passInp by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(30.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("ĐĂNG KÝ HỆ THỐNG", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2D3436))
        Spacer(modifier = Modifier.height(30.dp))
        OutlinedTextField(value = userInp, onValueChange = { userInp = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = passInp, onValueChange = { passInp = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), visualTransformation = PasswordVisualTransformation())
        Spacer(modifier = Modifier.height(30.dp))
        Button(onClick = {
            if (userInp.isEmpty() || passInp.isEmpty()) return@Button
            val id = db.collection("users").document().id
            db.collection("users").document(id).set(User(id, userInp, passInp, "user", "")).addOnSuccessListener { onBackToLogin() }
        }, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0984E3)), shape = RoundedCornerShape(16.dp)) { Text("HOÀN TẤT ĐĂNG KÝ") }
        TextButton(onClick = onBackToLogin) { Text("Đã có tài khoản? Đăng nhập", color = Color.Gray) }
    }
}

@Composable
fun UserDashboard(user: User, onLogout: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(Color.White), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        AsyncImage(model = user.imageUrl.ifEmpty { "https://cdn-icons-png.flaticon.com/512/149/149071.png" }, contentDescription = null, modifier = Modifier.size(140.dp).clip(CircleShape).border(4.dp, Color(0xFF00B894), CircleShape), contentScale = ContentScale.Crop)
        Spacer(modifier = Modifier.height(20.dp))
        Text("Xin chào,", fontSize = 18.sp, color = Color.Gray)
        Text(user.username, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2D3436))
        Spacer(modifier = Modifier.height(10.dp))
        Surface(color = Color(0xFFEFFFFB), shape = RoundedCornerShape(20.dp)) {
            Text(text = "QUYỀN: ${user.role.uppercase()}", modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp), color = Color(0xFF00B894), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Button(onClick = onLogout, modifier = Modifier.padding(top = 40.dp).width(200.dp).height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D3436)), shape = RoundedCornerShape(12.dp)) { Text("ĐĂNG XUẤT") }
    }
}