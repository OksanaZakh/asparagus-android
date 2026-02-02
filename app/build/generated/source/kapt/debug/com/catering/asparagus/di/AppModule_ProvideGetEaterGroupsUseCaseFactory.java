package com.catering.asparagus.di;

import com.catering.asparagus.domain.repository.AuthRepository;
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase;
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
public final class AppModule_ProvideGetEaterGroupsUseCaseFactory implements Factory<GetEaterGroupsUseCase> {
  private final Provider<AuthRepository> repoProvider;

  public AppModule_ProvideGetEaterGroupsUseCaseFactory(Provider<AuthRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public GetEaterGroupsUseCase get() {
    return provideGetEaterGroupsUseCase(repoProvider.get());
  }

  public static AppModule_ProvideGetEaterGroupsUseCaseFactory create(
      Provider<AuthRepository> repoProvider) {
    return new AppModule_ProvideGetEaterGroupsUseCaseFactory(repoProvider);
  }

  public static GetEaterGroupsUseCase provideGetEaterGroupsUseCase(AuthRepository repo) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideGetEaterGroupsUseCase(repo));
  }
}
