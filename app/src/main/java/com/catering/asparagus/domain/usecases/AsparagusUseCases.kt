package com.catering.asparagus.domain.usecases

import com.catering.asparagus.domain.models.*
import com.catering.asparagus.domain.repository.AsparagusRepository

class LoginUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: LoginRequest) = repo.login(request)
}

class RegisterUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: RegisterRequest) = repo.register(request)
}

class VerifyEmailUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: VerifyRequest) = repo.verifyEmail(request)
}

class ChangePasswordUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: ChangePasswordRequest) = repo.changePassword(request)
}

class LogoutUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.logout()
}

class GetProfileUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getProfile()
}

class GetSchoolInfoUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getSchoolInfo()
}

class GetEatersListUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getEatersList()
}

class GetEaterGroupsUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getEaterGroups()
}

class CreateEaterUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: CreateEaterRequest, updateSession: Boolean = true) = repo.createEater(request, updateSession)
}

class UpdateEaterUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(id: Int, request: UpdateEaterRequest) = repo.updateEater(id, request)
}

class DeleteEaterUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(id: Int) = repo.deleteEater(id)
}

class UnregisterUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.unregister()
}

class GetDishGroupsUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getDishGroups()
}

class GetMenuDatesUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getMenuDates()
}

class GetMenuTypesUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getMenuTypes()
}

class GetDishTypesUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getDishTypes()
}

class GetDishMeasuresUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getDishMeasures()
}

class GetMenuItemsUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(date: String, menuTypeId: Int, ageGroupId: Int, eatingId: Int) =
        repo.getMenuItems(date, menuTypeId, ageGroupId, eatingId)
}

class GetMenuParentsUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(eaterId: Int) = repo.getMenuParents(eaterId)
}

class GetMenuAdminUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getMenuAdmin()
}

class GetMenuSchoolAdminUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getMenuSchoolAdmin()
}

class GetTablewareUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(date: String, menuTypeId: Int, eatingId: Int) =
        repo.getTableware(date, menuTypeId, eatingId)
}

class GetParentsBalanceUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke() = repo.getParentsBalance()
}

class GetStatOrdersUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(startDate: String, endDate: String) = repo.getStatOrders(startDate, endDate)
}

class GetAccountActionsUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(page: Int, perPage: Int) = repo.getAccountActions(page, perPage)
}

class GetActsUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(schoolId: Int, page: Int, perPage: Int) = repo.getActs(schoolId, page, perPage)
}

class GetInvoicesUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(schoolId: Int, page: Int, perPage: Int) = repo.getInvoices(schoolId, page, perPage)
}

class GetMenuDocumentsUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(schoolId: Int, page: Int, perPage: Int) = repo.getMenuDocuments(schoolId, page, perPage)
}

class InitLiqPayPaymentUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(request: LiqPayInitRequest) = repo.initLiqPayPayment(request)
}

class GetLiqPayPaymentStatusUseCase(private val repo: AsparagusRepository) {
    suspend operator fun invoke(id: Int) = repo.getLiqPayPayment(id)
}
