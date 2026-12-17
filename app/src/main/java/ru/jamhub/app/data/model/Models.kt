package ru.jamhub.app.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val email: String,
    val name: String,
    val age: Int,
    val city: String,
    val role: String,
    val instrument: String = "",
    @SerializedName("skill_level") val skillLevel: String = "Любитель",
    val genres: String = "",
    val bio: String = "",
    @SerializedName("avatar_url") val avatarUrl: String = "",
    @SerializedName("looking_for_company") val lookingForCompany: Boolean = false,
    @SerializedName("is_online") val isOnline: Boolean = true,
    @SerializedName("match_score") val matchScore: Int = 85
)

data class AuthResponse(
    val token: String,
    val user: User
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String,
    val age: Int = 20,
    val city: String = "Москва",
    val role: String = "Музыкант",
    val instrument: String = "",
    val genres: String = "Рок, Инди",
    @SerializedName("avatar_url") val avatarUrl: String = ""
)

data class ProfileUpdateRequest(
    val name: String? = null,
    val city: String? = null,
    val instrument: String? = null,
    val genres: String? = null,
    val bio: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String? = null
)

data class PhotoUploadResponse(
    val url: String
)

data class ChatPreview(
    val id: Int,
    val name: String,
    @SerializedName("avatar_url") val avatarUrl: String = "",
    val role: String = "",
    val instrument: String = "",
    @SerializedName("is_online") val isOnline: Boolean = false,
    @SerializedName("last_message") val lastMessage: String = ""
)

data class ChatMessage(
    val id: Int,
    @SerializedName("sender_id") val senderId: Int,
    @SerializedName("receiver_id") val receiverId: Int,
    val text: String,
    @SerializedName("created_at") val createdAt: String = ""
)

data class ChatThreadResponse(
    val peer: ChatPreview,
    val messages: List<ChatMessage>
)

data class MessageCreateRequest(
    val text: String
)

data class MusicEvent(
    val id: Int,
    val title: String,
    @SerializedName("event_date") val eventDate: String,
    @SerializedName("event_time") val eventTime: String,
    val city: String,
    val address: String,
    val genre: String,
    val description: String,
    @SerializedName("organizer_name") val organizerName: String = "",
    @SerializedName("favorites_count") val favoritesCount: Int = 0,
    @SerializedName("is_favorite") val isFavorite: Boolean = false
)

data class EventCreateRequest(
    val title: String,
    @SerializedName("event_date") val eventDate: String,
    @SerializedName("event_time") val eventTime: String,
    val city: String,
    val address: String,
    val description: String,
    val genre: String = "Джем / Рок"
)

data class FavoriteToggleResponse(
    @SerializedName("event_id") val eventId: Int,
    @SerializedName("is_favorite") val isFavorite: Boolean,
    @SerializedName("favorites_count") val favoritesCount: Int
)

data class Community(
    val id: Int,
    val name: String,
    val city: String,
    val genre: String,
    val description: String,
    @SerializedName("members_count") val membersCount: Int
)
