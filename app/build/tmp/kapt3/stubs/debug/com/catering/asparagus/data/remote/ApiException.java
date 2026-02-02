package com.catering.asparagus.data.remote;

import com.catering.asparagus.domain.models.*;
import io.ktor.client.request.*;
import io.ktor.http.ContentType;
import io.ktor.http.HttpStatusCode;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0006\b\u0007\u0018\u00002\u00060\u0001j\u0002`\u0002B\u0015\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u00a2\u0006\u0002\u0010\u0007R\u0014\u0010\u0005\u001a\u00020\u0006X\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0003\u001a\u00020\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000b\u00a8\u0006\f"}, d2 = {"Lcom/catering/asparagus/data/remote/ApiException;", "Ljava/lang/Exception;", "Lkotlin/Exception;", "status", "Lio/ktor/http/HttpStatusCode;", "message", "", "(Lio/ktor/http/HttpStatusCode;Ljava/lang/String;)V", "getMessage", "()Ljava/lang/String;", "getStatus", "()Lio/ktor/http/HttpStatusCode;", "app_debug"})
public final class ApiException extends java.lang.Exception {
    @org.jetbrains.annotations.NotNull()
    private final io.ktor.http.HttpStatusCode status = null;
    @org.jetbrains.annotations.NotNull()
    private final java.lang.String message = null;
    
    public ApiException(@org.jetbrains.annotations.NotNull()
    io.ktor.http.HttpStatusCode status, @org.jetbrains.annotations.NotNull()
    java.lang.String message) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final io.ktor.http.HttpStatusCode getStatus() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public java.lang.String getMessage() {
        return null;
    }
}