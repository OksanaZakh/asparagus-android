package com.catering.asparagus.ui.viewmodel;

import com.catering.asparagus.domain.usecases.CreateEaterUseCase;
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase;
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
public final class ChildOnboardingViewModel_Factory implements Factory<ChildOnboardingViewModel> {
  private final Provider<GetEaterGroupsUseCase> getEaterGroupsUseCaseProvider;

  private final Provider<CreateEaterUseCase> createEaterUseCaseProvider;

  public ChildOnboardingViewModel_Factory(
      Provider<GetEaterGroupsUseCase> getEaterGroupsUseCaseProvider,
      Provider<CreateEaterUseCase> createEaterUseCaseProvider) {
    this.getEaterGroupsUseCaseProvider = getEaterGroupsUseCaseProvider;
    this.createEaterUseCaseProvider = createEaterUseCaseProvider;
  }

  @Override
  public ChildOnboardingViewModel get() {
    return newInstance(getEaterGroupsUseCaseProvider.get(), createEaterUseCaseProvider.get());
  }

  public static ChildOnboardingViewModel_Factory create(
      Provider<GetEaterGroupsUseCase> getEaterGroupsUseCaseProvider,
      Provider<CreateEaterUseCase> createEaterUseCaseProvider) {
    return new ChildOnboardingViewModel_Factory(getEaterGroupsUseCaseProvider, createEaterUseCaseProvider);
  }

  public static ChildOnboardingViewModel newInstance(GetEaterGroupsUseCase getEaterGroupsUseCase,
      CreateEaterUseCase createEaterUseCase) {
    return new ChildOnboardingViewModel(getEaterGroupsUseCase, createEaterUseCase);
  }
}
