package com.catering.asparagus.domain.repository;

import com.catering.asparagus.domain.models.*;
import kotlinx.coroutines.flow.StateFlow;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J\u0016\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u00a6@\u00a2\u0006\u0002\u0010\u000bJ\u000e\u0010\f\u001a\u00020\rH\u00a6@\u00a2\u0006\u0002\u0010\u000eJ\u000e\u0010\u000f\u001a\u00020\bH\u00a6@\u00a2\u0006\u0002\u0010\u000eJ\u000e\u0010\u0010\u001a\u00020\u0011H\u00a6@\u00a2\u0006\u0002\u0010\u000eJ\u000e\u0010\u0012\u001a\u00020\u0013H\u00a6@\u00a2\u0006\u0002\u0010\u000eJ\u0016\u0010\u0014\u001a\u00020\u00152\u0006\u0010\t\u001a\u00020\u0016H\u00a6@\u00a2\u0006\u0002\u0010\u0017J\u000e\u0010\u0018\u001a\u00020\u0019H\u00a6@\u00a2\u0006\u0002\u0010\u000eJ\u0016\u0010\u001a\u001a\u00020\u00152\u0006\u0010\t\u001a\u00020\u001bH\u00a6@\u00a2\u0006\u0002\u0010\u001cJ\u0016\u0010\u001d\u001a\u00020\u00152\u0006\u0010\t\u001a\u00020\u001eH\u00a6@\u00a2\u0006\u0002\u0010\u001fR\u0018\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u0003X\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0005\u0010\u0006\u00a8\u0006 "}, d2 = {"Lcom/catering/asparagus/domain/repository/AuthRepository;", "", "sessionFlow", "Lkotlinx/coroutines/flow/StateFlow;", "Lcom/catering/asparagus/domain/repository/SessionState;", "getSessionFlow", "()Lkotlinx/coroutines/flow/StateFlow;", "createEater", "Lcom/catering/asparagus/domain/models/EatersListResponse;", "request", "Lcom/catering/asparagus/domain/models/CreateEaterRequest;", "(Lcom/catering/asparagus/domain/models/CreateEaterRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getEaterGroups", "Lcom/catering/asparagus/domain/models/EaterGroupsResponse;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getEatersList", "getProfile", "Lcom/catering/asparagus/domain/models/UserProfileResponse;", "getSchoolInfo", "Lcom/catering/asparagus/domain/models/SchoolInfoResponse;", "login", "Lcom/catering/asparagus/domain/models/AuthResponse;", "Lcom/catering/asparagus/domain/models/LoginRequest;", "(Lcom/catering/asparagus/domain/models/LoginRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "logout", "", "register", "Lcom/catering/asparagus/domain/models/RegisterRequest;", "(Lcom/catering/asparagus/domain/models/RegisterRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "verifyEmail", "Lcom/catering/asparagus/domain/models/VerifyRequest;", "(Lcom/catering/asparagus/domain/models/VerifyRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public abstract interface AuthRepository {
    
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.StateFlow<com.catering.asparagus.domain.repository.SessionState> getSessionFlow();
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object register(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.RegisterRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.AuthResponse> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object login(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.LoginRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.AuthResponse> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object verifyEmail(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.VerifyRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.AuthResponse> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object logout(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getProfile(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.UserProfileResponse> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getSchoolInfo(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.SchoolInfoResponse> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getEatersList(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.EatersListResponse> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getEaterGroups(@org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.EaterGroupsResponse> $completion);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object createEater(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.models.CreateEaterRequest request, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.catering.asparagus.domain.models.EatersListResponse> $completion);
}