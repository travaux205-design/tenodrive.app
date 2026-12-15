package com.example.core.l10n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLocale(val code: String) {
    EN("en"),
    AR("ar");

    companion object {
        fun fromCode(code: String?): AppLocale = if (code == "ar") AR else EN
    }
}

interface AppStrings {
    val appName: String
    val appTagline: String
    val actionCancel: String
    val actionSave: String
    val actionRetry: String
    val actionConfirm: String
    val actionDone: String
    val actionClose: String
    val actionContinue: String

    // Role Selection
    val roleChooseTitle: String
    val roleChooseSub: String
    val roleDriver: String
    val roleDriverSub: String
    val roleActivePartner: String
    val roleRider: String
    val roleRiderSub: String
    val roleTerms: String

    // Auth
    val authWelcomeBack: String
    val authLoginSubtitle: String
    val authEmail: String
    val authEmailHint: String
    val authPassword: String
    val authPasswordHint: String
    val authLogin: String
    val authSignUp: String
    val authSignUpButton: String
    val authBecomeDriver: String
    val authNoAccountPrompt: String
    val authHaveAccountPrompt: String
    val authCreateAccount: String
    val authSignupSubtitle: String
    val authFullName: String
    val authPhoneHint: String
    val otpVerifyTitle: String
    val otpSentTo: String
    val otpVerify: String
    val otpResendCode: String
    val otpNewCodeSent: String
    val dsuTitle: String
    val dsuYourDetails: String
    val dsuLicenseVehicle: String
    val dsuLicenseNumber: String
    val dsuMake: String
    val dsuModel: String
    val dsuColor: String
    val dsuYear: String
    val dsuPlate: String
    val dsuCreateAccount: String
    val demoModeLabel: String
    val demoTryRider: String
    val demoTryDriver: String
    val demoCredentialsHint: String

    // Home & Search & Booking
    val homeGreeting: (String) -> String
    val homeGuestName: String
    val homeWhereToGo: String
    val homeEnterDestination: String
    val homeSavedHome: String
    val homeSetHomeAddress: String
    val homeSavedWork: String
    val homeSetWorkAddress: String
    val homeRating: (String) -> String
    val searchWhereTo: String
    val searchSetHomeAddress: String
    val searchSetWorkAddress: String
    val searchHint: String
    val searchPickOnMap: String
    val searchPickOnMapSubtitle: String
    val searchSavedPlaces: String
    val searchPrompt: String
    val pinnedLocation: String
    val pickDestinationTitle: String
    val pickConfirmLocation: String
    val pickTapToPick: String
    val bookingConfirmRequest: String
    val bookingEstimatedFare: String
    val bookingCurrentPickup: String
    val bookingMiniCar: String
    val bookingEco: String
    val bookingRideMeta: String
    val rideTierGo: String
    val rideTierGoSub: String
    val rideTierComfort: String
    val rideTierComfortSub: String
    val rideTierXl: String
    val rideTierXlSub: String
    val paymentMethodLabel: String
    val paymentCash: String
    val paymentWallet: String
    val paymentCard: String
    val paymentCashToDriver: String
    val paymentCashPolicyTitle: String
    val paymentCashPolicyBody: String
    val promoCodeLabel: String
    val promoCodeHint: String
    val promoApply: String
    val promoApplied: (Int) -> String
    val promoInvalid: String
    val saveLocationTitle: String
    val saveLocationOther: String
    val saveLocationLabelHint: String
    val saveLocationSkip: String
    val savedEmptyTitle: String
    val savedEmptyMessage: String
    val savedChangeLocation: String
    val savedRename: String
    val savedDelete: String
    val savedDeleteTitle: String
    val savedRenameTitle: String
    val savedLabel: String
    val savedAdd: String

    // Drawer & Nav
    val navHome: String
    val navActivity: String
    val navWallet: String
    val navAccount: String
    val drawerPayments: String
    val drawerNotifications: String
    val drawerAccount: String
    val drawerTripHistory: String
    val drawerSettings: String
    val drawerBecomeDriver: String
    val drawerHelpSupport: String
    val drawerEarnWithUs: String
    val drawerNew: String
    val drawerSafetyCenter: String
    val drawerSafetyServices: String
    val drawerCallEmergencyContacts: String
    val drawerCall122: String
    val drawerSafetySupport: String

    // Trip Tracking
    val tripLookingForDriver: String
    val tripDriverOnWay: String
    val tripDriverArrived: String
    val tripOnTheWay: String
    val tripCompleted: String
    val tripCancelled: String
    val tripPickup: String
    val tripDestination: String
    val tripDriver: String
    val tripSharePin: String
    val tripCancelRequest: String
    val tripCancelTrip: String
    val tripCancelTripQ: String
    val tripCancelConfirmBody: String
    val tripNoKeepIt: String
    val tripYesCancel: String
    val tripRateYourDriver: String
    val tripAddComment: String
    val tripSubmitRating: String
    val tripThanksFeedback: String
    val tripBackToHome: String

    // History & Details
    val historyTitle: String
    val historyRecentTrips: String
    val historyEmptyTitle: String
    val historyEmptyMessage: String
    val tdTitle: String
    val tdCompleted: String
    val tdCancelled: String
    val tdDate: String
    val tdDistance: String
    val tdRoute: String
    val tdDropoff: String
    val tdPeople: String

    // Wallet & Notifications
    val walletTitle: String
    val walletBalanceLabel: String
    val walletRechargeBalance: String
    val walletRecharge: String
    val walletMobileWallet: String
    val walletCardMethod: String
    val walletCustomAmount: String
    val walletInvalidAmount: String
    val walletRecentTransactions: String
    val walletNoTransactions: String
    val notifInbox: String
    val notifEmptyTitle: String
    val notifEmptyMessage: String
    val notifMarkAllRead: String

    // Profile & Settings
    val profileTitle: String
    val profileFallbackTitle: String
    val profileSectionPersonal: String
    val profileEmail: String
    val profilePhone: String
    val profileRating: String
    val profileTotalTrips: String
    val editProfileTitle: String
    val editChangePhoto: String
    val editSaveChanges: String
    val settingsTitle: String
    val settingsSectionPreferences: String
    val settingsSectionSavedLocations: String
    val settingsDarkMode: String
    val settingsLanguage: String
    val settingsManageSavedPlaces: String
    val settingsManageSavedPlacesSubtitle: String
    val settingsSignOut: String
    val settingsDeleteAccount: String
    val settingsServerUrl: String
    val languageEnglish: String
    val languageArabic: String
    val daTitle: String
    val daBody: String
    val daConfirmPassword: String
    val daDeletePermanently: String

