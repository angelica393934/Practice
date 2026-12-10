package com.bsb.newmobile.transaction.domain.usecase

import androidx.paging.PagingData
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface GetVirtualAccountsUseCase {
    /** A null [categoryId] searches every category. */
    operator fun invoke(categoryId: String?, keyword: String): Flow<PagingData<VirtualAccountService>>
}

class GetVirtualAccountsUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : GetVirtualAccountsUseCase {

    override fun invoke(categoryId: String?, keyword: String): Flow<PagingData<VirtualAccountService>> {
        return repository.getVirtualAccounts(categoryId = categoryId, keyword = keyword)
    }
}
