package ru.jamhub.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ru.jamhub.app.data.api.ApiClient
import ru.jamhub.app.data.model.ProfileUpdateRequest
import ru.jamhub.app.data.model.User
import ru.jamhub.app.ui.theme.*

@Composable
fun ProfileScreen(
    user: User?,
    onRequireAuth: () -> Unit,
    onUploadPhoto: (Uri) -> Unit,
    onUpdateProfile: (ProfileUpdateRequest) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onUploadPhoto(uri)
    }

    if (user == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(BgCream).padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Создайте профиль в JamHub", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Загрузите фото, укажите инструмент, жанры и ссылку на плейлист, чтобы находить команду.",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = onRequireAuth,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        Text("Войти / Регистрация")
                    }
                }
            }
        }
        return
    }

    var showEdit by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
            .verticalScroll(rememberScrollState())
            .padding(12.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, BorderWarm),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                        .background(SplashBeige),
                    contentAlignment = Alignment.Center
                ) {
                    if (user.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = ApiClient.fullImageUrl(user.avatarUrl),
                            contentDescription = user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("ФОТО", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = SplashBrown)
                    }
                    Button(
                        onClick = { photoPicker.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xAA000000)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp)
                    ) {
                        Text("Загрузить фото", fontSize = 12.sp, color = Color.White)
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${user.name}, ${user.age}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            val inst = if (user.instrument.isNotBlank()) " • ${user.instrument}" else ""
                            Text("${user.city} • ${user.role}$inst", fontSize = 13.sp, color = TextMuted)
                        }
                        OutlinedButton(onClick = { showEdit = true }) {
                            Text("Ред.", fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = BgCream,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderWarm),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("О себе", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                user.bio.ifBlank { "Расскажите о своём музыкальном опыте и любимых группах..." },
                                fontSize = 14.sp,
                                color = TextDark
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("Жанры: ${user.genres}", fontSize = 13.sp, color = TextMuted)

                    Spacer(Modifier.height(10.dp))
                    if (user.playlistUrl.isNotBlank()) {
                        Surface(
                            color = MatchBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(user.playlistUrl)))
                                }
                            }
                        ) {
                            Text(
                                "♫ Плейлист (${user.playlistPlatform.ifBlank { "Открыть" }}): ${user.playlistUrl}",
                                fontSize = 12.sp,
                                color = MatchText,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    } else {
                        OutlinedButton(onClick = { showEdit = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("♫ Импортировать плейлист по ссылке", fontSize = 12.sp, color = PrimaryOrange)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Выйти из аккаунта")
        }
    }

    if (showEdit) {
        var name by remember { mutableStateOf(user.name) }
        var city by remember { mutableStateOf(user.city) }
        var instrument by remember { mutableStateOf(user.instrument) }
        var genres by remember { mutableStateOf(user.genres) }
        var bio by remember { mutableStateOf(user.bio) }
        var playlistUrl by remember { mutableStateOf(user.playlistUrl) }

        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text("Редактировать профиль", color = PrimaryOrange, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя") }, singleLine = true)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Город") }, singleLine = true)
                    OutlinedTextField(value = instrument, onValueChange = { instrument = it }, label = { Text("Инструмент") }, singleLine = true)
                    OutlinedTextField(value = genres, onValueChange = { genres = it }, label = { Text("Жанры (через запятую)") }, singleLine = true)
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("О себе") }, maxLines = 3)
                    OutlinedTextField(
                        value = playlistUrl,
                        onValueChange = { playlistUrl = it },
                        label = { Text("Ссылка на плейлист (Яндекс/Spotify/VK)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(
                            ProfileUpdateRequest(
                                name = name,
                                city = city,
                                instrument = instrument,
                                genres = genres,
                                bio = bio,
                                playlistUrl = playlistUrl.trim()
                            )
                        )
                        showEdit = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { showEdit = false }) { Text("Отмена") } }
        )
    }
}
