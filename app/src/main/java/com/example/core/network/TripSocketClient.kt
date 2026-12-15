package com.example.core.network

import com.example.core.data.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject

class TripSocketClient(
    private val okHttpClient: OkHttpClient,
    private val sessionManager: SessionManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _events = MutableSharedFlow<JSONObject>(extraBufferCapacity = 32)
    val events: SharedFlow<JSONObject> = _events.asSharedFlow()

    private var webSocket: WebSocket? = null
    private var currentBaseUrl: String = ""
    private val joinedTrips = mutableSetOf<String>()
    private var retryCount = 0

    fun connect(baseUrl: String) {
        currentBaseUrl = baseUrl
        val token = sessionManager.cachedToken ?: return
        if (webSocket != null) return
        val wsUrl = baseUrl
            .replace("https://", "wss://")
            .replace("http://", "ws://")
            .trimEnd('/') + "/ws?token=$token"

        val request = Request.Builder().url(wsUrl).build()
        webSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                retryCount = 0
                joinedTrips.forEach { tripId ->
                    sendJson(JSONObject().put("type", "join_trip").put("tripId", tripId))
                }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                runCatching { JSONObject(text) }.getOrNull()?.let { _events.tryEmit(it) }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                this@TripSocketClient.webSocket = null
                scheduleReconnect()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                this@TripSocketClient.webSocket = null
            }
        })
    }

    private fun scheduleReconnect() {
        if (currentBaseUrl.isBlank() || sessionManager.cachedToken.isNullOrBlank()) return
        val backoffMs = (1000L shl retryCount.coerceAtMost(4)).coerceAtMost(30_000L)
        retryCount++
        scope.launch {
            delay(backoffMs)
            connect(currentBaseUrl)
        }
    }

    fun joinTrip(tripId: String) {
        joinedTrips.add(tripId)
        sendJson(JSONObject().put("type", "join_trip").put("tripId", tripId))
    }

    fun leaveTrip(tripId: String) {
        joinedTrips.remove(tripId)
    }

    fun sendTyping(tripId: String, isTyping: Boolean) {
        sendJson(
            JSONObject()
                .put("type", "chat_typing")
                .put("tripId", tripId)
                .put("isTyping", isTyping)
        )
    }

    private fun sendJson(obj: JSONObject) {
        webSocket?.send(obj.toString())
    }

    fun disconnect() {
        webSocket?.close(1000, "closed")
        webSocket = null
        joinedTrips.clear()
    }
}
