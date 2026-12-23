package com.bsb.newmobile.transaction.domain.usecase

import androidx.paging.PagingData
import com.bsb.newmobile.transaction.domain.model.VirtualAccountSavedItem
import com.bsb.newmobile.transaction.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface GetVirtualAccountSavedListUseCase {
    operator fun invoke(keyword: String): Flow<PagingData<VirtualAccountSavedItem>>
}

class GetVirtualAccountSavedListUseCaseImpl @Inject constructor(
    private val repository: TransactionRepository,
) : GetVirtualAccountSavedListUseCase {

    override fun invoke(keyword: String): Flow<PagingData<VirtualAccountSavedItem>> {
        return repository.getVirtualAccountSavedList(keyword = keyword)
    }
}
