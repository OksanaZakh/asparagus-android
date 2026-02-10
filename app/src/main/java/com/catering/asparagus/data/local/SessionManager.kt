package com.catering.asparagus.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.catering.asparagus.domain.repository.SessionState
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*
import java.util.Base64

private val Context.dataStore by preferencesDataStore(name = "secure_session")

class SessionManager(
    private val context: Context,
    private val scope: CoroutineScope
) {

    private val aead: Aead by lazy {
        AeadConfig.register()
        AndroidKeysetManager.Builder()
            .withSharedPref(context, "tink_keyset", "tink_prefs")
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri("android-keystore://tink_master_key")
            .build()
            .keysetHandle
            .getPrimitive(Aead::class.java)
    }

    private object Keys {
        val TOKEN = stringPreferencesKey("auth_token")
        val POLICY = stringPreferencesKey("order_policy")
        val SCHOOL = stringPreferencesKey("school_name")
        val ONBOARDING = booleanPreferencesKey("needs_onboarding")
    }

    val sessionState: StateFlow<SessionState> = context.dataStore.data
        .map { prefs ->
            SessionState(
                token = prefs[Keys.TOKEN]?.decrypt(),
                orderPolicy = prefs[Keys.POLICY]?.decrypt(),
                schoolName = prefs[Keys.SCHOOL]?.decrypt(),
                needsChildOnboarding = prefs[Keys.ONBOARDING]
            )
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = SessionState()
        )

    suspend fun getToken(): String? {
        return context.dataStore.data.map { prefs ->
            prefs[Keys.TOKEN]?.decrypt()
        }.firstOrNull()
    }

    suspend fun updateSession(
        token: String? = null,
        policy: String? = null,
        school: String? = null,
        onboarding: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            token?.let { prefs[Keys.TOKEN] = it.encrypt() }
            policy?.let { prefs[Keys.POLICY] = it.encrypt() }
            school?.let { prefs[Keys.SCHOOL] = it.encrypt() }
            onboarding?.let { prefs[Keys.ONBOARDING] = it }
        }
    }

    suspend fun clear() {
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
