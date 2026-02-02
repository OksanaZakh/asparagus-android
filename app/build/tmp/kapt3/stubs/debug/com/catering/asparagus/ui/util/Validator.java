package com.catering.asparagus.ui.util;

import android.util.Patterns;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\b\n\u0002\b\b\b\u00c7\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006J\u0010\u0010\u0007\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u0005\u001a\u00020\u0006J\u001a\u0010\b\u001a\u0004\u0018\u00010\u00062\u0006\u0010\t\u001a\u00020\u00062\b\b\u0002\u0010\n\u001a\u00020\u000bJ$\u0010\f\u001a\u0004\u0018\u00010\u00062\u0006\u0010\r\u001a\u00020\u00062\b\b\u0002\u0010\u000e\u001a\u00020\u000b2\b\b\u0002\u0010\u000f\u001a\u00020\u000bJ\u001a\u0010\u0010\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u0011\u001a\u00020\u00062\b\b\u0002\u0010\u0012\u001a\u00020\u000b\u00a8\u0006\u0013"}, d2 = {"Lcom/catering/asparagus/ui/util/Validator;", "", "()V", "isValidEmail", "", "email", "", "validateEmail", "validatePassword", "password", "minLength", "", "validatePhone", "phone", "minDigits", "maxDigits", "validateVerificationCode", "code", "requiredLength", "app_debug"})
public final class Validator {
    @org.jetbrains.annotations.NotNull()
    public static final com.catering.asparagus.ui.util.Validator INSTANCE = null;
    
    private Validator() {
        super();
    }
    
    public final boolean isValidEmail(@org.jetbrains.annotations.NotNull()
    java.lang.String email) {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String validateEmail(@org.jetbrains.annotations.NotNull()
    java.lang.String email) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String validatePassword(@org.jetbrains.annotations.NotNull()
    java.lang.String password, int minLength) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String validatePhone(@org.jetbrains.annotations.NotNull()
    java.lang.String phone, int minDigits, int maxDigits) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String validateVerificationCode(@org.jetbrains.annotations.NotNull()
    java.lang.String code, int requiredLength) {
        return null;
    }
}