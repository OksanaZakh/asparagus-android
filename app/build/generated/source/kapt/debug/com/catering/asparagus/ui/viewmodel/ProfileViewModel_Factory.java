package com.catering.asparagus.ui.viewmodel;

import com.catering.asparagus.domain.repository.AsparagusRepository;
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase;
import com.catering.asparagus.domain.usecases.GetEatersListUseCase;
import com.catering.asparagus.domain.usecases.GetProfileUseCase;
import com.catering.asparagus.domain.usecases.LogoutUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class ProfileViewModel_Factory implements Factory<ProfileViewModel> {
  private final Provider<AsparagusRepository> asparagusRepositoryProvider;

  private final Provider<GetProfileUseCase> getProfileUseCaseProvider;

  private final Provider<GetEatersListUseCase> getEatersListUseCaseProvider;

  private final Provider<GetEaterGroupsUseCase> getEaterGroupsUseCaseProvider;

  private final Provider<LogoutUseCase> logoutUseCaseProvider;

  public ProfileViewModel_Factory(Provider<AsparagusRepository> asparagusRepositoryProvider,
      Provider<GetProfileUseCase> getProfileUseCaseProvider,
      Provider<GetEatersListUseCase> getEatersListUseCaseProvider,
      Provider<GetEaterGroupsUseCase> getEaterGroupsUseCaseProvider,
      Provider<LogoutUseCase> logoutUseCaseProvider) {
    this.asparagusRepositoryProvider = asparagusRepositoryProvider;
    this.getProfileUseCaseProvider = getProfileUseCaseProvider;
    this.getEatersListUseCaseProvider = getEatersListUseCaseProvider;
    this.getEaterGroupsUseCaseProvider = getEaterGroupsUseCaseProvider;
    this.logoutUseCaseProvider = logoutUseCaseProvider;
  }

  @Override
  public ProfileViewModel get() {
    return newInstance(asparagusRepositoryProvider.get(), getProfileUseCaseProvider.get(), getEatersListUseCaseProvider.get(), getEaterGroupsUseCaseProvider.get(), logoutUseCaseProvider.get());
  }

  public static ProfileViewModel_Factory create(
      Provider<AsparagusRepository> asparagusRepositoryProvider,
      Provider<GetProfileUseCase> getProfileUseCaseProvider,
      Provider<GetEatersListUseCase> getEatersListUseCaseProvider,
      Provider<GetEaterGroupsUseCase> getEaterGroupsUseCaseProvider,
      Provider<LogoutUseCase> logoutUseCaseProvider) {
    return new ProfileViewModel_Factory(asparagusRepositoryProvider, getProfileUseCaseProvider, getEatersListUseCaseProvider, getEaterGroupsUseCaseProvider, logoutUseCaseProvider);
  }

  public static ProfileViewModel newInstance(AsparagusRepository asparagusRepository,
      GetProfileUseCase getProfileUseCase, GetEatersListUseCase getEatersListUseCase,
      GetEaterGroupsUseCase getEaterGroupsUseCase, LogoutUseCase logoutUseCase) {
    return new ProfileViewModel(asparagusRepository, getProfileUseCase, getEatersListUseCase, getEaterGroupsUseCase, logoutUseCase);
  }
}
