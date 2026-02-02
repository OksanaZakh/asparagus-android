package com.catering.asparagus.data.repository;

import com.catering.asparagus.data.local.TokenStorage;
import com.catering.asparagus.data.remote.ApiService;
import com.catering.asparagus.domain.models.*;
import com.catering.asparagus.domain.repository.AuthRepository;
import com.catering.asparagus.domain.repository.SessionState;
import kotlinx.coroutines.flow.StateFlow;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\u0002\u0010\bJ\u0016\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0096@\u00a2\u0006\u0002\u0010\u0014J\u000e\u0010\u0015\u001a\u00020\u0016H\u0096@\u00a2\u0006\u0002\u0010\u0017J\u000e\u0010\u0018\u001a\u00020\u0011H\u0096@\u00a2\u0006\u0002\u0010\u0017J\u000e\u0010\u0019\u001a\u00020\u001aH\u0096@\u00a2\u0006\u0002\u0010\u0017J\u000e\u0010\u001b\u001a\u00020\u001cH\u0096@\u00a2\u0006\u0002\u0010\u0017J\u0016\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u0012\u001a\u00020\u001fH\u0096@\u00a2\u0006\u0002\u0010 J\u000e\u0010!\u001a\u00020\"H\u0096@\u00a2\u0006\u0002\u0010\u0017J\u0016\u0010#\u001a\u00020\u001e2\u0006\u0010\u0012\u001a\u00020$H\u0096@\u00a2\u0006\u0002\u0010%J\b\u0010&\u001a\u00020\'H\u0002J\u0016\u0010(\u001a\u00020\u001e2\u0006\u0010\u0012\u001a\u00020)H\u0096@\u00a2\u0006\u0002\u0010*R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000b0\rX\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006+"}, d2 = {"Lcom/catering/asparagus/data/repository/AuthRepositoryImpl;", "Lcom/catering/asparagus/domain/repository/AuthRepository;", "apiService", "Lcom/catering/asparagus/data/remote/ApiService;", "tokenStorage", "Lcom/catering/asparagus/data/local/TokenStorage;", "appScope", "Lkotlinx/coroutines/CoroutineScope;", "(Lcom/catering/asparagus/data/remote/ApiService;Lcom/catering/asparagus/data/local/TokenStorage;Lkotlinx/coroutines/CoroutineScope;)V", "_sessionFlow", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/catering/asparagus/domain/repository/SessionState;", "sessionFlow", "Lkotlinx/coroutines/flow/StateFlow;", "getSessionFlow", "()Lkotlinx/coroutines/flow/StateFlow;", "createEater", "Lcom/catering/asparagus/domain/models/EatersListResponse;", "request", "Lcom/catering/asparagus/domain/models/CreateEaterRequest;", "(Lcom/catering/asparagus/domain/models/CreateEaterRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getEaterGroups", "Lcom/catering/asparagus/domain/models/EaterGroupsResponse;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getEatersList", "getProfile", "Lcom/catering/asparagus/domain/models/UserProfileResponse;", "getSchoolInfo", "Lcom/catering/asparagus/domain/models/SchoolInfoResponse;", "login", "Lcom/catering/asparagus/domain/models/AuthResponse;", "Lcom/catering/asparagus/domain/models/LoginRequest;", "(Lcom/catering/asparagus/domain/models/LoginRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "logout", "", "register", "Lcom/catering/asparagus/domain/models/RegisterRequest;", "(Lcom/catering/asparagus/domain/models/RegisterRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "requireToken", "", "verifyEmail", "Lcom/catering/asparagus/domain/models/VerifyRequest;", "(Lcom/catering/asparagus/domain/models/VerifyRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class AuthRepositoryImpl implements com.catering.asparagus.domain.repository.AuthRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.data.remote.ApiService apiService = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.data.local.TokenStorage tokenStorage = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.catering.asparagus.domain.repository.SessionState> _sessionFlow = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.catering.asparagus.domain.repository.SessionState> sessionFlow = null;
    
    public AuthRepositoryImpl(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.data.remote.ApiService apiService, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.data.local.TokenStorage tokenStorage, @org.jetbrains.annotations.NotNull()
    kotlinx.coroutines.CoroutineScope appScope) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.StateFlow<com.catering.asparagus.domain.repository.SessionState> getSessionFlow() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object register(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.RegisterRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.AuthResponse> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object login(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.LoginRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.AuthResponse> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object verifyEmail(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.VerifyRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.AuthResponse> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object logout(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object getProfile(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.UserProfileResponse> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object getSchoolInfo(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.SchoolInfoResponse> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object getEatersList(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.EatersListResponse> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object getEaterGroups(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.EaterGroupsResponse> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object createEater(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.CreateEaterRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.EatersListResponse> $completion) {
        return null;
    }
    
    private final java.lang.String requireToken() {
        return null;
    }
}