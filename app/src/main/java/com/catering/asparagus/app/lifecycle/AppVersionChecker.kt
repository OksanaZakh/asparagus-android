package com.catering.asparagus.app.lifecycle

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.catering.asparagus.app.domain.models.AppUpdateStatus
import com.catering.asparagus.app.domain.usecases.CheckAppVersionUseCase
import com.catering.asparagus.app.ui.appupdate.AppUpdateUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppVersionChecker @Inject constructor(
    private val checkAppVersionUseCase: CheckAppVersionUseCase,
    private val appScope: CoroutineScope
) : DefaultLifecycleObserver {

    private val _status = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.UpToDate)
    val status: StateFlow<AppUpdateUiState> = _status.asStateFlow()

    private var isColdStart = true
    private var backgroundedAt: Long? = null
    private var lastCheckAt: Long = 0L
    private var lastCheckSuccessful = false

    fun start() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStart(owner: LifecycleOwner) {
        val coldStart = isColdStart
        isColdStart = false
        if (shouldCheck(coldStart)) {
            appScope.launch { performCheck() }
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        backgroundedAt = System.currentTimeMillis()
    }

    private fun shouldCheck(isColdStart: Boolean): Boolean {
        if (isColdStart) return true

        val now = System.currentTimeMillis()
        val ttl = if (lastCheckSuccessful) SUCCESS_TTL_MS else FAILURE_TTL_MS
        if (now - lastCheckAt < ttl) return false

        val backgroundDuration = backgroundedAt?.let { now - it } ?: return true
        return backgroundDuration >= MIN_BACKGROUND_MS
    }

    private suspend fun performCheck() {
        val result = checkAppVersionUseCase()
        lastCheckAt = System.currentTimeMillis()
        if (result.isSuccess) {
            lastCheckSuccessful = true
            _status.value = when (val status = result.getOrThrow()) {
                AppUpdateStatus.UpToDate -> AppUpdateUiState.UpToDate
                is AppUpdateStatus.ForceRequired -> AppUpdateUiState.ForceRequired(status.requiredVersion)
            }
        } else {
            lastCheckSuccessful = false
            Timber.w(result.exceptionOrNull(), "App version check failed; allowing app (fail-open)")
        }
        Timber.d("App version check completed: %s", _status.value)
    }

    private companion object {
        const val SUCCESS_TTL_MS = 12L * 60 * 60 * 1000
        const val FAILURE_TTL_MS = 15L * 60 * 1000
        const val MIN_BACKGROUND_MS = 30L * 60 * 1000
    }
}
