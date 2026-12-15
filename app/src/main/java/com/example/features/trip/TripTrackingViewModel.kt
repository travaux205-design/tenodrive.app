package com.example.features.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.data.Za2zo2aRepository
import com.example.core.model.GeoPoint
import com.example.core.model.TripModel
import com.example.core.model.TripStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class TripTrackingUiState(
    val trip: TripModel? = null,
    val driverPosition: GeoPoint? = null,
    val ratingStars: Int = 5,
    val ratingComment: String = "",
    val ratingSubmitted: Boolean = false,
    val isSubmittingRating: Boolean = false,
    val isCancelling: Boolean = false,
    val errorMessage: String? = null
)

class TripTrackingViewModel(
    private val tripId: String,
    private val repo: Za2zo2aRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripTrackingUiState())
    val uiState: StateFlow<TripTrackingUiState> = _uiState.asStateFlow()

    private var pollJob: Job? = null

    init {
        loadTrip()
        observeSocket()
        startPolling()
    }

    private fun observeSocket() {
        viewModelScope.launch {
            repo.socketClient.joinTrip(tripId)
            repo.socketClient.events.collect { json ->
                val type = json.optString("type")
                val evTripId = json.optString("tripId")
                if (evTripId != tripId) return@collect
                when (type) {
                    "trip_updated", "trip_status" -> {
                        repo.getTrip(tripId)?.let { t ->
                            _uiState.update { it.copy(trip = t) }
                        }
                    }
                    "driver_location" -> {
                        val lat = json.optDouble("lat", Double.NaN)
                        val lng = json.optDouble("lng", Double.NaN)
                        if (!lat.isNaN() && !lng.isNaN()) {
                            _uiState.update { it.copy(driverPosition = GeoPoint(lat, lng)) }
                        }
                    }
                }
            }
        }
    }

    private fun loadTrip() {
        viewModelScope.launch {
            val trip = repo.getTrip(tripId)
            _uiState.update { it.copy(trip = trip) }
        }
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive) {
                delay(4000)
                val current = _uiState.value.trip
                if (current != null && (current.status == TripStatus.COMPLETED || current.status == TripStatus.CANCELLED)) {
                    break
                }
                repo.getTrip(tripId)?.let { updated ->
                    _uiState.update { it.copy(trip = updated) }
                }
            }
        }
    }

    fun cancelTrip(reason: String = "Rider cancelled") {
        viewModelScope.launch {
            _uiState.update { it.copy(isCancelling = true, errorMessage = null) }
            runCatching {
                repo.cancelTrip(tripId, reason)
                repo.getTrip(tripId)
            }.onSuccess { updated ->
                _uiState.update { it.copy(trip = updated, isCancelling = false) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isCancelling = false,
                        errorMessage = err.message ?: "Unable to cancel trip"
                    )
                }
            }
        }
    }

    fun setRatingStars(stars: Int) {
        _uiState.update { it.copy(ratingStars = stars) }
    }

    fun setRatingComment(comment: String) {
        _uiState.update { it.copy(ratingComment = comment) }
    }

    fun submitRating() {
        val state = _uiState.value
        if (state.isSubmittingRating) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingRating = true, errorMessage = null) }
            runCatching {
                repo.rateTrip(tripId, state.ratingStars, state.ratingComment.takeIf { it.isNotBlank() })
            }.onSuccess {
                _uiState.update { it.copy(isSubmittingRating = false, ratingSubmitted = true) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmittingRating = false,
                        errorMessage = err.message ?: "Unable to submit rating"
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        pollJob?.cancel()
        repo.socketClient.leaveTrip(tripId)
    }

    class Factory(
        private val tripId: String,
        private val repo: Za2zo2aRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            TripTrackingViewModel(tripId, repo) as T
    }
}
