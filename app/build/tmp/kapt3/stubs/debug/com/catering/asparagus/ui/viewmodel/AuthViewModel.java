package com.catering.asparagus.ui.viewmodel;

import androidx.lifecycle.ViewModel;
import com.catering.asparagus.domain.models.LoginRequest;
import com.catering.asparagus.domain.models.RegisterRequest;
import com.catering.asparagus.domain.models.VerifyRequest;
import com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase;
import com.catering.asparagus.domain.usecases.LoginUseCase;
import com.catering.asparagus.domain.usecases.RegisterUseCase;
import com.catering.asparagus.domain.usecases.VerifyEmailUseCase;
import com.catering.asparagus.ui.util.Validator;
import dagger.hilt.android.lifecycle.HiltViewModel;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0014\n\u0002\u0010\u000b\n\u0002\b3\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\b\u0007\u0018\u00002\u00020\u0001B\'\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u00a2\u0006\u0002\u0010\nJ\u0006\u0010T\u001a\u00020UJ\u0014\u0010V\u001a\u00020U2\f\u0010W\u001a\b\u0012\u0004\u0012\u00020U0XJ\u0006\u0010Y\u001a\u00020UJ\u0006\u0010Z\u001a\u00020UJ\u0006\u0010[\u001a\u00020UJ\u0006\u0010\\\u001a\u00020UJ\b\u0010]\u001a\u00020!H\u0002J\u0006\u0010^\u001a\u00020UJ\u001c\u0010_\u001a\u00020U2\u0006\u0010\u0014\u001a\u00020\f2\f\u0010W\u001a\b\u0012\u0004\u0012\u00020U0XR+\u0010\r\u001a\u00020\f2\u0006\u0010\u000b\u001a\u00020\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u0012\u0010\u0013\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R+\u0010\u0014\u001a\u00020\f2\u0006\u0010\u000b\u001a\u00020\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u0017\u0010\u0013\u001a\u0004\b\u0015\u0010\u000f\"\u0004\b\u0016\u0010\u0011R/\u0010\u0018\u001a\u0004\u0018\u00010\f2\b\u0010\u000b\u001a\u0004\u0018\u00010\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u001b\u0010\u0013\u001a\u0004\b\u0019\u0010\u000f\"\u0004\b\u001a\u0010\u0011R/\u0010\u001c\u001a\u0004\u0018\u00010\f2\b\u0010\u000b\u001a\u0004\u0018\u00010\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u001f\u0010\u0013\u001a\u0004\b\u001d\u0010\u000f\"\u0004\b\u001e\u0010\u0011R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0011\u0010 \u001a\u00020!8F\u00a2\u0006\u0006\u001a\u0004\b\"\u0010#R+\u0010$\u001a\u00020!2\u0006\u0010\u000b\u001a\u00020!8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\'\u0010\u0013\u001a\u0004\b$\u0010#\"\u0004\b%\u0010&R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R+\u0010(\u001a\u00020\f2\u0006\u0010\u000b\u001a\u00020\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b+\u0010\u0013\u001a\u0004\b)\u0010\u000f\"\u0004\b*\u0010\u0011R+\u0010,\u001a\u00020\f2\u0006\u0010\u000b\u001a\u00020\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b/\u0010\u0013\u001a\u0004\b-\u0010\u000f\"\u0004\b.\u0010\u0011R/\u00100\u001a\u0004\u0018\u00010\f2\b\u0010\u000b\u001a\u0004\u0018\u00010\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b3\u0010\u0013\u001a\u0004\b1\u0010\u000f\"\u0004\b2\u0010\u0011R+\u00104\u001a\u00020\f2\u0006\u0010\u000b\u001a\u00020\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b7\u0010\u0013\u001a\u0004\b5\u0010\u000f\"\u0004\b6\u0010\u0011R+\u00108\u001a\u00020\f2\u0006\u0010\u000b\u001a\u00020\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b;\u0010\u0013\u001a\u0004\b9\u0010\u000f\"\u0004\b:\u0010\u0011R/\u0010<\u001a\u0004\u0018\u00010\f2\b\u0010\u000b\u001a\u0004\u0018\u00010\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b?\u0010\u0013\u001a\u0004\b=\u0010\u000f\"\u0004\b>\u0010\u0011R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R+\u0010@\u001a\u00020\f2\u0006\u0010\u000b\u001a\u00020\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bC\u0010\u0013\u001a\u0004\bA\u0010\u000f\"\u0004\bB\u0010\u0011R+\u0010D\u001a\u00020!2\u0006\u0010\u000b\u001a\u00020!8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bG\u0010\u0013\u001a\u0004\bE\u0010#\"\u0004\bF\u0010&R+\u0010H\u001a\u00020\f2\u0006\u0010\u000b\u001a\u00020\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bK\u0010\u0013\u001a\u0004\bI\u0010\u000f\"\u0004\bJ\u0010\u0011R+\u0010L\u001a\u00020\f2\u0006\u0010\u000b\u001a\u00020\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bO\u0010\u0013\u001a\u0004\bM\u0010\u000f\"\u0004\bN\u0010\u0011R/\u0010P\u001a\u0004\u0018\u00010\f2\b\u0010\u000b\u001a\u0004\u0018\u00010\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bS\u0010\u0013\u001a\u0004\bQ\u0010\u000f\"\u0004\bR\u0010\u0011R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006`"}, d2 = {"Lcom/catering/asparagus/ui/viewmodel/AuthViewModel;", "Landroidx/lifecycle/ViewModel;", "loginUseCase", "Lcom/catering/asparagus/domain/usecases/LoginUseCase;", "registerUseCase", "Lcom/catering/asparagus/domain/usecases/RegisterUseCase;", "verifyEmailUseCase", "Lcom/catering/asparagus/domain/usecases/VerifyEmailUseCase;", "getSchoolInfoUseCase", "Lcom/catering/asparagus/domain/usecases/GetSchoolInfoUseCase;", "(Lcom/catering/asparagus/domain/usecases/LoginUseCase;Lcom/catering/asparagus/domain/usecases/RegisterUseCase;Lcom/catering/asparagus/domain/usecases/VerifyEmailUseCase;Lcom/catering/asparagus/domain/usecases/GetSchoolInfoUseCase;)V", "<set-?>", "", "code", "getCode", "()Ljava/lang/String;", "setCode", "(Ljava/lang/String;)V", "code$delegate", "Landroidx/compose/runtime/MutableState;", "email", "getEmail", "setEmail", "email$delegate", "emailError", "getEmailError", "setEmailError", "emailError$delegate", "errorMessage", "getErrorMessage", "setErrorMessage", "errorMessage$delegate", "hasValidationErrors", "", "getHasValidationErrors", "()Z", "isLoading", "setLoading", "(Z)V", "isLoading$delegate", "name", "getName", "setName", "name$delegate", "password", "getPassword", "setPassword", "password$delegate", "passwordError", "getPasswordError", "setPasswordError", "passwordError$delegate", "patronymic", "getPatronymic", "setPatronymic", "patronymic$delegate", "phone", "getPhone", "setPhone", "phone$delegate", "phoneError", "getPhoneError", "setPhoneError", "phoneError$delegate", "registrationEmail", "getRegistrationEmail", "setRegistrationEmail", "registrationEmail$delegate", "showVerification", "getShowVerification", "setShowVerification", "showVerification$delegate", "surname", "getSurname", "setSurname", "surname$delegate", "verificationCode", "getVerificationCode", "setVerificationCode", "verificationCode$delegate", "verificationCodeError", "getVerificationCodeError", "setVerificationCodeError", "verificationCodeError$delegate", "clearError", "", "login", "onSuccess", "Lkotlin/Function0;", "register", "validateEmail", "validatePassword", "validatePhone", "validateRegistration", "validateVerificationCode", "verifyEmail", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class AuthViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.LoginUseCase loginUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.RegisterUseCase registerUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.VerifyEmailUseCase verifyEmailUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase getSchoolInfoUseCase = null;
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
    com.catering.asparagus.domain.usecases.VerifyEmailUseCase verifyEmailUseCase, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase getSchoolInfoUseCase) {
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