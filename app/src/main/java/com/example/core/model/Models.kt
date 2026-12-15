package com.example.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
    RIDER,
    DRIVER;

    companion object {
        fun fromString(value: String?): UserRole =
            if (value?.lowercase()?.contains("driver") == true) DRIVER else RIDER
    }
}

@Serializable
enum class MotorcycleClass(val id: String) {
    SMALL("small"),
    LARGE("large");

    companion object {
        fun fromString(value: String?): MotorcycleClass =
            if (value?.lowercase()?.contains("large") == true || value?.lowercase()?.contains("big") == true) LARGE else SMALL
    }
}

@Serializable
data class VehicleInfo(
    val make: String = "",
    val model: String = "",
    val color: String = "",
    val plate: String = "",
    val year: String = "",
    val motorcycleClass: MotorcycleClass = MotorcycleClass.SMALL
) {
    val displayName: String
        get() = listOf(color, make, model).filter { it.isNotBlank() }.joinToString(" ")
}

@Serializable
data class UserModel(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: UserRole,
    val licenseNumber: String? = null,
    val vehicleInfo: VehicleInfo? = null,
    val rating: Double = 0.0,
    val totalRatings: Int = 0,
    val totalTrips: Int = 0,
    val isAvailable: Boolean = false,
    val photoUrl: String? = null
) {
    val isDriver: Boolean get() = role == UserRole.DRIVER
}

@Serializable
data class GeoPoint(
    val lat: Double,
    val lng: Double,
    val address: String? = null
)

@Serializable
data class PlaceResult(
    val id: String,
    val name: String,
    val displayAddress: String,
    val lat: Double,
    val lng: Double,
    val category: String? = null
)

@Serializable
data class SavedPlace(
    val label: String,
    val address: String,
    val lat: Double,
    val lng: Double
)

@Serializable
enum class RideCategory(
    val id: String,
    val multiplier: Double,
    val seats: Int,
    val etaOffsetMin: Int
) {
    TENO_GO("teno_go", 0.90, 1, 2),
    TENO_COMFORT("teno_comfort", 1.15, 1, 3),
    TENO_XL("teno_xl", 1.40, 1, 4)
}

@Serializable
enum class RidePaymentMethod(val id: String) {
    CASH("cash"),
    WALLET("wallet"),
    CARD("card")
}

@Serializable
data class RouteEstimate(
    val points: List<GeoPoint> = emptyList(),
    val distanceKm: Double = 0.0,
    val durationMinutes: Int = 0,
    val fareEgp: Double = 0.0
)

@Serializable
enum class TripStatus {
    REQUESTED,
    ACCEPTED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    companion object {
        fun fromString(raw: String?): TripStatus {
            return when (raw?.lowercase()?.trim()?.replace("-", "_")) {
                "requested", "pending", "searching", "matching", "created" -> REQUESTED
                "accepted", "matched", "assigned", "driver_assigned", "driver_en_route", "arrived" -> ACCEPTED
                "in_progress", "inprogress", "started", "ongoing", "on_trip" -> IN_PROGRESS
                "completed", "complete", "finished", "done" -> COMPLETED
                "cancelled", "canceled", "declined", "rejected" -> CANCELLED
                else -> REQUESTED
            }
        }
    }
}

@Serializable
data class DriverPublicInfo(
    val id: String = "",
    val name: String = "",
    val phone: String = "",
    val rating: Double = 0.0,
    val vehicleDisplay: String = "",
    val plateNumber: String = "",
    val photoUrl: String? = null
)

@Serializable
data class TripModel(
    val id: String,
    val status: TripStatus,
    val rawStatus: String = "",
    val origin: GeoPoint? = null,
    val destination: GeoPoint? = null,
    val driverId: String? = null,
    val riderId: String? = null,
    val riderName: String? = null,
    val riderPhone: String? = null,
    val driverInfo: DriverPublicInfo? = null,
    val pin: String? = null,
    val fare: Double? = null,
    val basePrice: Double? = null,
    val pickupSurcharge: Double? = null,
    val distanceKm: Double? = null,
    val cancelReason: String? = null,
    val riderRating: Double? = null,
    val driverRating: Double? = null,
    val routePoints: List<GeoPoint> = emptyList(),
    val arrivedAtEpochMs: Long? = null,
    val rideCategory: RideCategory = RideCategory.TENO_GO,
    val paymentMethod: RidePaymentMethod = RidePaymentMethod.CASH,
    val discountPercent: Int = 0
)

@Serializable
data class TripHistoryItem(
    val id: String,
    val date: String,
    val time: String,
    val pickup: String,
    val dropoff: String,
    val price: Double,
    val status: String,
    val distanceKm: Double? = null,
    val driverName: String? = null,
    val driverRating: Double? = null,
    val riderName: String? = null,
    val riderRating: Double? = null
) {
    val isCancelled: Boolean get() = status.lowercase().contains("cancel")
}

@Serializable
data class WalletTransaction(
    val id: String,
    val amount: Double,
    val type: String, // credit | debit | refund | topup | withdrawal
    val description: String,
    val tripId: String? = null,
    val createdAt: String = ""
) {
    val isDebit: Boolean get() = type == "debit" || type == "withdrawal"
}

@Serializable
data class WalletModel(
    val balance: Double = 0.0,
    val currency: String = "MAD",
    val transactions: List<WalletTransaction> = emptyList()
) {
    val isNegative: Boolean get() = balance < 0
}

