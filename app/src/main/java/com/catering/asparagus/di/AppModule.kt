package com.catering.asparagus.di

import android.content.Context
import com.catering.asparagus.BuildConfig
import com.catering.asparagus.data.local.SessionManager
import com.catering.asparagus.data.remote.ApiService
import com.catering.asparagus.data.repository.AsparagusRepositoryImpl
import com.catering.asparagus.domain.repository.AsparagusRepository
import com.catering.asparagus.domain.usecases.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.AuthConfig
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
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
        scope: CoroutineScope,
        authConfigHolder: AuthConfigHolder,
        bearerTokenClearer: BearerTokenClearer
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
                        !path.contains("verify")
                    }
                }
            }
            HttpResponseValidator {
                validateResponse { response ->
                    if (response.status == HttpStatusCode.Unauthorized) {
                        scope.launch {
                            bearerTokenClearer.clearBearerToken()
                            sessionManager.clear()
                        }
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

    @Provides
    fun provideLoginUseCase(repo: AsparagusRepository) = LoginUseCase(repo)

    @Provides
    fun provideRegisterUseCase(repo: AsparagusRepository) = RegisterUseCase(repo)

    @Provides
    fun provideVerifyEmailUseCase(repo: AsparagusRepository) = VerifyEmailUseCase(repo)

    @Provides
    fun provideChangePasswordUseCase(repo: AsparagusRepository) = ChangePasswordUseCase(repo)

    @Provides
    fun provideLogoutUseCase(repo: AsparagusRepository) = LogoutUseCase(repo)

    @Provides
    fun provideGetProfileUseCase(repo: AsparagusRepository) = GetProfileUseCase(repo)

    @Provides
    fun provideGetSchoolInfoUseCase(repo: AsparagusRepository) = GetSchoolInfoUseCase(repo)

    @Provides
    fun provideGetEatersListUseCase(repo: AsparagusRepository) = GetEatersListUseCase(repo)

    @Provides
    fun provideGetEaterGroupsUseCase(repo: AsparagusRepository) = GetEaterGroupsUseCase(repo)

    @Provides
    fun provideCreateEaterUseCase(repo: AsparagusRepository) = CreateEaterUseCase(repo)

    @Provides
    fun provideUpdateEaterUseCase(repo: AsparagusRepository) = UpdateEaterUseCase(repo)

    @Provides
    fun provideDeleteEaterUseCase(repo: AsparagusRepository) = DeleteEaterUseCase(repo)

    @Provides
    fun provideUnregisterUseCase(repo: AsparagusRepository) = UnregisterUseCase(repo)

    @Provides
    fun provideGetDishGroupsUseCase(repo: AsparagusRepository) = GetDishGroupsUseCase(repo)

    @Provides
    fun provideGetMenuDatesUseCase(repo: AsparagusRepository) = GetMenuDatesUseCase(repo)

    @Provides
    fun provideGetMenuTypesUseCase(repo: AsparagusRepository) = GetMenuTypesUseCase(repo)

    @Provides
    fun provideGetDishTypesUseCase(repo: AsparagusRepository) = GetDishTypesUseCase(repo)

    @Provides
    fun provideGetDishMeasuresUseCase(repo: AsparagusRepository) = GetDishMeasuresUseCase(repo)

    @Provides
    fun provideGetMenuItemsUseCase(repo: AsparagusRepository) = GetMenuItemsUseCase(repo)

    @Provides
    fun provideGetMenuParentsUseCase(repo: AsparagusRepository) = GetMenuParentsUseCase(repo)

    @Provides
    fun provideGetMenuAdminUseCase(repo: AsparagusRepository) = GetMenuAdminUseCase(repo)

    @Provides
    fun provideGetMenuSchoolAdminUseCase(repo: AsparagusRepository) = GetMenuSchoolAdminUseCase(repo)

    @Provides
    fun provideGetTablewareUseCase(repo: AsparagusRepository) = GetTablewareUseCase(repo)

    @Provides
    fun provideGetParentsBalanceUseCase(repo: AsparagusRepository) = GetParentsBalanceUseCase(repo)

    @Provides
    fun provideGetStatOrdersUseCase(repo: AsparagusRepository) = GetStatOrdersUseCase(repo)

    @Provides
    fun provideGetAccountActionsUseCase(repo: AsparagusRepository) = GetAccountActionsUseCase(repo)

    @Provides
    fun provideGetActsUseCase(repo: AsparagusRepository) = GetActsUseCase(repo)

    @Provides
    fun provideGetInvoicesUseCase(repo: AsparagusRepository) = GetInvoicesUseCase(repo)

    @Provides
    fun provideGetMenuDocumentsUseCase(repo: AsparagusRepository) = GetMenuDocumentsUseCase(repo)

    @Provides
    fun provideInitLiqPayPaymentUseCase(repo: AsparagusRepository) = InitLiqPayPaymentUseCase(repo)

    @Provides
    fun provideGetLiqPayPaymentStatusUseCase(repo: AsparagusRepository) = GetLiqPayPaymentStatusUseCase(repo)
}

/**
 * Holds the Auth plugin config so [BearerTokenClearer] can clear the Bearer provider's cache.
 */
class AuthConfigHolder {
    var authConfig: AuthConfig? = null
}
