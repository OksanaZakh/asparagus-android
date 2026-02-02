package com.catering.asparagus.ui.viewmodel;

import com.catering.asparagus.domain.repository.AsparagusRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class SessionViewModel_Factory implements Factory<SessionViewModel> {
  private final Provider<AsparagusRepository> asparagusRepositoryProvider;

  public SessionViewModel_Factory(Provider<AsparagusRepository> asparagusRepositoryProvider) {
    this.asparagusRepositoryProvider = asparagusRepositoryProvider;
  }

  @Override
  public SessionViewModel get() {
    return newInstance(asparagusRepositoryProvider.get());
  }

  public static SessionViewModel_Factory create(
      Provider<AsparagusRepository> asparagusRepositoryProvider) {
    return new SessionViewModel_Factory(asparagusRepositoryProvider);
  }

  public static SessionViewModel newInstance(AsparagusRepository asparagusRepository) {
    return new SessionViewModel(asparagusRepository);
  }
}
