package com.example.core.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class RegisterRiderRequest(
    val fullName: String,
    val phone: String,
    val email: String,
    val password: String,
    val role: String = "rider"
)

@Serializable
data class RegisterDriverRequest(
    val fullName: String,
    val phone: String,
    val email: String,
    val password: String,
    val role: String = "driver",
    val licenseNumber: String,
    val vehicleInfo: Map<String, String>
)

@Serializable
data class VerifyOtpRequest(val userId: String, val otp: String)

@Serializable
data class ResendOtpRequest(val userId: String)

@Serializable
data class DeleteAccountRequest(val password: String)

@Serializable
data class TripEndpointPayload(
    val coordinates: CoordinatesPayload,
    val address: String? = null
)

@Serializable
data class CoordinatesPayload(val lat: Double, val lng: Double)

@Serializable
data class RequestTripPayload(
    val origin: TripEndpointPayload,
    val destination: TripEndpointPayload
)

@Serializable
data class CancelTripPayload(val reason: String, val reasonCode: String? = null)

@Serializable
data class RateTripPayload(
    val rating: Int,
    val review: String? = null,
    val comment: String? = null
)

@Serializable
data class StartTripPayload(val pin: String)

@Serializable
data class RechargePayload(val amount: Double, val method: String)

@Serializable
data class ChatSendPayload(
    val type: String = "text",
    val message: String? = null,
    val mediaUrl: String? = null,
    val duration: Int? = null
)

@Serializable
data class SavedLocationPayload(
    val label: String,
    val address: String,
    val lat: Double,
    val lng: Double
)

@Serializable
data class DriverStatusPayload(val isAvailable: Boolean, val online: Boolean = isAvailable)

@Serializable
data class LiveShareLocationPayload(val lat: Double, val lng: Double)

