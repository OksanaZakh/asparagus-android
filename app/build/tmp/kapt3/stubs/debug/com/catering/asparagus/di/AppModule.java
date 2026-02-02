package com.catering.asparagus.di;

import android.content.Context;
import com.catering.asparagus.BuildConfig;
import com.catering.asparagus.data.local.TokenStorage;
import com.catering.asparagus.data.remote.ApiService;
import com.catering.asparagus.data.repository.AuthRepositoryImpl;
import com.catering.asparagus.domain.repository.AuthRepository;
import com.catering.asparagus.domain.usecases.*;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import io.ktor.client.engine.android.Android;
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation;
import kotlinx.coroutines.Dispatchers;
import javax.inject.Singleton;

@dagger.Module()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000x\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u00c7\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007J\b\u0010\u0007\u001a\u00020\bH\u0007J \u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\bH\u0007J\u0010\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\nH\u0007J\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0011\u001a\u00020\nH\u0007J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0011\u001a\u00020\nH\u0007J\u0010\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0011\u001a\u00020\nH\u0007J\u0010\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u0011\u001a\u00020\nH\u0007J\u0010\u0010\u001a\u001a\u00020\u00062\u0006\u0010\u001b\u001a\u00020\u001cH\u0007J\b\u0010\u001d\u001a\u00020\u001cH\u0007J\u0010\u0010\u001e\u001a\u00020\u001f2\u0006\u0010\u0011\u001a\u00020\nH\u0007J\u0010\u0010 \u001a\u00020!2\u0006\u0010\u0011\u001a\u00020\nH\u0007J\u0010\u0010\"\u001a\u00020#2\u0006\u0010\u0011\u001a\u00020\nH\u0007J\u0012\u0010$\u001a\u00020\r2\b\b\u0001\u0010%\u001a\u00020&H\u0007J\u0010\u0010\'\u001a\u00020(2\u0006\u0010\u0011\u001a\u00020\nH\u0007\u00a8\u0006)"}, d2 = {"Lcom/catering/asparagus/di/AppModule;", "", "()V", "provideApiService", "Lcom/catering/asparagus/data/remote/ApiService;", "client", "Lio/ktor/client/HttpClient;", "provideAppScope", "Lkotlinx/coroutines/CoroutineScope;", "provideAuthRepository", "Lcom/catering/asparagus/domain/repository/AuthRepository;", "apiService", "tokenStorage", "Lcom/catering/asparagus/data/local/TokenStorage;", "appScope", "provideCreateEaterUseCase", "Lcom/catering/asparagus/domain/usecases/CreateEaterUseCase;", "repo", "provideGetEaterGroupsUseCase", "Lcom/catering/asparagus/domain/usecases/GetEaterGroupsUseCase;", "provideGetEatersListUseCase", "Lcom/catering/asparagus/domain/usecases/GetEatersListUseCase;", "provideGetProfileUseCase", "Lcom/catering/asparagus/domain/usecases/GetProfileUseCase;", "provideGetSchoolInfoUseCase", "Lcom/catering/asparagus/domain/usecases/GetSchoolInfoUseCase;", "provideHttpClient", "json", "Lkotlinx/serialization/json/Json;", "provideJson", "provideLoginUseCase", "Lcom/catering/asparagus/domain/usecases/LoginUseCase;", "provideLogoutUseCase", "Lcom/catering/asparagus/domain/usecases/LogoutUseCase;", "provideRegisterUseCase", "Lcom/catering/asparagus/domain/usecases/RegisterUseCase;", "provideTokenStorage", "context", "Landroid/content/Context;", "provideVerifyEmailUseCase", "Lcom/catering/asparagus/domain/usecases/VerifyEmailUseCase;", "app_debug"})
@dagger.hilt.InstallIn(value = {dagger.hilt.components.SingletonComponent.class})
public final class AppModule {
    @org.jetbrains.annotations.NotNull()
    public static final com.catering.asparagus.di.AppModule INSTANCE = null;
    
    private AppModule() {
        super();
    }
    
    @dagger.Provides()
    @javax.inject.Singleton()
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.CoroutineScope provideAppScope() {
        return null;
    }
    
    @dagger.Provides()
    @javax.inject.Singleton()
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.serialization.json.Json provideJson() {
        return null;
    }
    
    @dagger.Provides()
    @javax.inject.Singleton()
    @org.jetbrains.annotations.NotNull()
    public final io.ktor.client.HttpClient provideHttpClient(@org.jetbrains.annotations.NotNull()
    kotlinx.serialization.json.Json json) {
        return null;
    }
    
    @dagger.Provides()
    @javax.inject.Singleton()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.data.local.TokenStorage provideTokenStorage(@dagger.hilt.android.qualifiers.ApplicationContext()
    @org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        return null;
    }
    
    @dagger.Provides()
    @javax.inject.Singleton()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.data.remote.ApiService provideApiService(@org.jetbrains.annotations.NotNull()
    io.ktor.client.HttpClient client) {
        return null;
    }
    
    @dagger.Provides()
    @javax.inject.Singleton()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.domain.repository.AuthRepository provideAuthRepository(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.data.remote.ApiService apiService, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.data.local.TokenStorage tokenStorage, @org.jetbrains.annotations.NotNull()
    kotlinx.coroutines.CoroutineScope appScope) {
        return null;
    }
    
    @dagger.Provides()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.domain.usecases.LoginUseCase provideLoginUseCase(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AuthRepository repo) {
        return null;
    }
    
    @dagger.Provides()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.domain.usecases.RegisterUseCase provideRegisterUseCase(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AuthRepository repo) {
        return null;
    }
    
    @dagger.Provides()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.domain.usecases.VerifyEmailUseCase provideVerifyEmailUseCase(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AuthRepository repo) {
        return null;
    }
    
    @dagger.Provides()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.domain.usecases.LogoutUseCase provideLogoutUseCase(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AuthRepository repo) {
        return null;
    }
    
    @dagger.Provides()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.domain.usecases.GetProfileUseCase provideGetProfileUseCase(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AuthRepository repo) {
        return null;
    }
    
    @dagger.Provides()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase provideGetSchoolInfoUseCase(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AuthRepository repo) {
        return null;
    }
    
    @dagger.Provides()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.domain.usecases.GetEatersListUseCase provideGetEatersListUseCase(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AuthRepository repo) {
        return null;
    }
    
    @dagger.Provides()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase provideGetEaterGroupsUseCase(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AuthRepository repo) {
        return null;
    }
    
    @dagger.Provides()
    @org.jetbrains.annotations.NotNull()
    public final com.catering.asparagus.domain.usecases.CreateEaterUseCase provideCreateEaterUseCase(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AuthRepository repo) {
        return null;
    }
}