package com.catering.asparagus.ui.viewmodel;

import androidx.lifecycle.ViewModel;
import com.catering.asparagus.domain.models.Eater;
import com.catering.asparagus.domain.models.EaterGroup;
import com.catering.asparagus.domain.models.UserProfile;
import com.catering.asparagus.domain.repository.AsparagusRepository;
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase;
import com.catering.asparagus.domain.usecases.GetEatersListUseCase;
import com.catering.asparagus.domain.usecases.GetProfileUseCase;
import com.catering.asparagus.domain.usecases.LogoutUseCase;
import dagger.hilt.android.lifecycle.HiltViewModel;
import java.time.LocalDateTime;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000l\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000b\n\u0002\b\t\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u0001B/\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u00a2\u0006\u0002\u0010\fJ\u000e\u0010>\u001a\u00020\u00172\u0006\u0010?\u001a\u000200J\u0006\u0010@\u001a\u00020AJ\u0006\u0010B\u001a\u00020AR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R7\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000e2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000e8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u0015\u0010\u0016\u001a\u0004\b\u0011\u0010\u0012\"\u0004\b\u0013\u0010\u0014R/\u0010\u0018\u001a\u0004\u0018\u00010\u00172\b\u0010\r\u001a\u0004\u0018\u00010\u00178F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\u001d\u0010\u0016\u001a\u0004\b\u0019\u0010\u001a\"\u0004\b\u001b\u0010\u001cR\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R7\u0010\u001f\u001a\b\u0012\u0004\u0012\u00020\u001e0\u000e2\f\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u001e0\u000e8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b\"\u0010\u0016\u001a\u0004\b \u0010\u0012\"\u0004\b!\u0010\u0014R\u0011\u0010#\u001a\u00020$8F\u00a2\u0006\u0006\u001a\u0004\b#\u0010%R+\u0010&\u001a\u00020$2\u0006\u0010\r\u001a\u00020$8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b)\u0010\u0016\u001a\u0004\b&\u0010%\"\u0004\b\'\u0010(R+\u0010*\u001a\u00020$2\u0006\u0010\r\u001a\u00020$8F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b,\u0010\u0016\u001a\u0004\b*\u0010%\"\u0004\b+\u0010(R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010-\u001a\b\u0012\u0004\u0012\u00020.0\u000e8F\u00a2\u0006\u0006\u001a\u0004\b/\u0010\u0012R+\u00101\u001a\u0002002\u0006\u0010\r\u001a\u0002008F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b6\u0010\u0016\u001a\u0004\b2\u00103\"\u0004\b4\u00105R/\u00108\u001a\u0004\u0018\u0001072\b\u0010\r\u001a\u0004\u0018\u0001078F@FX\u0086\u008e\u0002\u00a2\u0006\u0012\n\u0004\b=\u0010\u0016\u001a\u0004\b9\u0010:\"\u0004\b;\u0010<\u00a8\u0006C"}, d2 = {"Lcom/catering/asparagus/ui/viewmodel/ProfileViewModel;", "Landroidx/lifecycle/ViewModel;", "asparagusRepository", "Lcom/catering/asparagus/domain/repository/AsparagusRepository;", "getProfileUseCase", "Lcom/catering/asparagus/domain/usecases/GetProfileUseCase;", "getEatersListUseCase", "Lcom/catering/asparagus/domain/usecases/GetEatersListUseCase;", "getEaterGroupsUseCase", "Lcom/catering/asparagus/domain/usecases/GetEaterGroupsUseCase;", "logoutUseCase", "Lcom/catering/asparagus/domain/usecases/LogoutUseCase;", "(Lcom/catering/asparagus/domain/repository/AsparagusRepository;Lcom/catering/asparagus/domain/usecases/GetProfileUseCase;Lcom/catering/asparagus/domain/usecases/GetEatersListUseCase;Lcom/catering/asparagus/domain/usecases/GetEaterGroupsUseCase;Lcom/catering/asparagus/domain/usecases/LogoutUseCase;)V", "<set-?>", "", "Lcom/catering/asparagus/domain/models/Eater;", "eaters", "getEaters", "()Ljava/util/List;", "setEaters", "(Ljava/util/List;)V", "eaters$delegate", "Landroidx/compose/runtime/MutableState;", "", "errorMessage", "getErrorMessage", "()Ljava/lang/String;", "setErrorMessage", "(Ljava/lang/String;)V", "errorMessage$delegate", "Lcom/catering/asparagus/domain/models/EaterGroup;", "groups", "getGroups", "setGroups", "groups$delegate", "isAdmin", "", "()Z", "isLoading", "setLoading", "(Z)V", "isLoading$delegate", "isLogoutLoading", "setLogoutLoading", "isLogoutLoading$delegate", "transactions", "Lcom/catering/asparagus/ui/viewmodel/Transaction;", "getTransactions", "", "unreadMessagesCount", "getUnreadMessagesCount", "()I", "setUnreadMessagesCount", "(I)V", "unreadMessagesCount$delegate", "Lcom/catering/asparagus/domain/models/UserProfile;", "userProfile", "getUserProfile", "()Lcom/catering/asparagus/domain/models/UserProfile;", "setUserProfile", "(Lcom/catering/asparagus/domain/models/UserProfile;)V", "userProfile$delegate", "groupName", "groupId", "loadProfile", "", "logout", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class ProfileViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.repository.AsparagusRepository asparagusRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.GetProfileUseCase getProfileUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.GetEatersListUseCase getEatersListUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase getEaterGroupsUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.catering.asparagus.domain.usecases.LogoutUseCase logoutUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState userProfile$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState eaters$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState groups$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState isLoading$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState isLogoutLoading$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState errorMessage$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final androidx.compose.runtime.MutableState unreadMessagesCount$delegate = null;
    
    @javax.inject.Inject()
    public ProfileViewModel(@org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.repository.AsparagusRepository asparagusRepository, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.GetProfileUseCase getProfileUseCase, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.GetEatersListUseCase getEatersListUseCase, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase getEaterGroupsUseCase, @org.jetbrains.annotations.NotNull()
    com.catering.asparagus.domain.usecases.LogoutUseCase logoutUseCase) {
        super();
    }
    
    @org.jetbrains.annotations.Nullable()
    public final com.catering.asparagus.domain.models.UserProfile getUserProfile() {
        return null;
    }
    
    public final void setUserProfile(@org.jetbrains.annotations.Nullable()
    com.catering.asparagus.domain.models.UserProfile p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.catering.asparagus.domain.models.Eater> getEaters() {
        return null;
    }
    
    public final void setEaters(@org.jetbrains.annotations.NotNull()
    java.util.List<com.catering.asparagus.domain.models.Eater> p0) {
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
    
    public final boolean isLogoutLoading() {
        return false;
    }
    
    public final void setLogoutLoading(boolean p0) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.String getErrorMessage() {
        return null;
    }
    
    public final void setErrorMessage(@org.jetbrains.annotations.Nullable()
    java.lang.String p0) {
    }
    
    public final int getUnreadMessagesCount() {
        return 0;
    }
    
    public final void setUnreadMessagesCount(int p0) {
    }
    
    public final boolean isAdmin() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.catering.asparagus.ui.viewmodel.Transaction> getTransactions() {
        return null;
    }
    
    public final void loadProfile() {
    }
    
    public final void logout() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String groupName(int groupId) {
        return null;
    }
}