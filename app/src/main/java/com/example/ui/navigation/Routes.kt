package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable data object Splash : AppRoute
    @Serializable data object RoleSelection : AppRoute
    @Serializable data object Login : AppRoute
    @Serializable data object RiderSignup : AppRoute
    @Serializable data object DriverSignup : AppRoute
    @Serializable data class VerifyOtp(val userId: String, val email: String, val isDriver: Boolean) : AppRoute

    // Rider Shell & Screens
    @Serializable data object RiderHome : AppRoute
    @Serializable data object RiderTrips : AppRoute
    @Serializable data object RiderWallet : AppRoute
    @Serializable data object RiderProfile : AppRoute
    @Serializable data class SearchLocation(val type: String = "destination") : AppRoute
    @Serializable data class PickOnMap(val target: String = "destination") : AppRoute
    @Serializable data object SavedLocations : AppRoute
    @Serializable data class TripTracking(val tripId: String) : AppRoute
    @Serializable data class TripDetails(val tripId: String) : AppRoute
    @Serializable data class TripChat(val tripId: String, val otherName: String) : AppRoute
    @Serializable data object Notifications : AppRoute
    @Serializable data object Safety : AppRoute
    @Serializable data object Settings : AppRoute
    @Serializable data object EditProfile : AppRoute
    @Serializable data object HelpSupport : AppRoute
    @Serializable data class PaymobCheckout(val url: String) : AppRoute

    // Driver Screens
    @Serializable data object DriverHome : AppRoute
    @Serializable data class DriverTrip(val tripId: String) : AppRoute
    @Serializable data class DriverCancelReason(val tripId: String) : AppRoute
    @Serializable data object DriverEarnings : AppRoute
    @Serializable data object DriverTrips : AppRoute
    @Serializable data object DriverProfile : AppRoute
    @Serializable data object DriverPayment : AppRoute
}
