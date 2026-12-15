package com.example.core.data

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
import com.example.core.model.SavedPlace
import com.example.core.model.TripHistoryItem
import com.example.core.model.UserModel
import com.example.core.model.UserRole
import com.example.core.model.VehicleInfo
import com.example.core.model.VerificationDocumentType
import com.example.core.model.VerificationItem
import com.example.core.model.VerificationStatus
import com.example.core.model.WalletModel
import com.example.core.model.WalletTransaction
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DemoDataSeed {
    const val DEMO_RIDER_TOKEN = "demo_token_rider_ma"
    const val DEMO_DRIVER_TOKEN = "demo_token_driver_ma"
    const val DEMO_TRIP_PIN = "4821"

    fun isDemoToken(token: String?): Boolean =
        token == DEMO_RIDER_TOKEN || token == DEMO_DRIVER_TOKEN

    val demoRiderUser = UserModel(
        id = "demo_rider_ma_1",
        name = "سلمى الإدريسي",
        email = "rider@tenodrive.ma",
        phone = "0661482910",
        role = UserRole.RIDER,
        rating = 4.92,
        totalRatings = 48,
        totalTrips = 42,
        isAvailable = false
    )

    val demoDriverUser = UserModel(
        id = "demo_driver_ma_1",
        name = "يوسف بناني",
        email = "driver@tenodrive.ma",
        phone = "0663918472",
        role = UserRole.DRIVER,
        licenseNumber = "CERT-50CC-84729",
        vehicleInfo = VehicleInfo(
            make = "SYM",
            model = "Symphony 50",
            color = "Black",
            plate = "24680 | ط | 6",
            year = "2024",
            motorcycleClass = MotorcycleClass.SMALL
        ),
        rating = 4.95,
        totalRatings = 312,
        totalTrips = 340,
        isAvailable = true
    )

    val demoDriverPublicInfo = DriverPublicInfo(
        id = demoDriverUser.id,
        name = demoDriverUser.name,
        phone = demoDriverUser.phone,
        rating = demoDriverUser.rating,
        vehicleDisplay = "Black SYM Symphony 50",
        plateNumber = "24680 | ط | 6"
    )

    val demoSavedPlaces = listOf(
        SavedPlace(
            label = "Home",
            address = "شارع الزرقطوني، المعاريف، الدار البيضاء",
            lat = 33.5835,
            lng = -7.6326
        ),
        SavedPlace(
            label = "Work",
            address = "موروكو مول، عين الذئاب، الدار البيضاء",
            lat = 33.5754,
            lng = -7.7069
        ),
        SavedPlace(
            label = "محطة المسافرين",
            address = "محطة الدار البيضاء المسافرين، بلفيدير",
            lat = 33.5900,
            lng = -7.5903
        )
    )

    val demoEmergencyContacts = listOf(
        EmergencyContact(
            id = "ec_ma_1",
            name = "أمينة الإدريسي",
            phone = "0661223344",
            relation = "العائلة"
        ),
        EmergencyContact(
            id = "ec_ma_2",
            name = "كريم بنجلون",
            phone = "0667889900",
            relation = "أخ"
        )
    )

    val demoWallet = WalletModel(
        balance = 245.50,
        currency = "MAD",
        transactions = listOf(
            WalletTransaction(
                id = "tx_ma_1",
                amount = 200.0,
                type = "topup",
                description = "شحن المحفظة بالبطاقة البنكية",
                createdAt = "2026-12-14 10:15"
            ),
            WalletTransaction(
                id = "tx_ma_2",
                amount = 38.50,
                type = "debit",
                description = "رحلة: المعاريف ← موروكو مول",
                tripId = "trip_hist_ma_1",
                createdAt = "2026-12-13 18:40"
            ),
            WalletTransaction(
                id = "tx_ma_3",
                amount = 28.00,
                type = "credit",
                description = "مكافأة الترحيب بالمغرب",
                createdAt = "2026-12-12 09:00"
            ),
            WalletTransaction(
                id = "tx_ma_4",
                amount = 44.00,
                type = "debit",
                description = "رحلة: مسجد الحسن الثاني ← عين الذئاب",
                tripId = "trip_hist_ma_3",
                createdAt = "2026-12-10 20:10"
            )
        )
    )

    val demoNotifications = listOf(
        NotificationItem(
            id = "notif_ma_1",
            title = "مرحباً بك في TenoDrive المغرب",
            body = "استمتع برحلات موثوقة في الدار البيضاء والرباط ومراكش بأسعار واضحة بالدرهم.",
            type = "info",
            isRead = false,
            timeAgo = "الآن"
        ),
        NotificationItem(
            id = "notif_ma_2",
            title = "خصم 20% على رحلتك القادمة",
            body = "استعمل المحفظة الإلكترونية واحصل على تخفيض فوري في الدار البيضاء.",
            type = "wallet",
            isRead = false,
            timeAgo = "منذ ساعتين"
        ),
        NotificationItem(
            id = "notif_ma_3",
            title = "تم شحن رصيدك بنجاح",
            body = "تمت إضافة 200.00 MAD إلى محفظتك.",
            type = "wallet",
            isRead = true,
            timeAgo = "أمس"
        ),
        NotificationItem(
            id = "notif_ma_4",
            title = "جهات اتصال الطوارئ مفعّلة",
            body = "يمكنك مشاركة موقعك المباشر أو تفعيل نداء الاستغاثة SOS في أي وقت.",
            type = "safety",
            isRead = true,
            timeAgo = "منذ 3 أيام"
        )
    )

    val demoTripHistory = listOf(
        TripHistoryItem(
            id = "trip_hist_ma_1",
            date = "2026-12-13",
            time = "18:40",
            pickup = "شارع الزرقطوني، المعاريف، الدار البيضاء",
            dropoff = "موروكو مول، عين الذئاب، الدار البيضاء",
            price = 38.50,
            status = "completed",
            distanceKm = 7.4,
            driverName = "يوسف بناني",
            driverRating = 4.95,
            riderName = "سلمى الإدريسي",
            riderRating = 4.9
        ),
        TripHistoryItem(
            id = "trip_hist_ma_2",
            date = "2026-12-11",
            time = "09:15",
            pickup = "محطة الدار البيضاء المسافرين",
            dropoff = "توين سنتر، المعاريف، الدار البيضاء",
            price = 26.00,
            status = "completed",
            distanceKm = 4.2,
            driverName = "أمين التازي",
            driverRating = 4.85,
            riderName = "عمر الفاسي",
            riderRating = 4.9
        ),
        TripHistoryItem(
            id = "trip_hist_ma_3",
            date = "2026-12-10",
            time = "20:10",
            pickup = "مسجد الحسن الثاني، الدار البيضاء",
            dropoff = "كورنيش عين الذئاب، الدار البيضاء",
            price = 32.00,
            status = "completed",
            distanceKm = 5.8,
            driverName = "رشيد العلوي",
            driverRating = 5.0,
            riderName = "نادية السوسي",
            riderRating = 4.8
        ),
        TripHistoryItem(
            id = "trip_hist_ma_4",
            date = "2026-12-08",
            time = "14:25",
            pickup = "أنفا بليس، الدار البيضاء",
            dropoff = "حي الحبوس، الدار البيضاء",
            price = 24.00,
            status = "cancelled",
            distanceKm = 4.1,
            driverName = "كريم المنصوري",
            riderName = "مهدي الوجدي"
        )
    )

    val demoMoroccanPlaces = listOf(
        PlaceResult(
            id = "ma_place_1",
            name = "موروكو مول (Morocco Mall)",
            displayAddress = "كورنيش عين الذئاب، الدار البيضاء، المغرب",
            lat = 33.5754,
            lng = -7.7069,
            category = "mall"
        ),
        PlaceResult(
            id = "ma_place_2",
            name = "مسجد الحسن الثاني (Hassan II Mosque)",
            displayAddress = "بولفار سيدي محمد بن عبد الله، الدار البيضاء، المغرب",
            lat = 33.6085,
            lng = -7.6327,
            category = "landmark"
        ),
        PlaceResult(
            id = "ma_place_3",
            name = "توين سنتر المعاريف (Twin Center)",
            displayAddress = "شارع الزرقطوني، المعاريف، الدار البيضاء، المغرب",
            lat = 33.5866,
            lng = -7.6323,
            category = "commercial"
        ),
        PlaceResult(
            id = "ma_place_4",
            name = "محطة الدار البيضاء المسافرين (Casa Voyageurs)",
            displayAddress = "بلفيدير، الدار البيضاء، المغرب",
            lat = 33.5900,
            lng = -7.5903,
            category = "station"
        ),
        PlaceResult(
            id = "ma_place_5",
            name = "حي الحبوس (Quartier Habous)",
            displayAddress = "مرس السلطان، الدار البيضاء، المغرب",
            lat = 33.5784,
            lng = -7.6062,
            category = "neighborhood"
        ),
        PlaceResult(
            id = "ma_place_6",
            name = "مطار محمد الخامس الدولي (CMN)",
            displayAddress = "النواصر، الدار البيضاء، المغرب",
            lat = 33.3675,
            lng = -7.5899,
            category = "airport"
        ),
        PlaceResult(
            id = "ma_place_7",
            name = "محطة الرباط أكدال (Rabat Agdal)",
            displayAddress = "حي أكدال، الرباط، المغرب",
            lat = 34.0014,
            lng = -6.8555,
            category = "station"
        ),
        PlaceResult(
            id = "ma_place_8",
            name = "ساحة جامع الفنا (Jemaa el-Fnaa)",
            displayAddress = "المدينة العتيقة، مراكش، المغرب",
            lat = 31.6258,
            lng = -7.9891,
            category = "landmark"
        )
    )

    val demoDriverAvailableTrips = listOf(
        DriverAvailableTrip(
            id = "drv_req_ma_1",
            riderName = "سلمى الإدريسي",
            pickupAddress = "توين سنتر، المعاريف، الدار البيضاء",
            dropoffAddress = "موروكو مول، عين الذئاب، الدار البيضاء",
            origin = GeoPoint(33.5866, -7.6323, "توين سنتر، المعاريف، الدار البيضاء"),
            destination = GeoPoint(33.5754, -7.7069, "موروكو مول، عين الذئاب، الدار البيضاء"),
            fareEgp = 38.50,
            distanceKm = 7.4,
            pickupDistanceKm = 1.2
        ),
        DriverAvailableTrip(
            id = "drv_req_ma_2",
            riderName = "عمر الفاسي",
            pickupAddress = "محطة الدار البيضاء المسافرين",
            dropoffAddress = "مسجد الحسن الثاني، الدار البيضاء",
            origin = GeoPoint(33.5900, -7.5903, "محطة الدار البيضاء المسافرين"),
            destination = GeoPoint(33.6085, -7.6327, "مسجد الحسن الثاني، الدار البيضاء"),
            fareEgp = 31.00,
            distanceKm = 5.3,
            pickupDistanceKm = 2.1
        ),
        DriverAvailableTrip(
            id = "drv_req_ma_3",
            riderName = "نادية السوسي",
            pickupAddress = "أنفا بليس، عين الذئاب، الدار البيضاء",
            dropoffAddress = "حي الحبوس، الدار البيضاء",
            origin = GeoPoint(33.5955, -7.6695, "أنفا بليس، عين الذئاب، الدار البيضاء"),
            destination = GeoPoint(33.5784, -7.6062, "حي الحبوس، الدار البيضاء"),
            fareEgp = 45.00,
            distanceKm = 8.9,
            pickupDistanceKm = 3.4
        )
    )

    val demoDriverStats = DriverStats(
        totalTrips = 340,
        totalDistanceKm = 2480.5,
        onlineHours = 6.5,
        acceptanceRate = 94.0,
        cancellationRate = 2.5,
        weeklyGoalMiles = 150.0,
        weeklyGoalProgress = 112.0,
        tier = "Gold Partner",
        memberSince = "2024"
    )

    val demoDriverBonus = DriverBonus(
        target = 40,
        completed = 32,
        reward = 250.0,
        currency = "MAD",
        tier = "Gold",
        achieved = false
    )

    val demoDriverBalance = DriverBalance(
        pendingBalance = 640.0,
        totalLifetime = 28450.0,
        currency = "MAD",
        platformBalance = 150.0,
        commissionRate = 0.12,
        isBlocked = false,
        blockThreshold = 0.0,
        transactions = listOf(
            DriverCommissionTx(
                id = "drv_tx_1",
                type = "commission",
                tripFare = 38.50,
                commissionAmount = 4.62,
                netDriverCash = 33.88,
                description = "عمولة 12% — رحلة المعاريف ← موروكو مول",
                createdAt = "2026-12-13 18:40"
            ),
            DriverCommissionTx(
                id = "drv_tx_2",
                type = "commission",
                tripFare = 26.00,
                commissionAmount = 3.12,
                netDriverCash = 22.88,
                description = "عمولة 12% — محطة المسافرين ← توين سنتر",
                createdAt = "2026-12-11 09:15"
            ),
            DriverCommissionTx(
                id = "drv_tx_3",
                type = "topup",
                commissionAmount = 200.00,
                description = "شحن رصيد حساب السائق بالبطاقة",
                createdAt = "2026-12-10 08:30"
            )
        )
    )

    fun demoDriverEarnings(weekOffset: Int): DriverEarnings {
        val cal = Calendar.getInstance()
        cal.add(Calendar.WEEK_OF_YEAR, -weekOffset)
        cal.set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayFmt = SimpleDateFormat("EEE", Locale.US)
        val weekStart = sdf.format(cal.time)
        val baseAmounts = listOf(185.0, 240.0, 195.0, 310.0, 275.0, 340.0, 220.0)
        val baseTrips = listOf(5, 7, 6, 9, 8, 10, 6)
        val factor = if (weekOffset == 0) 1.0 else 0.85
        val breakdown = (0..6).map { idx ->
            val dStr = sdf.format(cal.time)
            val dName = dayFmt.format(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
            DailyEarning(
                day = dName,
                date = dStr,
                amount = (baseAmounts[idx] * factor).toInt().toDouble(),
                trips = baseTrips[idx]
            )
        }
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val weekEnd = sdf.format(cal.time)
        val total = breakdown.sumOf { it.amount }
        val trips = breakdown.sumOf { it.trips }
        return DriverEarnings(
            pendingBalance = demoDriverBalance.pendingBalance,
            totalEarnings = total,
            totalTrips = trips,
            avgFare = if (trips > 0) total / trips else 0.0,
            totalLifetime = demoDriverBalance.totalLifetime,
            currency = "MAD",
            weekStart = weekStart,
            weekEnd = weekEnd,
            weeklyBreakdown = breakdown
        )
    }

    val demoDriverProfile = DriverProfile(
        id = demoDriverUser.id,
        name = demoDriverUser.name,
        email = demoDriverUser.email,
        phone = demoDriverUser.phone,
        rating = demoDriverUser.rating,
        totalTrips = demoDriverUser.totalTrips,
        tier = "Gold Partner",
        acceptanceRate = 94.0,
        cancellationRate = 2.5,
        onlineHours = 6.5,
        totalDistanceKm = 2480.5,
        weeklyGoalKm = 150.0,
        weeklyGoalProgressKm = 112.0,
        carMake = "SYM",
        carModel = "Symphony 50",
        carColor = "Black",
        carYear = "2024",
        licensePlate = "24680 | ط | 6",
        motorcycleClass = MotorcycleClass.SMALL,
        verificationItems = listOf(
            VerificationItem(VerificationDocumentType.PROFILE_PHOTO, VerificationStatus.APPROVED),
            VerificationItem(VerificationDocumentType.NATIONAL_ID, VerificationStatus.APPROVED),
            VerificationItem(VerificationDocumentType.OWNERSHIP_CERTIFICATE, VerificationStatus.APPROVED),
            VerificationItem(VerificationDocumentType.DRIVER_LICENSE, VerificationStatus.NOT_UPLOADED),
            VerificationItem(VerificationDocumentType.VEHICLE_LICENSE, VerificationStatus.NOT_UPLOADED),
            VerificationItem(VerificationDocumentType.INSURANCE, VerificationStatus.APPROVED),
            VerificationItem(VerificationDocumentType.MOTO_PHOTO, VerificationStatus.PENDING),
            VerificationItem(VerificationDocumentType.CRIMINAL_RECORD, VerificationStatus.APPROVED)
        ),
        walletNumber = "0663918472",
        bankHolderName = "يوسف بناني",
        bankName = "CIH Bank",
        swiftCode = "CIHMMAMC",
        iban = "MA64230000000001234567890123",
        preferredPayout = "bank"
    )

    val demoSafetyCheckState = DriverSafetyCheckState(
        required = false,
        submitted = true,
        remainingSeconds = 900
    )

    fun initialDemoChat(tripId: String): List<ChatMessage> = listOf(
        ChatMessage(
            id = "demo_msg_${tripId}_1",
            type = ChatMessageType.TEXT,
            text = "السلام عليكم، أنا في طريقي إليك الآن.",
            senderId = demoDriverUser.id,
            timestampLabel = "الآن",
            isRead = true
        )
    )
}
