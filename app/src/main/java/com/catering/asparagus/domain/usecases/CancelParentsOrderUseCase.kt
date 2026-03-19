package com.catering.asparagus.domain.usecases

import com.catering.asparagus.domain.models.ParentsCancelOrderRequest
import com.catering.asparagus.domain.models.ParentsCancelOrderResponse
import com.catering.asparagus.domain.repository.AsparagusRepository
import javax.inject.Inject

class CancelParentsOrderUseCase @Inject constructor(
    private val repository: AsparagusRepository
) {
    suspend operator fun invoke(request: ParentsCancelOrderRequest): Result<ParentsCancelOrderResponse> =
        repository.parentsCancelOrder(request)
}
