package com.example.features.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.data.Za2zo2aRepository
import com.example.core.model.ChatMessage
import com.example.core.model.TripStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val myUserId: String = "me",
    val isOtherTyping: Boolean = false,
    val isTripEnded: Boolean = false,
    val isLoading: Boolean = true
)

class ChatViewModel(
    private val tripId: String,
    private val repo: Za2zo2aRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ChatUiState(myUserId = repo.sessionManager.cachedUser?.id ?: "me")
    )
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        loadMessages()
        observeSocket()
    }

    private fun loadMessages() {
        viewModelScope.launch {
            val trip = repo.getTrip(tripId)
            val ended = trip?.status == TripStatus.COMPLETED || trip?.status == TripStatus.CANCELLED
            val msgs = repo.getChatMessages(tripId)
            _uiState.update {
                it.copy(
                    messages = msgs,
                    isTripEnded = ended,
                    isLoading = false
                )
            }
        }
    }

    private fun observeSocket() {
        viewModelScope.launch {
            repo.socketClient.joinTrip(tripId)
            repo.socketClient.events.collect { json ->
                val type = json.optString("type")
                val evTripId = json.optString("tripId")
                if (evTripId != tripId) return@collect
                when (type) {
                    "chat_message" -> {
                        val msgs = repo.getChatMessages(tripId)
                        _uiState.update { it.copy(messages = msgs, isOtherTyping = false) }
                    }
                    "chat_typing" -> {
                        _uiState.update { it.copy(isOtherTyping = json.optBoolean("isTyping", false)) }
                    }
                }
            }
        }
    }

    fun onInputChanged(value: String) {
        _uiState.update { it.copy(inputText = value) }
        repo.socketClient.sendTyping(tripId, value.isNotBlank())
    }

    fun sendText() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank()) return
        _uiState.update { it.copy(inputText = "") }
        viewModelScope.launch {
            val msg = repo.sendChatText(tripId, text)
            _uiState.update { it.copy(messages = it.messages + msg) }
        }
    }

    fun sendImage(uriString: String) {
        viewModelScope.launch {
            val msg = repo.sendChatImage(tripId, uriString)
            _uiState.update { it.copy(messages = it.messages + msg) }
        }
    }

    fun sendVoice(path: String, durationSec: Int) {
        viewModelScope.launch {
            val msg = repo.sendChatVoice(tripId, path, durationSec)
            _uiState.update { it.copy(messages = it.messages + msg) }
        }
    }

    class Factory(
        private val tripId: String,
        private val repo: Za2zo2aRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ChatViewModel(tripId, repo) as T
    }
}
