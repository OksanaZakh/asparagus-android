package com.catering.asparagus.domain.usecases

import com.catering.asparagus.domain.models.SchoolOrderItem
import com.catering.asparagus.domain.models.SchoolOrderResponse
import com.catering.asparagus.domain.repository.AsparagusRepository
import javax.inject.Inject

class CreateSchoolOrderUseCase @Inject constructor(
    private val repository: AsparagusRepository
) {
    suspend operator fun invoke(items: List<SchoolOrderItem>): Result<SchoolOrderResponse> {
        return repository.createSchoolOrder(items)
    }
}
