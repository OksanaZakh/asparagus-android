package com.catering.asparagus.di;

import com.catering.asparagus.domain.repository.AsparagusRepository;
import com.catering.asparagus.domain.usecases.RegisterUseCase;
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
public final class AppModule_ProvideRegisterUseCaseFactory implements Factory<RegisterUseCase> {
  private final Provider<AsparagusRepository> repoProvider;

  public AppModule_ProvideRegisterUseCaseFactory(Provider<AsparagusRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public RegisterUseCase get() {
    return provideRegisterUseCase(repoProvider.get());
  }

  public static AppModule_ProvideRegisterUseCaseFactory create(
      Provider<AsparagusRepository> repoProvider) {
    return new AppModule_ProvideRegisterUseCaseFactory(repoProvider);
  }

  public static RegisterUseCase provideRegisterUseCase(AsparagusRepository repo) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideRegisterUseCase(repo));
  }
}
