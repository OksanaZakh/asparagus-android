package com.catering.asparagus.di;

import com.catering.asparagus.data.remote.ApiService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.ktor.client.HttpClient;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class AppModule_ProvideApiServiceFactory implements Factory<ApiService> {
  private final Provider<HttpClient> clientProvider;

  public AppModule_ProvideApiServiceFactory(Provider<HttpClient> clientProvider) {
    this.clientProvider = clientProvider;
  }

  @Override
  public ApiService get() {
    return provideApiService(clientProvider.get());
  }

  public static AppModule_ProvideApiServiceFactory create(Provider<HttpClient> clientProvider) {
    return new AppModule_ProvideApiServiceFactory(clientProvider);
  }

  public static ApiService provideApiService(HttpClient client) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideApiService(client));
  }
}
