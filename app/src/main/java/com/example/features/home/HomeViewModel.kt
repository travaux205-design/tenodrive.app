package com.example.features.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.data.Za2zo2aRepository
import com.example.core.location.LocationHelper
import com.example.core.model.GeoPoint
import com.example.core.model.PlaceResult
import com.example.core.model.RideCategory
import com.example.core.model.RidePaymentMethod
import com.example.core.model.RouteEstimate
import com.example.core.model.SavedPlace
import com.example.core.model.UserModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class HomeUiState(
    val user: UserModel? = null,
    val currentLocation: GeoPoint = LocationHelper.defaultCasablanca,
    val pickup: GeoPoint? = null,
    val destination: GeoPoint? = null,
    val routeEstimate: RouteEstimate? = null,
    val selectedRideCategory: RideCategory = RideCategory.TENO_GO,
    val selectedPaymentMethod: RidePaymentMethod = RidePaymentMethod.CASH,
    val promoCode: String? = null,
    val promoDiscountPercent: Int = 0,
    val promoInvalid: Boolean = false,
    val walletBalance: Double = 0.0,
    val savedPlaces: List<SavedPlace> = emptyList(),
    val unreadCount: Int = 0,
    val searchQuery: String = "",
    val searchResults: List<PlaceResult> = emptyList(),
    val isSearching: Boolean = false,
    val isEstimatingRoute: Boolean = false,
    val isRequestingTrip: Boolean = false,
    val errorMessage: String? = null
) {
    fun fareFor(category: RideCategory): Double? {
        val base = routeEstimate?.fareEgp ?: return null
        val raw = base * category.multiplier * (1.0 - promoDiscountPercent / 100.0)
        return (raw * 100.0).roundToInt() / 100.0
    }
}

class HomeViewModel(private val repo: Za2zo2aRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            repo.sessionManager.currentUserFlow.collect { user ->
                _uiState.update { it.copy(user = user) }
            }
        }
        viewModelScope.launch {
            repo.notificationsFlow.collect { items ->
                _uiState.update { it.copy(unreadCount = items.count { n -> !n.isRead }) }
            }
        }
        viewModelScope.launch {
            repo.walletFlow.collect { wallet ->
                _uiState.update { it.copy(walletBalance = wallet.balance) }
            }
        }
        refreshSavedPlaces()
    }

    fun refreshLocation(context: Context) {
        viewModelScope.launch {
            val loc = LocationHelper.getCurrentLocationOrDefault(context)
            val addr = if (loc.address.isNullOrBlank()) {
                repo.reverseGeocode(loc)
            } else loc.address
            val resolved = loc.copy(address = addr)
            _uiState.update { state ->
                val updatedPickup = state.pickup ?: resolved
                state.copy(
                    currentLocation = resolved,
                    pickup = updatedPickup
                )
            }
            val s = _uiState.value
            if (s.pickup != null && s.destination != null) {
                recalculateRoute(s.pickup, s.destination)
            }
        }
    }

    fun refreshSavedPlaces() {
        viewModelScope.launch {
            val places = repo.getSavedLocations()
            _uiState.update { it.copy(savedPlaces = places) }
        }
    }

    fun selectRideCategory(category: RideCategory) {
        _uiState.update { it.copy(selectedRideCategory = category) }
    }

    fun selectPaymentMethod(method: RidePaymentMethod) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun applyPromoCode(rawCode: String): Boolean {
        val code = rawCode.trim().uppercase()
        val discount = when (code) {
            "TENO20", "TENODRIVE20" -> 20
            "WELCOME10", "TENO10" -> 10
            "VIP25" -> 25
            else -> 0
        }
        return if (discount > 0) {
            _uiState.update {
                it.copy(
                    promoCode = code,
                    promoDiscountPercent = discount,
                    promoInvalid = false
                )
            }
            true
        } else {
            _uiState.update { it.copy(promoInvalid = true) }
            false
        }
    }

    fun clearPromoCode() {
        _uiState.update {
            it.copy(promoCode = null, promoDiscountPercent = 0, promoInvalid = false)
        }
    }

    fun setPickup(point: GeoPoint) {
        _uiState.update { it.copy(pickup = point, errorMessage = null) }
        val dest = _uiState.value.destination
        if (dest != null) {
            recalculateRoute(point, dest)
        }
    }

    fun clearPickup() {
        val current = _uiState.value.currentLocation
        _uiState.update { it.copy(pickup = current) }
        val dest = _uiState.value.destination
        if (dest != null) {
            recalculateRoute(current, dest)
        }
    }

    fun setDestination(point: GeoPoint) {
        val pickup = _uiState.value.pickup ?: _uiState.value.currentLocation
        _uiState.update { it.copy(pickup = pickup, destination = point, errorMessage = null) }
        recalculateRoute(pickup, point)
    }

    fun clearDestination() {
        _uiState.update {
            it.copy(
                destination = null,
                routeEstimate = null,
                errorMessage = null
            )
        }
    }

    private fun recalculateRoute(origin: GeoPoint, dest: GeoPoint) {
        viewModelScope.launch {
            _uiState.update { it.copy(isEstimatingRoute = true) }
            val estimate = repo.estimateRoute(origin, dest)
            _uiState.update {
                it.copy(
                    routeEstimate = estimate,
                    isEstimatingRoute = false
                )
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        if (query.isBlank()) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        searchJob = viewModelScope.launch {
            delay(280)
            _uiState.update { it.copy(isSearching = true) }
            val results = repo.searchPlaces(query)
            _uiState.update { it.copy(searchResults = results, isSearching = false) }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _uiState.update { it.copy(searchQuery = "", searchResults = emptyList(), isSearching = false) }
    }

    suspend fun reverseGeocode(point: GeoPoint): String = repo.reverseGeocode(point)

    fun savePlace(label: String, address: String, lat: Double, lng: Double) {
        viewModelScope.launch {
            val updated = repo.upsertSavedLocation(SavedPlace(label, address, lat, lng))
            _uiState.update { it.copy(savedPlaces = updated) }
        }
    }

    fun renamePlace(oldLabel: String, newLabel: String) {
        val trimmed = newLabel.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val existing = _uiState.value.savedPlaces.firstOrNull { it.label.equals(oldLabel, true) }
                ?: return@launch
            repo.deleteSavedLocation(oldLabel)
            val updated = repo.upsertSavedLocation(existing.copy(label = trimmed))
            _uiState.update { it.copy(savedPlaces = updated) }
        }
    }

    fun deletePlace(label: String) {
        viewModelScope.launch {
            val updated = repo.deleteSavedLocation(label)
            _uiState.update { it.copy(savedPlaces = updated) }
        }
    }

    fun requestTrip(onTripCreated: (String) -> Unit) {
        val state = _uiState.value
        val origin = state.pickup ?: state.currentLocation
        val dest = state.destination ?: return
        if (state.isRequestingTrip) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRequestingTrip = true, errorMessage = null) }
            runCatching {
                repo.requestTrip(
                    origin = origin,
                    destination = dest,
                    estimate = state.routeEstimate,
                    rideCategory = state.selectedRideCategory,
                    paymentMethod = state.selectedPaymentMethod,
                    discountPercent = state.promoDiscountPercent,
                    finalFare = state.fareFor(state.selectedRideCategory)
                )
            }.onSuccess { trip ->
                _uiState.update { it.copy(isRequestingTrip = false) }
                onTripCreated(trip.id)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRequestingTrip = false,
                        errorMessage = err.message ?: "Failed to request trip"
                    )
                }
            }
        }
    }

    class Factory(private val repo: Za2zo2aRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = HomeViewModel(repo) as T
    }
}