    // Safety
    val safetyTitle: String
    val safetyQuickActions: String
    val safetyCenterTitle: String
    val safetyCenterSub: String
    val safetyAudioRecord: String
    val safetyAudioRecordSub: String
    val safetySosTitle: String
    val safetySosIntro: String
    val safetySosHold: String
    val safetyCall122: String
    val safetySosStep1: String
    val safetySosStep2: String
    val safetySosStep3: String
    val safetyHowSosWorks: String
    val safetyLiveSharingActive: String
    val safetyShareTripStatus: String
    val safetyLiveSharingActiveSub: String
    val safetyShareTripStatusSub: String
    val safetyStopSharing: String
    val safetyShareWithFamily: String
    val safetyEmergencyContacts: String
    val safetyAddNew: String
    val safetyNoContacts: String
    val safetyResources: String
    val safetyReportComplaint: String
    val safetyHotline: String
    val safetyPolicy: String
    val safetyInsurance: String
    val cpAddTrusted: String
    val cpChooseFromContacts: String
    val cpPickFromList: String
    val cpEnterManually: String
    val cpEnterManuallySub: String
    val ecTrustedContact: String
    val ecEditTitle: String
    val ecName: String
    val ecPhone: String
    val ecRelation: String
    val ecAddContact: String
    val vrRecording: String
    val vrStopSend: String
    val vrWhoReceive: String
    val vrShareElse: String

    // Chat
    val chatTitle: String
    val chatInputHint: String
    val chatTyping: String
    val chatEmpty: String
    val chatClosedTripEnded: String
    val chatVoiceMessage: String
    val chatPhoto: String

    // Driver
    val driverNavDispatch: String
    val driverNavEarnings: String
    val driverNavTrips: String
    val driverNavProfile: String
    val driverGoOnline: String
    val driverGoOffline: String
    val driverOnlineStatus: String
    val driverOfflineStatus: String
    val driverAvailableTrips: String
    val driverStatTrips: String
    val driverStatOnline: String
    val driverStatAccept: String
    val driverTripsBonus: (Int, Int) -> String
    val driverAccept: String
    val driverAccepting: String
    val driverSkip: String
    val driverHeadToPickup: String
    val driverNavigateToPickup: String
    val driverArrivedAtPickup: String
    val driverStartTrip: String
    val driverEnterPin: String
    val driverTripInProgress: String
    val driverNavigateToDest: String
    val driverCompleteTrip: String
    val driverRateRider: String
    val driverEarningsTitle: String
    val driverAvailableBalance: String
    val driverWithdraw: String
    val driverWeeklyPulse: String
    val driverProfileTitle: String
    val driverSwitchToRider: String
    val driverSignOut: String
    val driverCurrentVehicle: String
    val driverTapToAddVehicle: String
    val driverPaymentSettings: String
    val driverAccountCredit: String
    val driverRechargeAccount: String
    val driverCommissionRateBadge: String
    val driverCollectCashLabel: String
    val driverPlatformCommission12: String
    val driverNetCashKeep: String
    val driverBalanceBlockedMsg: String
    val driverRechargeAmountLabel: String
    val driverCommissionLedger: String
    val driverCashCollectedToday: String
    val safetyCheckTitle: String
    val safetyCheckBody: String
    val safetyCheckTakeSelfie: String
    val safetyCheckSubmit: String
    val helpTitle: String
    val helpHowCanWeHelp: String

    // Motorcycle Classes & Documents
    val motoClassTitle: String
    val motoClassSmall: String
    val motoClassSmallSub: String
    val motoClassLarge: String
    val motoClassLargeSub: String
    val motoDocsSectionTitle: String
    val motoVerificationDocsTitle: String
    val motoDocProfilePhoto: String
    val motoDocNationalId: String
    val motoDocOwnershipCert: String
    val motoDocDriverLicense: String
    val motoDocVehicleLicense: String
    val motoDocInsurance: String
    val motoDocMotoPhoto: String
    val motoDocCriminalRecord: String
    val motoLicenseLabelSmall: String
    val motoLicenseLabelLarge: String
    val motoPlateOptionalHint: String
    val motoDocStatusApproved: String
    val motoDocStatusPending: String
    val motoDocStatusRejected: String
    val motoDocStatusNotUploaded: String
}

private object EnglishStrings : AppStrings {
    override val appName = "TenoDrive"
    override val appTagline = "TenoDrive Moto — Fast Motorcycle Rides"
    override val actionCancel = "Cancel"
    override val actionSave = "Save"
    override val actionRetry = "Retry"
    override val actionConfirm = "Confirm"
    override val actionDone = "Done"
    override val actionClose = "Close"
    override val actionContinue = "Continue"

    override val roleChooseTitle = "Choose Your Role"
    override val roleChooseSub = "How would you like to ride with TenoDrive Moto today?"
    override val roleDriver = "Moto Driver"
    override val roleDriverSub = "Ride your motorcycle & earn cash"
    override val roleActivePartner = "MOTO PARTNER"
    override val roleRider = "Rider"
    override val roleRiderSub = "Book fast motorcycle rides in seconds"
    override val roleTerms = "BY CONTINUING YOU AGREE TO THE TENODRIVE TERMS OF SERVICE"

    override val authWelcomeBack = "Welcome Back"
    override val authLoginSubtitle = "Sign in to your TenoDrive Moto account"
    override val authEmail = "Email"
    override val authEmailHint = "you@example.com"
    override val authPassword = "Password"
    override val authPasswordHint = "Enter your password"
    override val authLogin = "Sign In"
    override val authSignUp = "Sign up"
    override val authSignUpButton = "Create Account"
    override val authBecomeDriver = "Become a TenoDrive moto driver"
    override val authNoAccountPrompt = "Don't have an account? "
    override val authHaveAccountPrompt = "Already have an account? "
    override val authCreateAccount = "Create Account"
    override val authSignupSubtitle = "Join TenoDrive to book fast motorcycle rides"
    override val authFullName = "Full Name"
    override val authPhoneHint = "Phone Number (06XXXXXXXX)"
    override val otpVerifyTitle = "Verify your email"
    override val otpSentTo = "We sent a 6-digit code to"
    override val otpVerify = "Verify"
    override val otpResendCode = "Resend code"
    override val otpNewCodeSent = "A new code was sent to your email."
    override val dsuTitle = "Moto Driver Sign Up"
    override val dsuYourDetails = "Your details"
    override val dsuLicenseVehicle = "Motorcycle class & documents"
    override val dsuLicenseNumber = "Moto License / Title Number"
    override val dsuMake = "Brand"
    override val dsuModel = "Model"
    override val dsuColor = "Color"
    override val dsuYear = "Year"
    override val dsuPlate = "Plate / Reg. Number"
    override val dsuCreateAccount = "Create Moto Driver Account"
    override val demoModeLabel = "Quick Demo (Morocco)"
    override val demoTryRider = "Demo Rider"
    override val demoTryDriver = "Demo Moto Driver"
    override val demoCredentialsHint = "Explore TenoDrive Moto immediately with Casablanca cash motorcycle trips, 12% driver credit ledger, and live dispatch."