@Serializable
data class NotificationItem(
    val id: String,
    val title: String,
    val body: String,
    val type: String,
    val isRead: Boolean = false,
    val timeAgo: String = "Just now"
)

@Serializable
data class EmergencyContact(
    val id: String,
    val name: String,
    val phone: String,
    val relation: String = "Trusted contact"
)

enum class ChatMessageType { TEXT, VOICE, IMAGE }

data class ChatMessage(
    val id: String,
    val type: ChatMessageType,
    val text: String? = null,
    val mediaUrl: String? = null,
    val localPath: String? = null,
    val durationSeconds: Int? = null,
    val senderId: String,
    val timestampLabel: String,
    val isRead: Boolean = false,
    val sending: Boolean = false,
    val failed: Boolean = false
)

data class DriverStats(
    val totalTrips: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val onlineHours: Double = 0.0,
    val acceptanceRate: Double = 0.0,
    val cancellationRate: Double = 0.0,
    val weeklyGoalMiles: Double = 0.0,
    val weeklyGoalProgress: Double = 0.0,
    val tier: String = "",
    val memberSince: String = ""
)

data class DriverCommissionTx(
    val id: String,
    val type: String, // "commission" | "topup"
    val tripFare: Double = 0.0,
    val commissionAmount: Double,
    val netDriverCash: Double = 0.0,
    val description: String,
    val createdAt: String
)

data class DriverBalance(
    val pendingBalance: Double = 0.0,
    val totalLifetime: Double = 0.0,
    val currency: String = "MAD",
    val platformBalance: Double = 0.0,
    val commissionRate: Double = 0.12,
    val isBlocked: Boolean = false,
    val blockThreshold: Double = 0.0,
    val transactions: List<DriverCommissionTx> = emptyList()
)

data class DriverBonus(
    val target: Int = 0,
    val completed: Int = 0,
    val reward: Double = 0.0,
    val currency: String = "MAD",
    val tier: String = "",
    val achieved: Boolean = false
)

data class DailyEarning(
    val day: String,
    val date: String,
    val amount: Double,
    val trips: Int
)

data class DriverEarnings(
    val pendingBalance: Double,
    val totalEarnings: Double,
    val totalTrips: Int,
    val avgFare: Double,
    val totalLifetime: Double,
    val currency: String,
    val weekStart: String,
    val weekEnd: String,
    val weeklyBreakdown: List<DailyEarning>
)

enum class VerificationStatus {
    NOT_UPLOADED,
    PENDING,
    APPROVED,
    REJECTED
}

enum class VerificationDocumentType(
    val apiKey: String,
    val backendKey: String,
    val label: String,
    val requiredForSmallMoto: Boolean = true,
    val requiredForLargeMoto: Boolean = true
) {
    PROFILE_PHOTO("profile_photo", "profilePhoto", "Driver Selfie & Helmet", true, true),
    NATIONAL_ID("national_id", "nationalId", "National ID (CIN)", true, true),
    OWNERSHIP_CERTIFICATE("ownership_cert", "ownershipCert", "Ownership Title (<= 50cc)", true, false),
    DRIVER_LICENSE("driver_license", "drivingLicense", "Moto License (Cat. A/A1)", false, true),
    VEHICLE_LICENSE("vehicle_license", "carLicense", "Carte Grise (> 50cc)", false, true),
    INSURANCE("insurance", "insurance", "Motorcycle Insurance", true, true),
    MOTO_PHOTO("moto_photo", "motoPhoto", "Motorcycle Photo", true, true),
    CRIMINAL_RECORD("criminal_record", "criminalRecord", "Criminal Record", true, true);

    fun appliesTo(motoClass: MotorcycleClass): Boolean =
        if (motoClass == MotorcycleClass.SMALL) requiredForSmallMoto else requiredForLargeMoto
}

data class VerificationItem(
    val type: VerificationDocumentType,
    val status: VerificationStatus,
    val fileUrl: String? = null,
    val rejectionReason: String? = null
)

data class DriverProfile(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val rating: Double,
    val totalTrips: Int,
    val tier: String,
    val acceptanceRate: Double,
    val cancellationRate: Double,
    val onlineHours: Double,
    val totalDistanceKm: Double,
    val weeklyGoalKm: Double,
    val weeklyGoalProgressKm: Double,
    val carMake: String,
    val carModel: String,
    val carColor: String,
    val carYear: String,
    val licensePlate: String,
    val motorcycleClass: MotorcycleClass = MotorcycleClass.SMALL,
    val profilePhotoUrl: String? = null,
    val verificationItems: List<VerificationItem> = emptyList(),
    val walletNumber: String = "",
    val bankHolderName: String = "",
    val bankName: String = "",
    val swiftCode: String = "",
    val iban: String = "",
    val preferredPayout: String? = null
) {
    val vehicleDisplay: String
        get() = listOf(carColor, carMake, carModel).filter { it.isNotBlank() }.joinToString(" ")
}

data class DriverAvailableTrip(
    val id: String,
    val riderName: String,
    val pickupAddress: String,
    val dropoffAddress: String,
    val origin: GeoPoint,
    val destination: GeoPoint,
    val fareEgp: Double,
    val distanceKm: Double,
    val pickupDistanceKm: Double
)

data class DriverSafetyCheckState(
    val required: Boolean = false,
    val submitted: Boolean = false,
    val remainingSeconds: Int = 900,
    val reason: String? = null
)
