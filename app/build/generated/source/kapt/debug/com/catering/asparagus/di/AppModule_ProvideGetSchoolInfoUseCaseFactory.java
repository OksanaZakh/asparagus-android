package com.catering.asparagus.di;

import com.catering.asparagus.domain.repository.AsparagusRepository;
import com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase;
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
public final class AppModule_ProvideGetSchoolInfoUseCaseFactory implements Factory<GetSchoolInfoUseCase> {
  private final Provider<AsparagusRepository> repoProvider;

  public AppModule_ProvideGetSchoolInfoUseCaseFactory(Provider<AsparagusRepository> repoProvider) {
    this.repoProvider = repoProvider;
  }

  @Override
  public GetSchoolInfoUseCase get() {
    return provideGetSchoolInfoUseCase(repoProvider.get());
  }

  public static AppModule_ProvideGetSchoolInfoUseCaseFactory create(
      Provider<AsparagusRepository> repoProvider) {
    return new AppModule_ProvideGetSchoolInfoUseCaseFactory(repoProvider);
  }

  public static GetSchoolInfoUseCase provideGetSchoolInfoUseCase(AsparagusRepository repo) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideGetSchoolInfoUseCase(repo));
  }
}