    override val homeGreeting: (String) -> String = { name -> "Hello, $name!" }
    override val homeGuestName = "there"
    override val homeWhereToGo = "Where would you like to go?"
    override val homeEnterDestination = "Enter destination"
    override val homeSavedHome = "Home"
    override val homeSetHomeAddress = "Set home address"
    override val homeSavedWork = "Work"
    override val homeSetWorkAddress = "Set work address"
    override val homeRating: (String) -> String = { r -> "Rating $r" }
    override val searchWhereTo = "Where to?"
    override val searchSetHomeAddress = "Set Home Address"
    override val searchSetWorkAddress = "Set Work Address"
    override val searchHint = "Search places in Morocco…"
    override val searchPickOnMap = "Pick on map"
    override val searchPickOnMapSubtitle = "Tap to choose a location on the map"
    override val searchSavedPlaces = "Saved places"
    override val searchPrompt = "Search for a city, street, or landmark in Morocco."
    override val pinnedLocation = "Pinned location"
    override val pickDestinationTitle = "Pick destination"
    override val pickConfirmLocation = "Confirm location"
    override val pickTapToPick = "Tap on the map to pick"
    override val bookingConfirmRequest = "Confirm & Request Moto"
    override val bookingEstimatedFare = "Estimated fare"
    override val bookingCurrentPickup = "Current GPS location"
    override val bookingMiniCar = "Moto ≤50cc"
    override val bookingEco = "ECO"
    override val bookingRideMeta = "2 min away · Helmet incl."
    override val rideTierGo = "Moto ≤50cc"
    override val rideTierGoSub = "Small Moto · Helmet incl."
    override val rideTierComfort = "Moto +125cc"
    override val rideTierComfortSub = "Large Moto · Fast Lane"
    override val rideTierXl = "Maxi Scooter"
    override val rideTierXlSub = "Extra Comfort · Helmet"
    override val paymentMethodLabel = "Payment"
    override val paymentCash = "Cash"
    override val paymentWallet = "Wallet"
    override val paymentCard = "Card"
    override val paymentCashToDriver = "Cash to Driver"
    override val paymentCashPolicyTitle = "Pay Directly in Cash"
    override val paymentCashPolicyBody = "Riders pay the exact fare in cash directly to the driver at the end of every trip. No card or wallet balance is required."
    override val promoCodeLabel = "Promo"
    override val promoCodeHint = "Enter code (e.g. TENO20)"
    override val promoApply = "Apply"
    override val promoApplied: (Int) -> String = { pct -> "$pct% OFF applied" }
    override val promoInvalid = "Invalid code. Try TENO20 or WELCOME10"
    override val saveLocationTitle = "Save this location?"
    override val saveLocationOther = "Other"
    override val saveLocationLabelHint = "Label (e.g. Gym, Mom's house)"
    override val saveLocationSkip = "Skip"
    override val savedEmptyTitle = "No saved places yet"
    override val savedEmptyMessage = "Add your Home, Work or any place you visit often for quicker trip booking."
    override val savedChangeLocation = "Change location"
    override val savedRename = "Rename"
    override val savedDelete = "Delete"
    override val savedDeleteTitle = "Delete location?"
    override val savedRenameTitle = "Rename location"
    override val savedLabel = "Label"
    override val savedAdd = "Add"

    override val navHome = "Home"
    override val navActivity = "Activity"
    override val navWallet = "Payments"
    override val navAccount = "Account"
    override val drawerPayments = "Payments"
    override val drawerNotifications = "Notifications"
    override val drawerAccount = "Account"
    override val drawerTripHistory = "Trip History"
    override val drawerSettings = "Settings"
    override val drawerBecomeDriver = "Become a Driver"
    override val drawerHelpSupport = "Help & Support"
    override val drawerEarnWithUs = "Drive & earn with TenoDrive"
    override val drawerNew = "NEW"
    override val drawerSafetyCenter = "SAFETY CENTER"
    override val drawerSafetyServices = "Safety Services"
    override val drawerCallEmergencyContacts = "Call Emergency Contacts"
    override val drawerCall122 = "Call 19"
    override val drawerSafetySupport = "Safety Support"

    override val tripLookingForDriver = "Finding your TenoDrive…"
    override val tripDriverOnWay = "Driver on the way"
    override val tripDriverArrived = "Your driver has arrived"
    override val tripOnTheWay = "On the way to your destination"
    override val tripCompleted = "Trip completed"
    override val tripCancelled = "Trip cancelled"
    override val tripPickup = "Pickup"
    override val tripDestination = "Destination"
    override val tripDriver = "Driver"
    override val tripSharePin = "Share this PIN with your driver"
    override val tripCancelRequest = "Cancel request"
    override val tripCancelTrip = "Cancel trip"
    override val tripCancelTripQ = "Cancel trip?"
    override val tripCancelConfirmBody = "Are you sure you want to cancel this trip?"
    override val tripNoKeepIt = "No, keep it"
    override val tripYesCancel = "Yes, cancel"
    override val tripRateYourDriver = "Rate your driver"
    override val tripAddComment = "Add a comment (optional)"
    override val tripSubmitRating = "Submit rating"
    override val tripThanksFeedback = "Thanks for your feedback!"
    override val tripBackToHome = "Back to home"

    override val historyTitle = "Ride History"
    override val historyRecentTrips = "Recent Trips"
    override val historyEmptyTitle = "No trips yet"
    override val historyEmptyMessage = "Your completed rides will show up here. Book your first TenoDrive trip to get started!"
    override val tdTitle = "Trip Details"
    override val tdCompleted = "Completed"
    override val tdCancelled = "Cancelled"
    override val tdDate = "Date"
    override val tdDistance = "Distance"
    override val tdRoute = "Route"
    override val tdDropoff = "Drop-off"
    override val tdPeople = "People"

