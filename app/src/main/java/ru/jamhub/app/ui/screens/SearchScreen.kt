package ru.jamhub.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ru.jamhub.app.data.api.ApiClient
import ru.jamhub.app.data.model.User
import ru.jamhub.app.ui.theme.*

@Composable
fun SearchScreen(
    users: List<User>,
    query: String,
    selectedInstrument: String,
    companyOnly: Boolean,
    onQueryChange: (String) -> Unit,
    onInstrumentChange: (String) -> Unit,
    onCompanyToggle: (Boolean) -> Unit,
    onStartChat: (User) -> Unit
) {
    val context = LocalContext.current
    val instruments = listOf("" to "Все", "Гитара" to "Гитара", "Бас" to "Бас", "Вокал" to "Вокал", "Ударные" to "Ударные")
    var selectedUser by remember { mutableStateOf<User?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
            .padding(horizontal = 14.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Поиск по имени, жанру, инструменту...", fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedBorderColor = PrimaryOrange,
                unfocusedBorderColor = BorderWarm
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            instruments.forEach { (key, label) ->
                val active = selectedInstrument == key
                FilterChip(
                    selected = active,
                    onClick = { onInstrumentChange(key) },
                    label = { Text(label, fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryOrange,
                        selectedLabelColor = Color.White,
                        containerColor = CardWhite
                    )
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = companyOnly,
                onCheckedChange = onCompanyToggle,
                colors = CheckboxDefaults.colors(checkedColor = PrimaryOrange)
            )
            Text("Ищут компанию на концерт", fontSize = 13.sp, color = TextDark)
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(users) { user ->
                UserCard(
                    user = user,
                    onOpenProfile = { selectedUser = user },
                    onStartChat = { onStartChat(user) }
                )
            }
        }
    }

    selectedUser?.let { u ->
        AlertDialog(
            onDismissRequest = { selectedUser = null },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${u.name}, ${u.age}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark, modifier = Modifier.weight(1f))
                    Surface(color = MatchBg, shape = RoundedCornerShape(999.dp)) {
                        Text("${u.matchScore}%", color = MatchText, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SplashBeige),
                        contentAlignment = Alignment.Center
                    ) {
                        if (u.avatarUrl.isNotBlank()) {
                            AsyncImage(
                                model = ApiClient.fullImageUrl(u.avatarUrl),
                                contentDescription = u.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            val initials = u.name.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("").uppercase()
                            Text(initials, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = SplashBrown)
                        }
                    }
                    Text(
                        if (u.isOnline) "● Онлайн" else u.statusText.ifBlank { "Был(а) недавно" },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (u.isOnline) OnlineGreen else TextMuted
                    )
                    if (u.matchReason.isNotBlank()) {
                        Text("Почему подходит: ${u.matchReason}", fontSize = 12.sp, color = MatchText, fontWeight = FontWeight.Medium)
                    }
                    val inst = if (u.instrument.isNotBlank()) " • ${u.instrument}" else ""
                    Text("${u.city} • ${u.role}$inst", fontSize = 13.sp, color = PrimaryOrange, fontWeight = FontWeight.SemiBold)
                    Text("Уровень: ${u.skillLevel}", fontSize = 13.sp, color = TextMuted)
                    if (u.lookingForCompany) {
                        Text("✓ Ищет компанию на концерт", fontSize = 13.sp, color = OnlineGreen, fontWeight = FontWeight.SemiBold)
                    }
                    if (u.genres.isNotBlank()) {
                        Text("Жанры: ${u.genres}", fontSize = 13.sp, color = TextDark)
                    }
                    if (u.playlistUrl.isNotBlank()) {
                        Surface(
                            color = MatchBg,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u.playlistUrl)))
                                }
                            }
                        ) {
                            Text(
                                "♫ Открыть плейлист (${u.playlistPlatform.ifBlank { "Ссылка" }})",
                                color = MatchText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    Text("О себе", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                    Text(u.bio.ifBlank { "Пользователь пока не добавил описание." }, fontSize = 14.sp, color = TextDark)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedUser = null
                        onStartChat(u)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) { Text("Написать") }
            },
            dismissButton = {
                TextButton(onClick = { selectedUser = null }) { Text("Закрыть") }
            }
        )
    }
}

@Composable
fun UserCard(user: User, onOpenProfile: () -> Unit, onStartChat: () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, BorderWarm),
        modifier = Modifier.fillMaxWidth().clickable { onOpenProfile() }
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            if (user.avatarUrl.isNotBlank()) {
                AsyncImage(
                    model = ApiClient.fullImageUrl(user.avatarUrl),
                    contentDescription = user.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(54.dp).clip(CircleShape)
                )
            } else {
                val initials = user.name.split(" ").take(2).mapNotNull { it.firstOrNull() }.joinToString("").uppercase()
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(54.dp).clip(CircleShape).background(BorderWarm)
                ) {
                    Text(initials, fontWeight = FontWeight.Bold, color = PrimaryOrange, fontSize = 16.sp)
                }
            }

            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${user.name}, ${user.age}", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark, modifier = Modifier.weight(1f))
                    Surface(color = MatchBg, shape = RoundedCornerShape(999.dp)) {
                        Text(
                            "${user.matchScore}%",
                            color = MatchText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                val inst = if (user.instrument.isNotBlank()) " • ${user.instrument}" else ""
                Text("${user.role}$inst • ${user.city}", fontSize = 12.sp, color = TextMuted)
                Spacer(Modifier.height(4.dp))
                Text(user.bio.ifBlank { "Жанры: ${user.genres}" }, fontSize = 13.sp, color = TextDark, maxLines = 2)
                if (user.matchReason.isNotBlank()) {
                    Text(user.matchReason, fontSize = 11.sp, color = MatchText)
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (user.isOnline) "● Онлайн" else user.statusText.ifBlank { "Был(а) недавно" },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (user.isOnline) OnlineGreen else TextMuted
                    )
                    Button(
                        onClick = onStartChat,
                        shape = RoundedCornerShape(9.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text("Написать", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
