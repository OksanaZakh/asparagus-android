package com.catering.asparagus.data.remote;

import com.catering.asparagus.domain.models.*;
import io.ktor.client.request.*;
import io.ktor.http.ContentType;
import io.ktor.http.HttpStatusCode;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000h\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u0016\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0086@\u00a2\u0006\u0002\u0010\u000eJ\u001e\u0010\u000f\u001a\u0002H\u0010\"\u0006\b\u0000\u0010\u0010\u0018\u00012\u0006\u0010\u0011\u001a\u00020\u0005H\u0082H\u00a2\u0006\u0002\u0010\u0012J\u000e\u0010\u0013\u001a\u00020\u0014H\u0086@\u00a2\u0006\u0002\u0010\u0015J\u000e\u0010\u0016\u001a\u00020\u000bH\u0086@\u00a2\u0006\u0002\u0010\u0015J\u000e\u0010\u0017\u001a\u00020\u0018H\u0086@\u00a2\u0006\u0002\u0010\u0015J\u000e\u0010\u0019\u001a\u00020\u001aH\u0086@\u00a2\u0006\u0002\u0010\u0015J\u001e\u0010\u001b\u001a\u0002H\u0010\"\u0006\b\u0000\u0010\u0010\u0018\u00012\u0006\u0010\u001c\u001a\u00020\u001dH\u0082H\u00a2\u0006\u0002\u0010\u001eJ\u0016\u0010\u001f\u001a\u00020 2\u0006\u0010\f\u001a\u00020!H\u0086@\u00a2\u0006\u0002\u0010\"J\u000e\u0010#\u001a\u00020$H\u0086@\u00a2\u0006\u0002\u0010\u0015J(\u0010%\u001a\u0002H\u0010\"\u0006\b\u0000\u0010\u0010\u0018\u00012\u0006\u0010\u0011\u001a\u00020\u00052\b\u0010&\u001a\u0004\u0018\u00010\u0001H\u0082H\u00a2\u0006\u0002\u0010\'J\u0016\u0010(\u001a\u00020 2\u0006\u0010\f\u001a\u00020)H\u0086@\u00a2\u0006\u0002\u0010*J\u0016\u0010+\u001a\u00020 2\u0006\u0010\f\u001a\u00020,H\u0086@\u00a2\u0006\u0002\u0010-R\u000e\u0010\u0007\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006."}, d2 = {"Lcom/catering/asparagus/data/remote/ApiService;", "", "client", "Lio/ktor/client/HttpClient;", "baseUrl", "", "(Lio/ktor/client/HttpClient;Ljava/lang/String;)V", "authBaseUrl", "eatersBaseUrl", "schoolBaseUrl", "createEater", "Lcom/catering/asparagus/domain/models/EatersListResponse;", "request", "Lcom/catering/asparagus/domain/models/CreateEaterRequest;", "(Lcom/catering/asparagus/domain/models/CreateEaterRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "get", "T", "url", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getEaterGroups", "Lcom/catering/asparagus/domain/models/EaterGroupsResponse;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getEatersList", "getProfile", "Lcom/catering/asparagus/domain/models/UserProfileResponse;", "getSchoolInfo", "Lcom/catering/asparagus/domain/models/SchoolInfoResponse;", "handleResponse", "response", "Lio/ktor/client/statement/HttpResponse;", "(Lio/ktor/client/statement/HttpResponse;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "login", "Lcom/catering/asparagus/domain/models/AuthResponse;", "Lcom/catering/asparagus/domain/models/LoginRequest;", "(Lcom/catering/asparagus/domain/models/LoginRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "logout", "", "post", "body", "(Ljava/lang/String;Ljava/lang/Object;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "register", "Lcom/catering/asparagus/domain/models/RegisterRequest;", "(Lcom/catering/asparagus/domain/models/RegisterRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "verifyEmail", "Lcom/catering/asparagus/domain/models/VerifyRequest;", "(Lcom/catering/asparagus/domain/models/VerifyRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class ApiService {
    @org.jetbrains.annotations.NotNull()
    private final io.ktor.client.HttpClient client = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String baseUrl = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String authBaseUrl = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String schoolBaseUrl = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String eatersBaseUrl = null;
    
    public ApiService(@org.jetbrains.annotations.NotNull()
    io.ktor.client.HttpClient client, @org.jetbrains.annotations.NotNull()
    java.lang.String baseUrl) {
        super();
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object register(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.RegisterRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.AuthResponse> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object login(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.LoginRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.AuthResponse> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object verifyEmail(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.VerifyRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.AuthResponse> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object logout(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getProfile(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.UserProfileResponse> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getSchoolInfo(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.SchoolInfoResponse> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getEatersList(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.EatersListResponse> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getEaterGroups(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.EaterGroupsResponse> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object createEater(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.CreateEaterRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.EatersListResponse> $completion) {
        return null;
    }
}