    override val walletTitle = "TenoWallet"
    override val walletBalanceLabel = "BALANCE"
    override val walletRechargeBalance = "RECHARGE BALANCE"
    override val walletRecharge = "RECHARGE"
    override val walletMobileWallet = "Mobile Wallet"
    override val walletCardMethod = "Card"
    override val walletCustomAmount = "Custom amount (MAD)"
    override val walletInvalidAmount = "Enter a valid amount"
    override val walletRecentTransactions = "Recent Transactions"
    override val walletNoTransactions = "No transactions yet"
    override val notifInbox = "Inbox"
    override val notifEmptyTitle = "No notifications yet"
    override val notifEmptyMessage = "Trip updates, offers and safety alerts will appear here."
    override val notifMarkAllRead = "Mark all read"

    override val profileTitle = "Rider Profile"
    override val profileFallbackTitle = "TenoDrive Rider"
    override val profileSectionPersonal = "PERSONAL INFORMATION"
    override val profileEmail = "Email Address"
    override val profilePhone = "Phone Number"
    override val profileRating = "RATING"
    override val profileTotalTrips = "TOTAL TRIPS"
    override val editProfileTitle = "Edit Profile"
    override val editChangePhoto = "Change photo"
    override val editSaveChanges = "Save Changes"
    override val settingsTitle = "Settings"
    override val settingsSectionPreferences = "PREFERENCES"
    override val settingsSectionSavedLocations = "SAVED LOCATIONS"
    override val settingsDarkMode = "Dark Mode"
    override val settingsLanguage = "Language"
    override val settingsManageSavedPlaces = "Manage saved places"
    override val settingsManageSavedPlacesSubtitle = "Home, Work and custom places"
    override val settingsSignOut = "Sign Out"
    override val settingsDeleteAccount = "Delete Account"
    override val settingsServerUrl = "Backend API URL"
    override val languageEnglish = "English"
    override val languageArabic = "العربية"
    override val daTitle = "Delete account?"
    override val daBody = "This is permanent. Your account, trips and data will be removed and cannot be recovered."
    override val daConfirmPassword = "Confirm your password"
    override val daDeletePermanently = "Delete permanently"

    override val safetyTitle = "Safety & Emergency"
    override val safetyQuickActions = "QUICK ACTIONS"
    override val safetyCenterTitle = "Safety Center"
    override val safetyCenterSub = "Read our safety guide"
    override val safetyAudioRecord = "Audio Record"
    override val safetyAudioRecordSub = "Securely record ride audio"
    override val safetySosTitle = "SOS EMERGENCY"
    override val safetySosIntro = "Hold the button below to instantly send your live location to every trusted contact on WhatsApp."
    override val safetySosHold = "HOLD TO ACTIVATE SOS"
    override val safetyCall122 = "CALL 19 NOW"
    override val safetySosStep1 = "Hold the SOS button for a second"
    override val safetySosStep2 = "We grab your precise GPS location"
    override val safetySosStep3 = "WhatsApp opens for every trusted contact, ready to send"
    override val safetyHowSosWorks = "How SOS works"
    override val safetyLiveSharingActive = "Live Sharing Active"
    override val safetyShareTripStatus = "Share Trip Status"
    override val safetyLiveSharingActiveSub = "Your live location updates automatically. Anyone with the link can follow along until you stop sharing."
    override val safetyShareTripStatusSub = "Keep your loved ones informed with a live-updating link — pick who to send it to."
    override val safetyStopSharing = "Stop Sharing"
    override val safetyShareWithFamily = "Share with Family"
    override val safetyEmergencyContacts = "Emergency Contacts"
    override val safetyAddNew = "Add New"
    override val safetyNoContacts = "No trusted contacts yet. Add at least one so SOS has someone to notify."
    override val safetyResources = "SAFETY RESOURCES"
    override val safetyReportComplaint = "Report a complaint"
    override val safetyHotline = "Emergency: 112"
    override val safetyPolicy = "Safety policy"
    override val safetyInsurance = "Insurance info"
    override val cpAddTrusted = "Add trusted contact"
    override val cpChooseFromContacts = "Choose from Contacts"
    override val cpPickFromList = "Pick from your phone's contact list"
    override val cpEnterManually = "Enter Manually"
    override val cpEnterManuallySub = "Type the name and phone number"
    override val ecTrustedContact = "Trusted contact"
    override val ecEditTitle = "Edit trusted contact"
    override val ecName = "Name"
    override val ecPhone = "Phone number"
    override val ecRelation = "Relation (optional)"
    override val ecAddContact = "Add contact"
    override val vrRecording = "Recording…"
    override val vrStopSend = "Stop & Send"
    override val vrWhoReceive = "Who should receive this recording?"
    override val vrShareElse = "Share with someone else"

    override val chatTitle = "Chat"
    override val chatInputHint = "Message…"
    override val chatTyping = "typing…"
    override val chatEmpty = "No messages yet — say hello"
    override val chatClosedTripEnded = "Chat closed — trip ended"
    override val chatVoiceMessage = "Voice message"
    override val chatPhoto = "Photo"

