package com.catering.asparagus.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.catering.asparagus.app.domain.models.UserRole
import com.catering.asparagus.app.domain.repository.SessionState
import android.util.Log
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Base64

private val Context.dataStore by preferencesDataStore(name = "secure_session")

class SessionManager(
    private val context: Context,
    private val scope: CoroutineScope
) {

    private val aead: Aead by lazy {
        AeadConfig.register()
        try {
            buildAead()
        } catch (e: Exception) {
            Log.w("SessionManager", "Tink master key corrupted, resetting", e)
            try {
                java.security.KeyStore.getInstance("AndroidKeyStore").apply {
                    load(null)
                    deleteEntry("tink_master_key")
                }
            } catch (_: Exception) {}
            context.getSharedPreferences("tink_prefs", Context.MODE_PRIVATE)
                .edit().clear().commit()
            buildAead()
        }
    }

    private fun buildAead(): Aead =
        AndroidKeysetManager.Builder()
            .withSharedPref(context, "tink_keyset", "tink_prefs")
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri("android-keystore://tink_master_key")
            .build()
            .keysetHandle
            .getPrimitive(Aead::class.java)

    /** In-memory token so the next request after login gets the token before DataStore flow emits. */
    private val _tokenCache = MutableStateFlow<String?>(null)

    private object Keys {
        val TOKEN = stringPreferencesKey("auth_token")
        val USER_ROLE = stringPreferencesKey("user_role")
        val POLICY = stringPreferencesKey("order_policy")
        val SCHOOL = stringPreferencesKey("school_name")
        val ONBOARDING = booleanPreferencesKey("needs_onboarding")
        val VIEW_ORDERS = booleanPreferencesKey("view_orders")
    }

    val sessionState: StateFlow<SessionState> = context.dataStore.data
        .map { prefs ->
            val policyValue = prefs[Keys.POLICY]?.decrypt()
            val storedUserRole = prefs[Keys.USER_ROLE]?.decrypt()
            val userRole = storedUserRole ?: policyValue?.takeIf { UserRole.fromRaw(it) != null }
            val orderPolicy = when {
                storedUserRole != null -> policyValue
                UserRole.fromRaw(policyValue) != null -> null
                else -> policyValue
            }
            SessionState(
                token = prefs[Keys.TOKEN]?.decrypt(),
                userRole = userRole,
                orderPolicy = orderPolicy,
                schoolName = prefs[Keys.SCHOOL]?.decrypt(),
                needsChildOnboarding = prefs[Keys.ONBOARDING],
                viewOrders = prefs[Keys.VIEW_ORDERS] ?: false
            )
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = SessionState()
        )

    init {
        scope.launch {
            sessionState
                .map { it.token }
                .distinctUntilChanged()
                .collect { latestToken ->
                    _tokenCache.value = latestToken
                }
        }
    }

    suspend fun getToken(): String? {
        val cachedToken = _tokenCache.value
        if (cachedToken != null) return cachedToken

        val sessionToken = sessionState.value.token
        if (sessionToken != null) {
            _tokenCache.value = sessionToken
        }
        return sessionToken
    }

    suspend fun updateSession(
        token: String? = null,
        userRole: String? = null,
        policy: String? = null,
        school: String? = null,
        onboarding: Boolean? = null,
        viewOrders: Boolean? = null
    ) {
        if (token != null) _tokenCache.value = token
        context.dataStore.edit { prefs ->
            if (token != null) prefs[Keys.TOKEN] = token.encrypt()
            if (userRole != null) prefs[Keys.USER_ROLE] = userRole.encrypt()
            if (policy != null) prefs[Keys.POLICY] = policy.encrypt()
            if (school != null) prefs[Keys.SCHOOL] = school.encrypt()
            if (onboarding != null) prefs[Keys.ONBOARDING] = onboarding
            if (viewOrders != null) prefs[Keys.VIEW_ORDERS] = viewOrders
        }
    }

    suspend fun clear() {
        _tokenCache.value = null
        context.dataStore.edit { it.clear() }
    }

    private fun String.encrypt(): String {
        val encrypted = aead.encrypt(this.toByteArray(), null)
        return Base64.getEncoder().encodeToString(encrypted)
    }

    private fun String.decrypt(): String? = try {
        val decoded = Base64.getDecoder().decode(this)
        String(aead.decrypt(decoded, null))
    } catch (e: Exception) {
        null
    }
}
