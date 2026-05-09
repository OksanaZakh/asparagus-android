package com.catering.asparagus.app.domain.usecases

import com.catering.asparagus.app.domain.models.SchoolOrderItem
import com.catering.asparagus.app.domain.models.SchoolOrderResponse
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import javax.inject.Inject

class CreateSchoolOrderUseCase @Inject constructor(
    private val repository: AsparagusRepository
) {
    suspend operator fun invoke(items: List<SchoolOrderItem>): Result<SchoolOrderResponse> {
        return repository.createSchoolOrder(items)
    }
}