    override val driverNavDispatch = "Dispatch"
    override val driverNavEarnings = "Earnings"
    override val driverNavTrips = "Trips"
    override val driverNavProfile = "Profile"
    override val driverGoOnline = "GO ONLINE"
    override val driverGoOffline = "GO OFFLINE"
    override val driverOnlineStatus = "ONLINE"
    override val driverOfflineStatus = "OFFLINE"
    override val driverAvailableTrips = "Available Trips"
    override val driverStatTrips = "Trips"
    override val driverStatOnline = "Online"
    override val driverStatAccept = "Accept"
    override val driverTripsBonus: (Int, Int) -> String = { c, t -> "$c/$t trips bonus" }
    override val driverAccept = "Accept"
    override val driverAccepting = "Accepting…"
    override val driverSkip = "Skip"
    override val driverHeadToPickup = "Head to pickup"
    override val driverNavigateToPickup = "Navigate to Pickup"
    override val driverArrivedAtPickup = "Arrived at pickup"
    override val driverStartTrip = "Start Trip"
    override val driverEnterPin = "Enter the rider's 4-digit PIN to start"
    override val driverTripInProgress = "Trip in progress"
    override val driverNavigateToDest = "Navigate to Destination"
    override val driverCompleteTrip = "Complete trip"
    override val driverRateRider = "Rate your rider"
    override val driverEarningsTitle = "Earnings"
    override val driverAvailableBalance = "AVAILABLE BALANCE"
    override val driverWithdraw = "Withdraw"
    override val driverWeeklyPulse = "Weekly Pulse"
    override val driverProfileTitle = "Profile & Account"
    override val driverSwitchToRider = "Switch to Rider"
    override val driverSignOut = "SIGN OUT"
    override val driverCurrentVehicle = "CURRENT MOTORCYCLE"
    override val driverTapToAddVehicle = "Tap to add motorcycle"
    override val driverPaymentSettings = "Driver Account & Recharge"
    override val driverAccountCredit = "ACCOUNT CREDIT"
    override val driverRechargeAccount = "Recharge"
    override val driverCommissionRateBadge = "12% platform fee per cash trip"
    override val driverCollectCashLabel = "Collect Cash from Rider"
    override val driverPlatformCommission12 = "12% Platform Fee"
    override val driverNetCashKeep = "Your Net Cash (88%)"
    override val driverBalanceBlockedMsg = "Insufficient driver credit. Recharge your account to go online."
    override val driverRechargeAmountLabel = "Recharge Account Balance (MAD)"
    override val driverCommissionLedger = "Commission & Recharge Ledger"
    override val driverCashCollectedToday = "Cash Collected"
    override val safetyCheckTitle = "Identity check required"
    override val safetyCheckBody = "For everyone's safety, we need to confirm it's really you before you continue. Please take a quick selfie."
    override val safetyCheckTakeSelfie = "Take selfie"
    override val safetyCheckSubmit = "Submit"
    override val helpTitle = "Help & Support"
    override val helpHowCanWeHelp = "How can we help?"

    override val motoClassTitle = "MOTORCYCLE CLASS"
    override val motoClassSmall = "Small Moto ≤50cc"
    override val motoClassSmallSub = "Ownership title & insurance"
    override val motoClassLarge = "Large Moto >50cc"
    override val motoClassLargeSub = "License Cat. A/A1 & Carte Grise"
    override val motoDocsSectionTitle = "REQUIRED DOCUMENTS FOR THIS CLASS"
    override val motoVerificationDocsTitle = "Motorcycle Documents & Verification"
    override val motoDocProfilePhoto = "Driver Selfie & Helmet"
    override val motoDocNationalId = "National ID Card (CIN)"
    override val motoDocOwnershipCert = "Ownership Title / Invoice (≤ 50cc)"
    override val motoDocDriverLicense = "Moto License Cat. A/A1 (> 50cc)"
    override val motoDocVehicleLicense = "Carte Grise / Registration (> 50cc)"
    override val motoDocInsurance = "Valid Motorcycle Insurance"
    override val motoDocMotoPhoto = "Clear Motorcycle Photo"
    override val motoDocCriminalRecord = "Criminal Record Certificate"
    override val motoLicenseLabelSmall = "Ownership Title / Chassis No."
    override val motoLicenseLabelLarge = "Moto Driving License (Cat. A/A1)"
    override val motoPlateOptionalHint = "Plate / Local Tag (if applicable)"
    override val motoDocStatusApproved = "APPROVED"
    override val motoDocStatusPending = "PENDING"
    override val motoDocStatusRejected = "REJECTED"
    override val motoDocStatusNotUploaded = "UPLOAD"
}

private object ArabicStrings : AppStrings {
    override val appName = "TenoDrive"
    override val appTagline = "تينودرايف — رحلات الدراجات النارية فقط"
    override val actionCancel = "إلغاء"
    override val actionSave = "حفظ"
    override val actionRetry = "إعادة المحاولة"
    override val actionConfirm = "تأكيد"
    override val actionDone = "تم"
    override val actionClose = "إغلاق"
    override val actionContinue = "متابعة"

    override val roleChooseTitle = "اختر دورك"
    override val roleChooseSub = "كيف تود التنقّل بالدراجة النارية مع TenoDrive اليوم؟"
    override val roleDriver = "سائق دراجة نارية"
    override val roleDriverSub = "وصّل الركاب بدراجتك النارية وحقّق دخلًا مرنًا"
    override val roleActivePartner = "شريك دراجات"
    override val roleRider = "راكب"
    override val roleRiderSub = "احجز دراجة نارية سريعة خلال ثوانٍ"
    override val roleTerms = "بالمتابعة أنت توافق على شروط خدمة TenoDrive للدراجات النارية"

    override val authWelcomeBack = "أهلاً بعودتك"
    override val authLoginSubtitle = "سجّل الدخول إلى حسابك في TenoDrive Moto"
    override val authEmail = "البريد الإلكتروني"
    override val authEmailHint = "you@example.com"
    override val authPassword = "كلمة المرور"
    override val authPasswordHint = "أدخل كلمة المرور"
    override val authLogin = "تسجيل الدخول"
    override val authSignUp = "إنشاء حساب"
    override val authSignUpButton = "إنشاء حساب"
    override val authBecomeDriver = "انضم كسائق دراجة نارية"
    override val authNoAccountPrompt = "ليس لديك حساب؟ "
    override val authHaveAccountPrompt = "لديك حساب بالفعل؟ "
    override val authCreateAccount = "إنشاء حساب"
    override val authSignupSubtitle = "سجّل لحجز رحلات الدراجات النارية بسرعة"
    override val authFullName = "الاسم الكامل"
    override val authPhoneHint = "رقم الهاتف (06XXXXXXXX)"
    override val otpVerifyTitle = "تأكيد بريدك الإلكتروني"
    override val otpSentTo = "أرسلنا رمزًا من 6 أرقام إلى"
    override val otpVerify = "تأكيد"
    override val otpResendCode = "إعادة إرسال الرمز"
    override val otpNewCodeSent = "تم إرسال رمز جديد إلى بريدك الإلكتروني."
    override val dsuTitle = "تسجيل سائق دراجة نارية"
    override val dsuYourDetails = "بياناتك الشخصية"
    override val dsuLicenseVehicle = "فئة الدراجة النارية والوثائق"
    override val dsuLicenseNumber = "رقم الرخصة / شهادة الملكية"
    override val dsuMake = "الماركة"
    override val dsuModel = "الموديل"
    override val dsuColor = "اللون"
    override val dsuYear = "السنة"
    override val dsuPlate = "رقم اللوحة / الترقيم"
    override val dsuCreateAccount = "إنشاء حساب سائق دراجة"
    override val demoModeLabel = "تجربة سريعة (بيانات المغرب)"
    override val demoTryRider = "دخول كراكب"
    override val demoTryDriver = "دخول كسائق دراجة"
    override val demoCredentialsHint = "جرّب TenoDrive Moto فورًا برحلات الدراجات النارية في الدار البيضاء ودفع نقدي وعمولة 12%."

