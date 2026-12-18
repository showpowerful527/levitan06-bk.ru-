package ru.jamhub.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import ru.jamhub.app.data.api.ApiClient
import ru.jamhub.app.data.model.Community
import ru.jamhub.app.data.model.CommunityDetail
import ru.jamhub.app.data.model.EventCreateRequest
import ru.jamhub.app.data.model.MusicEvent
import ru.jamhub.app.data.model.User
import ru.jamhub.app.ui.theme.*

@Composable
fun EventsScreen(
    events: List<MusicEvent>,
    communities: List<Community>,
    communityDetail: CommunityDetail?,
    isLoggedIn: Boolean,
    onRequireAuth: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCreateEvent: (EventCreateRequest) -> Unit,
    onOpenCommunity: (Int) -> Unit,
    onCloseCommunity: () -> Unit,
    onToggleCommunity: (Int) -> Unit,
    onCreateCommunityPost: (Int, String) -> Unit,
    onStartChatUser: (User) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedEvent by remember { mutableStateOf<MusicEvent?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Локальные события", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Button(
                    onClick = { if (isLoggedIn) showCreateDialog = true else onRequireAuth() },
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) { Text("+ Создать", fontSize = 12.sp) }
            }
        }

        items(events) { ev ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, BorderWarm),
                modifier = Modifier.fillMaxWidth().clickable { selectedEvent = ev }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(ev.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Surface(color = MatchBg, shape = RoundedCornerShape(999.dp)) {
                            Text(ev.genre, color = MatchText, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("${ev.eventDate} в ${ev.eventTime} • ${ev.city}, ${ev.address}", fontSize = 12.sp, color = PrimaryOrange)
                    Spacer(Modifier.height(6.dp))
                    Text(ev.description, fontSize = 13.sp, color = TextDark, maxLines = 2)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Организатор: ${ev.organizerName}", fontSize = 12.sp, color = TextMuted)
                        OutlinedButton(
                            onClick = { if (isLoggedIn) onToggleFavorite(ev.id) else onRequireAuth() },
                            shape = RoundedCornerShape(9.dp),
                            border = BorderStroke(1.dp, PrimaryOrange),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (ev.isFavorite) PrimaryOrange else CardWhite,
                                contentColor = if (ev.isFavorite) Color.White else PrimaryOrange
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(if (ev.isFavorite) "★ В избранном (${ev.favoritesCount})" else "★ Избранное (${ev.favoritesCount})", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Text("Сообщества", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextDark)
        }

        items(communities) { c ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, BorderWarm),
                modifier = Modifier.fillMaxWidth().clickable { onOpenCommunity(c.id) }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(c.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        Text("${c.membersCount} уч. • ${c.postsCount} пост.", fontSize = 12.sp, color = MatchText, fontWeight = FontWeight.Bold)
                    }
                    Text("${c.city} • ${c.genre}", fontSize = 12.sp, color = TextMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(c.description, fontSize = 13.sp, color = TextDark)
                    if (c.isMember) {
                        Spacer(Modifier.height(6.dp))
                        Text("✓ Вы участник", fontSize = 11.sp, color = OnlineGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var date by remember { mutableStateOf("2026-12-28") }
        var time by remember { mutableStateOf("19:00") }
        var city by remember { mutableStateOf("Москва") }
        var address by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Новое событие", color = PrimaryOrange, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Название") }, singleLine = true)
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Дата (ГГГГ-ММ-ДД)") }, singleLine = true)
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Время") }, singleLine = true)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Город") }, singleLine = true)
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Адрес") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Описание") }, maxLines = 3)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && address.isNotBlank()) {
                            onCreateEvent(EventCreateRequest(title, date, time, city, address, desc))
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) { Text("Опубликовать") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Отмена") }
            }
        )
    }

    selectedEvent?.let { ev ->
        val currentEv = events.find { it.id == ev.id } ?: ev
        AlertDialog(
            onDismissRequest = { selectedEvent = null },
            title = { Text(currentEv.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryOrange) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = MatchBg, shape = RoundedCornerShape(999.dp)) {
                        Text(currentEv.genre, color = MatchText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
                    }
                    Text("Когда: ${currentEv.eventDate} в ${currentEv.eventTime}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                    Text("Где: ${currentEv.city}, ${currentEv.address}", fontSize = 13.sp, color = TextDark)
                    Text("Организатор: ${currentEv.organizerName}", fontSize = 13.sp, color = TextMuted)
                    Spacer(Modifier.height(4.dp))
                    Text("Описание", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                    Text(currentEv.description.ifBlank { "Описание не указано." }, fontSize = 14.sp, color = TextDark)
                }
            },
            confirmButton = {
                Button(
                    onClick = { if (isLoggedIn) onToggleFavorite(currentEv.id) else onRequireAuth() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    Text(if (currentEv.isFavorite) "★ В избранном (${currentEv.favoritesCount})" else "★ В избранное (${currentEv.favoritesCount})")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedEvent = null }) { Text("Закрыть") }
            }
        )
    }

    communityDetail?.let { cd ->
        var subTab by remember(cd.id) { mutableIntStateOf(0) }
        var postText by remember(cd.id) { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = onCloseCommunity,
            title = {
                Column {
                    Text(cd.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryOrange)
                    Text("${cd.city} • ${cd.genre}", fontSize = 12.sp, color = TextMuted)
                }
            },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(cd.description, fontSize = 13.sp, color = TextDark)
                    Button(
                        onClick = { if (isLoggedIn) onToggleCommunity(cd.id) else onRequireAuth() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (cd.isMember) Color(0xFF4B5563) else PrimaryOrange
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (cd.isMember) "✓ Вы в сообществе (выйти)" else "Вступить в сообщество")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = subTab == 0,
                            onClick = { subTab = 0 },
                            label = { Text("Стена (${cd.posts.size})", fontSize = 12.sp) }
                        )
                        FilterChip(
                            selected = subTab == 1,
                            onClick = { subTab = 1 },
                            label = { Text("Участники (${cd.members.size})", fontSize = 12.sp) }
                        )
                    }

                    if (subTab == 0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = postText,
                                onValueChange = { postText = it },
                                placeholder = { Text("Написать пост...", fontSize = 13.sp) },
                                modifier = Modifier.weight(1f),
                                maxLines = 2
                            )
                            Spacer(Modifier.width(6.dp))
                            Button(
                                onClick = {
                                    if (!isLoggedIn) {
                                        onRequireAuth()
                                    } else if (postText.isNotBlank()) {
                                        onCreateCommunityPost(cd.id, postText.trim())
                                        postText = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                            ) { Text("ОК", fontSize = 12.sp) }
                        }
                        if (cd.posts.isEmpty()) {
                            Text("Пока нет записей. Напишите первый пост!", fontSize = 13.sp, color = TextMuted)
                        } else {
                            cd.posts.forEach { p ->
                                Surface(
                                    color = BgCream,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BorderWarm),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("${p.authorName} • ${p.authorRole}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryOrange)
                                        Spacer(Modifier.height(2.dp))
                                        Text(p.text, fontSize = 13.sp, color = TextDark)
                                    }
                                }
                            }
                        }
                    } else {
                        cd.members.forEach { m ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(BgCream)
                                    .clickable {
                                        onCloseCommunity()
                                        onStartChatUser(m)
                                    }
                                    .padding(8.dp)
                            ) {
                                if (m.avatarUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = ApiClient.fullImageUrl(m.avatarUrl),
                                        contentDescription = m.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(36.dp).clip(CircleShape)
                                    )
                                } else {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(36.dp).clip(CircleShape).background(BorderWarm)
                                    ) {
                                        Text(m.name.take(2).uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange)
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                                    val inst = if (m.instrument.isNotBlank()) " • ${m.instrument}" else ""
                                    Text("${m.role}$inst • ${m.city}", fontSize = 11.sp, color = TextMuted)
                                }
                                Text(
                                    if (m.isOnline) "●" else "○",
                                    color = if (m.isOnline) OnlineGreen else TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onCloseCommunity) { Text("Закрыть") }
            }
        )
    }
}
