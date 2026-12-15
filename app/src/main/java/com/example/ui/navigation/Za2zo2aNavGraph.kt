package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.core.data.Za2zo2aRepository
import com.example.core.model.UserModel
import com.example.core.model.UserRole
import com.example.features.auth.AuthViewModel
import com.example.features.auth.DriverSignupScreen
import com.example.features.auth.LoginScreen
import com.example.features.auth.RoleSelectionScreen
import com.example.features.auth.SignupScreen
import com.example.features.auth.SplashScreen
import com.example.features.auth.VerifyOtpScreen
import com.example.features.chat.ChatScreen
import com.example.features.chat.ChatViewModel
import com.example.features.driver.DriverCancelReasonScreen
import com.example.features.driver.DriverEarningsScreen
import com.example.features.driver.DriverHomeScreen
import com.example.features.driver.DriverHomeViewModel
import com.example.features.driver.DriverPaymentScreen
import com.example.features.driver.DriverProfileScreen
import com.example.features.driver.DriverTripScreen
import com.example.features.driver.DriverTripViewModel
import com.example.features.driver.DriverTripsScreen
import com.example.features.help.HelpSupportScreen
import com.example.features.history.TripDetailsScreen
import com.example.features.history.TripHistoryScreen
import com.example.features.home.HomeViewModel
import com.example.features.home.PickOnMapScreen
import com.example.features.home.RiderHomeScreen
import com.example.features.home.SavedLocationsScreen
import com.example.features.home.SearchLocationScreen
import com.example.features.notifications.NotificationsScreen
import com.example.features.profile.EditProfileScreen
import com.example.features.profile.ProfileScreen
import com.example.features.profile.SettingsScreen
import com.example.features.safety.SafetyScreen
import com.example.features.safety.SafetyViewModel
import com.example.features.trip.TripTrackingScreen
import com.example.features.trip.TripTrackingViewModel
import com.example.features.wallet.PaymentScreen
import com.example.features.wallet.PaymobWebViewScreen
import com.example.features.wallet.WalletViewModel

