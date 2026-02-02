package com.catering.asparagus.ui.viewmodel;

import androidx.lifecycle.ViewModel;
import com.catering.asparagus.domain.models.EaterGroup;
import com.catering.asparagus.domain.models.CreateEaterRequest;
import com.catering.asparagus.domain.usecases.CreateEaterUseCase;
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase;
import dagger.hilt.android.lifecycle.HiltViewModel;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0010\u000e\n\u0002\b\n\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u001a\n\u0002\u0010\b\n\u0002\b\u0013\n\u0002\u0010\u0002\n\u0002\b\u0007\b\u0007\u0018\u00002\u00020\u0001B\u0017\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u0006\u0010J\u001a\u00020KJ\u0006\u0010L\u001a\u00020KJ\u0006\u0010M\u001a\u00020KJ\u0006\u0010N\u001a\u00020KJ\u0006\u0010O\u001a\u00020KJ\u0006\u0010P\u001a\u00020KJ\u0006\u0010Q\u001a\u00020KR+\u0010\t\u001a\u00020\b2\u0006\u0010\u0007\u001a\u00020\b8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u000e\u0010\u000f\u001a\u0004\b\n\u0010\u000b\"\u0004\b\f\u0010\rR\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R/\u0010\u0011\u001a\u0004\u0018\u00010\u00102\b\u0010\u0007\u001a\u0004\u0018\u00010\u00108F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u0016\u0010\u000f\u001a\u0004\b\u0012\u0010\u0013\"\u0004\b\u0014\u0010\u0015R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R/\u0010\u0017\u001a\u0004\u0018\u00010\u00102\b\u0010\u0007\u001a\u0004\u0018\u00010\u00108F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u001a\u0010\u000f\u001a\u0004\b\u0018\u0010\u0013\"\u0004\b\u0019\u0010\u0015R7\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u001c0\u001b2\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u001c0\u001b8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\"\u0010\u000f\u001a\u0004\b\u001e\u0010\u001f\"\u0004\b \u0010!R\u0011\u0010#\u001a\u00020\b8F\u00a2\u0006\u0006\u001a\u0004\b$\u0010\u000bR+\u0010%\u001a\u00020\b2\u0006\u0010\u0007\u001a\u00020\b8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\'\u0010\u000f\u001a\u0004\b%\u0010\u000b\"\u0004\b&\u0010\rR+\u0010(\u001a\u00020\b2\u0006\u0010\u0007\u001a\u00020\b8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b*\u0010\u000f\u001a\u0004\b(\u0010\u000b\"\u0004\b)\u0010\rR+\u0010+\u001a\u00020\u00102\u0006\u0010\u0007\u001a\u00020\u00108F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b.\u0010\u000f\u001a\u0004\b,\u0010\u0013\"\u0004\b-\u0010\u0015R/\u0010/\u001a\u0004\u0018\u00010\u00102\b\u0010\u0007\u001a\u0004\u0018\u00010\u00108F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b2\u0010\u000f\u001a\u0004\b0\u0010\u0013\"\u0004\b1\u0010\u0015R+\u00103\u001a\u00020\u00102\u0006\u0010\u0007\u001a\u00020\u00108F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b6\u0010\u000f\u001a\u0004\b4\u0010\u0013\"\u0004\b5\u0010\u0015R/\u00108\u001a\u0004\u0018\u0001072\b\u0010\u0007\u001a\u0004\u0018\u0001078F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b=\u0010\u000f\u001a\u0004\b9\u0010:\"\u0004\b;\u0010<R+\u0010>\u001a\u00020\b2\u0006\u0010\u0007\u001a\u00020\b8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bA\u0010\u000f\u001a\u0004\b?\u0010\u000b\"\u0004\b@\u0010\rR+\u0010B\u001a\u00020\u00102\u0006\u0010\u0007\u001a\u00020\u00108F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bE\u0010\u000f\u001a\u0004\bC\u0010\u0013\"\u0004\bD\u0010\u0015R/\u0010F\u001a\u0004\u0018\u00010\u00102\b\u0010\u0007\u001a\u0004\u0018\u00010\u00108F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bI\u0010\u000f\u001a\u0004\bG\u0010\u0013\"\u0004\bH\u0010\u0015\u00a8\u0006R"}, d2 = {"Lcom/catering/asparagus/ui/viewmodel/ChildOnboardingViewModel;", "Landroidx/lifecycle/ViewModel;", "getEaterGroupsUseCase", "Lcom/catering/asparagus/domain/usecases/GetEaterGroupsUseCase;", "createEaterUseCase", "Lcom/catering/asparagus/domain/usecases/CreateEaterUseCase;", "(Lcom/catering/asparagus/domain/usecases/GetEaterGroupsUseCase;Lcom/catering/asparagus/domain/usecases/CreateEaterUseCase;)V", "<set-?>", "", "bgl", "getBgl", "()Z", "setBgl", "(Z)V", "bgl$delegate", "Landroidx/compose/runtime/MutableState;", "", "errorMessage", "getErrorMessage", "()Ljava/lang/String;", "setErrorMessage", "(Ljava/lang/String;)V", "errorMessage$delegate", "groupError", "getGroupError", "setGroupError", "groupError$delegate", "", "Lcom/catering/asparagus/domain/models/EaterGroup;", "groups", "getGroups", "()Ljava/util/List;", "setGroups", "(Ljava/util/List;)V", "groups$delegate", "hasValidationErrors", "getHasValidationErrors", "isLoading", "setLoading", "isLoading$delegate", "isSubmitting", "setSubmitting", "isSubmitting$delegate", "name", "getName", "setName", "name$delegate", "nameError", "getNameError", "setNameError", "nameError$delegate", "patronymic", "getPatronymic", "setPatronymic", "patronymic$delegate", "", "selectedGroupId", "getSelectedGroupId", "()Ljava/lang/Integer;", "setSelectedGroupId", "(Ljava/lang/Integer;)V", "selectedGroupId$delegate", "showSuccessPrompt", "getShowSuccessPrompt", "setShowSuccessPrompt", "showSuccessPrompt$delegate", "surname", "getSurname", "setSurname", "surname$delegate", "surnameError", "getSurnameError", "setSurnameError", "surnameError$delegate", "createEater", "", "loadGroups", "resetForm", "validateAll", "validateGroup", "validateName", "validateSurname", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class ChildOnboardingViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase getEaterGroupsUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.CreateEaterUseCase createEaterUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState name$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState surname$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState patronymic$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState selectedGroupId$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState bgl$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState groups$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState isLoading$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState isSubmitting$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState errorMessage$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState showSuccessPrompt$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState nameError$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState surnameError$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState groupError$delegate = null;
    
    @javax.inject.Inject()
    public ChildOnboardingViewModel(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase getEaterGroupsUseCase, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.CreateEaterUseCase createEaterUseCase) {
        super();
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
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Integer getSelectedGroupId() {
        return null;
    }
    
    public final void setSelectedGroupId(@org.jetbrains.annotations.Nullable()
    java.lang.Integer p0) {
    }
    
    public final boolean getBgl() {
        return false;
    }
    
    public final void setBgl(boolean p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.catering.asparagus.domain.models.EaterGroup> getGroups() {
        return null;
    }
    
    public final void setGroups(@org.jetbrains.annotations.NotNull()
    java.util.List<com.catering.asparagus.domain.models.EaterGroup> p0) {
    }
    
    public final boolean isLoading() {
        return false;
    }
    
    public final void setLoading(boolean p0) {
    }
    
    public final boolean isSubmitting() {
        return false;
    }
    
    public final void setSubmitting(boolean p0) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getErrorMessage() {
        return null;
    }
    
    public final void setErrorMessage(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    public final boolean getShowSuccessPrompt() {
        return false;
    }
    
    public final void setShowSuccessPrompt(boolean p0) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getNameError() {
        return null;
    }
    
    public final void setNameError(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getSurnameError() {
        return null;
    }
    
    public final void setSurnameError(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getGroupError() {
        return null;
    }
    
    public final void setGroupError(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    public final void loadGroups() {
    }
    
    public final void createEater() {
    }
    
    public final void resetForm() {
    }
    
    public final void validateName() {
    }
    
    public final void validateSurname() {
    }
    
    public final void validateGroup() {
    }
    
    public final void validateAll() {
    }
    
    public final boolean getHasValidationErrors() {
        return false;
    }
}