package com.catering.asparagus.di;

import com.catering.asparagus.domain.repository.AuthRepository;
import com.catering.asparagus.domain.usecases.GetEatersListUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideGetEatersListUseCaseFactory implements Factory<GetEatersListUseCase> {
  private final Provider<AuthRepository> repoProvider;

  public AppModule_ProvideGetEatersListUseCaseFactory(Provider<AuthRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public GetEatersListUseCase get() {
    return provideGetEatersListUseCase(repoProvider.get());
  }

  public static AppModule_ProvideGetEatersListUseCaseFactory create(
      Provider<AuthRepository> repoProvider) {
    return new AppModule_ProvideGetEatersListUseCaseFactory(repoProvider);
  }

  public static GetEatersListUseCase provideGetEatersListUseCase(AuthRepository repo) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideGetEatersListUseCase(repo));
  }
}
