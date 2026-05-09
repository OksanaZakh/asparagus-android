package com.catering.asparagus.app.domain.usecases

import com.catering.asparagus.app.domain.models.ParentsCancelOrderRequest
import com.catering.asparagus.app.domain.models.ParentsCancelOrderResponse
import com.catering.asparagus.app.domain.repository.AsparagusRepository
import javax.inject.Inject

class CancelParentsOrderUseCase @Inject constructor(
    private val repository: AsparagusRepository
) {
    suspend operator fun invoke(request: ParentsCancelOrderRequest): Result<ParentsCancelOrderResponse> =
        repository.parentsCancelOrder(request)
}
