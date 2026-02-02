package com.catering.asparagus.di;

import com.catering.asparagus.domain.repository.AsparagusRepository;
import com.catering.asparagus.domain.usecases.CreateEaterUseCase;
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
public final class AppModule_ProvideCreateEaterUseCaseFactory implements Factory<CreateEaterUseCase> {
  private final Provider<AsparagusRepository> repoProvider;

  public AppModule_ProvideCreateEaterUseCaseFactory(Provider<AsparagusRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public CreateEaterUseCase get() {
    return provideCreateEaterUseCase(repoProvider.get());
  }

  public static AppModule_ProvideCreateEaterUseCaseFactory create(
      Provider<AsparagusRepository> repoProvider) {
    return new AppModule_ProvideCreateEaterUseCaseFactory(repoProvider);
  }

  public static CreateEaterUseCase provideCreateEaterUseCase(AsparagusRepository repo) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideCreateEaterUseCase(repo));
  }
}
