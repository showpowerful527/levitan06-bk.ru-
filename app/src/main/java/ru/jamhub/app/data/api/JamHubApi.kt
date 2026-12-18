package ru.jamhub.app.data.api

import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import ru.jamhub.app.data.model.*

interface JamHubApi {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @Multipart
    @POST("api/upload/photo")
    suspend fun uploadPhoto(@Part file: MultipartBody.Part): PhotoUploadResponse

    @GET("api/users/me")
    suspend fun getMe(@Header("Authorization") auth: String): User

    @PUT("api/users/me")
    suspend fun updateMe(
        @Header("Authorization") auth: String,
        @Body body: ProfileUpdateRequest
    ): User

    @GET("api/users")
    suspend fun listUsers(
        @Header("Authorization") auth: String? = null,
        @Query("q") q: String = "",
        @Query("instrument") instrument: String = "",
        @Query("city") city: String = "",
        @Query("company_only") companyOnly: Boolean = false
    ): List<User>

    @GET("api/chats")
    suspend fun listChats(@Header("Authorization") auth: String): List<ChatPreview>

    @GET("api/chats/{peerId}")
    suspend fun getChatMessages(
        @Header("Authorization") auth: String,
        @Path("peerId") peerId: Int
    ): ChatThreadResponse

    @POST("api/chats/{peerId}")
    suspend fun sendMessage(
        @Header("Authorization") auth: String,
        @Path("peerId") peerId: Int,
        @Body body: MessageCreateRequest
    ): ChatMessage

    @GET("api/events")
    suspend fun listEvents(@Header("Authorization") auth: String? = null): List<MusicEvent>

    @POST("api/events")
    suspend fun createEvent(
        @Header("Authorization") auth: String,
        @Body body: EventCreateRequest
    ): MusicEvent

    @POST("api/events/{eventId}/favorite")
    suspend fun toggleFavorite(
        @Header("Authorization") auth: String,
        @Path("eventId") eventId: Int
    ): FavoriteToggleResponse

    @GET("api/communities")
    suspend fun listCommunities(@Header("Authorization") auth: String? = null): List<Community>

    @POST("api/communities")
    suspend fun createCommunity(
        @Header("Authorization") auth: String,
        @Body body: CommunityCreateRequest
    ): Community

    @GET("api/communities/{communityId}")
    suspend fun getCommunityDetail(
        @Header("Authorization") auth: String? = null,
        @Path("communityId") communityId: Int
    ): CommunityDetail

    @POST("api/communities/{communityId}/toggle")
    suspend fun toggleCommunity(
        @Header("Authorization") auth: String,
        @Path("communityId") communityId: Int
    ): CommunityToggleResponse

    @POST("api/communities/{communityId}/posts")
    suspend fun createCommunityPost(
        @Header("Authorization") auth: String,
        @Path("communityId") communityId: Int,
        @Body body: CommunityPostCreateRequest
    ): CommunityPost

    @GET("api/notifications")
    suspend fun getNotifications(@Header("Authorization") auth: String): NotificationsResponse
}

object ApiClient {
    const val BASE_URL = "http://10.0.2.2:8000/"

    private val logger = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("ngrok-skip-browser-warning", "true")
                    .build()
            )
        }
        .addInterceptor(logger)
        .build()

    val api: JamHubApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JamHubApi::class.java)
    }

    fun fullImageUrl(path: String): String {
        if (path.isBlank()) return ""
        return if (path.startsWith("http")) path else BASE_URL.trimEnd('/') + path
    }
}
