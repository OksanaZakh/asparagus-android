package com.catering.asparagus.di;

import com.catering.asparagus.data.local.SessionManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.ktor.client.HttpClient;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.json.Json;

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
public final class AppModule_ProvideHttpClientFactory implements Factory<HttpClient> {
  private final Provider<Json> jsonProvider;

  private final Provider<SessionManager> sessionManagerProvider;

  private final Provider<CoroutineScope> scopeProvider;

  public AppModule_ProvideHttpClientFactory(Provider<Json> jsonProvider,
      Provider<SessionManager> sessionManagerProvider, Provider<CoroutineScope> scopeProvider) {
    this.jsonProvider = jsonProvider;
    this.sessionManagerProvider = sessionManagerProvider;
    this.scopeProvider = scopeProvider;
  }

  @Override
  public HttpClient get() {
    return provideHttpClient(jsonProvider.get(), sessionManagerProvider.get(), scopeProvider.get());
  }

  public static AppModule_ProvideHttpClientFactory create(Provider<Json> jsonProvider,
      Provider<SessionManager> sessionManagerProvider, Provider<CoroutineScope> scopeProvider) {
    return new AppModule_ProvideHttpClientFactory(jsonProvider, sessionManagerProvider, scopeProvider);
  }

  public static HttpClient provideHttpClient(Json json, SessionManager sessionManager,
      CoroutineScope scope) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideHttpClient(json, sessionManager, scope));
  }
}
