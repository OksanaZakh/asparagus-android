package com.catering.asparagus.domain.usecases

import com.catering.asparagus.domain.models.*
import com.catering.asparagus.domain.repository.AuthRepository

class LoginUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(request: LoginRequest) = repo.login(request)
}

class RegisterUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(request: RegisterRequest) = repo.register(request)
}

class VerifyEmailUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(request: VerifyRequest) = repo.verifyEmail(request)
}

class LogoutUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke() = repo.logout()
}

class GetProfileUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke() = repo.getProfile()
}

class GetSchoolInfoUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke() = repo.getSchoolInfo()
}

class GetEatersListUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke() = repo.getEatersList()
}

class GetEaterGroupsUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke() = repo.getEaterGroups()
}

class CreateEaterUseCase(private val repo: AuthRepository) {
    suspend operator fun invoke(request: CreateEaterRequest) = repo.createEater(request)
}