    override val homeGreeting: (String) -> String = { name -> "أهلاً يا $name!" }
    override val homeGuestName = "صديقي"
    override val homeWhereToGo = "إلى أين تريد الذهاب؟"
    override val homeEnterDestination = "أدخل الوجهة"
    override val homeSavedHome = "المنزل"
    override val homeSetHomeAddress = "حدّد عنوان المنزل"
    override val homeSavedWork = "العمل"
    override val homeSetWorkAddress = "حدّد عنوان العمل"
    override val homeRating: (String) -> String = { r -> "التقييم $r" }
    override val searchWhereTo = "إلى أين؟"
    override val searchSetHomeAddress = "تحديد عنوان المنزل"
    override val searchSetWorkAddress = "تحديد عنوان العمل"
    override val searchHint = "ابحث عن أماكن في المغرب…"
    override val searchPickOnMap = "اختر على الخريطة"
    override val searchPickOnMapSubtitle = "اضغط لتحديد الموقع بدقة على الخريطة"
    override val searchSavedPlaces = "الأماكن المحفوظة"
    override val searchPrompt = "ابحث عن مدينة أو شارع أو معلم في المغرب."
    override val pinnedLocation = "موقع محدد"
    override val pickDestinationTitle = "اختر الوجهة"
    override val pickConfirmLocation = "تأكيد الموقع"
    override val pickTapToPick = "اضغط على الخريطة للاختيار"
    override val bookingConfirmRequest = "تأكيد وطلب الدراجة"
    override val bookingEstimatedFare = "الأجرة التقديرية"
    override val bookingCurrentPickup = "موقعك الحالي عبر GPS"
    override val bookingMiniCar = "دراجة ≤50cc"
    override val bookingEco = "اقتصادية"
    override val bookingRideMeta = "على بعد دقيقتين · خوذة مجانية"
    override val rideTierGo = "دراجة ≤50cc"
    override val rideTierGoSub = "دراجة صغيرة · خوذة"
    override val rideTierComfort = "دراجة +125cc"
    override val rideTierComfortSub = "دراجة كبيرة · سريعة"
    override val rideTierXl = "ماكسي سكوتر"
    override val rideTierXlSub = "راحة إضافية · خوذة"
    override val paymentMethodLabel = "الدفع"
    override val paymentCash = "نقدًا"
    override val paymentWallet = "المحفظة"
    override val paymentCard = "بطاقة"
    override val paymentCashToDriver = "الدفع نقدًا للسائق"
    override val paymentCashPolicyTitle = "الدفع نقدًا عند الوصول"
    override val paymentCashPolicyBody = "في TenoDrive يدفع الراكب الأجرة نقدًا مباشرة للسائق عند نهاية كل رحلة، دون الحاجة لبطاقة بنكية."
    override val promoCodeLabel = "كود خصم"
    override val promoCodeHint = "أدخل الكود (مثل TENO20)"
    override val promoApply = "تطبيق"
    override val promoApplied: (Int) -> String = { pct -> "تم تطبيق خصم $pct%" }
    override val promoInvalid = "كود غير صالح. جرّب TENO20 أو WELCOME10"
    override val saveLocationTitle = "حفظ هذا المكان؟"
    override val saveLocationOther = "أخرى"
    override val saveLocationLabelHint = "التسمية (مثل: النادي، منزل العائلة)"
    override val saveLocationSkip = "تخطّي"
    override val savedEmptyTitle = "لا توجد أماكن محفوظة بعد"
    override val savedEmptyMessage = "أضف المنزل أو العمل أو أي مكان تزوره باستمرار لحجز أسرع."
    override val savedChangeLocation = "تغيير الموقع"
    override val savedRename = "إعادة تسمية"
    override val savedDelete = "حذف"
    override val savedDeleteTitle = "حذف المكان؟"
    override val savedRenameTitle = "إعادة تسمية المكان"
    override val savedLabel = "التسمية"
    override val savedAdd = "إضافة"

    override val navHome = "الرئيسية"
    override val navActivity = "النشاط"
    override val navWallet = "الدفع"
    override val navAccount = "الحساب"
    override val drawerPayments = "المدفوعات"
    override val drawerNotifications = "الإشعارات"
    override val drawerAccount = "الحساب"
    override val drawerTripHistory = "سجل الرحلات"
    override val drawerSettings = "الإعدادات"
    override val drawerBecomeDriver = "كن سائقًا"
    override val drawerHelpSupport = "المساعدة والدعم"
    override val drawerEarnWithUs = "اربح معنا عبر TenoDrive"
    override val drawerNew = "جديد"
    override val drawerSafetyCenter = "مركز الأمان"
    override val drawerSafetyServices = "خدمات الأمان"
    override val drawerCallEmergencyContacts = "الاتصال بجهات الطوارئ"
    override val drawerCall122 = "اتصل بـ 19"
    override val drawerSafetySupport = "دعم الأمان"

    override val tripLookingForDriver = "جارٍ البحث عن سائق TenoDrive…"
    override val tripDriverOnWay = "السائق في الطريق إليك"
    override val tripDriverArrived = "وصل السائق — في انتظارك"
    override val tripOnTheWay = "في الطريق إلى وجهتك"
    override val tripCompleted = "اكتملت الرحلة"
    override val tripCancelled = "أُلغيت الرحلة"
    override val tripPickup = "الانطلاق"
    override val tripDestination = "الوجهة"
    override val tripDriver = "السائق"
    override val tripSharePin = "شارك هذا الرمز مع السائق"
    override val tripCancelRequest = "إلغاء الطلب"
    override val tripCancelTrip = "إلغاء الرحلة"
    override val tripCancelTripQ = "إلغاء الرحلة؟"
    override val tripCancelConfirmBody = "هل أنت متأكد من رغبتك في إلغاء هذه الرحلة؟"
    override val tripNoKeepIt = "لا، احتفظ بها"
    override val tripYesCancel = "نعم، إلغاء"
    override val tripRateYourDriver = "قيّم السائق"
    override val tripAddComment = "أضف تعليقًا (اختياري)"
    override val tripSubmitRating = "إرسال التقييم"
    override val tripThanksFeedback = "شكرًا لمشاركتنا رأيك!"
    override val tripBackToHome = "العودة للرئيسية"

