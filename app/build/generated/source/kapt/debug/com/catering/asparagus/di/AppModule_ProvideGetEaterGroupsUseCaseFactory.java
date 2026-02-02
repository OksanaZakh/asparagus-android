package com.catering.asparagus.di;

import com.catering.asparagus.domain.repository.AsparagusRepository;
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
  private final Provider<AsparagusRepository> repoProvider;

  public AppModule_ProvideGetEaterGroupsUseCaseFactory(Provider<AsparagusRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public GetEaterGroupsUseCase get() {
    return provideGetEaterGroupsUseCase(repoProvider.get());
  }

  public static AppModule_ProvideGetEaterGroupsUseCaseFactory create(
      Provider<AsparagusRepository> repoProvider) {
    return new AppModule_ProvideGetEaterGroupsUseCaseFactory(repoProvider);
  }

  public static GetEaterGroupsUseCase provideGetEaterGroupsUseCase(AsparagusRepository repo) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideGetEaterGroupsUseCase(repo));
  }
}
