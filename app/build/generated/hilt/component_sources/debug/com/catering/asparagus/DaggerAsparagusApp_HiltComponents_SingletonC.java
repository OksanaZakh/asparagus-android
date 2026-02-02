package com.catering.asparagus;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.catering.asparagus.data.local.SessionManager;
import com.catering.asparagus.data.remote.ApiService;
import com.catering.asparagus.di.AppModule_ProvideApiServiceFactory;
import com.catering.asparagus.di.AppModule_ProvideAppScopeFactory;
import com.catering.asparagus.di.AppModule_ProvideAsparagusRepositoryFactory;
import com.catering.asparagus.di.AppModule_ProvideCreateEaterUseCaseFactory;
import com.catering.asparagus.di.AppModule_ProvideGetEaterGroupsUseCaseFactory;
import com.catering.asparagus.di.AppModule_ProvideGetEatersListUseCaseFactory;
import com.catering.asparagus.di.AppModule_ProvideGetProfileUseCaseFactory;
import com.catering.asparagus.di.AppModule_ProvideGetSchoolInfoUseCaseFactory;
import com.catering.asparagus.di.AppModule_ProvideHttpClientFactory;
import com.catering.asparagus.di.AppModule_ProvideJsonFactory;
import com.catering.asparagus.di.AppModule_ProvideLoginUseCaseFactory;
import com.catering.asparagus.di.AppModule_ProvideLogoutUseCaseFactory;
import com.catering.asparagus.di.AppModule_ProvideRegisterUseCaseFactory;
import com.catering.asparagus.di.AppModule_ProvideSessionManagerFactory;
import com.catering.asparagus.di.AppModule_ProvideVerifyEmailUseCaseFactory;
import com.catering.asparagus.domain.repository.AsparagusRepository;
import com.catering.asparagus.domain.usecases.CreateEaterUseCase;
import com.catering.asparagus.domain.usecases.GetEaterGroupsUseCase;
import com.catering.asparagus.domain.usecases.GetEatersListUseCase;
import com.catering.asparagus.domain.usecases.GetProfileUseCase;
import com.catering.asparagus.domain.usecases.GetSchoolInfoUseCase;
import com.catering.asparagus.domain.usecases.LoginUseCase;
import com.catering.asparagus.domain.usecases.LogoutUseCase;
import com.catering.asparagus.domain.usecases.RegisterUseCase;
import com.catering.asparagus.domain.usecases.VerifyEmailUseCase;
import com.catering.asparagus.ui.viewmodel.AuthViewModel;
import com.catering.asparagus.ui.viewmodel.AuthViewModel_HiltModules;
import com.catering.asparagus.ui.viewmodel.ChildOnboardingViewModel;
import com.catering.asparagus.ui.viewmodel.ChildOnboardingViewModel_HiltModules;
import com.catering.asparagus.ui.viewmodel.MenuViewModel;
import com.catering.asparagus.ui.viewmodel.MenuViewModel_HiltModules;
import com.catering.asparagus.ui.viewmodel.ProfileViewModel;
import com.catering.asparagus.ui.viewmodel.ProfileViewModel_HiltModules;
import com.catering.asparagus.ui.viewmodel.SessionViewModel;
import com.catering.asparagus.ui.viewmodel.SessionViewModel_HiltModules;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.IdentifierNameString;
import dagger.internal.KeepFieldType;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import io.ktor.client.HttpClient;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.json.Json;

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
public final class DaggerAsparagusApp_HiltComponents_SingletonC {
  private DaggerAsparagusApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public AsparagusApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements AsparagusApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public AsparagusApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements AsparagusApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public AsparagusApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements AsparagusApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public AsparagusApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements AsparagusApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public AsparagusApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements AsparagusApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public AsparagusApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements AsparagusApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public AsparagusApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements AsparagusApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public AsparagusApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends AsparagusApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends AsparagusApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends AsparagusApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends AsparagusApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity arg0) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(MapBuilder.<String, Boolean>newMapBuilder(5).put(LazyClassKeyProvider.com_catering_asparagus_ui_viewmodel_AuthViewModel, AuthViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_catering_asparagus_ui_viewmodel_ChildOnboardingViewModel, ChildOnboardingViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_catering_asparagus_ui_viewmodel_MenuViewModel, MenuViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_catering_asparagus_ui_viewmodel_ProfileViewModel, ProfileViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_catering_asparagus_ui_viewmodel_SessionViewModel, SessionViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_catering_asparagus_ui_viewmodel_AuthViewModel = "com.catering.asparagus.ui.viewmodel.AuthViewModel";

      static String com_catering_asparagus_ui_viewmodel_SessionViewModel = "com.catering.asparagus.ui.viewmodel.SessionViewModel";

      static String com_catering_asparagus_ui_viewmodel_ChildOnboardingViewModel = "com.catering.asparagus.ui.viewmodel.ChildOnboardingViewModel";

      static String com_catering_asparagus_ui_viewmodel_MenuViewModel = "com.catering.asparagus.ui.viewmodel.MenuViewModel";

      static String com_catering_asparagus_ui_viewmodel_ProfileViewModel = "com.catering.asparagus.ui.viewmodel.ProfileViewModel";

      @KeepFieldType
      AuthViewModel com_catering_asparagus_ui_viewmodel_AuthViewModel2;

      @KeepFieldType
      SessionViewModel com_catering_asparagus_ui_viewmodel_SessionViewModel2;

      @KeepFieldType
      ChildOnboardingViewModel com_catering_asparagus_ui_viewmodel_ChildOnboardingViewModel2;

      @KeepFieldType
      MenuViewModel com_catering_asparagus_ui_viewmodel_MenuViewModel2;

      @KeepFieldType
      ProfileViewModel com_catering_asparagus_ui_viewmodel_ProfileViewModel2;
    }
  }

  private static final class ViewModelCImpl extends AsparagusApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<AuthViewModel> authViewModelProvider;

    private Provider<ChildOnboardingViewModel> childOnboardingViewModelProvider;

    private Provider<MenuViewModel> menuViewModelProvider;

    private Provider<ProfileViewModel> profileViewModelProvider;

    private Provider<SessionViewModel> sessionViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.authViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.childOnboardingViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.menuViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.profileViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.sessionViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(5).put(LazyClassKeyProvider.com_catering_asparagus_ui_viewmodel_AuthViewModel, ((Provider) authViewModelProvider)).put(LazyClassKeyProvider.com_catering_asparagus_ui_viewmodel_ChildOnboardingViewModel, ((Provider) childOnboardingViewModelProvider)).put(LazyClassKeyProvider.com_catering_asparagus_ui_viewmodel_MenuViewModel, ((Provider) menuViewModelProvider)).put(LazyClassKeyProvider.com_catering_asparagus_ui_viewmodel_ProfileViewModel, ((Provider) profileViewModelProvider)).put(LazyClassKeyProvider.com_catering_asparagus_ui_viewmodel_SessionViewModel, ((Provider) sessionViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_catering_asparagus_ui_viewmodel_SessionViewModel = "com.catering.asparagus.ui.viewmodel.SessionViewModel";

      static String com_catering_asparagus_ui_viewmodel_MenuViewModel = "com.catering.asparagus.ui.viewmodel.MenuViewModel";

      static String com_catering_asparagus_ui_viewmodel_ChildOnboardingViewModel = "com.catering.asparagus.ui.viewmodel.ChildOnboardingViewModel";

      static String com_catering_asparagus_ui_viewmodel_ProfileViewModel = "com.catering.asparagus.ui.viewmodel.ProfileViewModel";

      static String com_catering_asparagus_ui_viewmodel_AuthViewModel = "com.catering.asparagus.ui.viewmodel.AuthViewModel";

      @KeepFieldType
      SessionViewModel com_catering_asparagus_ui_viewmodel_SessionViewModel2;

      @KeepFieldType
      MenuViewModel com_catering_asparagus_ui_viewmodel_MenuViewModel2;

      @KeepFieldType
      ChildOnboardingViewModel com_catering_asparagus_ui_viewmodel_ChildOnboardingViewModel2;

      @KeepFieldType
      ProfileViewModel com_catering_asparagus_ui_viewmodel_ProfileViewModel2;

      @KeepFieldType
      AuthViewModel com_catering_asparagus_ui_viewmodel_AuthViewModel2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.catering.asparagus.ui.viewmodel.AuthViewModel 
          return (T) new AuthViewModel(singletonCImpl.loginUseCase(), singletonCImpl.registerUseCase(), singletonCImpl.verifyEmailUseCase(), singletonCImpl.getSchoolInfoUseCase());

          case 1: // com.catering.asparagus.ui.viewmodel.ChildOnboardingViewModel 
          return (T) new ChildOnboardingViewModel(singletonCImpl.getEaterGroupsUseCase(), singletonCImpl.createEaterUseCase());

          case 2: // com.catering.asparagus.ui.viewmodel.MenuViewModel 
          return (T) new MenuViewModel(singletonCImpl.provideAsparagusRepositoryProvider.get(), singletonCImpl.getProfileUseCase(), singletonCImpl.getEatersListUseCase(), singletonCImpl.getSchoolInfoUseCase());

          case 3: // com.catering.asparagus.ui.viewmodel.ProfileViewModel 
          return (T) new ProfileViewModel(singletonCImpl.provideAsparagusRepositoryProvider.get(), singletonCImpl.getProfileUseCase(), singletonCImpl.getEatersListUseCase(), singletonCImpl.getEaterGroupsUseCase(), singletonCImpl.logoutUseCase());

          case 4: // com.catering.asparagus.ui.viewmodel.SessionViewModel 
          return (T) new SessionViewModel(singletonCImpl.provideAsparagusRepositoryProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends AsparagusApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends AsparagusApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends AsparagusApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<Json> provideJsonProvider;

    private Provider<CoroutineScope> provideAppScopeProvider;

    private Provider<SessionManager> provideSessionManagerProvider;

    private Provider<HttpClient> provideHttpClientProvider;

    private Provider<ApiService> provideApiServiceProvider;

    private Provider<AsparagusRepository> provideAsparagusRepositoryProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private LoginUseCase loginUseCase() {
      return AppModule_ProvideLoginUseCaseFactory.provideLoginUseCase(provideAsparagusRepositoryProvider.get());
    }

    private RegisterUseCase registerUseCase() {
      return AppModule_ProvideRegisterUseCaseFactory.provideRegisterUseCase(provideAsparagusRepositoryProvider.get());
    }

    private VerifyEmailUseCase verifyEmailUseCase() {
      return AppModule_ProvideVerifyEmailUseCaseFactory.provideVerifyEmailUseCase(provideAsparagusRepositoryProvider.get());
    }

    private GetSchoolInfoUseCase getSchoolInfoUseCase() {
      return AppModule_ProvideGetSchoolInfoUseCaseFactory.provideGetSchoolInfoUseCase(provideAsparagusRepositoryProvider.get());
    }

    private GetEaterGroupsUseCase getEaterGroupsUseCase() {
      return AppModule_ProvideGetEaterGroupsUseCaseFactory.provideGetEaterGroupsUseCase(provideAsparagusRepositoryProvider.get());
    }

    private CreateEaterUseCase createEaterUseCase() {
      return AppModule_ProvideCreateEaterUseCaseFactory.provideCreateEaterUseCase(provideAsparagusRepositoryProvider.get());
    }

    private GetProfileUseCase getProfileUseCase() {
      return AppModule_ProvideGetProfileUseCaseFactory.provideGetProfileUseCase(provideAsparagusRepositoryProvider.get());
    }

    private GetEatersListUseCase getEatersListUseCase() {
      return AppModule_ProvideGetEatersListUseCaseFactory.provideGetEatersListUseCase(provideAsparagusRepositoryProvider.get());
    }

    private LogoutUseCase logoutUseCase() {
      return AppModule_ProvideLogoutUseCaseFactory.provideLogoutUseCase(provideAsparagusRepositoryProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideJsonProvider = DoubleCheck.provider(new SwitchingProvider<Json>(singletonCImpl, 3));
      this.provideAppScopeProvider = DoubleCheck.provider(new SwitchingProvider<CoroutineScope>(singletonCImpl, 5));
      this.provideSessionManagerProvider = DoubleCheck.provider(new SwitchingProvider<SessionManager>(singletonCImpl, 4));
      this.provideHttpClientProvider = DoubleCheck.provider(new SwitchingProvider<HttpClient>(singletonCImpl, 2));
      this.provideApiServiceProvider = DoubleCheck.provider(new SwitchingProvider<ApiService>(singletonCImpl, 1));
      this.provideAsparagusRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<AsparagusRepository>(singletonCImpl, 0));
    }

    @Override
    public void injectAsparagusApp(AsparagusApp arg0) {
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.catering.asparagus.domain.repository.AsparagusRepository 
          return (T) AppModule_ProvideAsparagusRepositoryFactory.provideAsparagusRepository(singletonCImpl.provideApiServiceProvider.get(), singletonCImpl.provideSessionManagerProvider.get());

          case 1: // com.catering.asparagus.data.remote.ApiService 
          return (T) AppModule_ProvideApiServiceFactory.provideApiService(singletonCImpl.provideHttpClientProvider.get());

          case 2: // io.ktor.client.HttpClient 
          return (T) AppModule_ProvideHttpClientFactory.provideHttpClient(singletonCImpl.provideJsonProvider.get(), singletonCImpl.provideSessionManagerProvider.get(), singletonCImpl.provideAppScopeProvider.get());

          case 3: // kotlinx.serialization.json.Json 
          return (T) AppModule_ProvideJsonFactory.provideJson();

          case 4: // com.catering.asparagus.data.local.SessionManager 
          return (T) AppModule_ProvideSessionManagerFactory.provideSessionManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.provideAppScopeProvider.get());

          case 5: // kotlinx.coroutines.CoroutineScope 
          return (T) AppModule_ProvideAppScopeFactory.provideAppScope();

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