    override val historyTitle = "سجل الرحلات"
    override val historyRecentTrips = "الرحلات الأخيرة"
    override val historyEmptyTitle = "لا توجد رحلات بعد"
    override val historyEmptyMessage = "ستظهر رحلاتك المكتملة هنا. احجز أول رحلة لك عبر TenoDrive الآن!"
    override val tdTitle = "تفاصيل الرحلة"
    override val tdCompleted = "مكتملة"
    override val tdCancelled = "ملغاة"
    override val tdDate = "التاريخ"
    override val tdDistance = "المسافة"
    override val tdRoute = "المسار"
    override val tdDropoff = "الوجهة"
    override val tdPeople = "الأشخاص"

    override val walletTitle = "محفظة Teno"
    override val walletBalanceLabel = "الرصيد"
    override val walletRechargeBalance = "شحن الرصيد"
    override val walletRecharge = "شحن الآن"
    override val walletMobileWallet = "محفظة إلكترونية"
    override val walletCardMethod = "بطاقة بنكية"
    override val walletCustomAmount = "مبلغ مخصص (MAD)"
    override val walletInvalidAmount = "أدخل مبلغًا صحيحًا"
    override val walletRecentTransactions = "أحدث المعاملات"
    override val walletNoTransactions = "لا توجد معاملات بعد"
    override val notifInbox = "الوارد"
    override val notifEmptyTitle = "لا توجد إشعارات بعد"
    override val notifEmptyMessage = "ستظهر هنا تحديثات الرحلات والعروض وتنبيهات الأمان."
    override val notifMarkAllRead = "تحديد الكل كمقروء"

    override val profileTitle = "ملف الراكب"
    override val profileFallbackTitle = "راكب TenoDrive"
    override val profileSectionPersonal = "المعلومات الشخصية"
    override val profileEmail = "البريد الإلكتروني"
    override val profilePhone = "رقم الهاتف"
    override val profileRating = "التقييم"
    override val profileTotalTrips = "إجمالي الرحلات"
    override val editProfileTitle = "تعديل الملف الشخصي"
    override val editChangePhoto = "تغيير الصورة"
    override val editSaveChanges = "حفظ التغييرات"
    override val settingsTitle = "الإعدادات"
    override val settingsSectionPreferences = "التفضيلات"
    override val settingsSectionSavedLocations = "الأماكن المحفوظة"
    override val settingsDarkMode = "الوضع الليلي"
    override val settingsLanguage = "اللغة"
    override val settingsManageSavedPlaces = "إدارة الأماكن المحفوظة"
    override val settingsManageSavedPlacesSubtitle = "المنزل والعمل والأماكن المفضلة"
    override val settingsSignOut = "تسجيل الخروج"
    override val settingsDeleteAccount = "حذف الحساب"
    override val settingsServerUrl = "عنوان الخادم (API)"
    override val languageEnglish = "English"
    override val languageArabic = "العربية"
    override val daTitle = "حذف الحساب؟"
    override val daBody = "هذا الإجراء نهائي. سيتم حذف حسابك ورحلاتك وبياناتك ولا يمكن استرجاعها."
    override val daConfirmPassword = "أكّد كلمة المرور"
    override val daDeletePermanently = "حذف نهائي"

    override val safetyTitle = "الأمان والطوارئ"
    override val safetyQuickActions = "إجراءات سريعة"
    override val safetyCenterTitle = "مركز الأمان"
    override val safetyCenterSub = "اقرأ دليل السلامة"
    override val safetyAudioRecord = "تسجيل صوتي"
    override val safetyAudioRecordSub = "سجّل صوت الرحلة بأمان"
    override val safetySosTitle = "استغاثة طوارئ SOS"
    override val safetySosIntro = "اضغط مطولًا على الزر بالأسفل لإرسال موقعك المباشر فورًا إلى جهات الطوارئ عبر واتساب."
    override val safetySosHold = "اضغط مطولًا لتفعيل الاستغاثة"
    override val safetyCall122 = "اتصل بـ 19 الآن"
    override val safetySosStep1 = "اضغط زر الاستغاثة لثانية واحدة"
    override val safetySosStep2 = "نلتقط موقعك الدقيق عبر GPS"
    override val safetySosStep3 = "يفتح واتساب لكل جهة موثوقة جاهزًا للإرسال"
    override val safetyHowSosWorks = "كيف تعمل الاستغاثة"
    override val safetyLiveSharingActive = "المشاركة المباشرة مفعّلة"
    override val safetyShareTripStatus = "مشاركة حالة الرحلة"
    override val safetyLiveSharingActiveSub = "يتحدّث موقعك المباشر تلقائيًا. يمكن لأي شخص لديه الرابط متابعتك حتى إيقاف المشاركة."
    override val safetyShareTripStatusSub = "أبقِ عائلتك على اطلاع برابط مباشر لحالة رحلتك."
    override val safetyStopSharing = "إيقاف المشاركة"
    override val safetyShareWithFamily = "مشاركة مع العائلة"
    override val safetyEmergencyContacts = "جهات اتصال الطوارئ"
    override val safetyAddNew = "إضافة جديد"
    override val safetyNoContacts = "لا توجد جهات موثوقة بعد. أضف جهة واحدة على الأقل لاستخدام ميزة الطوارئ."
    override val safetyResources = "موارد الأمان"
    override val safetyReportComplaint = "تقديم شكوى"
    override val safetyHotline = "خط الطوارئ: 112"
    override val safetyPolicy = "سياسة الأمان"
    override val safetyInsurance = "معلومات التأمين"
    override val cpAddTrusted = "إضافة جهة موثوقة"
    override val cpChooseFromContacts = "اختيار من جهات الاتصال"
    override val cpPickFromList = "اختر من قائمة جهات الاتصال في هاتفك"
    override val cpEnterManually = "إدخال يدوي"
    override val cpEnterManuallySub = "أدخل الاسم ورقم الهاتف"
    override val ecTrustedContact = "جهة موثوقة"
    override val ecEditTitle = "تعديل جهة موثوقة"
    override val ecName = "الاسم"
    override val ecPhone = "رقم الهاتف"
    override val ecRelation = "صلة القرابة (اختياري)"
    override val ecAddContact = "إضافة جهة"
    override val vrRecording = "جارٍ التسجيل…"
    override val vrStopSend = "إيقاف وإرسال"
    override val vrWhoReceive = "من يستلم هذا التسجيل؟"
    override val vrShareElse = "مشاركة مع شخص آخر"

