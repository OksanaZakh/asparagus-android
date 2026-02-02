package com.catering.asparagus.di;

import com.catering.asparagus.data.local.TokenStorage;
import com.catering.asparagus.data.remote.ApiService;
import com.catering.asparagus.domain.repository.AuthRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import kotlinx.coroutines.CoroutineScope;

@ScopeMetadata("javax.inject.Singleton")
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
public final class AppModule_ProvideAuthRepositoryFactory implements Factory<AuthRepository> {
  private final Provider<ApiService> apiServiceProvider;

  private final Provider<TokenStorage> tokenStorageProvider;

  private final Provider<CoroutineScope> appScopeProvider;

  public AppModule_ProvideAuthRepositoryFactory(Provider<ApiService> apiServiceProvider,
      Provider<TokenStorage> tokenStorageProvider, Provider<CoroutineScope> appScopeProvider) {
    this.apiServiceProvider = apiServiceProvider;
    this.tokenStorageProvider = tokenStorageProvider;
    this.appScopeProvider = appScopeProvider;
  }

  @Override
  public AuthRepository get() {
    return provideAuthRepository(apiServiceProvider.get(), tokenStorageProvider.get(), appScopeProvider.get());
  }

  public static AppModule_ProvideAuthRepositoryFactory create(
      Provider<ApiService> apiServiceProvider, Provider<TokenStorage> tokenStorageProvider,
      Provider<CoroutineScope> appScopeProvider) {
    return new AppModule_ProvideAuthRepositoryFactory(apiServiceProvider, tokenStorageProvider, appScopeProvider);
  }

  public static AuthRepository provideAuthRepository(ApiService apiService,
      TokenStorage tokenStorage, CoroutineScope appScope) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideAuthRepository(apiService, tokenStorage, appScope));
  }
}
