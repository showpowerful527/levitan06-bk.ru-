package ru.jamhub.app

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import ru.jamhub.app.data.api.ApiClient
import ru.jamhub.app.data.model.*
import ru.jamhub.app.ui.screens.*
import ru.jamhub.app.ui.theme.CardWhite
import ru.jamhub.app.ui.theme.JamHubTheme
import ru.jamhub.app.ui.theme.PrimaryOrange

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JamHubApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("jamhub_prefs", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()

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

    var chats by remember { mutableStateOf<List<ChatPreview>>(emptyList()) }
    var activePeer by remember { mutableStateOf<ChatPreview?>(null) }
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }

    fun authHeader(): String? = if (token.isNotBlank()) "Bearer $token" else null

    fun refreshUsers() = scope.launch {
        runCatching {
            ApiClient.api.listUsers(authHeader(), searchQuery, selectedInstrument, companyOnly = companyOnly)
        }.onSuccess { users = it }
    }

    fun refreshEvents() = scope.launch {
        runCatching { ApiClient.api.listEvents(authHeader()) }.onSuccess { events = it }
        runCatching { ApiClient.api.listCommunities() }.onSuccess { communities = it }
    }

    fun refreshChats() = scope.launch {
        val auth = authHeader() ?: return@launch
        runCatching { ApiClient.api.listChats(auth) }.onSuccess { chats = it }
    }

    LaunchedEffect(Unit) {
        if (token.isNotBlank()) {
            runCatching { ApiClient.api.getMe("Bearer $token") }
                .onSuccess { currentUser = it }
        }
        refreshUsers()
        refreshEvents()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("JamHub", fontWeight = FontWeight.ExtraBold, color = Color.White) },
                actions = {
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
                    onClick = { selectedTab = 2; refreshChats() },
                    icon = { Icon(Icons.Default.Chat, contentDescription = null) },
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
                            val peer = ChatPreview(id = user.id, name = user.name, avatarUrl = user.avatarUrl, role = user.role)
                            activePeer = peer
                            selectedTab = 2
                            scope.launch {
                                runCatching { ApiClient.api.getChatMessages("Bearer $token", user.id) }
                                    .onSuccess { messages = it.messages }
                            }
                        }
                    }
                )
                1 -> EventsScreen(
                    events = events,
                    communities = communities,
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
                                .onSuccess { messages = it.messages }
                        }
                    },
                    onCloseThread = { activePeer = null; refreshChats() },
                    onSendMessage = { text ->
                        val peerId = activePeer?.id ?: return@ChatsScreen
                        scope.launch {
                            runCatching { ApiClient.api.sendMessage("Bearer $token", peerId, MessageCreateRequest(text)) }
                                .onSuccess {
                                    val res = ApiClient.api.getChatMessages("Bearer $token", peerId)
                                    messages = res.messages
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
                                    Toast.makeText(context, "Профиль сохранён", Toast.LENGTH_SHORT).show()
                                }
                        }
                    },
                    onLogout = {
                        prefs.edit().remove("token").apply()
                        token = ""
                        currentUser = null
                        activePeer = null
                        refreshUsers()
                    }
                )
            }
        }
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
                    }.onFailure {
                        Toast.makeText(context, "Ошибка регистрации", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}
