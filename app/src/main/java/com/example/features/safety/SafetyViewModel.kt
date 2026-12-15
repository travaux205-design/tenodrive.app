package com.example.features.safety

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.data.Za2zo2aRepository
import com.example.core.location.LocationHelper
import com.example.core.model.EmergencyContact
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.util.UUID

data class SafetyUiState(
    val contacts: List<EmergencyContact> = emptyList(),
    val isLiveSharing: Boolean = false,
    val liveShareToken: String? = null,
    val liveShareUrl: String? = null,
    val sosMessageStatus: String? = null
)

class SafetyViewModel(private val repo: Za2zo2aRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SafetyUiState())
    val uiState: StateFlow<SafetyUiState> = _uiState.asStateFlow()

    private var liveShareJob: Job? = null

    init {
        refreshContacts()
    }

    fun refreshContacts() {
        viewModelScope.launch {
            val contacts = repo.getEmergencyContacts()
            _uiState.update { it.copy(contacts = contacts) }
        }
    }

    fun addOrUpdateContact(id: String?, name: String, phone: String, relation: String) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        if (cleanName.isBlank() || cleanPhone.isBlank()) return
        val cleanRel = relation.trim().ifBlank { "Trusted contact" }
        val updated = if (id == null) {
            _uiState.value.contacts + EmergencyContact(
                id = "ec_${UUID.randomUUID()}",
                name = cleanName,
                phone = cleanPhone,
                relation = cleanRel
            )
        } else {
            _uiState.value.contacts.map {
                if (it.id == id) it.copy(name = cleanName, phone = cleanPhone, relation = cleanRel) else it
            }
        }
        _uiState.update { it.copy(contacts = updated) }
        viewModelScope.launch { repo.saveEmergencyContacts(updated) }
    }

    fun removeContact(id: String) {
        val updated = _uiState.value.contacts.filterNot { it.id == id }
        _uiState.update { it.copy(contacts = updated) }
        viewModelScope.launch { repo.saveEmergencyContacts(updated) }
    }

    fun triggerSos(context: Context) {
        viewModelScope.launch {
            val loc = LocationHelper.getCurrentLocationOrDefault(context)
            val mapUrl = "https://maps.google.com/?q=${loc.lat},${loc.lng}"
            val user = repo.sessionManager.cachedUser?.name ?: "Za2zo2a User"
            val text = "SOS ALERT from $user via Za2zo2a! I may need urgent help. My live location: $mapUrl"
            val encoded = URLEncoder.encode(text, "UTF-8")
            val contacts = _uiState.value.contacts
            if (contacts.isEmpty()) {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(Intent.createChooser(share, "Send SOS Alert"))
                _uiState.update { it.copy(sosMessageStatus = "SOS alert prepared") }
            } else {
                val first = contacts.first()
                val digits = formatMoroccoWhatsApp(first.phone)
                val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$digits?text=$encoded"))
                runCatching { context.startActivity(waIntent) }.onFailure {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    context.startActivity(Intent.createChooser(share, "Send SOS Alert"))
                }
                _uiState.update { it.copy(sosMessageStatus = "SOS opened for ${first.name}") }
            }
            repo.pushNotification("SOS Activated", "Emergency alert prepared with live GPS coordinates.", "safety")
        }
    }

    fun toggleLiveSharing(context: Context, onShareUrlReady: (String) -> Unit) {
        val state = _uiState.value
        if (state.isLiveSharing) {
            liveShareJob?.cancel()
            val token = state.liveShareToken
            _uiState.update { it.copy(isLiveSharing = false, liveShareToken = null, liveShareUrl = null) }
            if (token != null) {
                viewModelScope.launch { repo.stopLiveShare(token) }
            }
        } else {
            viewModelScope.launch {
                runCatching { repo.startLiveShare() }
                    .onSuccess { (token, url) ->
                        _uiState.update { it.copy(isLiveSharing = true, liveShareToken = token, liveShareUrl = url) }
                        onShareUrlReady(url)
                        liveShareJob?.cancel()
                        liveShareJob = viewModelScope.launch {
                            while (isActive) {
                                val loc = LocationHelper.getCurrentLocationOrDefault(context)
                                repo.pushLiveShareLocation(token, loc.lat, loc.lng)
                                delay(8000)
                            }
                        }
                    }
                    .onFailure { err ->
                        _uiState.update { it.copy(sosMessageStatus = err.message ?: "Live share unavailable") }
                    }
            }
        }
    }

    fun clearSosStatus() {
        _uiState.update { it.copy(sosMessageStatus = null) }
    }

    private fun formatMoroccoWhatsApp(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return when {
            digits.startsWith("0") && digits.length == 10 -> "212${digits.drop(1)}"
            digits.startsWith("212") -> digits
            digits.length == 9 && (digits.startsWith("5") || digits.startsWith("6") || digits.startsWith("7")) -> "212$digits"
            else -> digits
        }
    }

    override fun onCleared() {
        super.onCleared()
        liveShareJob?.cancel()
    }

    class Factory(private val repo: Za2zo2aRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = SafetyViewModel(repo) as T
    }
}
