package com.catering.asparagus.app.domain.usecases

import com.catering.asparagus.app.domain.models.*
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: LoginRequest) = repo.login(request)
}

class RegisterUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: RegisterRequest) = repo.register(request)
}

class VerifyEmailUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: VerifyRequest) = repo.verifyEmail(request)
}

class ResendVerificationCodeUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: ResendCodeRequest) = repo.resendVerificationCode(request)
}

class ForgotPasswordUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: ForgotPasswordRequest) = repo.forgotPassword(request)
}

class ResetPasswordUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: ResetPasswordRequest) = repo.resetPassword(request)
}

class ChangePasswordUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: ChangePasswordRequest) = repo.changePassword(request)
}

class LogoutUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.logout()
}

class GetProfileUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getProfile()
}

class GetSchoolInfoUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getSchoolInfo()
}

class RefreshChildOnboardingStatusUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.refreshChildOnboardingStatus()
}

class GetEatersListUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getEatersList()
}

class GetEaterGroupsUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getEaterGroups()
}

class CreateEaterUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: CreateEaterRequest, updateSession: Boolean = true) = repo.createEater(request, updateSession)
}

class UpdateEaterUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(id: Int, request: UpdateEaterRequest) = repo.updateEater(id, request)
}

class DeleteEaterUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(id: Int) = repo.deleteEater(id)
}

class UnregisterUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.unregister()
}

class GetDishGroupsUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getDishGroups()
}

class GetMenuDatesUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getMenuDates()
}

class GetMenuTypesUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getMenuTypes()
}

class GetDishTypesUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getDishTypes()
}

class GetDishMeasuresUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getDishMeasures()
}

class GetMenuItemsUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(date: String, menuTypeId: Int, ageGroupId: Int, eatingId: Int) =
        repo.getMenuItems(date, menuTypeId, ageGroupId, eatingId)
}

class GetMenuParentsUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(eaterId: Int) = repo.getMenuParents(eaterId)
}

class GetMenuAdminUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getMenuAdmin()
}

class GetMenuSchoolAdminUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getMenuSchoolAdmin()
}

class GetTablewareUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(date: String, menuTypeId: Int, eatingId: Int) =
        repo.getTableware(date, menuTypeId, eatingId)
}

class GetParentsBalanceUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getParentsBalance()
}

class GetStatOrdersUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(startDate: String, endDate: String) = repo.getStatOrders(startDate, endDate)
}

class GetParentAllOrdersUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(date: String, eatingId: Int) = repo.getParentAllOrders(date, eatingId)
}

class GetAccountActionsUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(page: Int, perPage: Int) = repo.getAccountActions(page, perPage)
}

class GetActsUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(schoolId: Int, page: Int, perPage: Int) = repo.getActs(schoolId, page, perPage)
}

class GetInvoicesUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(schoolId: Int, page: Int, perPage: Int) = repo.getInvoices(schoolId, page, perPage)
}

class GetMenuDocumentsUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(schoolId: Int, page: Int, perPage: Int) = repo.getMenuDocuments(schoolId, page, perPage)
}

class GetNotificationsUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(page: Int, perPage: Int) = repo.getNotifications(page, perPage)
}

class MarkNotificationsReadUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(ids: List<String>) = repo.markNotificationsRead(ids)
}

class InitLiqPayPaymentUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: LiqPayInitRequest) = repo.initLiqPayPayment(request)
}

class GetLiqPayPaymentStatusUseCase @Inject constructor(private val repo: AsparagusRepository) {
    suspend operator fun invoke(id: Int) = repo.getLiqPayPayment(id)
}
