package com.catering.asparagus.ui.viewmodel;

import com.catering.asparagus.domain.repository.AuthRepository;
import com.catering.asparagus.domain.usecases.GetEatersListUseCase;
import com.catering.asparagus.domain.usecases.GetProfileUseCase;
import com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase;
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
public final class MenuViewModel_Factory implements Factory<MenuViewModel> {
  private final Provider<AuthRepository> authRepositoryProvider;

  private final Provider<GetProfileUseCase> getProfileUseCaseProvider;

  private final Provider<GetEatersListUseCase> getEatersListUseCaseProvider;

  private final Provider<GetSchoolInfoUseCase> getSchoolInfoUseCaseProvider;

  public MenuViewModel_Factory(Provider<AuthRepository> authRepositoryProvider,
      Provider<GetProfileUseCase> getProfileUseCaseProvider,
      Provider<GetEatersListUseCase> getEatersListUseCaseProvider,
      Provider<GetSchoolInfoUseCase> getSchoolInfoUseCaseProvider) {
    this.authRepositoryProvider = authRepositoryProvider;
    this.getProfileUseCaseProvider = getProfileUseCaseProvider;
    this.getEatersListUseCaseProvider = getEatersListUseCaseProvider;
    this.getSchoolInfoUseCaseProvider = getSchoolInfoUseCaseProvider;
  }

  @Override
  public MenuViewModel get() {
    return newInstance(authRepositoryProvider.get(), getProfileUseCaseProvider.get(), getEatersListUseCaseProvider.get(), getSchoolInfoUseCaseProvider.get());
  }

  public static MenuViewModel_Factory create(Provider<AuthRepository> authRepositoryProvider,
      Provider<GetProfileUseCase> getProfileUseCaseProvider,
      Provider<GetEatersListUseCase> getEatersListUseCaseProvider,
      Provider<GetSchoolInfoUseCase> getSchoolInfoUseCaseProvider) {
    return new MenuViewModel_Factory(authRepositoryProvider, getProfileUseCaseProvider, getEatersListUseCaseProvider, getSchoolInfoUseCaseProvider);
  }

  public static MenuViewModel newInstance(AuthRepository authRepository,
      GetProfileUseCase getProfileUseCase, GetEatersListUseCase getEatersListUseCase,
      GetSchoolInfoUseCase getSchoolInfoUseCase) {
    return new MenuViewModel(authRepository, getProfileUseCase, getEatersListUseCase, getSchoolInfoUseCase);
  }
}