@Composable
fun Za2zo2aNavGraph(
    repo: Za2zo2aRepository,
    authViewModel: AuthViewModel,
    navController: NavHostController = rememberNavController()
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()
    val selectedRole by authViewModel.selectedRole.collectAsStateWithLifecycle()
    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(repo))
    val safetyViewModel: SafetyViewModel = viewModel(factory = SafetyViewModel.Factory(repo))
    val walletViewModel: WalletViewModel = viewModel(factory = WalletViewModel.Factory(repo))
    val driverHomeViewModel: DriverHomeViewModel = viewModel(factory = DriverHomeViewModel.Factory(repo))

    fun navigateForUser(user: UserModel) {
        val target: AppRoute = if (user.isDriver) AppRoute.DriverHome else AppRoute.RiderHome
        navController.navigate(target) {
            popUpTo(0) { inclusive = true }
        }
    }

    fun navigateRiderTab(tabIndex: Int) {
        val dest: AppRoute = when (tabIndex) {
            0 -> AppRoute.RiderHome
            1 -> AppRoute.RiderTrips
            2 -> AppRoute.RiderWallet
            else -> AppRoute.RiderProfile
        }
        navController.navigate(dest) {
            popUpTo(AppRoute.RiderHome) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateDriverTab(tabIndex: Int) {
        val dest: AppRoute = when (tabIndex) {
            0 -> AppRoute.DriverHome
            1 -> AppRoute.DriverEarnings
            2 -> AppRoute.DriverTrips
            else -> AppRoute.DriverProfile
        }
        navController.navigate(dest) {
            popUpTo(AppRoute.DriverHome) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoute.Splash
    ) {
        composable<AppRoute.Splash> {
            SplashScreen(
                onBootstrap = { authViewModel.bootstrapSession() },
                onNavigate = { user ->
                    val dest: AppRoute = when {
                        user == null -> AppRoute.RoleSelection
                        user.isDriver -> AppRoute.DriverHome
                        else -> AppRoute.RiderHome
                    }
                    navController.navigate(dest) {
                        popUpTo(AppRoute.Splash) { inclusive = true }
                    }
                }
            )
        }

        composable<AppRoute.RoleSelection> {
            RoleSelectionScreen(
                selectedRole = selectedRole,
                onSelectRole = { authViewModel.selectRole(it) },
                onContinue = { _ ->
                    navController.navigate(AppRoute.Login)
                },
                onEnterDemo = { role ->
                    authViewModel.enterDemoMode(role) { user ->
                        homeViewModel.refreshSavedPlaces()
                        driverHomeViewModel.loadOverview()
                        navigateForUser(user)
                    }
                }
            )
        }

        composable<AppRoute.Login> {
            LoginScreen(
                authState = authState,
                onLogin = { e, p -> authViewModel.login(e, p) },
                onEnterDemo = { role ->
                    authViewModel.enterDemoMode(role) { user ->
                        homeViewModel.refreshSavedPlaces()
                        driverHomeViewModel.loadOverview()
                        navigateForUser(user)
                    }
                },
                onAuthenticated = { user ->
                    homeViewModel.refreshSavedPlaces()
                    driverHomeViewModel.loadOverview()
                    navigateForUser(user)
                },
                onNavigateSignup = {
                    if (selectedRole == UserRole.DRIVER) {
                        navController.navigate(AppRoute.DriverSignup)
                    } else {
                        navController.navigate(AppRoute.RiderSignup)
                    }
                },
                onNavigateDriverSignup = { navController.navigate(AppRoute.DriverSignup) },
                onClearError = { authViewModel.clearError() }
            )
        }

        composable<AppRoute.RiderSignup> {
            SignupScreen(
                authState = authState,
                onBack = { navController.popBackStack() },
                onSignup = { n, ph, e, p -> authViewModel.registerRider(n, ph, e, p) },
                onOtpRequired = { uid, email ->
                    navController.navigate(AppRoute.VerifyOtp(uid, email, isDriver = false))
                },
                onNavigateLogin = { navController.popBackStack() },
                onClearError = { authViewModel.clearError() }
            )
        }

        composable<AppRoute.DriverSignup> {
            DriverSignupScreen(
                authState = authState,
                onBack = { navController.popBackStack() },
                onRegisterDriver = { n, ph, e, p, lic, v ->
                    authViewModel.registerDriver(n, ph, e, p, lic, v)
                },
                onOtpRequired = { uid, email ->
                    navController.navigate(AppRoute.VerifyOtp(uid, email, isDriver = true))
                },
                onClearError = { authViewModel.clearError() }
            )
        }

        composable<AppRoute.VerifyOtp> { entry ->
            val route = entry.toRoute<AppRoute.VerifyOtp>()
            VerifyOtpScreen(
                userId = route.userId,
                email = route.email,
                authState = authState,
                onBack = { navController.popBackStack() },
                onVerify = { uid, code -> authViewModel.verifyOtp(uid, code) },
                onResend = { uid, done -> authViewModel.resendOtp(uid, done) },
                onAuthenticated = ::navigateForUser,
                onClearError = { authViewModel.clearError() }
            )
        }

        // ── Rider Flow ───────────────────────────────────────────────────

        composable<AppRoute.RiderHome> {
            RiderHomeScreen(
                homeViewModel = homeViewModel,
                onNavigateTab = ::navigateRiderTab,
                onOpenSearch = { type -> navController.navigate(AppRoute.SearchLocation(type)) },
                onOpenPickOnMap = { target -> navController.navigate(AppRoute.PickOnMap(target)) },
                onOpenNotifications = { navController.navigate(AppRoute.Notifications) },
                onOpenSafety = { navController.navigate(AppRoute.Safety) },
                onOpenSettings = { navController.navigate(AppRoute.Settings) },
                onOpenHelpSupport = { navController.navigate(AppRoute.HelpSupport) },
                onOpenDriverSignup = {
                    authViewModel.swapToDriver(
                        onSuccess = {
                            navController.navigate(AppRoute.DriverHome) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNeedSignup = { navController.navigate(AppRoute.DriverSignup) }
                    )
                },
                onTripRequested = { tripId -> navController.navigate(AppRoute.TripTracking(tripId)) },
                onSignOut = {
                    authViewModel.logout {
                        navController.navigate(AppRoute.RoleSelection) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable<AppRoute.SearchLocation> { entry ->
            val route = entry.toRoute<AppRoute.SearchLocation>()
            SearchLocationScreen(
                type = route.type,
                homeViewModel = homeViewModel,
                onBack = { navController.popBackStack() },
                onPickOnMap = { navController.navigate(AppRoute.PickOnMap(route.type)) },
                onPlaceSelected = { navController.popBackStack() }
            )
        }

        composable<AppRoute.PickOnMap> { entry ->
            val route = entry.toRoute<AppRoute.PickOnMap>()
            PickOnMapScreen(
                target = route.target,
                homeViewModel = homeViewModel,
                onBack = { navController.popBackStack() },
                onConfirmed = {
                    navController.popBackStack(AppRoute.RiderHome, inclusive = false)
                }
            )
        }

        composable<AppRoute.SavedLocations> {
            SavedLocationsScreen(
                homeViewModel = homeViewModel,
                onBack = { navController.popBackStack() },
                onAddSavedPlace = { navController.navigate(AppRoute.PickOnMap("add_saved")) },
                onChangeLocation = { target -> navController.navigate(AppRoute.PickOnMap(target)) }
            )
        }

        composable<AppRoute.TripTracking> { entry ->
            val route = entry.toRoute<AppRoute.TripTracking>()
            val trackingVm: TripTrackingViewModel = viewModel(
                key = "track_${route.tripId}",
                factory = TripTrackingViewModel.Factory(route.tripId, repo)
            )
            TripTrackingScreen(
                viewModel = trackingVm,
                onBackHome = {
                    homeViewModel.clearDestination()
                    navController.popBackStack(AppRoute.RiderHome, inclusive = false)
                },
                onOpenChat = { id, other -> navController.navigate(AppRoute.TripChat(id, other)) },
                onOpenSafety = { navController.navigate(AppRoute.Safety) }
            )
        }

        composable<AppRoute.RiderTrips> {
            TripHistoryScreen(
                repo = repo,
                onNavigateTab = ::navigateRiderTab,
                onTripClick = { id -> navController.navigate(AppRoute.TripDetails(id)) }
            )
        }

        composable<AppRoute.TripDetails> { entry ->
            val route = entry.toRoute<AppRoute.TripDetails>()
            TripDetailsScreen(
                tripId = route.tripId,
                repo = repo,
                onBack = { navController.popBackStack() }
            )
        }

        composable<AppRoute.RiderWallet> {
            PaymentScreen(
                viewModel = walletViewModel,
                onNavigateTab = ::navigateRiderTab,
                onOpenPaymobCheckout = { url -> navController.navigate(AppRoute.PaymobCheckout(url)) }
            )
        }

        composable<AppRoute.PaymobCheckout> { entry ->
            val route = entry.toRoute<AppRoute.PaymobCheckout>()
            PaymobWebViewScreen(
                url = route.url,
                onBack = { navController.popBackStack() }
            )
        }

        composable<AppRoute.RiderProfile> {
            ProfileScreen(
                repo = repo,
                onNavigateTab = ::navigateRiderTab,
                onEditProfile = { navController.navigate(AppRoute.EditProfile) },
                onOpenSettings = { navController.navigate(AppRoute.Settings) }
            )
        }

        composable<AppRoute.EditProfile> {
            EditProfileScreen(
                repo = repo,
                onBack = { navController.popBackStack() }
            )
        }

        composable<AppRoute.Settings> {
            SettingsScreen(
                repo = repo,
                onBack = { navController.popBackStack() },
                onOpenSavedLocations = { navController.navigate(AppRoute.SavedLocations) },
                onSignedOut = {
                    navController.navigate(AppRoute.RoleSelection) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable<AppRoute.Notifications> {
            NotificationsScreen(
                repo = repo,
                onBack = { navController.popBackStack() }
            )
        }

        composable<AppRoute.Safety> {
            SafetyScreen(
                viewModel = safetyViewModel,
                onBack = { navController.popBackStack() },
                onOpenHelp = { navController.navigate(AppRoute.HelpSupport) }
            )
        }

        composable<AppRoute.TripChat> { entry ->
            val route = entry.toRoute<AppRoute.TripChat>()
            val chatVm: ChatViewModel = viewModel(
                key = "chat_${route.tripId}",
                factory = ChatViewModel.Factory(route.tripId, repo)
            )
            ChatScreen(
                otherName = route.otherName,
                viewModel = chatVm,
                onBack = { navController.popBackStack() }
            )
        }

        composable<AppRoute.HelpSupport> {
            HelpSupportScreen(onBack = { navController.popBackStack() })
        }

        // ── Driver Flow ──────────────────────────────────────────────────

        composable<AppRoute.DriverHome> {
            DriverHomeScreen(
                viewModel = driverHomeViewModel,
                onNavigateTab = ::navigateDriverTab,
                onTripAccepted = { tripId -> navController.navigate(AppRoute.DriverTrip(tripId)) },
                onOpenRecharge = { navController.navigate(AppRoute.DriverPayment) }
            )
        }

        composable<AppRoute.DriverTrip> { entry ->
            val route = entry.toRoute<AppRoute.DriverTrip>()
            val driverTripVm: DriverTripViewModel = viewModel(
                key = "drv_trip_${route.tripId}",
                factory = DriverTripViewModel.Factory(route.tripId, repo)
            )
            DriverTripScreen(
                viewModel = driverTripVm,
                onBackHome = {
                    navController.popBackStack(AppRoute.DriverHome, inclusive = false)
                },
                onOpenChat = { id, other -> navController.navigate(AppRoute.TripChat(id, other)) },
                onOpenCancelReason = { id -> navController.navigate(AppRoute.DriverCancelReason(id)) }
            )
        }

        composable<AppRoute.DriverCancelReason> { entry ->
            val route = entry.toRoute<AppRoute.DriverCancelReason>()
            val driverTripVm: DriverTripViewModel = viewModel(
                key = "drv_cancel_${route.tripId}",
                factory = DriverTripViewModel.Factory(route.tripId, repo)
            )
            DriverCancelReasonScreen(
                viewModel = driverTripVm,
                onBack = { navController.popBackStack() },
                onCancelled = {
                    navController.popBackStack(AppRoute.DriverHome, inclusive = false)
                }
            )
        }

        composable<AppRoute.DriverEarnings> {
            DriverEarningsScreen(
                repo = repo,
                onNavigateTab = ::navigateDriverTab,
                onOpenWithdraw = { navController.navigate(AppRoute.DriverPayment) }
            )
        }

        composable<AppRoute.DriverTrips> {
            DriverTripsScreen(
                repo = repo,
                onNavigateTab = ::navigateDriverTab,
                onTripClick = { id -> navController.navigate(AppRoute.TripDetails(id)) }
            )
        }

        composable<AppRoute.DriverProfile> {
            DriverProfileScreen(
                repo = repo,
                onNavigateTab = ::navigateDriverTab,
                onOpenPaymentSettings = { navController.navigate(AppRoute.DriverPayment) },
                onSwitchToRider = {
                    authViewModel.swapToRider(
                        onSuccess = {
                            navController.navigate(AppRoute.RiderHome) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onNeedLogin = {
                            navController.navigate(AppRoute.RoleSelection) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                },
                onSignedOut = {
                    navController.navigate(AppRoute.RoleSelection) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable<AppRoute.DriverPayment> {
            DriverPaymentScreen(
                repo = repo,
                onBack = { navController.popBackStack() },
                onOpenPaymobCheckout = { url -> navController.navigate(AppRoute.PaymobCheckout(url)) }
            )
        }
    }
}
