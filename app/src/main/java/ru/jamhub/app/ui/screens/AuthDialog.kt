package ru.jamhub.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.jamhub.app.data.model.RegisterRequest
import ru.jamhub.app.ui.theme.PrimaryOrange

@Composable
fun AuthDialog(
    onDismiss: () -> Unit,
    onLogin: (String, String) -> Unit,
    onRegister: (RegisterRequest, Uri) -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("dmitry@jamhub.ru") }
    var password by remember { mutableStateOf("jamhub123") }
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Музыкант") }
    var instrument by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Москва") }
    var genres by remember { mutableStateOf("Рок, Инди") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var errorMsg by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        photoUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (isRegister) "Регистрация в JamHub" else "Вход в JamHub", color = PrimaryOrange, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isRegister, onClick = { isRegister = false }, label = { Text("Вход") })
                    FilterChip(selected = isRegister, onClick = { isRegister = true }, label = { Text("Регистрация") })
                }

                if (isRegister) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя *") }, singleLine = true)
                }
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email *") }, singleLine = true)
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Пароль *") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )

                if (isRegister) {
                    val roles = listOf("Музыкант", "Меломан", "Любитель музыки", "Организатор")
                    Text("Роль:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        roles.take(2).forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r, fontSize = 11.sp) })
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        roles.drop(2).forEach { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r, fontSize = 11.sp) })
                        }
                    }
                    if (role == "Музыкант") {
                        OutlinedTextField(value = instrument, onValueChange = { instrument = it }, label = { Text("Инструмент *") }, singleLine = true)
                    }
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Город *") }, singleLine = true)
                    OutlinedTextField(value = genres, onValueChange = { genres = it }, label = { Text("Жанры") }, singleLine = true)
                    OutlinedButton(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (photoUri == null) "Выбрать фото профиля (обязательно)" else "Фото выбрано ✓")
                    }
                }
                if (errorMsg.isNotBlank()) {
                    Text(errorMsg, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (!isRegister) {
                        onLogin(email, password)
                    } else {
                        if (name.isBlank() || email.isBlank() || password.isBlank()) {
                            errorMsg = "Заполните обязательные поля"
                            return@Button
                        }
                        if (role == "Музыкант" && instrument.isBlank()) {
                            errorMsg = "Укажите музыкальный инструмент"
                            return@Button
                        }
                        if (photoUri == null) {
                            errorMsg = "Добавьте фото профиля"
                            return@Button
                        }
                        onRegister(
                            RegisterRequest(email = email, password = password, name = name, city = city, role = role, instrument = instrument, genres = genres),
                            photoUri!!
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) { Text("Продолжить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
