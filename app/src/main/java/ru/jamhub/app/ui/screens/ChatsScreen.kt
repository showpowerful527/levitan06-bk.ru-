package ru.jamhub.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import ru.jamhub.app.data.model.ChatMessage
import ru.jamhub.app.data.model.ChatPreview
import ru.jamhub.app.ui.theme.*

@Composable
fun ChatsScreen(
    isLoggedIn: Boolean,
    currentUserId: Int?,
    chats: List<ChatPreview>,
    activePeer: ChatPreview?,
    messages: List<ChatMessage>,
    onRequireAuth: () -> Unit,
    onOpenThread: (ChatPreview) -> Unit,
    onCloseThread: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    if (!isLoggedIn) {
        Box(
            modifier = Modifier.fillMaxSize().background(BgCream).padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Войдите, чтобы открыть чаты", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onRequireAuth,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) { Text("Войти") }
                }
            }
        }
        return
    }

    if (activePeer == null) {
        Column(modifier = Modifier.fillMaxSize().background(BgCream).padding(14.dp)) {
            Text("Сообщения", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(Modifier.height(10.dp))
            if (chats.isEmpty()) {
                Text("Пока нет диалогов. Нажмите «Написать» в поиске.", color = TextMuted, fontSize = 14.sp)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(chats) { chat ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            border = BorderStroke(1.dp, BorderWarm),
                            modifier = Modifier.fillMaxWidth().clickable { onOpenThread(chat) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box {
                                    if (chat.avatarUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = ApiClient.fullImageUrl(chat.avatarUrl),
                                            contentDescription = chat.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(48.dp).clip(CircleShape)
                                        )
                                    } else {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.size(48.dp).clip(CircleShape).background(BorderWarm)
                                        ) {
                                            Text(chat.name.take(2).uppercase(), fontWeight = FontWeight.Bold, color = PrimaryOrange)
                                        }
                                    }
                                    if (chat.isOnline) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .align(Alignment.BottomEnd)
                                                .clip(CircleShape)
                                                .background(OnlineGreen)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(chat.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.weight(1f))
                                        if (chat.unreadCount > 0) {
                                            Surface(color = BadgeRed, shape = CircleShape) {
                                                Text(
                                                    "${chat.unreadCount}",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        if (chat.isOnline) "● Онлайн" else chat.statusText.ifBlank { "Был(а) недавно" },
                                        fontSize = 11.sp,
                                        color = if (chat.isOnline) OnlineGreen else TextMuted,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(chat.lastMessage, fontSize = 13.sp, color = TextMuted, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        var input by remember { mutableStateOf("") }
        val listState = rememberLazyListState()

        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) {
                listState.animateScrollToItem(messages.size - 1)
            }
        }

        Column(modifier = Modifier.fillMaxSize().background(BgCream).padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onCloseThread,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) { Text("← Назад", fontSize = 12.sp) }
                Spacer(Modifier.width(10.dp))
                if (activePeer.avatarUrl.isNotBlank()) {
                    AsyncImage(
                        model = ApiClient.fullImageUrl(activePeer.avatarUrl),
                        contentDescription = activePeer.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(36.dp).clip(CircleShape)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Column {
                    Text(activePeer.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                    Text(
                        if (activePeer.isOnline) "● Онлайн" else activePeer.statusText.ifBlank { "Был(а) недавно" },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (activePeer.isOnline) OnlineGreen else TextMuted
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { msg ->
                    val isMe = msg.senderId == currentUserId
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Surface(
                            color = if (isMe) PrimaryOrange else CardWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = if (isMe) null else BorderStroke(1.dp, BorderWarm),
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Text(
                                msg.text,
                                color = if (isMe) Color.White else TextDark,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Написать сообщение...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSendMessage(input.trim())
                            input = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) { Text("Отпр.") }
            }
        }
    }
}
