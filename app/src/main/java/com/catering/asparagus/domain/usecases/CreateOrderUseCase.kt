package com.catering.asparagus.domain.usecases

import com.catering.asparagus.domain.models.OrderRequest
import com.catering.asparagus.domain.models.OrderResponse
import com.catering.asparagus.domain.repository.AsparagusRepository
import javax.inject.Inject

class CreateOrderUseCase @Inject constructor(
    private val repository: AsparagusRepository
) {
    suspend operator fun invoke(request: OrderRequest): Result<OrderResponse> {
        return repository.createOrder(request)
    }
}