interface Za2zo2aApi {
    @GET("health")
    suspend fun health(): JsonElement

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): JsonObject

    @POST("api/auth/register")
    suspend fun registerRider(@Body body: RegisterRiderRequest): JsonObject

    @POST("api/auth/register")
    suspend fun registerDriver(@Body body: RegisterDriverRequest): JsonObject

    @POST("api/auth/verify-otp")
    suspend fun verifyOtp(@Body body: VerifyOtpRequest): JsonObject

    @POST("api/auth/resend-otp")
    suspend fun resendOtp(@Body body: ResendOtpRequest): JsonObject

    @POST("api/auth/delete-account")
    suspend fun deleteAccount(@Body body: DeleteAccountRequest): JsonObject

    @GET("api/users/me")
    suspend fun getMe(): JsonObject

    @PUT("api/users/me")
    suspend fun updateMe(@Body body: Map<String, String>): JsonObject

    @GET("api/users/me/saved-locations")
    suspend fun getSavedLocations(): JsonObject

    @POST("api/users/me/saved-locations")
    suspend fun addSavedLocation(@Body body: SavedLocationPayload): JsonObject

    @DELETE("api/users/me/saved-locations/{label}")
    suspend fun deleteSavedLocation(@Path("label") label: String): JsonObject

    @GET("api/notifications")
    suspend fun getNotifications(): JsonObject

    @PATCH("api/notifications/read-all")
    suspend fun markAllNotificationsRead(): JsonObject

    @PATCH("api/notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): JsonObject

    @GET("api/wallet")
    suspend fun getWallet(): JsonObject

    @GET("api/wallet/transactions")
    suspend fun getWalletTransactions(): JsonObject

    @POST("api/wallet/recharge")
    suspend fun rechargeWallet(@Body body: RechargePayload): JsonObject

    @GET("api/wallet/recharge/{id}/status")
    suspend fun getWalletRechargeStatus(@Path("id") transactionId: String): JsonObject

    @POST("api/trips/request")
    suspend fun requestTrip(@Body body: RequestTripPayload): JsonObject

    @GET("api/trips/active")
    suspend fun getActiveTrip(): JsonObject

    @GET("api/trips/available")
    suspend fun getAvailableTrips(): JsonObject

    @GET("api/trips/history")
    suspend fun getTripHistory(@Query("page") page: Int = 1, @Query("limit") limit: Int = 20): JsonObject

    @GET("api/trips/{id}")
    suspend fun getTrip(@Path("id") id: String): JsonObject

    @POST("api/trips/{id}/accept")
    suspend fun acceptTrip(@Path("id") id: String): JsonObject

    @POST("api/trips/{id}/arrived")
    suspend fun arrivedTrip(@Path("id") id: String): JsonObject

    @POST("api/trips/{id}/start")
    suspend fun startTrip(@Path("id") id: String, @Body body: StartTripPayload): JsonObject

    @POST("api/trips/{id}/end")
    suspend fun completeTrip(@Path("id") id: String): JsonObject

    @POST("api/trips/{id}/cancel")
    suspend fun cancelTrip(@Path("id") id: String, @Body body: CancelTripPayload): JsonObject

    @POST("api/trips/{id}/rate")
    suspend fun rateTrip(@Path("id") id: String, @Body body: RateTripPayload): JsonObject

    @GET("api/trips/{id}/chat")
    suspend fun getChat(@Path("id") tripId: String): JsonObject

    @POST("api/trips/{id}/chat")
    suspend fun sendChat(@Path("id") tripId: String, @Body body: ChatSendPayload): JsonObject

    @PATCH("api/trips/{id}/chat/read")
    suspend fun markChatRead(@Path("id") tripId: String): JsonObject

    @PATCH("api/driver/status")
    suspend fun setDriverStatus(@Body body: DriverStatusPayload): JsonObject

    @PATCH("api/driver/location")
    suspend fun updateDriverLocation(@Body body: CoordinatesPayload): JsonObject

    @GET("api/driver/profile")
    suspend fun getDriverProfile(): JsonObject

    @GET("api/driver/stats")
    suspend fun getDriverStats(): JsonObject

    @GET("api/driver/earnings")
    suspend fun getDriverEarnings(@Query("weekOffset") weekOffset: Int = 0): JsonObject

    @GET("api/driver/balance")
    suspend fun getDriverBalance(): JsonObject

    @PATCH("api/driver/balance/recharge")
    suspend fun rechargeDriverBalance(@Body body: RechargePayload): JsonObject

    @GET("api/driver/bonus")
    suspend fun getDriverBonus(): JsonObject

    @PUT("api/driver/vehicle")
    suspend fun updateDriverVehicle(@Body body: Map<String, String>): JsonObject

    @PUT("api/driver/wallet")
    suspend fun saveDriverWallet(@Body body: Map<String, String>): JsonObject

    @PUT("api/driver/bank")
    suspend fun saveDriverBank(@Body body: Map<String, String>): JsonObject

    @PATCH("api/driver/payout-method")
    suspend fun setPreferredPayout(@Body body: Map<String, String>): JsonObject

    @GET("api/driver/selfie-check/status")
    suspend fun getSelfieStatus(): JsonObject

    @POST("api/safety/live-share/start")
    suspend fun startLiveShare(): JsonObject

    @POST("api/safety/live-share/{token}/location")
    suspend fun updateLiveShareLocation(
        @Path("token") token: String,
        @Body body: LiveShareLocationPayload
    ): JsonObject

    @POST("api/safety/live-share/{token}/stop")
    suspend fun stopLiveShare(@Path("token") token: String): JsonObject
}

@Serializable
data class NominatimPlaceDto(
    @SerialName("place_id") val placeId: Long = 0L,
    @SerialName("display_name") val displayName: String = "",
    val name: String? = null,
    val lat: String = "0",
    val lon: String = "0",
    val type: String? = null
)

@Serializable
data class OsrmRouteResponse(
    val routes: List<OsrmRouteDto> = emptyList()
)

@Serializable
data class OsrmRouteDto(
    val distance: Double = 0.0,
    val duration: Double = 0.0,
    val geometry: OsrmGeometryDto? = null
)

@Serializable
data class OsrmGeometryDto(
    val coordinates: List<List<Double>> = emptyList()
)

interface NominatimApi {
    @GET("search")
    suspend fun search(
        @Query("q") query: String,
        @Query("format") format: String = "jsonv2",
        @Query("countrycodes") countryCodes: String = "ma",
        @Query("limit") limit: Int = 10,
        @Query("accept-language") acceptLanguage: String = "ar,en"
    ): List<NominatimPlaceDto>

    @GET("reverse")
    suspend fun reverse(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("format") format: String = "jsonv2",
        @Query("accept-language") acceptLanguage: String = "ar,en"
    ): NominatimPlaceDto
}

interface OsrmApi {
    @GET("route/v1/driving/{coords}")
    suspend fun route(
        @Path("coords", encoded = true) coords: String,
        @Query("overview") overview: String = "full",
        @Query("geometries") geometries: String = "geojson"
    ): OsrmRouteResponse
}
