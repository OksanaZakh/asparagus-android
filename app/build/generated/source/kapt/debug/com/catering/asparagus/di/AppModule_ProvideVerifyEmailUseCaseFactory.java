package com.catering.asparagus.di;

import com.catering.asparagus.domain.repository.AsparagusRepository;
import com.catering.asparagus.domain.usecases.VerifyEmailUseCase;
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
public final class AppModule_ProvideVerifyEmailUseCaseFactory implements Factory<VerifyEmailUseCase> {
  private final Provider<AsparagusRepository> repoProvider;

  public AppModule_ProvideVerifyEmailUseCaseFactory(Provider<AsparagusRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public VerifyEmailUseCase get() {
    return provideVerifyEmailUseCase(repoProvider.get());
  }

  public static AppModule_ProvideVerifyEmailUseCaseFactory create(
      Provider<AsparagusRepository> repoProvider) {
    return new AppModule_ProvideVerifyEmailUseCaseFactory(repoProvider);
  }

  public static VerifyEmailUseCase provideVerifyEmailUseCase(AsparagusRepository repo) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideVerifyEmailUseCase(repo));
  }
}
