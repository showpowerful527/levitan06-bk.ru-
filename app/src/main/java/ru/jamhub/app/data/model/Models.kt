package ru.jamhub.app.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Int,
    val email: String = "",
    val name: String,
    val age: Int = 20,
    val city: String = "Москва",
    val role: String = "Музыкант",
    val instrument: String = "",
    @SerializedName("skill_level") val skillLevel: String = "Любитель",
    val genres: String = "",
    val bio: String = "",
    @SerializedName("avatar_url") val avatarUrl: String = "",
    @SerializedName("playlist_url") val playlistUrl: String = "",
    @SerializedName("playlist_platform") val playlistPlatform: String = "",
    @SerializedName("looking_for_company") val lookingForCompany: Boolean = false,
    @SerializedName("is_online") val isOnline: Boolean = true,
    @SerializedName("last_seen") val lastSeen: String = "",
    @SerializedName("status_text") val statusText: String = "Онлайн",
    @SerializedName("match_score") val matchScore: Int = 85,
    @SerializedName("match_reason") val matchReason: String = ""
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
    @SerializedName("avatar_url") val avatarUrl: String = "",
    @SerializedName("playlist_url") val playlistUrl: String = ""
)

data class ProfileUpdateRequest(
    val name: String? = null,
    val city: String? = null,
    val instrument: String? = null,
    val genres: String? = null,
    val bio: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String? = null,
    @SerializedName("playlist_url") val playlistUrl: String? = null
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
    @SerializedName("last_seen") val lastSeen: String = "",
    @SerializedName("status_text") val statusText: String = "Был(а) недавно",
    @SerializedName("last_message") val lastMessage: String = "",
    @SerializedName("unread_count") val unreadCount: Int = 0
)

data class ChatMessage(
    val id: Int,
    @SerializedName("sender_id") val senderId: Int,
    @SerializedName("receiver_id") val receiverId: Int,
    val text: String,
    @SerializedName("is_read") val isRead: Boolean = false,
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
    @SerializedName("members_count") val membersCount: Int,
    @SerializedName("posts_count") val postsCount: Int = 0,
    @SerializedName("is_member") val isMember: Boolean = false
)

data class CommunityCreateRequest(
    val name: String,
    val city: String = "Москва",
    val genre: String = "Рок",
    val description: String = ""
)

data class CommunityPost(
    val id: Int,
    @SerializedName("community_id") val communityId: Int,
    @SerializedName("author_id") val authorId: Int,
    @SerializedName("author_name") val authorName: String,
    @SerializedName("author_avatar_url") val authorAvatarUrl: String = "",
    @SerializedName("author_role") val authorRole: String = "",
    val text: String,
    @SerializedName("image_url") val imageUrl: String = "",
    @SerializedName("created_at") val createdAt: String = ""
)

data class CommunityDetail(
    val id: Int,
    val name: String,
    val city: String,
    val genre: String,
    val description: String,
    @SerializedName("is_member") val isMember: Boolean = false,
    @SerializedName("members_count") val membersCount: Int = 0,
    @SerializedName("posts_count") val postsCount: Int = 0,
    val members: List<User> = emptyList(),
    val posts: List<CommunityPost> = emptyList()
)

data class CommunityToggleResponse(
    @SerializedName("community_id") val communityId: Int,
    @SerializedName("is_member") val isMember: Boolean,
    @SerializedName("members_count") val membersCount: Int
)

data class CommunityPostCreateRequest(
    val text: String = "",
    @SerializedName("image_url") val imageUrl: String = ""
)

data class NotificationItem(
    val type: String,
    val title: String,
    val body: String,
    @SerializedName("peer_id") val peerId: Int? = null,
    @SerializedName("peer_name") val peerName: String? = null,
    @SerializedName("peer_avatar_url") val peerAvatarUrl: String? = null,
    @SerializedName("community_id") val communityId: Int? = null,
    @SerializedName("created_at") val createdAt: String = ""
)

data class NotificationsResponse(
    @SerializedName("unread_messages_count") val unreadMessagesCount: Int = 0,
    @SerializedName("total_badge") val totalBadge: Int = 0,
    val items: List<NotificationItem> = emptyList()
)
