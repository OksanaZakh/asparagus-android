package com.catering.asparagus.ui.viewmodel;

import androidx.lifecycle.ViewModel;
import com.catering.asparagus.domain.models.Eater;
import com.catering.asparagus.domain.models.UserProfile;
import com.catering.asparagus.domain.usecases.GetEatersListUseCase;
import com.catering.asparagus.domain.usecases.GetProfileUseCase;
import com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase;
import com.catering.asparagus.domain.repository.AsparagusRepository;
import dagger.hilt.android.lifecycle.HiltViewModel;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000^\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\t\n\u0002\u0010\u000b\n\u0002\b\u001d\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\'\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u00a2\u0006\u0002\u0010\nJ\u0006\u0010N\u001a\u00020OR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR+\u0010\u0012\u001a\u00020\u00112\u0006\u0010\u0010\u001a\u00020\u00118F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u0017\u0010\u0018\u001a\u0004\b\u0013\u0010\u0014\"\u0004\b\u0015\u0010\u0016R7\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\u00190\f2\f\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00190\f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u001e\u0010\u0018\u001a\u0004\b\u001b\u0010\u000f\"\u0004\b\u001c\u0010\u001dR/\u0010 \u001a\u0004\u0018\u00010\u001f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u001f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b%\u0010\u0018\u001a\u0004\b!\u0010\"\"\u0004\b#\u0010$R\u0011\u0010&\u001a\u00020\u001f8F\u00a2\u0006\u0006\u001a\u0004\b\'\u0010\"R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0011\u0010(\u001a\u00020)8F\u00a2\u0006\u0006\u001a\u0004\b(\u0010*R+\u0010+\u001a\u00020)2\u0006\u0010\u0010\u001a\u00020)8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b.\u0010\u0018\u001a\u0004\b+\u0010*\"\u0004\b,\u0010-R\u0011\u0010/\u001a\u00020)8F\u00a2\u0006\u0006\u001a\u0004\b/\u0010*R\u0017\u00100\u001a\b\u0012\u0004\u0012\u00020\u001f0\f\u00a2\u0006\b\n\u0000\u001a\u0004\b1\u0010\u000fR/\u00102\u001a\u0004\u0018\u00010\u001f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u001f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b5\u0010\u0018\u001a\u0004\b3\u0010\"\"\u0004\b4\u0010$R+\u00106\u001a\u00020\u001f2\u0006\u0010\u0010\u001a\u00020\u001f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b9\u0010\u0018\u001a\u0004\b7\u0010\"\"\u0004\b8\u0010$R;\u0010;\u001a\n :*\u0004\u0018\u00010\r0\r2\u000e\u0010\u0010\u001a\n :*\u0004\u0018\u00010\r0\r8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b@\u0010\u0018\u001a\u0004\b<\u0010=\"\u0004\b>\u0010?R+\u0010A\u001a\u00020\u001f2\u0006\u0010\u0010\u001a\u00020\u001f8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bD\u0010\u0018\u001a\u0004\bB\u0010\"\"\u0004\bC\u0010$R\u0011\u0010E\u001a\u00020\u001f8F\u00a2\u0006\u0006\u001a\u0004\bF\u0010\"R/\u0010H\u001a\u0004\u0018\u00010G2\b\u0010\u0010\u001a\u0004\u0018\u00010G8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\bM\u0010\u0018\u001a\u0004\bI\u0010J\"\u0004\bK\u0010L\u00a8\u0006P"}, d2 = {"Lcom/catering/asparagus/ui/viewmodel/MenuViewModel;", "Landroidx/lifecycle/ViewModel;", "asparagusRepository", "Lcom/catering/asparagus/domain/repository/AsparagusRepository;", "getProfileUseCase", "Lcom/catering/asparagus/domain/usecases/GetProfileUseCase;", "getEatersListUseCase", "Lcom/catering/asparagus/domain/usecases/GetEatersListUseCase;", "getSchoolInfoUseCase", "Lcom/catering/asparagus/domain/usecases/GetSchoolInfoUseCase;", "(Lcom/catering/asparagus/domain/repository/AsparagusRepository;Lcom/catering/asparagus/domain/usecases/GetProfileUseCase;Lcom/catering/asparagus/domain/usecases/GetEatersListUseCase;Lcom/catering/asparagus/domain/usecases/GetSchoolInfoUseCase;)V", "availableDates", "", "Ljava/time/LocalDate;", "getAvailableDates", "()Ljava/util/List;", "<set-?>", "", "balance", "getBalance", "()D", "setBalance", "(D)V", "balance$delegate", "Landroidx/compose/runtime/MutableState;", "Lcom/catering/asparagus/domain/models/Eater;", "eaters", "getEaters", "setEaters", "(Ljava/util/List;)V", "eaters$delegate", "", "errorMessage", "getErrorMessage", "()Ljava/lang/String;", "setErrorMessage", "(Ljava/lang/String;)V", "errorMessage$delegate", "fullName", "getFullName", "isAdmin", "", "()Z", "isLoading", "setLoading", "(Z)V", "isLoading$delegate", "isParent", "mealTypes", "getMealTypes", "orderPolicy", "getOrderPolicy", "setOrderPolicy", "orderPolicy$delegate", "schoolName", "getSchoolName", "setSchoolName", "schoolName$delegate", "kotlin.jvm.PlatformType", "selectedDate", "getSelectedDate", "()Ljava/time/LocalDate;", "setSelectedDate", "(Ljava/time/LocalDate;)V", "selectedDate$delegate", "selectedMealType", "getSelectedMealType", "setSelectedMealType", "selectedMealType$delegate", "userName", "getUserName", "Lcom/catering/asparagus/domain/models/UserProfile;", "userProfile", "getUserProfile", "()Lcom/catering/asparagus/domain/models/UserProfile;", "setUserProfile", "(Lcom/catering/asparagus/domain/models/UserProfile;)V", "userProfile$delegate", "loadAll", "", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class MenuViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.repository.AsparagusRepository asparagusRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.GetProfileUseCase getProfileUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.GetEatersListUseCase getEatersListUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase getSchoolInfoUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState userProfile$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState balance$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState eaters$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState isLoading$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState errorMessage$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState orderPolicy$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState schoolName$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState selectedDate$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState selectedMealType$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<java.time.LocalDate> availableDates = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<java.lang.String> mealTypes = null;
    
    @javax.inject.Inject()
    public MenuViewModel(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AsparagusRepository asparagusRepository, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.GetProfileUseCase getProfileUseCase, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.GetEatersListUseCase getEatersListUseCase, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase getSchoolInfoUseCase) {
        super();
    }
    
    @org.jetbrains.annotations.Nullable()
    public final com.catering.asparagus.domain.models.UserProfile getUserProfile() {
        return null;
    }
    
    public final void setUserProfile(@org.jetbrains.annotations.Nullable()
    com.catering.asparagus.domain.models.UserProfile p0) {
    }
    
    public final double getBalance() {
        return 0.0;
    }
    
    public final void setBalance(double p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.catering.asparagus.domain.models.Eater> getEaters() {
        return null;
    }
    
    public final void setEaters(@org.jetbrains.annotations.NotNull()
    java.util.List<com.catering.asparagus.domain.models.Eater> p0) {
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
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getOrderPolicy() {
        return null;
    }
    
    public final void setOrderPolicy(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getSchoolName() {
        return null;
    }
    
    public final void setSchoolName(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    public final java.time.LocalDate getSelectedDate() {
        return null;
    }
    
    public final void setSelectedDate(java.time.LocalDate p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getSelectedMealType() {
        return null;
    }
    
    public final void setSelectedMealType(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<java.time.LocalDate> getAvailableDates() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<java.lang.String> getMealTypes() {
        return null;
    }
    
    public final boolean isAdmin() {
        return false;
    }
    
    public final boolean isParent() {
        return false;
    }
    
    public final void loadAll() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getUserName() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getFullName() {
        return null;
    }
}