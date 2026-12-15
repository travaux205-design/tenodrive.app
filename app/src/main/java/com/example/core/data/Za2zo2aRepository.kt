package com.example.core.data

import com.example.core.location.LocationHelper
import com.example.core.model.ChatMessage
import com.example.core.model.ChatMessageType
import com.example.core.model.DailyEarning
import com.example.core.model.DriverAvailableTrip
import com.example.core.model.DriverBalance
import com.example.core.model.DriverBonus
import com.example.core.model.DriverCommissionTx
import com.example.core.model.DriverEarnings
import com.example.core.model.DriverProfile
import com.example.core.model.DriverPublicInfo
import com.example.core.model.DriverSafetyCheckState
import com.example.core.model.DriverStats
import com.example.core.model.EmergencyContact
import com.example.core.model.GeoPoint
import com.example.core.model.MotorcycleClass
import com.example.core.model.NotificationItem
import com.example.core.model.PlaceResult
import com.example.core.model.RideCategory
import com.example.core.model.RidePaymentMethod
import com.example.core.model.RouteEstimate
import com.example.core.model.SavedPlace
import com.example.core.model.TripHistoryItem
import com.example.core.model.TripModel
import com.example.core.model.TripStatus
import com.example.core.model.UserModel
import com.example.core.model.UserRole
import com.example.core.model.VehicleInfo
import com.example.core.model.VerificationDocumentType
import com.example.core.model.VerificationItem
import com.example.core.model.VerificationStatus
import com.example.core.model.WalletModel
import com.example.core.model.WalletTransaction
import com.example.core.network.CancelTripPayload
import com.example.core.network.ChatSendPayload
import com.example.core.network.CoordinatesPayload
import com.example.core.network.DeleteAccountRequest
import com.example.core.network.DriverStatusPayload
import com.example.core.network.LiveShareLocationPayload
import com.example.core.network.LoginRequest
import com.example.core.network.NetworkModule
import com.example.core.network.RateTripPayload
import com.example.core.network.RechargePayload
import com.example.core.network.RegisterDriverRequest
import com.example.core.network.RegisterRiderRequest
import com.example.core.network.RequestTripPayload
import com.example.core.network.ResendOtpRequest
import com.example.core.network.SavedLocationPayload
import com.example.core.network.StartTripPayload
import com.example.core.network.TripEndpointPayload
import com.example.core.network.TripSocketClient
import com.example.core.network.VerifyOtpRequest
import com.example.core.network.Za2zo2aApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

