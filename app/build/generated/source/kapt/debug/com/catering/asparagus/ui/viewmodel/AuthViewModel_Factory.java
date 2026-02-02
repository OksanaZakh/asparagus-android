package com.catering.asparagus.ui.viewmodel;

import com.catering.asparagus.domain.usecases.LoginUseCase;
import com.catering.asparagus.domain.usecases.RegisterUseCase;
import com.catering.asparagus.domain.usecases.VerifyEmailUseCase;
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
public final class AuthViewModel_Factory implements Factory<AuthViewModel> {
  private final Provider<LoginUseCase> loginUseCaseProvider;

  private final Provider<RegisterUseCase> registerUseCaseProvider;

  private final Provider<VerifyEmailUseCase> verifyEmailUseCaseProvider;

  public AuthViewModel_Factory(Provider<LoginUseCase> loginUseCaseProvider,
      Provider<RegisterUseCase> registerUseCaseProvider,
      Provider<VerifyEmailUseCase> verifyEmailUseCaseProvider) {
    this.loginUseCaseProvider = loginUseCaseProvider;
    this.registerUseCaseProvider = registerUseCaseProvider;
    this.verifyEmailUseCaseProvider = verifyEmailUseCaseProvider;
  }

  @Override
  public AuthViewModel get() {
    return newInstance(loginUseCaseProvider.get(), registerUseCaseProvider.get(), verifyEmailUseCaseProvider.get());
  }

  public static AuthViewModel_Factory create(Provider<LoginUseCase> loginUseCaseProvider,
      Provider<RegisterUseCase> registerUseCaseProvider,
      Provider<VerifyEmailUseCase> verifyEmailUseCaseProvider) {
    return new AuthViewModel_Factory(loginUseCaseProvider, registerUseCaseProvider, verifyEmailUseCaseProvider);
  }

  public static AuthViewModel newInstance(LoginUseCase loginUseCase,
      RegisterUseCase registerUseCase, VerifyEmailUseCase verifyEmailUseCase) {
    return new AuthViewModel(loginUseCase, registerUseCase, verifyEmailUseCase);
  }
}
