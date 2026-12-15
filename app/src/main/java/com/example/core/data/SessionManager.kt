package com.example.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.core.l10n.AppLocale
import com.example.core.model.EmergencyContact
import com.example.core.model.SavedPlace
import com.example.core.model.UserModel
import com.example.core.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "za2zo2a_session")

class SessionManager(private val context: Context) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("auth_token")
        private val KEY_USER = stringPreferencesKey("auth_user")
        private val KEY_RIDER_TOKEN = stringPreferencesKey("rider_token")
        private val KEY_RIDER_USER = stringPreferencesKey("rider_user")
        private val KEY_DRIVER_TOKEN = stringPreferencesKey("driver_token")
        private val KEY_DRIVER_USER = stringPreferencesKey("driver_user")
        private val KEY_DARK_MODE = booleanPreferencesKey("dark_mode_enabled")
        private val KEY_LOCALE = stringPreferencesKey("app_locale")
        private val KEY_BASE_URL = stringPreferencesKey("api_base_url")
        private val KEY_DRIVER_ONLINE = booleanPreferencesKey("driver_is_online")
        private val KEY_DRIVER_ONLINE_SECONDS = longPreferencesKey("driver_online_seconds")
        private val KEY_DRIVER_ONLINE_DATE = stringPreferencesKey("driver_online_date")
    }

    @Volatile
    var cachedToken: String? = null
        private set

    @Volatile
    var cachedUser: UserModel? = null
        private set

    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_DARK_MODE] ?: false }
    val localeFlow: Flow<AppLocale> = context.dataStore.data.map { AppLocale.fromCode(it[KEY_LOCALE]) }
    val baseUrlFlow: Flow<String> = context.dataStore.data.map {
        it[KEY_BASE_URL]?.takeIf { url -> url.isNotBlank() } ?: BuildConfig.BASE_URL
    }
    val currentUserFlow: Flow<UserModel?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USER]?.let { raw ->
            runCatching { json.decodeFromString<UserModel>(raw) }.getOrNull()
        }
    }
    val isDriverOnlineFlow: Flow<Boolean> = context.dataStore.data.map { it[KEY_DRIVER_ONLINE] ?: false }

    suspend fun bootstrap() {
        val prefs = context.dataStore.data.first()
        cachedToken = prefs[KEY_TOKEN]
        cachedUser = prefs[KEY_USER]?.let { raw ->
            runCatching { json.decodeFromString<UserModel>(raw) }.getOrNull()
        }
    }

    suspend fun saveSession(token: String, user: UserModel) {
        cachedToken = token
        cachedUser = user
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
            val encoded = json.encodeToString(user)
            prefs[KEY_USER] = encoded
            if (user.role == UserRole.RIDER) {
                prefs[KEY_RIDER_TOKEN] = token
                prefs[KEY_RIDER_USER] = encoded
            } else {
                prefs[KEY_DRIVER_TOKEN] = token
                prefs[KEY_DRIVER_USER] = encoded
            }
        }
    }

    suspend fun updateUser(user: UserModel) {
        cachedUser = user
        context.dataStore.edit { prefs ->
            val encoded = json.encodeToString(user)
            prefs[KEY_USER] = encoded
            if (user.role == UserRole.RIDER) {
                prefs[KEY_RIDER_USER] = encoded
            } else {
                prefs[KEY_DRIVER_USER] = encoded
            }
        }
    }

    suspend fun hasRiderSession(): Boolean {
        val prefs = context.dataStore.data.first()
        return !prefs[KEY_RIDER_TOKEN].isNullOrBlank() && !prefs[KEY_RIDER_USER].isNullOrBlank()
    }

    suspend fun hasDriverSession(): Boolean {
        val prefs = context.dataStore.data.first()
        return !prefs[KEY_DRIVER_TOKEN].isNullOrBlank() && !prefs[KEY_DRIVER_USER].isNullOrBlank()
    }

    suspend fun swapToRider(): UserModel? {
        val prefs = context.dataStore.data.first()
        val token = prefs[KEY_RIDER_TOKEN] ?: return null
        val user = prefs[KEY_RIDER_USER]?.let {
            runCatching { json.decodeFromString<UserModel>(it) }.getOrNull()
        } ?: return null
        saveSession(token, user)
        return user
    }

    suspend fun swapToDriver(): UserModel? {
        val prefs = context.dataStore.data.first()
        val token = prefs[KEY_DRIVER_TOKEN] ?: return null
        val user = prefs[KEY_DRIVER_USER]?.let {
            runCatching { json.decodeFromString<UserModel>(it) }.getOrNull()
        } ?: return null
        saveSession(token, user)
        return user
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }

    suspend fun setLocale(locale: AppLocale) {
        context.dataStore.edit { it[KEY_LOCALE] = locale.code }
    }

    suspend fun setBaseUrl(url: String) {
        context.dataStore.edit { it[KEY_BASE_URL] = url.trim() }
    }

    suspend fun getSavedPlaces(userId: String): List<SavedPlace> {
        val key = stringPreferencesKey("saved_places_$userId")
        val raw = context.dataStore.data.first()[key] ?: return emptyList()
        return runCatching { json.decodeFromString<List<SavedPlace>>(raw) }.getOrDefault(emptyList())
    }

    suspend fun savePlaces(userId: String, places: List<SavedPlace>) {
        val key = stringPreferencesKey("saved_places_$userId")
        context.dataStore.edit { it[key] = json.encodeToString(places) }
    }

    suspend fun getEmergencyContacts(userId: String): List<EmergencyContact> {
        val key = stringPreferencesKey("emergency_contacts_$userId")
        val raw = context.dataStore.data.first()[key] ?: return emptyList()
        return runCatching { json.decodeFromString<List<EmergencyContact>>(raw) }.getOrDefault(emptyList())
    }

    suspend fun saveEmergencyContacts(userId: String, contacts: List<EmergencyContact>) {
        val key = stringPreferencesKey("emergency_contacts_$userId")
        context.dataStore.edit { it[key] = json.encodeToString(contacts) }
    }

    suspend fun getDriverOnline(): Boolean = context.dataStore.data.first()[KEY_DRIVER_ONLINE] ?: false

    suspend fun setDriverOnline(online: Boolean) {
        context.dataStore.edit { it[KEY_DRIVER_ONLINE] = online }
    }

    suspend fun getDriverOnlineSecondsToday(todayKey: String): Long {
        val prefs = context.dataStore.data.first()
        return if (prefs[KEY_DRIVER_ONLINE_DATE] == todayKey) {
            prefs[KEY_DRIVER_ONLINE_SECONDS] ?: 0L
        } else {
            0L
        }
    }

    suspend fun saveDriverOnlineSecondsToday(todayKey: String, seconds: Long) {
        context.dataStore.edit {
            it[KEY_DRIVER_ONLINE_DATE] = todayKey
            it[KEY_DRIVER_ONLINE_SECONDS] = seconds
        }
    }

    suspend fun clearSession() {
        cachedToken = null
        cachedUser = null
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_TOKEN)
            prefs.remove(KEY_USER)
            prefs.remove(KEY_DRIVER_ONLINE)
        }
    }
}