class Za2zo2aRepository(
    val sessionManager: SessionManager,
    private val networkModule: NetworkModule,
    val socketClient: TripSocketClient
) {
    private var cachedApiUrl: String? = null
    private var cachedApi: Za2zo2aApi? = null

    private suspend fun api(): Za2zo2aApi {
        val url = sessionManager.baseUrlFlow.first()
        if (cachedApi == null || cachedApiUrl != url) {
            cachedApiUrl = url
            cachedApi = networkModule.createBackendApi(url)
        }
        return cachedApi!!
    }

    private val _walletFlow = MutableStateFlow(WalletModel(balance = 0.0, currency = "MAD", transactions = emptyList()))
    val walletFlow: StateFlow<WalletModel> = _walletFlow.asStateFlow()

    private val _notificationsFlow = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notificationsFlow: StateFlow<List<NotificationItem>> = _notificationsFlow.asStateFlow()

    private val _historyFlow = MutableStateFlow<List<TripHistoryItem>>(emptyList())
    val historyFlow: StateFlow<List<TripHistoryItem>> = _historyFlow.asStateFlow()

    private val _driverBalanceFlow = MutableStateFlow(DemoDataSeed.demoDriverBalance)
    val driverBalanceFlow: StateFlow<DriverBalance> = _driverBalanceFlow.asStateFlow()

    private val activeTripsCache = mutableMapOf<String, TripModel>()
    private val demoTripStartMs = mutableMapOf<String, Long>()
    private val demoDriverControlledTrips = mutableSetOf<String>()
    private val demoCommissionChargedTrips = mutableSetOf<String>()
    private val demoChatStore = mutableMapOf<String, MutableList<ChatMessage>>()
    private var demoDriverProfileState: DriverProfile = DemoDataSeed.demoDriverProfile
    private var demoDriverBalanceState: DriverBalance = DemoDataSeed.demoDriverBalance
    private var demoAvailableTripsState: List<DriverAvailableTrip> = DemoDataSeed.demoDriverAvailableTrips
    private var pendingUserEmail: String = ""

    val isDemoMode: Boolean
        get() = DemoDataSeed.isDemoToken(sessionManager.cachedToken)

    suspend fun enterDemoMode(role: UserRole): UserModel {
        val primaryUser = if (role == UserRole.DRIVER) DemoDataSeed.demoDriverUser else DemoDataSeed.demoRiderUser
        val primaryToken = if (role == UserRole.DRIVER) DemoDataSeed.DEMO_DRIVER_TOKEN else DemoDataSeed.DEMO_RIDER_TOKEN
        val secondaryUser = if (role == UserRole.DRIVER) DemoDataSeed.demoRiderUser else DemoDataSeed.demoDriverUser
        val secondaryToken = if (role == UserRole.DRIVER) DemoDataSeed.DEMO_RIDER_TOKEN else DemoDataSeed.DEMO_DRIVER_TOKEN

        sessionManager.saveSession(secondaryToken, secondaryUser)
        sessionManager.saveSession(primaryToken, primaryUser)
        seedDemoCollectionsIfNeeded()
        if (role == UserRole.DRIVER) {
            sessionManager.setDriverOnline(true)
        }
        return primaryUser
    }

    suspend fun ensureDemoSeededOnBootstrap() {
        if (isDemoMode) {
            seedDemoCollectionsIfNeeded()
        }
    }

    private suspend fun seedDemoCollectionsIfNeeded() {
        if (_walletFlow.value.transactions.isEmpty()) {
            _walletFlow.value = DemoDataSeed.demoWallet
        }
        if (_notificationsFlow.value.isEmpty()) {
            _notificationsFlow.value = DemoDataSeed.demoNotifications
        }
        if (_historyFlow.value.isEmpty()) {
            _historyFlow.value = DemoDataSeed.demoTripHistory
        }
        if (sessionManager.getSavedPlaces(DemoDataSeed.demoRiderUser.id).isEmpty()) {
            sessionManager.savePlaces(DemoDataSeed.demoRiderUser.id, DemoDataSeed.demoSavedPlaces)
        }
        if (sessionManager.getEmergencyContacts(DemoDataSeed.demoRiderUser.id).isEmpty()) {
            sessionManager.saveEmergencyContacts(DemoDataSeed.demoRiderUser.id, DemoDataSeed.demoEmergencyContacts)
        }
        if (sessionManager.getEmergencyContacts(DemoDataSeed.demoDriverUser.id).isEmpty()) {
            sessionManager.saveEmergencyContacts(DemoDataSeed.demoDriverUser.id, DemoDataSeed.demoEmergencyContacts)
        }
        if (demoAvailableTripsState.isEmpty()) {
            demoAvailableTripsState = DemoDataSeed.demoDriverAvailableTrips
        }
        _driverBalanceFlow.value = demoDriverBalanceState
    }

    // ── Auth ─────────────────────────────────────────────────────────────

    suspend fun login(email: String, password: String): Result<UserModel> {
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (cleanEmail == DemoDataSeed.demoRiderUser.email) {
            return Result.success(enterDemoMode(UserRole.RIDER))
        }
        if (cleanEmail == DemoDataSeed.demoDriverUser.email) {
            return Result.success(enterDemoMode(UserRole.DRIVER))
        }
        return try {
            val res = api().login(LoginRequest(email, password))
            val token = res.str("token", "accessToken", "data.token", "data.accessToken")
            val userObj = res.obj("user", "data.user") ?: res
            val user = parseUser(userObj, fallbackEmail = email)
            if (!token.isNullOrBlank()) {
                sessionManager.saveSession(token, user)
                socketClient.connect(sessionManager.baseUrlFlow.first())
                Result.success(user)
            } else {
                Result.failure(Exception(res.str("message") ?: "Invalid login response"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Unable to connect to server"))
        }
    }

    suspend fun registerRider(name: String, phone: String, email: String, password: String): Result<String> {
        pendingUserEmail = email
        return try {
            val res = api().registerRider(RegisterRiderRequest(name, phone, email, password))
            val userId = res.str("userId", "_id", "id", "data.userId", "data._id", "data.id")
            if (!userId.isNullOrBlank()) {
                Result.success(userId)
            } else {
                Result.failure(Exception(res.str("message") ?: "Registration failed"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Unable to connect to server"))
        }
    }

    suspend fun registerDriver(
        name: String,
        phone: String,
        email: String,
        password: String,
        licenseNumber: String,
        vehicleInfo: VehicleInfo
    ): Result<String> {
        pendingUserEmail = email
        return try {
            val res = api().registerDriver(
                RegisterDriverRequest(
                    fullName = name,
                    phone = phone,
                    email = email,
                    password = password,
                    licenseNumber = licenseNumber,
                    vehicleInfo = mapOf(
                        "make" to vehicleInfo.make,
                        "model" to vehicleInfo.model,
                        "color" to vehicleInfo.color,
                        "plateNumber" to vehicleInfo.plate,
                        "year" to vehicleInfo.year,
                        "motorcycleClass" to vehicleInfo.motorcycleClass.id
                    )
                )
            )
            val userId = res.str("userId", "_id", "id", "data.userId", "data._id", "data.id")
            if (!userId.isNullOrBlank()) {
                Result.success(userId)
            } else {
                Result.failure(Exception(res.str("message") ?: "Driver registration failed"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Unable to connect to server"))
        }
    }

    suspend fun verifyOtp(userId: String, otp: String): Result<UserModel> {
        return try {
            val res = api().verifyOtp(VerifyOtpRequest(userId, otp))
            val token = res.str("token", "accessToken", "data.token", "data.accessToken")
            val userObj = res.obj("user", "data.user") ?: res
            val user = parseUser(userObj, fallbackEmail = pendingUserEmail)
            if (!token.isNullOrBlank()) {
                sessionManager.saveSession(token, user)
                socketClient.connect(sessionManager.baseUrlFlow.first())
                Result.success(user)
            } else {
                Result.failure(Exception(res.str("message") ?: "Invalid verification code"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Verification failed"))
        }
    }

    suspend fun resendOtp(userId: String): Result<Unit> {
        return try {
            api().resendOtp(ResendOtpRequest(userId))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Could not resend verification code"))
        }
    }

    suspend fun refreshMe(): UserModel? {
        val local = sessionManager.cachedUser
        if (isDemoMode) return local
        return try {
            val res = api().getMe()
            val userObj = res.obj("user", "data.user", "data") ?: res
            val parsed = parseUser(userObj, fallbackEmail = local?.email ?: "")
            sessionManager.updateUser(parsed)
            parsed
        } catch (_: Exception) {
            local
        }
    }

    suspend fun updateProfile(name: String, phone: String, email: String, photoUrl: String? = null): UserModel? {
        val current = sessionManager.cachedUser ?: return null
        val updated = current.copy(
            name = name,
            phone = phone,
            email = email,
            photoUrl = photoUrl ?: current.photoUrl
        )
        sessionManager.updateUser(updated)
        if (!isDemoMode) {
            runCatching {
                api().updateMe(
                    buildMap {
                        put("fullName", name)
                        put("phone", phone)
                        put("email", email)
                        if (photoUrl != null) put("photoUrl", photoUrl)
                    }
                )
            }
        }
        return updated
    }

    suspend fun deleteAccount(password: String): Result<Unit> {
        return try {
            api().deleteAccount(DeleteAccountRequest(password))
            sessionManager.clearSession()
            socketClient.disconnect()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Failed to delete account"))
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
        socketClient.disconnect()
        _walletFlow.value = WalletModel(balance = 0.0, currency = "MAD", transactions = emptyList())
        _notificationsFlow.value = emptyList()
        _historyFlow.value = emptyList()
        activeTripsCache.clear()
        demoTripStartMs.clear()
        demoDriverControlledTrips.clear()
        demoCommissionChargedTrips.clear()
        demoChatStore.clear()
    }

    // ── Places, Geocoding, Routing (Real OSM Nominatim + OSRM) ──────────

    suspend fun searchPlaces(query: String): List<PlaceResult> {
        if (query.isBlank()) return emptyList()
        val localMatches = DemoDataSeed.demoMoroccanPlaces.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.displayAddress.contains(query, ignoreCase = true)
        }
        val remote = runCatching {
            networkModule.nominatimApi.search(query = query).map {
                val primaryName = it.name?.takeIf { n -> n.isNotBlank() }
                    ?: it.displayName.substringBefore(",").trim()
                PlaceResult(
                    id = it.placeId.toString(),
                    name = primaryName,
                    displayAddress = it.displayName,
                    lat = it.lat.toDoubleOrNull() ?: 0.0,
                    lng = it.lon.toDoubleOrNull() ?: 0.0,
                    category = it.type
                )
            }
        }.getOrDefault(emptyList())
        return if (isDemoMode) {
            (localMatches + remote).distinctBy { it.name }
        } else {
            remote.ifEmpty { localMatches }
        }
    }

    suspend fun reverseGeocode(point: GeoPoint): String {
        return runCatching {
            val res = networkModule.nominatimApi.reverse(lat = point.lat, lon = point.lng)
            res.displayName.takeIf { it.isNotBlank() }
        }.getOrNull() ?: String.format(Locale.US, "%.4f, %.4f", point.lat, point.lng)
    }

    suspend fun estimateRoute(origin: GeoPoint, destination: GeoPoint): RouteEstimate {
        val coords = "${origin.lng},${origin.lat};${destination.lng},${destination.lat}"
        val osrm = runCatching {
            val res = networkModule.osrmApi.route(coords)
            val route = res.routes.firstOrNull()
            if (route != null) {
                val pts = route.geometry?.coordinates?.mapNotNull { pair ->
                    if (pair.size >= 2) GeoPoint(lat = pair[1], lng = pair[0]) else null
                } ?: listOf(origin, destination)
                val km = (route.distance / 1000.0).coerceAtLeast(0.5)
                val mins = (route.duration / 60.0).roundToInt().coerceAtLeast(3)
                val fare = calculateFareEgp(km)
                RouteEstimate(points = pts, distanceKm = km, durationMinutes = mins, fareEgp = fare)
            } else null
        }.getOrNull()

        if (osrm != null) return osrm

        val meters = LocationHelper.distanceMeters(origin, destination)
        val km = ((meters / 1000.0) * 1.28).coerceAtLeast(0.5)
        val mins = (km * 2.4).roundToInt().coerceAtLeast(3)
        return RouteEstimate(
            points = listOf(origin, destination),
            distanceKm = km,
            durationMinutes = mins,
            fareEgp = calculateFareEgp(km)
        )
    }

    private fun calculateFareEgp(distanceKm: Double): Double {
        val base = 15.0
        val perKm = 5.2
        return ((base + distanceKm * perKm) * 100.0).roundToInt() / 100.0
    }

    // ── Saved Locations ──────────────────────────────────────────────────

    suspend fun getSavedLocations(): List<SavedPlace> {
        val userId = sessionManager.cachedUser?.id ?: return emptyList()
        if (isDemoMode) {
            val existing = sessionManager.getSavedPlaces(userId)
            if (existing.isEmpty()) {
                sessionManager.savePlaces(userId, DemoDataSeed.demoSavedPlaces)
                return DemoDataSeed.demoSavedPlaces
            }
            return existing
        }
        val remote = runCatching {
            val res = api().getSavedLocations()
            val arr = res.arr("savedLocations", "data.savedLocations", "data", "locations")
            arr?.mapNotNull { el ->
                val obj = el.jsonObject
                SavedPlace(
                    label = obj.str("label") ?: return@mapNotNull null,
                    address = obj.str("address") ?: "",
                    lat = obj.dbl("lat") ?: return@mapNotNull null,
                    lng = obj.dbl("lng") ?: return@mapNotNull null
                )
            }
        }.getOrNull()

        if (remote != null) {
            sessionManager.savePlaces(userId, remote)
            return remote
        }
        return sessionManager.getSavedPlaces(userId)
    }

    suspend fun upsertSavedLocation(place: SavedPlace): List<SavedPlace> {
        val userId = sessionManager.cachedUser?.id ?: return emptyList()
        val current = sessionManager.getSavedPlaces(userId).toMutableList()
        current.removeAll { it.label.equals(place.label, ignoreCase = true) }
        current.add(place)
        sessionManager.savePlaces(userId, current)
        runCatching {
            api().addSavedLocation(SavedLocationPayload(place.label, place.address, place.lat, place.lng))
        }
        return current
    }

    suspend fun deleteSavedLocation(label: String): List<SavedPlace> {
        val userId = sessionManager.cachedUser?.id ?: return emptyList()
        val current = sessionManager.getSavedPlaces(userId).toMutableList()
        current.removeAll { it.label.equals(label, ignoreCase = true) }
        sessionManager.savePlaces(userId, current)
        runCatching { api().deleteSavedLocation(label) }
        return current
    }

    // ── Trips (Rider & Shared) ───────────────────────────────────────────

    suspend fun requestTrip(
        origin: GeoPoint,
        destination: GeoPoint,
        estimate: RouteEstimate?,
        rideCategory: RideCategory = RideCategory.TENO_GO,
        paymentMethod: RidePaymentMethod = RidePaymentMethod.CASH,
        discountPercent: Int = 0,
        finalFare: Double? = null
    ): TripModel {
        if (isDemoMode) {
            val id = "demo_trip_${System.currentTimeMillis()}"
            val computedFare = finalFare ?: ((estimate?.fareEgp ?: 34.0) * rideCategory.multiplier * (1.0 - discountPercent / 100.0))
            val roundedFare = (computedFare * 100.0).roundToInt() / 100.0
            val trip = TripModel(
                id = id,
                status = TripStatus.REQUESTED,
                rawStatus = "requested",
                origin = origin,
                destination = destination,
                driverId = DemoDataSeed.demoDriverUser.id,
                riderId = sessionManager.cachedUser?.id ?: DemoDataSeed.demoRiderUser.id,
                riderName = sessionManager.cachedUser?.name ?: DemoDataSeed.demoRiderUser.name,
                riderPhone = sessionManager.cachedUser?.phone ?: DemoDataSeed.demoRiderUser.phone,
                driverInfo = DemoDataSeed.demoDriverPublicInfo,
                pin = DemoDataSeed.DEMO_TRIP_PIN,
                fare = roundedFare,
                distanceKm = estimate?.distanceKm ?: 5.6,
                routePoints = estimate?.points?.takeIf { it.isNotEmpty() } ?: listOf(origin, destination),
                rideCategory = rideCategory,
                paymentMethod = paymentMethod,
                discountPercent = discountPercent
            )
            demoTripStartMs[id] = System.currentTimeMillis()
            activeTripsCache[id] = trip
            demoChatStore[id] = DemoDataSeed.initialDemoChat(id).toMutableList()
            pushNotification(
                title = "تم إرسال طلب الرحلة",
                body = "جارٍ البحث عن أقرب سائق TenoDrive في الدار البيضاء…",
                type = "trip"
            )
            return trip
        }
        val res = api().requestTrip(
            RequestTripPayload(
                origin = TripEndpointPayload(CoordinatesPayload(origin.lat, origin.lng), origin.address),
                destination = TripEndpointPayload(CoordinatesPayload(destination.lat, destination.lng), destination.address)
            )
        )
        val trip = parseTrip(res)
        if (trip.id.isBlank()) {
            throw Exception(res.str("message") ?: "Unable to create trip")
        }
        val enriched = trip.copy(
            routePoints = if (trip.routePoints.isEmpty() && estimate != null) estimate.points else trip.routePoints,
            rideCategory = rideCategory,
            paymentMethod = paymentMethod,
            discountPercent = discountPercent
        )
        activeTripsCache[enriched.id] = enriched
        return enriched
    }

    suspend fun getTrip(id: String): TripModel? {
        if (isDemoMode || id.startsWith("demo_")) {
            val cached = activeTripsCache[id] ?: return null
            if (demoDriverControlledTrips.contains(id) ||
                cached.status == TripStatus.CANCELLED ||
                cached.status == TripStatus.COMPLETED
            ) {
                return cached
            }
            val start = demoTripStartMs[id] ?: System.currentTimeMillis()
            val elapsedSec = (System.currentTimeMillis() - start) / 1000L
            val updated = when {
                elapsedSec < 4L -> cached.copy(status = TripStatus.REQUESTED, rawStatus = "requested")
                elapsedSec < 10L -> cached.copy(status = TripStatus.ACCEPTED, rawStatus = "accepted")
                elapsedSec < 15L -> cached.copy(status = TripStatus.ACCEPTED, rawStatus = "arrived")
                elapsedSec < 24L -> cached.copy(status = TripStatus.IN_PROGRESS, rawStatus = "in_progress")
                else -> {
                    val done = cached.copy(status = TripStatus.COMPLETED, rawStatus = "completed")
                    recordDemoTripHistory(done, "completed")
                    chargeDriverCommissionIfNeeded(done)
                    done
                }
            }
            activeTripsCache[id] = updated
            return updated
        }
        val remote = runCatching { parseTrip(api().getTrip(id)) }.getOrNull()
        if (remote != null && remote.id.isNotBlank()) {
            val prev = activeTripsCache[id]
            val merged = if (remote.routePoints.isEmpty() && prev != null) {
                remote.copy(routePoints = prev.routePoints)
            } else remote
            activeTripsCache[id] = merged
            return merged
        }
        return activeTripsCache[id]
    }

    suspend fun cancelTrip(id: String, reason: String, reasonCode: String? = null): Double? {
        if (isDemoMode || id.startsWith("demo_")) {
            activeTripsCache[id]?.let { existing ->
                val cancelled = existing.copy(
                    status = TripStatus.CANCELLED,
                    rawStatus = "cancelled",
                    cancelReason = reason
                )
                activeTripsCache[id] = cancelled
                recordDemoTripHistory(cancelled, "cancelled")
            }
            return 0.0
        }
        val res = api().cancelTrip(id, CancelTripPayload(reason, reasonCode))
        val comp = res.dbl("compensation", "data.compensation")
        activeTripsCache[id]?.let { existing ->
            activeTripsCache[id] = existing.copy(
                status = TripStatus.CANCELLED,
                rawStatus = "cancelled",
                cancelReason = reason
            )
        }
        return comp
    }

    suspend fun rateTrip(id: String, rating: Int, comment: String?) {
        if (isDemoMode || id.startsWith("demo_")) {
            activeTripsCache[id]?.let { existing ->
                activeTripsCache[id] = existing.copy(driverRating = rating.toDouble())
            }
            return
        }
        api().rateTrip(id, RateTripPayload(rating, comment, comment))
    }

    private fun recordDemoTripHistory(trip: TripModel, status: String) {
        if (_historyFlow.value.any { it.id == trip.id }) return
        val now = Date()
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
        val timeStr = SimpleDateFormat("HH:mm", Locale.US).format(now)
        val entry = TripHistoryItem(
            id = trip.id,
            date = dateStr,
            time = timeStr,
            pickup = trip.origin?.address ?: "الدار البيضاء",
            dropoff = trip.destination?.address ?: "الدار البيضاء",
            price = trip.fare ?: 0.0,
            status = status,
            distanceKm = trip.distanceKm,
            driverName = trip.driverInfo?.name ?: DemoDataSeed.demoDriverUser.name,
            driverRating = trip.driverInfo?.rating ?: DemoDataSeed.demoDriverUser.rating,
            riderName = trip.riderName ?: DemoDataSeed.demoRiderUser.name
        )
        _historyFlow.value = listOf(entry) + _historyFlow.value
    }

    private fun settleDemoWalletIfNeeded(trip: TripModel) {
        if (trip.paymentMethod != RidePaymentMethod.WALLET) return
        val fare = trip.fare ?: return
        val current = _walletFlow.value
        if (current.transactions.any { it.tripId == trip.id }) return
        val tx = WalletTransaction(
            id = "tx_trip_${trip.id}",
            amount = fare,
            type = "debit",
            description = "TenoDrive: ${trip.destination?.address?.substringBefore(",") ?: "Trip"}",
            tripId = trip.id,
            createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        )
        _walletFlow.value = current.copy(
            balance = ((current.balance - fare) * 100.0).roundToInt() / 100.0,
            transactions = listOf(tx) + current.transactions
        )
    }

    suspend fun getTripHistory(): List<TripHistoryItem> {
        if (isDemoMode) {
            if (_historyFlow.value.isEmpty()) {
                _historyFlow.value = DemoDataSeed.demoTripHistory
            }
            return _historyFlow.value
        }
        val remote = runCatching {
            val res = api().getTripHistory()
            val arr = res.arr("trips", "data.trips", "data", "results", "items") ?: return@runCatching null
            arr.map { el ->
                val o = el.jsonObject
                val originObj = o.obj("origin", "pickup")
                val destObj = o.obj("destination", "dropoff")
                val created = o.str("createdAt") ?: ""
                TripHistoryItem(
                    id = o.str("_id", "id") ?: UUID.randomUUID().toString(),
                    date = created.take(10),
                    time = created.drop(11).take(5),
                    pickup = originObj?.str("address") ?: o.str("pickupAddress") ?: "",
                    dropoff = destObj?.str("address") ?: o.str("dropoffAddress") ?: "",
                    price = o.dbl("fare", "price", "totalFare") ?: o.obj("fare")?.dbl("total") ?: 0.0,
                    status = o.str("status") ?: "completed",
                    distanceKm = o.dbl("distanceKm"),
                    driverName = o.obj("driver")?.str("fullName", "name"),
                    driverRating = o.dbl("driverRating"),
                    riderName = o.obj("rider")?.str("fullName", "name"),
                    riderRating = o.dbl("riderRating")
                )
            }
        }.getOrNull()

        if (remote != null) {
            _historyFlow.value = remote
        }
        return _historyFlow.value
    }

    fun pushNotification(title: String, body: String, type: String = "trip") {
        val item = NotificationItem(
            id = "notif_${System.currentTimeMillis()}",
            title = title,
            body = body,
            type = type,
            isRead = false,
            timeAgo = "Just now"
        )
        _notificationsFlow.value = listOf(item) + _notificationsFlow.value
    }

    // ── Wallet & Notifications ───────────────────────────────────────────

    suspend fun loadWallet(): WalletModel {
        if (isDemoMode) {
            if (_walletFlow.value.transactions.isEmpty()) {
                _walletFlow.value = DemoDataSeed.demoWallet
            }
            return _walletFlow.value
        }
        val remote = runCatching {
            val wRes = api().getWallet()
            val txRes = api().getWalletTransactions()
            val wObj = wRes.obj("data.wallet", "wallet", "data") ?: wRes
            val txArr = txRes.arr("transactions", "data.transactions", "data") ?: emptyList()
            WalletModel(
                balance = wObj.dbl("balance") ?: 0.0,
                currency = wObj.str("currency") ?: "MAD",
                transactions = txArr.map { el ->
                    val o = el.jsonObject
                    WalletTransaction(
                        id = o.str("_id", "id") ?: "",
                        amount = o.dbl("amount") ?: 0.0,
                        type = o.str("type") ?: "credit",
                        description = o.str("description") ?: "",
                        tripId = o.str("tripId"),
                        createdAt = o.str("createdAt")?.take(16)?.replace("T", " ") ?: ""
                    )
                }
            )
        }.getOrNull()

        if (remote != null) {
            _walletFlow.value = remote
        }
        return _walletFlow.value
    }

    suspend fun rechargeWallet(amount: Double, method: String): Pair<String?, WalletModel> {
        if (isDemoMode) {
            val current = loadWallet()
            val nowLabel = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            val tx = WalletTransaction(
                id = "tx_demo_${System.currentTimeMillis()}",
                amount = amount,
                type = "topup",
                description = if (method == "wallet") "شحن عبر المحفظة الإلكترونية" else "شحن بالبطاقة البنكية",
                createdAt = nowLabel
            )
            val updated = current.copy(
                balance = current.balance + amount,
                transactions = listOf(tx) + current.transactions
            )
            _walletFlow.value = updated
            return null to updated
        }
        val res = api().rechargeWallet(RechargePayload(amount, method))
        val data = res.obj("data") ?: res
        val status = data.str("status") ?: "pending"
        val payUrl = data.str("paymentUrl")
        return if (status == "completed") {
            val updated = loadWallet()
            null to updated
        } else {
            payUrl to _walletFlow.value
        }
    }

    suspend fun loadNotifications(): List<NotificationItem> {
        if (isDemoMode) {
            if (_notificationsFlow.value.isEmpty()) {
                _notificationsFlow.value = DemoDataSeed.demoNotifications
            }
            return _notificationsFlow.value
        }
        val remote = runCatching {
            val res = api().getNotifications()
            val arr = res.arr("notifications", "data.notifications", "data") ?: return@runCatching null
            arr.map { el ->
                val o = el.jsonObject
                NotificationItem(
                    id = o.str("_id", "id") ?: UUID.randomUUID().toString(),
                    title = o.str("title") ?: "",
                    body = o.str("body") ?: "",
                    type = o.str("type") ?: "info",
                    isRead = o.bool("isRead") ?: false,
                    timeAgo = o.str("createdAt")?.take(10) ?: ""
                )
            }
        }.getOrNull()
        if (remote != null) {
            _notificationsFlow.value = remote
        }
        return _notificationsFlow.value
    }

    suspend fun markNotificationRead(id: String) {
        _notificationsFlow.value = _notificationsFlow.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
        if (!isDemoMode) {
            runCatching { api().markNotificationRead(id) }
        }
    }

    suspend fun markAllNotificationsRead() {
        _notificationsFlow.value = _notificationsFlow.value.map { it.copy(isRead = true) }
        if (!isDemoMode) {
            runCatching { api().markAllNotificationsRead() }
        }
    }

    // ── Chat ─────────────────────────────────────────────────────────────

    suspend fun getChatMessages(tripId: String): List<ChatMessage> {
        if (isDemoMode || tripId.startsWith("demo_")) {
            return demoChatStore.getOrPut(tripId) {
                DemoDataSeed.initialDemoChat(tripId).toMutableList()
            }.toList()
        }
        return runCatching {
            val res = api().getChat(tripId)
            val arr = res.arr("messages", "data.messages", "data") ?: return@runCatching emptyList()
            arr.map { el ->
                val o = el.jsonObject
                val senderObj = o.obj("sender")
                val senderId = senderObj?.str("_id", "id") ?: o.str("sender") ?: ""
                ChatMessage(
                    id = o.str("_id", "id") ?: UUID.randomUUID().toString(),
                    type = when (o.str("type")) {
                        "voice" -> ChatMessageType.VOICE
                        "image" -> ChatMessageType.IMAGE
                        else -> ChatMessageType.TEXT
                    },
                    text = o.str("message"),
                    mediaUrl = o.str("mediaUrl"),
                    durationSeconds = o.int("duration"),
                    senderId = senderId,
                    timestampLabel = o.str("createdAt")?.drop(11)?.take(5) ?: "",
                    isRead = o.bool("isRead") ?: true
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun sendChatText(tripId: String, text: String): ChatMessage {
        val myId = sessionManager.cachedUser?.id ?: ""
        val timeLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        if (isDemoMode || tripId.startsWith("demo_")) {
            val msg = ChatMessage(
                id = "msg_${System.currentTimeMillis()}",
                type = ChatMessageType.TEXT,
                text = text,
                senderId = myId,
                timestampLabel = timeLabel,
                isRead = true
            )
            demoChatStore.getOrPut(tripId) { DemoDataSeed.initialDemoChat(tripId).toMutableList() }.add(msg)
            return msg
        }
        val res = runCatching { api().sendChat(tripId, ChatSendPayload(type = "text", message = text)) }.getOrNull()
        val msgObj = res?.obj("message", "data.message", "data")
        return ChatMessage(
            id = msgObj?.str("_id", "id") ?: "msg_${System.currentTimeMillis()}",
            type = ChatMessageType.TEXT,
            text = text,
            senderId = myId,
            timestampLabel = timeLabel,
            isRead = true
        )
    }

    suspend fun sendChatImage(tripId: String, localUri: String): ChatMessage {
        val myId = sessionManager.cachedUser?.id ?: ""
        val timeLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        if (!isDemoMode) {
            runCatching { api().sendChat(tripId, ChatSendPayload(type = "image", mediaUrl = localUri)) }
        }
        val msg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            type = ChatMessageType.IMAGE,
            localPath = localUri,
            senderId = myId,
            timestampLabel = timeLabel,
            isRead = true
        )
        if (isDemoMode || tripId.startsWith("demo_")) {
            demoChatStore.getOrPut(tripId) { DemoDataSeed.initialDemoChat(tripId).toMutableList() }.add(msg)
        }
        return msg
    }

    suspend fun sendChatVoice(tripId: String, filePath: String, durationSec: Int): ChatMessage {
        val myId = sessionManager.cachedUser?.id ?: ""
        val timeLabel = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        if (!isDemoMode) {
            runCatching { api().sendChat(tripId, ChatSendPayload(type = "voice", mediaUrl = filePath, duration = durationSec)) }
        }
        val msg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            type = ChatMessageType.VOICE,
            localPath = filePath,
            durationSeconds = durationSec,
            senderId = myId,
            timestampLabel = timeLabel,
            isRead = true
        )
        if (isDemoMode || tripId.startsWith("demo_")) {
            demoChatStore.getOrPut(tripId) { DemoDataSeed.initialDemoChat(tripId).toMutableList() }.add(msg)
        }
        return msg
    }

    // ── Safety ───────────────────────────────────────────────────────────

    suspend fun getEmergencyContacts(): List<EmergencyContact> {
        val userId = sessionManager.cachedUser?.id ?: return emptyList()
        val stored = sessionManager.getEmergencyContacts(userId)
        if (isDemoMode && stored.isEmpty()) {
            sessionManager.saveEmergencyContacts(userId, DemoDataSeed.demoEmergencyContacts)
            return DemoDataSeed.demoEmergencyContacts
        }
        return stored
    }

    suspend fun saveEmergencyContacts(contacts: List<EmergencyContact>) {
        val userId = sessionManager.cachedUser?.id ?: return
        sessionManager.saveEmergencyContacts(userId, contacts)
    }

    suspend fun startLiveShare(): Pair<String, String> {
        if (isDemoMode) {
            return "demo_live_ma" to "https://za2zo2a.ma/live/casablanca-demo"
        }
        val res = api().startLiveShare()
        val data = res.obj("data") ?: res
        val token = data.str("token") ?: ""
        val url = data.str("shareUrl") ?: ""
        if (token.isBlank() || url.isBlank()) {
            throw Exception(res.str("message") ?: "Live share unavailable")
        }
        return token to url
    }

    suspend fun pushLiveShareLocation(token: String, lat: Double, lng: Double) {
        if (isDemoMode) return
        runCatching { api().updateLiveShareLocation(token, LiveShareLocationPayload(lat, lng)) }
    }

    suspend fun stopLiveShare(token: String) {
        if (isDemoMode) return
        runCatching { api().stopLiveShare(token) }
    }

    // ── Driver ───────────────────────────────────────────────────────────

    suspend fun setDriverOnline(online: Boolean): Result<Boolean> {
        if (isDemoMode) {
            if (online && demoDriverBalanceState.platformBalance <= demoDriverBalanceState.blockThreshold) {
                return Result.failure(Exception("Insufficient driver credit. Please recharge your account."))
            }
            sessionManager.setDriverOnline(online)
            return Result.success(online)
        }
        return try {
            api().setDriverStatus(DriverStatusPayload(isAvailable = online))
            sessionManager.setDriverOnline(online)
            Result.success(online)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Failed to update driver status"))
        }
    }

    suspend fun getDriverAvailableTrips(driverLocation: GeoPoint): List<DriverAvailableTrip> {
        if (isDemoMode) {
            return demoAvailableTripsState.map {
                it.copy(pickupDistanceKm = LocationHelper.distanceMeters(driverLocation, it.origin) / 1000.0)
            }
        }
        return runCatching {
            val res = api().getAvailableTrips()
            val arr = res.arr("trips", "data.trips", "data") ?: return@runCatching emptyList()
            arr.mapNotNull { el ->
                val o = el.jsonObject
                val origin = parseGeo(o.obj("origin", "pickup")) ?: return@mapNotNull null
                val dest = parseGeo(o.obj("destination", "dropoff")) ?: return@mapNotNull null
                DriverAvailableTrip(
                    id = o.str("_id", "id") ?: return@mapNotNull null,
                    riderName = o.obj("rider")?.str("fullName", "name") ?: o.str("riderName") ?: "",
                    pickupAddress = origin.address ?: "",
                    dropoffAddress = dest.address ?: "",
                    origin = origin,
                    destination = dest,
                    fareEgp = o.dbl("fare", "price") ?: o.obj("fare")?.dbl("total") ?: 0.0,
                    distanceKm = o.dbl("distanceKm") ?: 0.0,
                    pickupDistanceKm = LocationHelper.distanceMeters(driverLocation, origin) / 1000.0
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun acceptDriverTrip(available: DriverAvailableTrip): Result<TripModel> {
        if (isDemoMode) {
            val id = "demo_drv_trip_${available.id}_${System.currentTimeMillis()}"
            val trip = TripModel(
                id = id,
                status = TripStatus.ACCEPTED,
                rawStatus = "accepted",
                origin = available.origin,
                destination = available.destination,
                driverId = DemoDataSeed.demoDriverUser.id,
                riderId = DemoDataSeed.demoRiderUser.id,
                riderName = available.riderName,
                riderPhone = DemoDataSeed.demoRiderUser.phone,
                driverInfo = DemoDataSeed.demoDriverPublicInfo,
                pin = DemoDataSeed.DEMO_TRIP_PIN,
                fare = available.fareEgp,
                distanceKm = available.distanceKm,
                routePoints = listOf(available.origin, available.destination)
            )
            demoDriverControlledTrips.add(id)
            activeTripsCache[id] = trip
            demoChatStore[id] = mutableListOf(
                ChatMessage(
                    id = "demo_rider_msg_$id",
                    type = ChatMessageType.TEXT,
                    text = "مرحباً، أنا بانتظارك عند نقطة الانطلاق (رمز PIN: ${DemoDataSeed.DEMO_TRIP_PIN}).",
                    senderId = DemoDataSeed.demoRiderUser.id,
                    timestampLabel = "الآن",
                    isRead = true
                )
            )
            demoAvailableTripsState = demoAvailableTripsState.filterNot { it.id == available.id }
            return Result.success(trip)
        }
        return try {
            val trip = parseTrip(api().acceptTrip(available.id))
            if (trip.id.isNotBlank()) {
                activeTripsCache[trip.id] = trip
                Result.success(trip)
            } else {
                Result.failure(Exception("Unable to accept trip"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Unable to accept trip"))
        }
    }

    suspend fun markDriverArrived(tripId: String): TripModel? {
        if (isDemoMode || tripId.startsWith("demo_")) {
            val existing = activeTripsCache[tripId] ?: return null
            val updated = existing.copy(
                status = TripStatus.ACCEPTED,
                rawStatus = "arrived",
                arrivedAtEpochMs = System.currentTimeMillis()
            )
            activeTripsCache[tripId] = updated
            return updated
        }
        return runCatching {
            val trip = parseTrip(api().arrivedTrip(tripId))
            if (trip.id.isNotBlank()) {
                activeTripsCache[tripId] = trip
                trip
            } else activeTripsCache[tripId]
        }.getOrNull()
    }

    suspend fun startDriverTrip(tripId: String, pin: String): Result<TripModel> {
        if (isDemoMode || tripId.startsWith("demo_")) {
            val existing = activeTripsCache[tripId]
                ?: return Result.failure(Exception("Trip not found"))
            val expectedPin = existing.pin ?: DemoDataSeed.DEMO_TRIP_PIN
            if (pin.trim() != expectedPin) {
                return Result.failure(Exception("Invalid PIN (Demo PIN: $expectedPin)"))
            }
            val started = existing.copy(status = TripStatus.IN_PROGRESS, rawStatus = "in_progress")
            activeTripsCache[tripId] = started
            return Result.success(started)
        }
        return try {
            val trip = parseTrip(api().startTrip(tripId, StartTripPayload(pin)))
            if (trip.id.isNotBlank()) {
                activeTripsCache[tripId] = trip
                Result.success(trip)
            } else {
                Result.failure(Exception("Invalid PIN or unable to start trip"))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Invalid PIN or unable to start trip"))
        }
    }

    private fun chargeDriverCommissionIfNeeded(trip: TripModel) {
        if (demoCommissionChargedTrips.contains(trip.id)) return
        val fare = trip.fare ?: return
        demoCommissionChargedTrips.add(trip.id)
        val commission = ((fare * demoDriverBalanceState.commissionRate) * 100.0).roundToInt() / 100.0
        val netCash = ((fare - commission) * 100.0).roundToInt() / 100.0
        val newPlatformBalance = ((demoDriverBalanceState.platformBalance - commission) * 100.0).roundToInt() / 100.0
        val blocked = newPlatformBalance <= demoDriverBalanceState.blockThreshold
        val destShort = trip.destination?.address?.substringBefore(",") ?: "Casablanca"
        val tx = DriverCommissionTx(
            id = "drv_comm_${trip.id}",
            type = "commission",
            tripFare = fare,
            commissionAmount = commission,
            netDriverCash = netCash,
            description = "عمولة 12% — $destShort",
            createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        )
        demoDriverBalanceState = demoDriverBalanceState.copy(
            pendingBalance = ((demoDriverBalanceState.pendingBalance + netCash) * 100.0).roundToInt() / 100.0,
            totalLifetime = ((demoDriverBalanceState.totalLifetime + netCash) * 100.0).roundToInt() / 100.0,
            platformBalance = newPlatformBalance,
            isBlocked = blocked,
            transactions = listOf(tx) + demoDriverBalanceState.transactions
        )
        _driverBalanceFlow.value = demoDriverBalanceState
    }

    suspend fun completeDriverTrip(tripId: String): TripModel? {
        if (isDemoMode || tripId.startsWith("demo_")) {
            val existing = activeTripsCache[tripId] ?: return null
            val completed = existing.copy(status = TripStatus.COMPLETED, rawStatus = "completed")
            activeTripsCache[tripId] = completed
            recordDemoTripHistory(completed, "completed")
            chargeDriverCommissionIfNeeded(completed)
            return completed
        }
        return runCatching {
            val trip = parseTrip(api().completeTrip(tripId))
            if (trip.id.isNotBlank()) {
                activeTripsCache[tripId] = trip
                trip
            } else activeTripsCache[tripId]
        }.getOrNull()
    }

    suspend fun getDriverStats(): DriverStats {
        if (isDemoMode) return DemoDataSeed.demoDriverStats
        return runCatching {
            val res = api().getDriverStats()
            val d = res.obj("data") ?: res
            DriverStats(
                totalTrips = d.int("totalTrips") ?: 0,
                totalDistanceKm = d.dbl("totalDistanceKm") ?: 0.0,
                onlineHours = d.dbl("onlineHours") ?: 0.0,
                acceptanceRate = d.dbl("acceptanceRate") ?: 0.0,
                cancellationRate = d.dbl("cancellationRate") ?: 0.0,
                weeklyGoalMiles = d.dbl("weeklyGoalMiles", "weeklyGoalKm") ?: 0.0,
                weeklyGoalProgress = d.dbl("weeklyGoalProgress", "weeklyGoalProgressKm") ?: 0.0,
                tier = d.str("tier") ?: ""
            )
        }.getOrDefault(DriverStats())
    }

    suspend fun getDriverBonus(): DriverBonus {
        if (isDemoMode) return DemoDataSeed.demoDriverBonus
        return runCatching {
            val res = api().getDriverBonus()
            val d = res.obj("data") ?: res
            DriverBonus(
                target = d.int("target") ?: 0,
                completed = d.int("completed") ?: 0,
                reward = d.dbl("reward") ?: 0.0,
                currency = d.str("currency") ?: "MAD",
                tier = d.str("tier") ?: "",
                achieved = d.bool("achieved") ?: false
            )
        }.getOrDefault(DriverBonus())
    }

    suspend fun getDriverBalance(): DriverBalance {
        if (isDemoMode) {
            _driverBalanceFlow.value = demoDriverBalanceState
            return demoDriverBalanceState
        }
        return runCatching {
            val res = api().getDriverBalance()
            val d = res.obj("data") ?: res
            DriverBalance(
                pendingBalance = d.dbl("pendingBalance", "balance") ?: 0.0,
                totalLifetime = d.dbl("totalLifetime") ?: 0.0,
                currency = d.str("currency") ?: "MAD",
                platformBalance = d.dbl("platformBalance") ?: 0.0,
                commissionRate = d.dbl("commissionRate") ?: 0.12,
                isBlocked = d.bool("isBlocked") ?: false,
                blockThreshold = d.dbl("blockThreshold") ?: 0.0
            )
        }.getOrDefault(DriverBalance()).also { _driverBalanceFlow.value = it }
    }

    suspend fun rechargeDriverBalance(amount: Double, method: String): Pair<String?, DriverBalance> {
        if (isDemoMode) {
            val newBal = ((demoDriverBalanceState.platformBalance + amount) * 100.0).roundToInt() / 100.0
            val tx = DriverCommissionTx(
                id = "drv_topup_${System.currentTimeMillis()}",
                type = "topup",
                commissionAmount = amount,
                description = if (method == "wallet") "شحن رصيد السائق (محفظة)" else "شحن رصيد السائق بالبطاقة",
                createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
            )
            demoDriverBalanceState = demoDriverBalanceState.copy(
                platformBalance = newBal,
                isBlocked = newBal <= demoDriverBalanceState.blockThreshold,
                transactions = listOf(tx) + demoDriverBalanceState.transactions
            )
            _driverBalanceFlow.value = demoDriverBalanceState
            return null to demoDriverBalanceState
        }
        val res = api().rechargeDriverBalance(RechargePayload(amount, method))
        val d = res.obj("data") ?: res
        val url = d.str("paymentUrl")
        return if (d.str("status") == "completed") {
            null to getDriverBalance()
        } else {
            url to getDriverBalance()
        }
    }

    suspend fun getDriverEarnings(weekOffset: Int): DriverEarnings {
        if (isDemoMode) return DemoDataSeed.demoDriverEarnings(weekOffset)
        val remote = runCatching {
            val res = api().getDriverEarnings(weekOffset)
            val d = res.obj("data") ?: res
            val breakdownArr = d.arr("weeklyBreakdown", "breakdown", "days") ?: emptyList()
            val breakdown = breakdownArr.map { el ->
                val o = el.jsonObject
                DailyEarning(
                    day = o.str("day") ?: "",
                    date = o.str("date") ?: "",
                    amount = o.dbl("amount", "earnings") ?: 0.0,
                    trips = o.int("trips") ?: 0
                )
            }
            DriverEarnings(
                pendingBalance = d.dbl("pendingBalance") ?: 0.0,
                totalEarnings = d.dbl("totalEarnings") ?: breakdown.sumOf { it.amount },
                totalTrips = d.int("totalTrips") ?: breakdown.sumOf { it.trips },
                avgFare = d.dbl("avgFare") ?: 0.0,
                totalLifetime = d.dbl("totalLifetime") ?: 0.0,
                currency = d.str("currency") ?: "MAD",
                weekStart = d.str("weekStart") ?: "",
                weekEnd = d.str("weekEnd") ?: "",
                weeklyBreakdown = breakdown
            )
        }.getOrNull()

        if (remote != null) return remote

        val cal = Calendar.getInstance()
        cal.add(Calendar.WEEK_OF_YEAR, -weekOffset)
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EEE", Locale.US)
        val weekStart = sdf.format(cal.time)
        val breakdown = (0..6).map {
            val dStr = sdf.format(cal.time)
            val dName = dayFmt.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            DailyEarning(day = dName, date = dStr, amount = 0.0, trips = 0)
        }
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val weekEnd = sdf.format(cal.time)
        return DriverEarnings(
            pendingBalance = 0.0,
            totalEarnings = 0.0,
            totalTrips = 0,
            avgFare = 0.0,
            totalLifetime = 0.0,
            currency = "MAD",
            weekStart = weekStart,
            weekEnd = weekEnd,
            weeklyBreakdown = breakdown
        )
    }

    suspend fun getDriverProfile(): DriverProfile {
        if (isDemoMode) return demoDriverProfileState
        val current = sessionManager.cachedUser
        val remote = runCatching {
            val res = api().getDriverProfile()
            val d = res.obj("data.driver", "driver", "data") ?: res
            val v = d.obj("vehicleInfo", "vehicle")
            val docsObj = d.obj("documents", "verification")
            val items = VerificationDocumentType.entries.map { docType ->
                val docEntry = docsObj?.obj(docType.backendKey, docType.apiKey)
                val statusStr = docEntry?.str("status")?.uppercase()
                val status = when (statusStr) {
                    "APPROVED" -> VerificationStatus.APPROVED
                    "PENDING" -> VerificationStatus.PENDING
                    "REJECTED" -> VerificationStatus.REJECTED
                    else -> VerificationStatus.NOT_UPLOADED
                }
                VerificationItem(
                    type = docType,
                    status = status,
                    fileUrl = docEntry?.str("url", "fileUrl"),
                    rejectionReason = docEntry?.str("rejectionReason")
                )
            }
            val walletObj = d.obj("payout", "payoutDetails")
            DriverProfile(
                id = d.str("_id", "id") ?: current?.id ?: "",
                name = d.str("fullName", "name") ?: current?.name ?: "",
                email = d.str("email") ?: current?.email ?: "",
                phone = d.str("phone") ?: current?.phone ?: "",
                rating = d.dbl("rating") ?: current?.rating ?: 0.0,
                totalTrips = d.int("totalTrips") ?: current?.totalTrips ?: 0,
                tier = d.str("tier") ?: "",
                acceptanceRate = d.dbl("acceptanceRate") ?: 0.0,
                cancellationRate = d.dbl("cancellationRate") ?: 0.0,
                onlineHours = d.dbl("onlineHours") ?: 0.0,
                totalDistanceKm = d.dbl("totalDistanceKm") ?: 0.0,
                weeklyGoalKm = d.dbl("weeklyGoalKm") ?: 0.0,
                weeklyGoalProgressKm = d.dbl("weeklyGoalProgressKm") ?: 0.0,
                carMake = v?.str("make") ?: current?.vehicleInfo?.make ?: "",
                carModel = v?.str("model") ?: current?.vehicleInfo?.model ?: "",
                carColor = v?.str("color") ?: current?.vehicleInfo?.color ?: "",
                carYear = v?.str("year") ?: current?.vehicleInfo?.year ?: "",
                licensePlate = v?.str("plateNumber", "plate") ?: current?.vehicleInfo?.plate ?: "",
                motorcycleClass = MotorcycleClass.fromString(v?.str("motorcycleClass", "vehicleClass", "motoClass") ?: current?.vehicleInfo?.motorcycleClass?.id),
                profilePhotoUrl = d.str("photoUrl", "profilePhoto") ?: current?.photoUrl,
                verificationItems = items,
                walletNumber = walletObj?.str("walletNumber") ?: d.str("walletNumber") ?: "",
                bankHolderName = walletObj?.str("holderName") ?: "",
                bankName = walletObj?.str("bankName") ?: "",
                swiftCode = walletObj?.str("swiftCode") ?: "",
                iban = walletObj?.str("iban") ?: "",
                preferredPayout = d.str("preferredPayout")
            )
        }.getOrNull()

        if (remote != null) return remote

        return DriverProfile(
            id = current?.id ?: "",
            name = current?.name ?: "",
            email = current?.email ?: "",
            phone = current?.phone ?: "",
            rating = current?.rating ?: 0.0,
            totalTrips = current?.totalTrips ?: 0,
            tier = "",
            acceptanceRate = 0.0,
            cancellationRate = 0.0,
            onlineHours = 0.0,
            totalDistanceKm = 0.0,
            weeklyGoalKm = 0.0,
            weeklyGoalProgressKm = 0.0,
            carMake = current?.vehicleInfo?.make ?: "",
            carModel = current?.vehicleInfo?.model ?: "",
            carColor = current?.vehicleInfo?.color ?: "",
            carYear = current?.vehicleInfo?.year ?: "",
            licensePlate = current?.vehicleInfo?.plate ?: "",
            motorcycleClass = current?.vehicleInfo?.motorcycleClass ?: MotorcycleClass.SMALL,
            profilePhotoUrl = current?.photoUrl,
            verificationItems = VerificationDocumentType.entries.map {
                VerificationItem(type = it, status = VerificationStatus.NOT_UPLOADED)
            }
        )
    }

    suspend fun updateDriverVehicle(
        make: String,
        model: String,
        color: String,
        plate: String,
        year: String,
        motorcycleClass: MotorcycleClass = MotorcycleClass.SMALL
    ): DriverProfile {
        if (isDemoMode) {
            demoDriverProfileState = demoDriverProfileState.copy(
                carMake = make,
                carModel = model,
                carColor = color,
                licensePlate = plate,
                carYear = year,
                motorcycleClass = motorcycleClass
            )
            return demoDriverProfileState
        }
        runCatching {
            api().updateDriverVehicle(
                mapOf(
                    "make" to make,
                    "model" to model,
                    "color" to color,
                    "plateNumber" to plate,
                    "year" to year,
                    "motorcycleClass" to motorcycleClass.id
                )
            )
        }
        return getDriverProfile().copy(
            carMake = make,
            carModel = model,
            carColor = color,
            licensePlate = plate,
            carYear = year,
            motorcycleClass = motorcycleClass
        )
    }

    suspend fun uploadDriverDocument(type: VerificationDocumentType, uriString: String): DriverProfile {
        val current = getDriverProfile()
        val hasType = current.verificationItems.any { it.type == type }
        val updatedItems = if (hasType) {
            current.verificationItems.map {
                if (it.type == type) it.copy(status = VerificationStatus.PENDING, fileUrl = uriString) else it
            }
        } else {
            current.verificationItems + VerificationItem(
                type = type,
                status = VerificationStatus.PENDING,
                fileUrl = uriString
            )
        }
        val updated = if (type == VerificationDocumentType.PROFILE_PHOTO) {
            current.copy(profilePhotoUrl = uriString, verificationItems = updatedItems)
        } else {
            current.copy(verificationItems = updatedItems)
        }
        if (isDemoMode) {
            demoDriverProfileState = updated
        }
        return updated
    }

    suspend fun saveDriverWallet(walletNumber: String): DriverProfile {
        if (isDemoMode) {
            demoDriverProfileState = demoDriverProfileState.copy(walletNumber = walletNumber)
            return demoDriverProfileState
        }
        runCatching { api().saveDriverWallet(mapOf("walletNumber" to walletNumber)) }
        return getDriverProfile().copy(walletNumber = walletNumber)
    }

    suspend fun saveDriverBank(holder: String, bankName: String, swift: String, iban: String): DriverProfile {
        if (isDemoMode) {
            demoDriverProfileState = demoDriverProfileState.copy(
                bankHolderName = holder, bankName = bankName, swiftCode = swift, iban = iban
            )
            return demoDriverProfileState
        }
        runCatching {
            api().saveDriverBank(mapOf("holderName" to holder, "bankName" to bankName, "swiftCode" to swift, "iban" to iban))
        }
        return getDriverProfile().copy(
            bankHolderName = holder, bankName = bankName, swiftCode = swift, iban = iban
        )
    }

    suspend fun setPreferredPayout(method: String): DriverProfile {
        if (isDemoMode) {
            demoDriverProfileState = demoDriverProfileState.copy(preferredPayout = method)
            return demoDriverProfileState
        }
        runCatching { api().setPreferredPayout(mapOf("preferred" to method)) }
        return getDriverProfile().copy(preferredPayout = method)
    }

    suspend fun checkDriverSafetyStatus(): DriverSafetyCheckState {
        if (isDemoMode) return DemoDataSeed.demoSafetyCheckState
        return runCatching {
            val res = api().getSelfieStatus()
            val d = res.obj("data") ?: res
            DriverSafetyCheckState(
                required = d.bool("required") ?: false,
                remainingSeconds = d.int("remainingSeconds") ?: 900,
                reason = d.str("reason")
            )
        }.getOrDefault(DriverSafetyCheckState(required = false))
    }

    // ── JSON Helpers ─────────────────────────────────────────────────────

    private fun parseUser(obj: JsonObject, fallbackEmail: String): UserModel {
        val vehicleObj = obj.obj("vehicleInfo", "vehicle", "car")
        val vehicle = vehicleObj?.let {
            VehicleInfo(
                make = it.str("make", "brand") ?: "",
                model = it.str("model") ?: "",
                color = it.str("color", "colour") ?: "",
                plate = it.str("plate", "plateNumber", "licensePlate") ?: "",
                year = it.str("year") ?: "",
                motorcycleClass = MotorcycleClass.fromString(it.str("motorcycleClass", "vehicleClass", "motoClass"))
            )
        }
        return UserModel(
            id = obj.str("id", "_id", "userId", "uid") ?: "",
            name = obj.str("fullName", "name", "username") ?: fallbackEmail.substringBefore("@"),
            email = obj.str("email") ?: fallbackEmail,
            phone = obj.str("phone", "phoneNumber", "mobile") ?: "",
            role = UserRole.fromString(obj.str("role", "type", "userType")),
            licenseNumber = obj.str("licenseNumber", "license"),
            vehicleInfo = vehicle,
            rating = obj.dbl("rating", "averageRating") ?: 0.0,
            totalRatings = obj.int("totalRatings") ?: 0,
            totalTrips = obj.int("totalTrips", "trips") ?: 0,
            isAvailable = obj.bool("isAvailable", "online") ?: false,
            photoUrl = obj.str("photoUrl", "profilePhoto", "photo", "avatar")
        )
    }

    private fun parseTrip(raw: JsonObject): TripModel {
        val m = raw.obj("data.trip", "trip", "data", "result") ?: raw
        val rawStatus = m.str("status", "state") ?: "requested"
        val driverObj = m.obj("driver")
        val riderObj = m.obj("rider", "user")
        val fareObj = m.obj("fare")
        val fare = fareObj?.dbl("total", "amount") ?: m.dbl("fare", "price", "estimatedFare")
        return TripModel(
            id = m.str("_id", "id", "tripId") ?: "",
            status = TripStatus.fromString(rawStatus),
            rawStatus = rawStatus,
            origin = parseGeo(m.obj("origin", "pickup", "from")),
            destination = parseGeo(m.obj("destination", "dropoff", "to")),
            driverId = driverObj?.str("_id", "id") ?: m.str("driverId"),
            riderId = riderObj?.str("_id", "id") ?: m.str("riderId"),
            riderName = riderObj?.str("fullName", "name") ?: m.str("riderName"),
            riderPhone = riderObj?.str("phone") ?: m.str("riderPhone"),
            driverInfo = driverObj?.let {
                DriverPublicInfo(
                    id = it.str("_id", "id") ?: "",
                    name = it.str("fullName", "name") ?: "",
                    phone = it.str("phone") ?: "",
                    rating = it.dbl("rating") ?: 0.0,
                    vehicleDisplay = it.obj("vehicleInfo")?.let { v ->
                        listOfNotNull(v.str("color"), v.str("make"), v.str("model")).joinToString(" ")
                    } ?: "",
                    plateNumber = it.obj("vehicleInfo")?.str("plateNumber", "plate") ?: "",
                    photoUrl = it.str("photoUrl", "profilePhoto")
                )
            },
            pin = m.str("pin", "startPin", "otp"),
            fare = fare,
            basePrice = fareObj?.dbl("basePrice"),
            pickupSurcharge = fareObj?.dbl("pickupSurcharge"),
            distanceKm = m.dbl("distanceKm"),
            cancelReason = m.str("cancelReason", "reason"),
            riderRating = m.dbl("riderRating"),
            driverRating = m.dbl("driverRating")
        )
    }

    private fun parseGeo(obj: JsonObject?): GeoPoint? {
        obj ?: return null
        val coords = obj.obj("coordinates") ?: obj
        val lat = coords.dbl("lat", "latitude") ?: return null
        val lng = coords.dbl("lng", "lon", "longitude") ?: return null
        return GeoPoint(lat, lng, obj.str("address"))
    }

    private fun JsonObject.pick(path: String): JsonElement? {
        var cur: JsonElement = this
        for (part in path.split(".")) {
            val obj = cur as? JsonObject ?: return null
            cur = obj[part] ?: return null
        }
        return cur
    }

    private fun JsonObject.str(vararg paths: String): String? {
        for (p in paths) {
            val el = pick(p) as? JsonPrimitive ?: continue
            val s = el.contentOrNull?.takeIf { it.isNotBlank() && it != "null" }
            if (s != null) return s
        }
        return null
    }

    private fun JsonObject.dbl(vararg paths: String): Double? {
        for (p in paths) {
            val el = pick(p) as? JsonPrimitive ?: continue
            el.doubleOrNull?.let { return it }
        }
        return null
    }

    private fun JsonObject.int(vararg paths: String): Int? {
        for (p in paths) {
            val el = pick(p) as? JsonPrimitive ?: continue
            el.intOrNull?.let { return it }
        }
        return null
    }

    private fun JsonObject.bool(vararg paths: String): Boolean? {
        for (p in paths) {
            val el = pick(p) as? JsonPrimitive ?: continue
            el.booleanOrNull?.let { return it }
        }
        return null
    }

    private fun JsonObject.obj(vararg paths: String): JsonObject? {
        for (p in paths) {
            val el = pick(p) as? JsonObject
            if (el != null) return el
        }
        return null
    }

    private fun JsonObject.arr(vararg paths: String): JsonArray? {
        for (p in paths) {
            val el = pick(p) as? JsonArray
            if (el != null) return el
        }
        return null
    }
}
