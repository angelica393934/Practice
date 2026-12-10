package com.bsb.newmobile.transaction.domain.usecase

import com.bsb.newmobile.transaction.domain.model.VirtualAccountCategory
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

interface GetVirtualAccountCategoriesUseCase {
    suspend operator fun invoke(): List<VirtualAccountCategory>
}

class GetVirtualAccountCategoriesUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : GetVirtualAccountCategoriesUseCase {

    override suspend fun invoke(): List<VirtualAccountCategory> {
        return repository.getVirtualAccountCategories()
    }
}
