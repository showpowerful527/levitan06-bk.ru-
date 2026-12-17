package ru.jamhub.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.jamhub.app.data.model.Community
import ru.jamhub.app.data.model.EventCreateRequest
import ru.jamhub.app.data.model.MusicEvent
import ru.jamhub.app.ui.theme.*

@Composable
fun EventsScreen(
    events: List<MusicEvent>,
    communities: List<Community>,
    isLoggedIn: Boolean,
    onRequireAuth: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCreateEvent: (EventCreateRequest) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedEvent by remember { mutableStateOf<MusicEvent?>(null) }
    var selectedCommunity by remember { mutableStateOf<Community?>(null) }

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
                ) {
                    Text("+ Создать", fontSize = 12.sp)
                }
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
                    Text(ev.description, fontSize = 13.sp, color = TextDark)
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
                modifier = Modifier.fillMaxWidth().clickable { selectedCommunity = c }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(c.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("${c.membersCount} уч.", fontSize = 12.sp, color = MatchText, fontWeight = FontWeight.Bold)
                    }
                    Text("${c.city} • ${c.genre}", fontSize = 12.sp, color = TextMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(c.description, fontSize = 13.sp, color = TextDark)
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

    selectedCommunity?.let { c ->
        AlertDialog(
            onDismissRequest = { selectedCommunity = null },
            title = { Text(c.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryOrange) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("${c.city} • ${c.genre}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextMuted)
                    Text("Участников: ${c.membersCount}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MatchText)
                    Spacer(Modifier.height(4.dp))
                    Text("О сообществе", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                    Text(c.description.ifBlank { "Описание не указано." }, fontSize = 14.sp, color = TextDark)
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedCommunity = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) { Text("Понятно") }
            }
        )
    }
}
