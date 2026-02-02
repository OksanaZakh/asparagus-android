package com.catering.asparagus.ui.screens.profile;

import androidx.compose.foundation.layout.*;
import androidx.compose.material3.*;
import androidx.compose.runtime.Composable;
import androidx.compose.ui.Modifier;
import com.catering.asparagus.domain.models.Eater;
import com.catering.asparagus.domain.models.UserProfile;
import com.catering.asparagus.ui.viewmodel.ProfileViewModel;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u00008\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u001a*\u0010\u0000\u001a\u00020\u00012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\u0012\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006H\u0003\u001a\u0010\u0010\t\u001a\u00020\u00012\u0006\u0010\n\u001a\u00020\u000bH\u0003\u001a\u0010\u0010\f\u001a\u00020\u00012\u0006\u0010\r\u001a\u00020\u000eH\u0007\u001a\u0016\u0010\u000f\u001a\u00020\u00012\f\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00110\u0003H\u0003\u00a8\u0006\u0012"}, d2 = {"EatersCard", "", "eaters", "", "Lcom/catering/asparagus/domain/models/Eater;", "groupNameProvider", "Lkotlin/Function1;", "", "", "ProfileInfoCard", "profile", "Lcom/catering/asparagus/domain/models/UserProfile;", "ProfileScreen", "padding", "Landroidx/compose/foundation/layout/PaddingValues;", "TransactionsCard", "transactions", "Lcom/catering/asparagus/ui/viewmodel/Transaction;", "app_debug"})
public final class ProfileScreenKt {
    
    @androidx.compose.runtime.Composable()
    public static final void ProfileScreen(@org.jetbrains.annotations.NotNull()
    androidx.compose.foundation.layout.PaddingValues padding) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void ProfileInfoCard(com.catering.asparagus.domain.models.UserProfile profile) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void TransactionsCard(java.util.List<com.catering.asparagus.ui.viewmodel.Transaction> transactions) {
    }
    
    @androidx.compose.runtime.Composable()
    private static final void EatersCard(java.util.List<com.catering.asparagus.domain.models.Eater> eaters, kotlin.jvm.functions.Function1<? super java.lang.Integer, java.lang.String> groupNameProvider) {
    }
}