    override val chatTitle = "المحادثة"
    override val chatInputHint = "اكتب رسالة…"
    override val chatTyping = "يكتب الآن…"
    override val chatEmpty = "لا توجد رسائل بعد — ابدأ المحادثة"
    override val chatClosedTripEnded = "أُغلقت المحادثة — انتهت الرحلة"
    override val chatVoiceMessage = "رسالة صوتية"
    override val chatPhoto = "صورة"

    override val driverNavDispatch = "الطلبات"
    override val driverNavEarnings = "الأرباح"
    override val driverNavTrips = "الرحلات"
    override val driverNavProfile = "الحساب"
    override val driverGoOnline = "ابدأ العمل"
    override val driverGoOffline = "إيقاف العمل"
    override val driverOnlineStatus = "متصل"
    override val driverOfflineStatus = "غير متصل"
    override val driverAvailableTrips = "الرحلات المتاحة"
    override val driverStatTrips = "الرحلات"
    override val driverStatOnline = "ساعات العمل"
    override val driverStatAccept = "القبول"
    override val driverTripsBonus: (Int, Int) -> String = { c, t -> "مكافأة $c/$t رحلة" }
    override val driverAccept = "قبول"
    override val driverAccepting = "جارٍ القبول…"
    override val driverSkip = "تخطّي"
    override val driverHeadToPickup = "توجه لنقطة الانطلاق"
    override val driverNavigateToPickup = "التوجيه لنقطة الانطلاق"
    override val driverArrivedAtPickup = "وصلت لنقطة الانطلاق"
    override val driverStartTrip = "بدء الرحلة"
    override val driverEnterPin = "أدخل رمز PIN المكون من ٤ أرقام من الراكب"
    override val driverTripInProgress = "الرحلة جارية"
    override val driverNavigateToDest = "التوجيه للوجهة"
    override val driverCompleteTrip = "إنهاء الرحلة"
    override val driverRateRider = "قيّم الراكب"
    override val driverEarningsTitle = "الأرباح"
    override val driverAvailableBalance = "الرصيد المتاح"
    override val driverWithdraw = "سحب"
    override val driverWeeklyPulse = "الأداء الأسبوعي"
    override val driverProfileTitle = "الحساب والملف الشخصي"
    override val driverSwitchToRider = "التبديل لحساب الراكب"
    override val driverSignOut = "تسجيل الخروج"
    override val driverCurrentVehicle = "الدراجة النارية الحالية"
    override val driverTapToAddVehicle = "اضغط لإضافة دراجة نارية"
    override val driverPaymentSettings = "شحن رصيد السائق والعمولة"
    override val driverAccountCredit = "رصيد حساب السائق"
    override val driverRechargeAccount = "شحن الحساب"
    override val driverCommissionRateBadge = "عمولة المنصة 12% تُخصم من رصيدك لكل رحلة"
    override val driverCollectCashLabel = "استلم نقدًا من الراكب"
    override val driverPlatformCommission12 = "عمولة المنصة (12%)"
    override val driverNetCashKeep = "صافي أرباحك النقدية (88%)"
    override val driverBalanceBlockedMsg = "رصيد حسابك غير كافٍ. اشحن حسابك لبدء العمل واستقبال الرحلات."
    override val driverRechargeAmountLabel = "مبلغ شحن الحساب (MAD)"
    override val driverCommissionLedger = "سجل العمولات والشحن"
    override val driverCashCollectedToday = "التحصيل النقدي"
    override val safetyCheckTitle = "مطلوب التحقق من الهوية"
    override val safetyCheckBody = "من أجل سلامة الجميع، نحتاج للتحقق من هويتك قبل المتابعة. يرجى التقاط صورة سيلفي سريعة مع الخوذة."
    override val safetyCheckTakeSelfie = "التقاط سيلفي"
    override val safetyCheckSubmit = "إرسال"
    override val helpTitle = "المساعدة والدعم"
    override val helpHowCanWeHelp = "كيف يمكننا مساعدتك؟"

    override val motoClassTitle = "فئة الدراجة النارية"
    override val motoClassSmall = "دراجة صغيرة ≤ 50cc"
    override val motoClassSmallSub = "شهادة الملكية والتأمين"
    override val motoClassLarge = "دراجة كبيرة > 50cc"
    override val motoClassLargeSub = "رخصة A/A1 والبطاقة الرمادية"
    override val motoDocsSectionTitle = "الوثائق المطلوبة لهذه الفئة"
    override val motoVerificationDocsTitle = "وثائق الدراجة النارية والتحقق"
    override val motoDocProfilePhoto = "صورة السائق مع الخوذة"
    override val motoDocNationalId = "البطاقة الوطنية للتعريف (CIN)"
    override val motoDocOwnershipCert = "شهادة الملكية / فاتورة الشراء (≤ 50cc)"
    override val motoDocDriverLicense = "رخصة السياقة صنف A/A1 (> 50cc)"
    override val motoDocVehicleLicense = "البطاقة الرمادية للدراجة (> 50cc)"
    override val motoDocInsurance = "تأمين الدراجة النارية ساري المفعول"
    override val motoDocMotoPhoto = "صورة واضحة للدراجة النارية"
    override val motoDocCriminalRecord = "شهادة السجل العدلي (حسن السيرة)"
    override val motoLicenseLabelSmall = "رقم شهادة الملكية / الهيكل (≤ 50cc)"
    override val motoLicenseLabelLarge = "رقم رخصة السياقة (صنف A/A1)"
    override val motoPlateOptionalHint = "رقم اللوحة أو الترقيم (إن وجد)"
    override val motoDocStatusApproved = "مقبول"
    override val motoDocStatusPending = "قيد المراجعة"
    override val motoDocStatusRejected = "مرفوض"
    override val motoDocStatusNotUploaded = "رفع"
}

fun stringsFor(locale: AppLocale): AppStrings =
    if (locale == AppLocale.AR) ArabicStrings else EnglishStrings

val LocalAppStrings = staticCompositionLocalOf<AppStrings> { EnglishStrings }

val strings: AppStrings
    @Composable
    @ReadOnlyComposable
    get() = LocalAppStrings.current
