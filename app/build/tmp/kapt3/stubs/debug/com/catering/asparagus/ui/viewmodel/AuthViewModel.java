package com.catering.asparagus.ui.viewmodel;

import androidx.lifecycle.ViewModel;
import com.catering.asparagus.domain.models.LoginRequest;
import com.catering.asparagus.domain.models.RegisterRequest;
import com.catering.asparagus.domain.models.VerifyRequest;
import com.catering.asparagus.domain.usecases.LoginUseCase;
import com.catering.asparagus.domain.usecases.RegisterUseCase;
import com.catering.asparagus.domain.usecases.VerifyEmailUseCase;
import com.catering.asparagus.ui.util.Validator;
import dagger.hilt.android.lifecycle.HiltViewModel;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0014\n\u0002\u0010\u000b\n\u0002\b3\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\b\u0007\u0018\u00002\u00020\u0001B\u001f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\u0002\u0010\bJ\u0006\u0010R\u001a\u00020SJ\u0014\u0010T\u001a\u00020S2\f\u0010U\u001a\b\u0012\u0004\u0012\u00020S0VJ\u0006\u0010W\u001a\u00020SJ\u0006\u0010X\u001a\u00020SJ\u0006\u0010Y\u001a\u00020SJ\u0006\u0010Z\u001a\u00020SJ\b\u0010[\u001a\u00020\u001fH\u0002J\u0006\u0010\\\u001a\u00020SJ\u001c\u0010]\u001a\u00020S2\u0006\u0010\u0012\u001a\u00020\n2\f\u0010U\u001a\b\u0012\u0004\u0012\u00020S0VR+\u0010\u000b\u001a\u00020\n2\u0006\u0010\t\u001a\u00020\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u0010\u0010\u0011\u001a\u0004\b\f\u0010\r\"\u0004\b\u000e\u0010\u000fR+\u0010\u0012\u001a\u00020\n2\u0006\u0010\t\u001a\u00020\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u0015\u0010\u0011\u001a\u0004\b\u0013\u0010\r\"\u0004\b\u0014\u0010\u000fR/\u0010\u0016\u001a\u0004\u0018\u00010\n2\b\u0010\t\u001a\u0004\u0018\u00010\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u0019\u0010\u0011\u001a\u0004\b\u0017\u0010\r\"\u0004\b\u0018\u0010\u000fR/\u0010\u001a\u001a\u0004\u0018\u00010\n2\b\u0010\t\u001a\u0004\u0018\u00010\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u001d\u0010\u0011\u001a\u0004\b\u001b\u0010\r\"\u0004\b\u001c\u0010\u000fR\u0011\u0010\u001e\u001a\u00020\u001f8F\u00a2\u0006\u0006\u001a\u0004\b \u0010!R+\u0010\"\u001a\u00020\u001f2\u0006\u0010\t\u001a\u00020\u001f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b%\u0010\u0011\u001a\u0004\b\"\u0010!\"\u0004\b#\u0010$R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R+\u0010&\u001a\u00020\n2\u0006\u0010\t\u001a\u00020\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b)\u0010\u0011\u001a\u0004\b\'\u0010\r\"\u0004\b(\u0010\u000fR+\u0010*\u001a\u00020\n2\u0006\u0010\t\u001a\u00020\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b-\u0010\u0011\u001a\u0004\b+\u0010\r\"\u0004\b,\u0010\u000fR/\u0010.\u001a\u0004\u0018\u00010\n2\b\u0010\t\u001a\u0004\u0018\u00010\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b1\u0010\u0011\u001a\u0004\b/\u0010\r\"\u0004\b0\u0010\u000fR+\u00102\u001a\u00020\n2\u0006\u0010\t\u001a\u00020\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b5\u0010\u0011\u001a\u0004\b3\u0010\r\"\u0004\b4\u0010\u000fR+\u00106\u001a\u00020\n2\u0006\u0010\t\u001a\u00020\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b9\u0010\u0011\u001a\u0004\b7\u0010\r\"\u0004\b8\u0010\u000fR/\u0010:\u001a\u0004\u0018\u00010\n2\b\u0010\t\u001a\u0004\u0018\u00010\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b=\u0010\u0011\u001a\u0004\b;\u0010\r\"\u0004\b<\u0010\u000fR\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R+\u0010>\u001a\u00020\n2\u0006\u0010\t\u001a\u00020\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bA\u0010\u0011\u001a\u0004\b?\u0010\r\"\u0004\b@\u0010\u000fR+\u0010B\u001a\u00020\u001f2\u0006\u0010\t\u001a\u00020\u001f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bE\u0010\u0011\u001a\u0004\bC\u0010!\"\u0004\bD\u0010$R+\u0010F\u001a\u00020\n2\u0006\u0010\t\u001a\u00020\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bI\u0010\u0011\u001a\u0004\bG\u0010\r\"\u0004\bH\u0010\u000fR+\u0010J\u001a\u00020\n2\u0006\u0010\t\u001a\u00020\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bM\u0010\u0011\u001a\u0004\bK\u0010\r\"\u0004\bL\u0010\u000fR/\u0010N\u001a\u0004\u0018\u00010\n2\b\u0010\t\u001a\u0004\u0018\u00010\n8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bQ\u0010\u0011\u001a\u0004\bO\u0010\r\"\u0004\bP\u0010\u000fR\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006^"}, d2 = {"Lcom/catering/asparagus/ui/viewmodel/AuthViewModel;", "Landroidx/lifecycle/ViewModel;", "loginUseCase", "Lcom/catering/asparagus/domain/usecases/LoginUseCase;", "registerUseCase", "Lcom/catering/asparagus/domain/usecases/RegisterUseCase;", "verifyEmailUseCase", "Lcom/catering/asparagus/domain/usecases/VerifyEmailUseCase;", "(Lcom/catering/asparagus/domain/usecases/LoginUseCase;Lcom/catering/asparagus/domain/usecases/RegisterUseCase;Lcom/catering/asparagus/domain/usecases/VerifyEmailUseCase;)V", "<set-?>", "", "code", "getCode", "()Ljava/lang/String;", "setCode", "(Ljava/lang/String;)V", "code$delegate", "Landroidx/compose/runtime/MutableState;", "email", "getEmail", "setEmail", "email$delegate", "emailError", "getEmailError", "setEmailError", "emailError$delegate", "errorMessage", "getErrorMessage", "setErrorMessage", "errorMessage$delegate", "hasValidationErrors", "", "getHasValidationErrors", "()Z", "isLoading", "setLoading", "(Z)V", "isLoading$delegate", "name", "getName", "setName", "name$delegate", "password", "getPassword", "setPassword", "password$delegate", "passwordError", "getPasswordError", "setPasswordError", "passwordError$delegate", "patronymic", "getPatronymic", "setPatronymic", "patronymic$delegate", "phone", "getPhone", "setPhone", "phone$delegate", "phoneError", "getPhoneError", "setPhoneError", "phoneError$delegate", "registrationEmail", "getRegistrationEmail", "setRegistrationEmail", "registrationEmail$delegate", "showVerification", "getShowVerification", "setShowVerification", "showVerification$delegate", "surname", "getSurname", "setSurname", "surname$delegate", "verificationCode", "getVerificationCode", "setVerificationCode", "verificationCode$delegate", "verificationCodeError", "getVerificationCodeError", "setVerificationCodeError", "verificationCodeError$delegate", "clearError", "", "login", "onSuccess", "Lkotlin/Function0;", "register", "validateEmail", "validatePassword", "validatePhone", "validateRegistration", "validateVerificationCode", "verifyEmail", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class AuthViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.LoginUseCase loginUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.RegisterUseCase registerUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.VerifyEmailUseCase verifyEmailUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState email$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState password$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState name$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState surname$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState patronymic$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState phone$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState code$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState verificationCode$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState isLoading$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState errorMessage$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState registrationEmail$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState showVerification$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState emailError$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState passwordError$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState phoneError$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState verificationCodeError$delegate = null;
    
    @javax.inject.Inject()
    public AuthViewModel(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.LoginUseCase loginUseCase, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.RegisterUseCase registerUseCase, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.VerifyEmailUseCase verifyEmailUseCase) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getEmail() {
        return null;
    }
    
    public final void setEmail(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getPassword() {
        return null;
    }
    
    public final void setPassword(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getName() {
        return null;
    }
    
    public final void setName(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getSurname() {
        return null;
    }
    
    public final void setSurname(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getPatronymic() {
        return null;
    }
    
    public final void setPatronymic(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getPhone() {
        return null;
    }
    
    public final void setPhone(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getCode() {
        return null;
    }
    
    public final void setCode(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getVerificationCode() {
        return null;
    }
    
    public final void setVerificationCode(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    public final boolean isLoading() {
        return false;
    }
    
    public final void setLoading(boolean p0) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getErrorMessage() {
        return null;
    }
    
    public final void setErrorMessage(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getRegistrationEmail() {
        return null;
    }
    
    public final void setRegistrationEmail(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    public final boolean getShowVerification() {
        return false;
    }
    
    public final void setShowVerification(boolean p0) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getEmailError() {
        return null;
    }
    
    public final void setEmailError(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getPasswordError() {
        return null;
    }
    
    public final void setPasswordError(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getPhoneError() {
        return null;
    }
    
    public final void setPhoneError(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getVerificationCodeError() {
        return null;
    }
    
    public final void setVerificationCodeError(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    public final void login(@org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onSuccess) {
    }
    
    public final void register() {
    }
    
    public final void verifyEmail(@org.jetbrains.annotations.NotNull()
    java.lang.String email, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onSuccess) {
    }
    
    public final void validateEmail() {
    }
    
    public final void validatePassword() {
    }
    
    public final void validatePhone() {
    }
    
    public final void validateVerificationCode() {
    }
    
    public final boolean getHasValidationErrors() {
        return false;
    }
    
    public final void clearError() {
    }
    
    private final boolean validateRegistration() {
        return false;
    }
}