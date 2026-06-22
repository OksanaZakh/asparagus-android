package com.catering.asparagus.app.domain.usecases

import com.catering.asparagus.app.BuildConfig
import com.catering.asparagus.app.domain.models.AppUpdateStatus
import com.catering.asparagus.app.domain.repository.AppVersionRepository
import com.catering.asparagus.app.domain.util.SemanticVersion
import javax.inject.Inject

class CheckAppVersionUseCase @Inject constructor(
    private val appVersionRepository: AppVersionRepository
) {
    suspend operator fun invoke(): Result<AppUpdateStatus> {
        return appVersionRepository.getMinimumAndroidVersion().map { requiredVersion ->
            if (SemanticVersion.isLessThan(BuildConfig.VERSION_NAME, requiredVersion)) {
                AppUpdateStatus.ForceRequired(requiredVersion)
            } else {
                AppUpdateStatus.UpToDate
            }
        }
    }
}
