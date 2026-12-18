package ru.jamhub.app

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import ru.jamhub.app.data.api.ApiClient
import ru.jamhub.app.data.model.*
import ru.jamhub.app.ui.screens.*
import ru.jamhub.app.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JamHubTheme {
                JamHubApp()
            }
        }
    }
}

private fun uriToMultipart(context: Context, uri: Uri): MultipartBody.Part {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
    val reqBody = bytes.toRequestBody("image/*".toMediaTypeOrNull())
    return MultipartBody.Part.createFormData("file", "avatar.jpg", reqBody)
}

@Composable
fun JamHubSplashScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(SplashBeige),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "JamHub",
                color = SplashBrown,
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(16.dp))
            CircularProgressIndicator(
                color = SplashBrown,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JamHubApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("jamhub_prefs", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()

    var isInitializing by remember { mutableStateOf(true) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var token by remember { mutableStateOf(prefs.getString("token", "") ?: "") }
    var currentUser by remember { mutableStateOf<User?>(null) }
    var showAuthDialog by remember { mutableStateOf(false) }

    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedInstrument by remember { mutableStateOf("") }
    var companyOnly by remember { mutableStateOf(false) }

    var events by remember { mutableStateOf<List<MusicEvent>>(emptyList()) }
    var communities by remember { mutableStateOf<List<Community>>(emptyList()) }
    var activeCommunity by remember { mutableStateOf<CommunityDetail?>(null) }

    var chats by remember { mutableStateOf<List<ChatPreview>>(emptyList()) }
    var activePeer by remember { mutableStateOf<ChatPreview?>(null) }
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }

    var unreadCount by remember { mutableIntStateOf(0) }
    var notifications by remember { mutableStateOf<List<NotificationItem>>(emptyList()) }
    var showNotifications by remember { mutableStateOf(false) }

    fun authHeader(): String? = if (token.isNotBlank()) "Bearer $token" else null

    fun refreshUsers() = scope.launch {
        runCatching {
            ApiClient.api.listUsers(authHeader(), searchQuery, selectedInstrument, companyOnly = companyOnly)
        }.onSuccess { users = it }
    }

    fun refreshEvents() = scope.launch {
        runCatching { ApiClient.api.listEvents(authHeader()) }.onSuccess { events = it }
        runCatching { ApiClient.api.listCommunities(authHeader()) }.onSuccess { communities = it }
    }

    fun refreshChats() = scope.launch {
        val auth = authHeader() ?: return@launch
        runCatching { ApiClient.api.listChats(auth) }.onSuccess { chats = it }
    }

    fun refreshNotifications() = scope.launch {
        val auth = authHeader() ?: return@launch
        runCatching { ApiClient.api.getNotifications(auth) }.onSuccess {
            unreadCount = it.unreadMessagesCount
            notifications = it.items
        }
    }

    fun openCommunity(cid: Int) = scope.launch {
        runCatching { ApiClient.api.getCommunityDetail(authHeader(), cid) }
            .onSuccess { activeCommunity = it }
    }

    LaunchedEffect(Unit) {
        if (token.isNotBlank()) {
            runCatching { ApiClient.api.getMe("Bearer $token") }
                .onSuccess { currentUser = it }
        }
        runCatching { ApiClient.api.listUsers(authHeader(), searchQuery, selectedInstrument, companyOnly = companyOnly) }
            .onSuccess { users = it }
        runCatching { ApiClient.api.listEvents(authHeader()) }.onSuccess { events = it }
        runCatching { ApiClient.api.listCommunities(authHeader()) }.onSuccess { communities = it }
        if (token.isNotBlank()) {
            refreshNotifications()
            refreshChats()
        }
        delay(600)
        isInitializing = false
    }

    // Fast polling inside open chat thread (every 2 seconds)
    LaunchedEffect(activePeer?.id, token) {
        val peerId = activePeer?.id ?: return@LaunchedEffect
        val auth = authHeader() ?: return@LaunchedEffect
        while (activePeer?.id == peerId && token.isNotBlank()) {
            runCatching { ApiClient.api.getChatMessages(auth, peerId) }
                .onSuccess {
                    activePeer = it.peer
                    messages = it.messages
                }
            delay(2000)
        }
    }

    // Background polling for notifications & chat unread badges (every 5 seconds)
    LaunchedEffect(token) {
        while (token.isNotBlank()) {
            val auth = "Bearer $token"
            runCatching { ApiClient.api.getNotifications(auth) }.onSuccess {
                unreadCount = it.unreadMessagesCount
                notifications = it.items
            }
            if (selectedTab == 2 && activePeer == null) {
                runCatching { ApiClient.api.listChats(auth) }.onSuccess { chats = it }
            }
            delay(5000)
        }
    }

    var showExitDialog by remember { mutableStateOf(false) }
    val activity = context as? Activity

    BackHandler(enabled = !isInitializing) {
        when {
            showExitDialog -> showExitDialog = false
            showNotifications -> showNotifications = false
            showAuthDialog -> showAuthDialog = false
            activeCommunity != null -> activeCommunity = null
            selectedTab == 2 && activePeer != null -> {
                activePeer = null
                refreshChats()
                refreshNotifications()
            }
            selectedTab != 0 -> selectedTab = 0
            else -> showExitDialog = true
        }
    }

    if (isInitializing) {
        JamHubSplashScreen()
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("JamHub", fontWeight = FontWeight.ExtraBold, color = Color.White) },
                actions = {
                    if (currentUser != null) {
                        IconButton(onClick = {
                            refreshNotifications()
                            showNotifications = true
                        }) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge(containerColor = BadgeRed, contentColor = Color.White) {
                                            Text(if (unreadCount > 99) "99+" else "$unreadCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "Уведомления", tint = Color.White)
                            }
                        }
                    }
                    TextButton(onClick = { if (currentUser == null) showAuthDialog = true else selectedTab = 3 }) {
                        Text(currentUser?.name?.substringBefore(" ") ?: "Войти", color = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryOrange)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = CardWhite) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0; refreshUsers() },
                    icon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("Поиск") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; refreshEvents() },
                    icon = { Icon(Icons.Default.Event, contentDescription = null) },
                    label = { Text("События") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2; refreshChats(); refreshNotifications() },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(containerColor = BadgeRed, contentColor = Color.White) {
                                        Text(if (unreadCount > 99) "99+" else "$unreadCount")
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null)
                        }
                    },
                    label = { Text("Чаты") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Профиль") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> SearchScreen(
                    users = users,
                    query = searchQuery,
                    selectedInstrument = selectedInstrument,
                    companyOnly = companyOnly,
                    onQueryChange = { searchQuery = it; refreshUsers() },
                    onInstrumentChange = { selectedInstrument = it; refreshUsers() },
                    onCompanyToggle = { companyOnly = it; refreshUsers() },
                    onStartChat = { user ->
                        if (currentUser == null) {
                            showAuthDialog = true
                        } else {
                            val peer = ChatPreview(
                                id = user.id,
                                name = user.name,
                                avatarUrl = user.avatarUrl,
                                role = user.role,
                                isOnline = user.isOnline,
                                lastSeen = user.lastSeen,
                                statusText = user.statusText
                            )
                            activePeer = peer
                            selectedTab = 2
                            scope.launch {
                                runCatching { ApiClient.api.getChatMessages("Bearer $token", user.id) }
                                    .onSuccess {
                                        activePeer = it.peer
                                        messages = it.messages
                                        refreshNotifications()
                                    }
                            }
                        }
                    }
                )
                1 -> EventsScreen(
                    events = events,
                    communities = communities,
                    communityDetail = activeCommunity,
                    isLoggedIn = currentUser != null,
                    onRequireAuth = { showAuthDialog = true },
                    onToggleFavorite = { eventId ->
                        scope.launch {
                            runCatching { ApiClient.api.toggleFavorite("Bearer $token", eventId) }
                                .onSuccess { refreshEvents() }
                        }
                    },
                    onCreateEvent = { req ->
                        scope.launch {
                            runCatching { ApiClient.api.createEvent("Bearer $token", req) }
                                .onSuccess {
                                    refreshEvents()
                                    Toast.makeText(context, "Событие опубликовано!", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    onCreateCommunity = { req ->
                        scope.launch {
                            runCatching { ApiClient.api.createCommunity("Bearer $token", req) }
                                .onSuccess {
                                    refreshEvents()
                                    openCommunity(it.id)
                                    Toast.makeText(context, "Сообщество создано!", Toast.LENGTH_SHORT).show()
                                }
                                .onFailure {
                                    Toast.makeText(context, "Не удалось создать сообщество", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    onOpenCommunity = { cid -> openCommunity(cid) },
                    onCloseCommunity = { activeCommunity = null },
                    onToggleCommunity = { cid ->
                        scope.launch {
                            runCatching { ApiClient.api.toggleCommunity("Bearer $token", cid) }
                                .onSuccess {
                                    openCommunity(cid)
                                    refreshEvents()
                                }
                        }
                    },
                    onUploadPostPhoto = { uri, onDone ->
                        scope.launch {
                            runCatching {
                                ApiClient.api.uploadPhoto(uriToMultipart(context, uri))
                            }.onSuccess {
                                onDone(it.url)
                            }.onFailure {
                                onDone("")
                                Toast.makeText(context, "Ошибка загрузки фото", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onCreateCommunityPost = { cid, text, imageUrl ->
                        scope.launch {
                            runCatching {
                                ApiClient.api.createCommunityPost(
                                    "Bearer $token",
                                    cid,
                                    CommunityPostCreateRequest(text = text, imageUrl = imageUrl)
                                )
                            }.onSuccess {
                                openCommunity(cid)
                                refreshEvents()
                                Toast.makeText(context, "Пост опубликован!", Toast.LENGTH_SHORT).show()
                            }.onFailure {
                                Toast.makeText(context, "Не удалось опубликовать пост", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onStartChatUser = { user ->
                        if (currentUser == null) {
                            showAuthDialog = true
                        } else {
                            activePeer = ChatPreview(
                                id = user.id,
                                name = user.name,
                                avatarUrl = user.avatarUrl,
                                role = user.role,
                                isOnline = user.isOnline,
                                lastSeen = user.lastSeen,
                                statusText = user.statusText
                            )
                            selectedTab = 2
                        }
                    }
                )
                2 -> ChatsScreen(
                    isLoggedIn = currentUser != null,
                    currentUserId = currentUser?.id,
                    chats = chats,
                    activePeer = activePeer,
                    messages = messages,
                    onRequireAuth = { showAuthDialog = true },
                    onOpenThread = { peer ->
                        activePeer = peer
                        scope.launch {
                            runCatching { ApiClient.api.getChatMessages("Bearer $token", peer.id) }
                                .onSuccess {
                                    activePeer = it.peer
                                    messages = it.messages
                                    refreshNotifications()
                                }
                                .onFailure {
                                    Toast.makeText(context, "Ошибка загрузки сообщений", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    onCloseThread = { activePeer = null; refreshChats(); refreshNotifications() },
                    onSendMessage = { text ->
                        val peerId = activePeer?.id ?: return@ChatsScreen
                        scope.launch {
                            runCatching { ApiClient.api.sendMessage("Bearer $token", peerId, MessageCreateRequest(text)) }
                                .onSuccess { sent ->
                                    if (messages.none { it.id == sent.id }) {
                                        messages = messages + sent
                                    }
                                    runCatching { ApiClient.api.getChatMessages("Bearer $token", peerId) }
                                        .onSuccess { res ->
                                            activePeer = res.peer
                                            messages = res.messages
                                        }
                                }
                                .onFailure {
                                    Toast.makeText(context, "Не удалось отправить сообщение", Toast.LENGTH_SHORT).show()
                                }
                        }
                    }
                )
                3 -> ProfileScreen(
                    user = currentUser,
                    onRequireAuth = { showAuthDialog = true },
                    onUploadPhoto = { uri ->
                        scope.launch {
                            runCatching {
                                val up = ApiClient.api.uploadPhoto(uriToMultipart(context, uri))
                                ApiClient.api.updateMe("Bearer $token", ProfileUpdateRequest(avatarUrl = up.url))
                            }.onSuccess {
                                currentUser = it
                                Toast.makeText(context, "Фото обновлено!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onUpdateProfile = { req ->
                        scope.launch {
                            runCatching { ApiClient.api.updateMe("Bearer $token", req) }
                                .onSuccess {
                                    currentUser = it
                                    refreshUsers()
                                    Toast.makeText(context, "Профиль сохранён", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    onLogout = {
                        prefs.edit().remove("token").apply()
                        token = ""
                        currentUser = null
                        activePeer = null
                        unreadCount = 0
                        notifications = emptyList()
                        refreshUsers()
                    }
                )
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Выйти из приложения?", fontWeight = FontWeight.Bold, color = PrimaryOrange) },
            text = { Text("Вы действительно хотите закрыть JamHub?", fontSize = 14.sp, color = TextDark) },
            confirmButton = {
                Button(
                    onClick = { activity?.finish() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) { Text("Выйти") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Отмена") }
            }
        )
    }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text("Уведомления", color = PrimaryOrange, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (notifications.isEmpty()) {
                        Text("Новых уведомлений пока нет.", fontSize = 14.sp, color = TextMuted)
                    } else {
                        notifications.forEach { n ->
                            Surface(
                                color = if (n.type == "message") MatchBg else BgCream,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    showNotifications = false
                                    if (n.type == "message" && n.peerId != null) {
                                        activePeer = ChatPreview(
                                            id = n.peerId,
                                            name = n.peerName ?: "Пользователь",
                                            avatarUrl = n.peerAvatarUrl ?: ""
                                        )
                                        selectedTab = 2
                                    } else if (n.type == "post" && n.communityId != null) {
                                        selectedTab = 1
                                        openCommunity(n.communityId)
                                    }
                                }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(n.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark)
                                    Text(n.body, fontSize = 12.sp, color = TextMuted, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) { Text("Закрыть") }
            }
        )
    }

    if (showAuthDialog) {
        AuthDialog(
            onDismiss = { showAuthDialog = false },
            onLogin = { email, password ->
                scope.launch {
                    runCatching { ApiClient.api.login(LoginRequest(email, password)) }
                        .onSuccess {
                            prefs.edit().putString("token", it.token).apply()
                            token = it.token
                            currentUser = it.user
                            showAuthDialog = false
                            refreshUsers()
                            refreshEvents()
                            refreshChats()
                            refreshNotifications()
                        }
                        .onFailure {
                            Toast.makeText(context, "Ошибка входа: проверьте данные", Toast.LENGTH_SHORT).show()
                        }
                }
            },
            onRegister = { req, photoUri ->
                scope.launch {
                    runCatching {
                        val up = ApiClient.api.uploadPhoto(uriToMultipart(context, photoUri))
                        ApiClient.api.register(req.copy(avatarUrl = up.url))
                    }.onSuccess {
                        prefs.edit().putString("token", it.token).apply()
                        token = it.token
                        currentUser = it.user
                        showAuthDialog = false
                        refreshUsers()
                        refreshEvents()
                        refreshChats()
                        refreshNotifications()
                    }.onFailure {
                        Toast.makeText(context, "Ошибка регистрации", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}
