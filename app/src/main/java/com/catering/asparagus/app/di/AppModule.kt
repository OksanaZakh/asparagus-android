package com.catering.asparagus.app.di

import android.content.Context
import com.catering.asparagus.app.BuildConfig
import com.catering.asparagus.app.data.local.SessionManager
import com.catering.asparagus.app.data.remote.ApiService
import com.catering.asparagus.app.data.repository.AsparagusRepositoryImpl
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.AuthConfig
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    fun provideSessionManager(
        @ApplicationContext context: Context,
        scope: CoroutineScope
    ): SessionManager = SessionManager(context, scope)

    @Provides
    @Singleton
    fun provideAuthConfigHolder(): AuthConfigHolder = AuthConfigHolder()

    @Provides
    @Singleton
    fun provideHttpClient(
        json: Json,
        sessionManager: SessionManager,
        authConfigHolder: AuthConfigHolder
    ): HttpClient {
        return HttpClient(Android) {
            install(ContentNegotiation) {
                json(json)
            }
            install(Auth) {
                authConfigHolder.authConfig = this
                bearer {
                    loadTokens {
                        sessionManager.getToken()?.let {
                            BearerTokens(it, "")
                        }
                    }
                    sendWithoutRequest { request ->
                        val path = request.url.pathSegments.joinToString("/")
                        !path.contains("login") &&
                        !path.contains("register") &&
                        !path.contains("verify") &&
                        !path.contains("resend-code") &&
                        !path.contains("forgot-password") &&
                        !path.contains("reset-password") &&
                        !path.contains("version")
                    }
                }
            }
            defaultRequest {
                url(BuildConfig.BASE_URL)
            }
        }
    }

    @Provides
    @Singleton
    fun provideBearerTokenClearer(authConfigHolder: AuthConfigHolder): BearerTokenClearer =
        object : BearerTokenClearer {
            override fun clearBearerToken() {
                authConfigHolder.authConfig?.providers
                    ?.filterIsInstance<BearerAuthProvider>()
                    ?.firstOrNull()
                    ?.clearToken()
            }
        }

    @Provides
    @Singleton
    fun provideApiService(
        @ApplicationContext context: Context,
        client: HttpClient
    ): ApiService = ApiService(client, BuildConfig.BASE_URL, context)

    @Provides
    @Singleton
    fun provideAsparagusRepository(
        apiService: ApiService,
        sessionManager: SessionManager,
        ioDispatcher: CoroutineDispatcher,
        bearerTokenClearer: BearerTokenClearer
    ): AsparagusRepository = AsparagusRepositoryImpl(
        apiService, sessionManager, ioDispatcher, bearerTokenClearer
    )

}

/**
 * Holds the Auth plugin config so [BearerTokenClearer] can clear the Bearer provider's cache.
 */
class AuthConfigHolder {
    var authConfig: AuthConfig? = null
}
