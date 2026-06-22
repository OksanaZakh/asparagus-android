package com.catering.asparagus.app

import android.app.Application
import com.catering.asparagus.app.di.AppVersionEntryPoint
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.EntryPointAccessors
import timber.log.Timber

@HiltAndroidApp
class AsparagusApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        EntryPointAccessors.fromApplication(this, AppVersionEntryPoint::class.java)
            .appVersionChecker()
            .start()
    }
}
