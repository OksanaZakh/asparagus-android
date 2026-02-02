package com.catering.asparagus.di

import android.content.Context
import com.catering.asparagus.BuildConfig
import com.catering.asparagus.data.local.TokenStorage
import com.catering.asparagus.data.remote.ApiService
import com.catering.asparagus.data.repository.AuthRepositoryImpl
import com.catering.asparagus.domain.repository.AuthRepository
import com.catering.asparagus.domain.usecases.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    fun provideHttpClient(json: Json, tokenStorage: TokenStorage): HttpClient {
        return HttpClient(Android) {
            install(ContentNegotiation) {
                json(json)
            }
            install(Auth) {
                bearer {
                    loadTokens {
                        // Use runBlocking here because loadTokens is suspend but we are in a non-suspend context of HttpClient config
                        // Actually Ktor's loadTokens IS suspend, so we can just call it.
                        // However, tokenFlow is a Flow, so we get the first value.
                        tokenStorage.tokenFlow.first()?.let {
                            BearerTokens(it, "")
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
    fun provideTokenStorage(@ApplicationContext context: Context): TokenStorage =
        TokenStorage(context)

    @Provides
    @Singleton
    fun provideApiService(client: HttpClient): ApiService =
        ApiService(client, BuildConfig.BASE_URL)

    @Provides
    @Singleton
    fun provideAuthRepository(
        apiService: ApiService,
        tokenStorage: TokenStorage,
        appScope: CoroutineScope
    ): AuthRepository = AuthRepositoryImpl(apiService, tokenStorage, appScope)

    @Provides
    fun provideLoginUseCase(repo: AuthRepository) = LoginUseCase(repo)

    @Provides
    fun provideRegisterUseCase(repo: AuthRepository) = RegisterUseCase(repo)

    @Provides
    fun provideVerifyEmailUseCase(repo: AuthRepository) = VerifyEmailUseCase(repo)

    @Provides
    fun provideLogoutUseCase(repo: AuthRepository) = LogoutUseCase(repo)

    @Provides
    fun provideGetProfileUseCase(repo: AuthRepository) = GetProfileUseCase(repo)

    @Provides
    fun provideGetSchoolInfoUseCase(repo: AuthRepository) = GetSchoolInfoUseCase(repo)

    @Provides
    fun provideGetEatersListUseCase(repo: AuthRepository) = GetEatersListUseCase(repo)

    @Provides
    fun provideGetEaterGroupsUseCase(repo: AuthRepository) = GetEaterGroupsUseCase(repo)

    @Provides
    fun provideCreateEaterUseCase(repo: AuthRepository) = CreateEaterUseCase(repo)
}
