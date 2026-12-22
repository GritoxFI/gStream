package com.example.network

import com.example.data.model.KickChannelInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class KickApiClient {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchChannel(rawSlug: String): Result<KickChannelInfo> = withContext(Dispatchers.IO) {
        val slug = sanitizeSlug(rawSlug)
        if (slug.isBlank()) return@withContext Result.failure(IllegalArgumentException("Empty channel slug"))

        runCatching {
            val request = Request.Builder()
                .url("https://kick.com/api/v2/channels/$slug")
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val reason = when (response.code) {
                        404 -> "Channel not found (404)"
                        403 -> "Kick API blocked request (HTTP 403 / Cloudflare)"
                        429 -> "Rate limited (HTTP 429)"
                        else -> "HTTP ${response.code}"
                    }
                    throw IllegalStateException(reason)
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) throw IllegalStateException("Empty response")

                val json = JSONObject(body)
                val userObj = json.optJSONObject("user")
                val chatroomObj = json.optJSONObject("chatroom")
                val livestreamObj = json.optJSONObject("livestream")

                val playbackRaw = json.optString("playback_url").takeIf { it.isNotBlank() && it != "null" }
                    ?: livestreamObj?.optString("playback_url")?.takeIf { it.isNotBlank() && it != "null" }
                    ?: fetchPlaybackUrlOnly(slug)

                val playbackUrl = playbackRaw?.replace("\\/", "/")?.takeIf { it.startsWith("https://") }

                val categories = livestreamObj?.optJSONArray("categories")
                val categoryName = categories?.optJSONObject(0)?.optString("name").orEmpty()
                    .ifBlank {
                        json.optJSONArray("recent_categories")
                            ?.optJSONObject(0)
                            ?.optString("name")
                            .orEmpty()
                    }

                val isLive = livestreamObj != null && (livestreamObj.optBoolean("is_live", true) || playbackUrl != null)

                KickChannelInfo(
                    slug = slug,
                    displayName = userObj?.optString("username")?.takeIf { it.isNotBlank() }
                        ?: json.optString("slug", slug),
                    avatarUrl = userObj?.optString("profile_pic")?.takeIf { it.isNotBlank() && it != "null" },
                    bannerUrl = json.optJSONObject("banner_image")?.optString("url")
                        ?.takeIf { it.isNotBlank() && it != "null" },
                    chatroomId = chatroomObj?.optLong("id")?.takeIf { it > 0 },
                    playbackUrl = playbackUrl,
                    streamTitle = livestreamObj?.optString("session_title").orEmpty(),
                    categoryName = categoryName,
                    viewerCount = livestreamObj?.optInt("viewer_count", 0) ?: 0,
                    isLive = isLive,
                    broadcasterId = json.optLong("user_id").takeIf { it > 0 }
                )
            }
        }
    }

    private fun fetchPlaybackUrlOnly(slug: String): String? = runCatching {
        val req = Request.Builder()
            .url("https://kick.com/api/v2/channels/$slug/livestream")
            .header("Accept", "application/json")
            .header("User-Agent", USER_AGENT)
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val body = resp.body?.string().orEmpty()
            val data = JSONObject(body).optJSONObject("data") ?: return@use null
            data.optString("playback_url").takeIf { it.isNotBlank() && it != "null" }
        }
    }.getOrNull()

    suspend fun sendOfficialChatMessage(
        accessToken: String,
        broadcasterUserId: Long?,
        content: String,
        replyToMessageId: String? = null
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = JSONObject().apply {
                if (broadcasterUserId != null && broadcasterUserId > 0) {
                    put("broadcaster_user_id", broadcasterUserId)
                }
                put("content", content)
                put("type", "user")
                if (!replyToMessageId.isNullOrBlank()) {
                    put("reply_to_message_id", replyToMessageId)
                }
            }
            val request = Request.Builder()
                .url("https://api.kick.com/public/v1/chat")
                .header("Authorization", "Bearer $accessToken")
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP ${response.code}: ${response.message}")
                }
            }
        }
    }

    suspend fun fetchAuthenticatedUsername(accessToken: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url("https://api.kick.com/public/v1/users")
                .header("Authorization", "Bearer $accessToken")
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                val body = response.body?.string().orEmpty()
                val arr = JSONObject(body).optJSONArray("data") ?: return@use null
                arr.optJSONObject(0)?.optString("name")?.takeIf { it.isNotBlank() }
            }
        }.getOrNull()
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

        fun sanitizeSlug(raw: String): String = raw
            .trim()
            .removePrefix("https://kick.com/")
            .removePrefix("http://kick.com/")
            .removePrefix("kick.com/")
            .removePrefix("@")
            .substringBefore("/")
            .substringBefore("?")
            .lowercase()
            .replace(Regex("[^a-z0-9_\\-]"), "")
    }
}
