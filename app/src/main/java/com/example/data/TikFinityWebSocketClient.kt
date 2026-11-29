package com.example.data

import com.example.model.ConnectionStatus
import com.example.model.EventType
import com.example.model.ParsedTikTokEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class TikFinityWebSocketClient(
    private val scope: CoroutineScope
) {
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var reconnectJob: Job? = null
    private var currentUrl: String = "ws://localhost:21213/"
    private var autoReconnectEnabled: Boolean = true
    private var manuallyDisconnected: Boolean = false

    private val _events = MutableSharedFlow<ParsedTikTokEvent>(extraBufferCapacity = 128)
    val events: SharedFlow<ParsedTikTokEvent> = _events.asSharedFlow()

    private val _status = MutableStateFlow(ConnectionStatus.DISCONNECTED)
    val status: StateFlow<ConnectionStatus> = _status.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun setAutoReconnect(enabled: Boolean) {
        autoReconnectEnabled = enabled
        if (!enabled) {
            reconnectJob?.cancel()
        }
    }

    fun connect(url: String) {
        val trimmed = url.trim()
        if (trimmed.isEmpty() || (!trimmed.startsWith("ws://") && !trimmed.startsWith("wss://"))) {
            _status.value = ConnectionStatus.ERROR
            _statusMessage.value = "Invalid WebSocket URL (must start with ws:// or wss://)"
            return
        }

        currentUrl = trimmed
        manuallyDisconnected = false
        reconnectJob?.cancel()
        webSocket?.close(1000, "Reconnecting")
        webSocket = null

        _status.value = ConnectionStatus.CONNECTING
        _statusMessage.value = "Connecting to $currentUrl"

        val request = Request.Builder().url(currentUrl).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                _status.value = ConnectionStatus.CONNECTED
                _statusMessage.value = "Connected to $currentUrl"
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                parsePayload(text)?.let { parsed ->
                    _events.tryEmit(parsed)
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (!manuallyDisconnected) {
                    _status.value = ConnectionStatus.DISCONNECTED
                    _statusMessage.value = "Disconnected ($code)"
                    scheduleReconnect()
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (!manuallyDisconnected) {
                    _status.value = ConnectionStatus.ERROR
                    _statusMessage.value = t.localizedMessage ?: "TikFinity unreachable"
                    scheduleReconnect()
                }
            }
        })
    }

    fun disconnect() {
        manuallyDisconnected = true
        reconnectJob?.cancel()
        webSocket?.close(1000, "User disconnected")
        webSocket = null
        _status.value = ConnectionStatus.DISCONNECTED
        _statusMessage.value = "Disconnected"
    }

    private fun scheduleReconnect() {
        if (!autoReconnectEnabled || manuallyDisconnected) return
        reconnectJob?.cancel()
        reconnectJob = scope.launch(Dispatchers.IO) {
            delay(6000L)
            if (!manuallyDisconnected && autoReconnectEnabled) {
                connect(currentUrl)
            }
        }
    }

    internal fun parsePayload(rawJson: String): ParsedTikTokEvent? {
        return try {
            val root = JSONObject(rawJson)
            val eventName = root.optString("event", "").lowercase()
            val data = root.optJSONObject("data") ?: return null

            if (eventName == "roomuser" || eventName == "room_user") {
                val count = data.optInt("viewerCount", data.optInt("viewers", -1))
                return if (count >= 0) ParsedTikTokEvent.RoomViewerUpdate(count) else null
            }

            val userId = data.optString("uniqueId")
                .ifBlank { data.optString("userId") }
                .ifBlank { data.optString("nickname") }
                .ifBlank { "guest_${System.currentTimeMillis()}" }

            val nickname = data.optString("nickname")
                .ifBlank { data.optString("uniqueId") }
                .ifBlank { "ဓမ္မမိတ်ဆွေ" }

            val avatarUrl = data.optString("profilePictureUrl").takeIf { it.isNotBlank() }

            when (eventName) {
                "chat" -> ParsedTikTokEvent.ViewerInteraction(
                    userId = userId,
                    nickname = nickname,
                    avatarUrl = avatarUrl,
                    type = EventType.COMMENT,
                    comment = data.optString("comment", "သာဓု 🙏").ifBlank { "သာဓု 🙏" }
                )
                "follow" -> ParsedTikTokEvent.ViewerInteraction(
                    userId = userId,
                    nickname = nickname,
                    avatarUrl = avatarUrl,
                    type = EventType.FOLLOW
                )
                "share" -> ParsedTikTokEvent.ViewerInteraction(
                    userId = userId,
                    nickname = nickname,
                    avatarUrl = avatarUrl,
                    type = EventType.SHARE
                )
                "member" -> ParsedTikTokEvent.ViewerInteraction(
                    userId = userId,
                    nickname = nickname,
                    avatarUrl = avatarUrl,
                    type = EventType.JOIN
                )
                "gift" -> {
                    val repeat = data.optInt("repeatCount", 1).coerceAtLeast(1)
                    val unitDiamonds = data.optInt("diamondCount", 1).coerceAtLeast(1)
                    val giftName = data.optString("giftName", "Lotus Offering").ifBlank { "Gift" }
                    ParsedTikTokEvent.ViewerInteraction(
                        userId = userId,
                        nickname = nickname,
                        avatarUrl = avatarUrl,
                        type = EventType.GIFT,
                        giftName = giftName,
                        diamondCount = unitDiamonds * repeat
                    )
                }
                "like" -> ParsedTikTokEvent.ViewerInteraction(
                    userId = userId,
                    nickname = nickname,
                    avatarUrl = avatarUrl,
                    type = EventType.LIKE,
                    likeCount = data.optInt("likeCount", 1).coerceAtLeast(1)
                )
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }
}
