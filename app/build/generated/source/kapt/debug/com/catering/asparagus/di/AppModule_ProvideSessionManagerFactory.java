package com.catering.asparagus.di;

import android.content.Context;
import com.catering.asparagus.data.local.SessionManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import kotlinx.coroutines.CoroutineScope;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class AppModule_ProvideSessionManagerFactory implements Factory<SessionManager> {
  private final Provider<Context> contextProvider;

  private final Provider<CoroutineScope> scopeProvider;

  public AppModule_ProvideSessionManagerFactory(Provider<Context> contextProvider,
      Provider<CoroutineScope> scopeProvider) {
    this.contextProvider = contextProvider;
    this.scopeProvider = scopeProvider;
  }

  @Override
  public SessionManager get() {
    return provideSessionManager(contextProvider.get(), scopeProvider.get());
  }

  public static AppModule_ProvideSessionManagerFactory create(Provider<Context> contextProvider,
      Provider<CoroutineScope> scopeProvider) {
    return new AppModule_ProvideSessionManagerFactory(contextProvider, scopeProvider);
  }

  public static SessionManager provideSessionManager(Context context, CoroutineScope scope) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideSessionManager(context, scope));
  }
}
