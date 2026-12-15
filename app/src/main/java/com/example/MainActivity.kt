package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.l10n.AppLocale
import com.example.core.l10n.LocalAppStrings
import com.example.core.l10n.stringsFor
import com.example.features.auth.AuthViewModel
import com.example.ui.navigation.Za2zo2aNavGraph
import com.example.ui.theme.Za2zo2aTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repo = (application as Za2zo2aApp).container.repository
        val authViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = AuthViewModel(repo) as T
            }
        )[AuthViewModel::class.java]

        setContent {
            val darkTheme by authViewModel.darkMode.collectAsStateWithLifecycle()
            val locale by authViewModel.locale.collectAsStateWithLifecycle()
            val layoutDirection = if (locale == AppLocale.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(
                LocalAppStrings provides stringsFor(locale),
                LocalLayoutDirection provides layoutDirection
            ) {
                Za2zo2aTheme(
                    darkTheme = darkTheme,
                    locale = locale
                ) {
                    Za2zo2aNavGraph(
                        repo = repo,
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
}
