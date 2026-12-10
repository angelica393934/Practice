package com.bsb.newmobile.transaction.presentation.virtualaccount.ack

import com.bsb.newmobile.coreui.screen.ack.AckReceipt
import com.bsb.newmobile.coreui.screen.ack.AckStrategy
import com.bsb.newmobile.transaction.domain.usecase.GetVirtualAccountTransactionDetailUseCase
import javax.inject.Inject

class VirtualAccountAckStrategy @Inject constructor(
    private val getVirtualAccountTransactionDetailUseCase: GetVirtualAccountTransactionDetailUseCase,
) : AckStrategy {

    override suspend fun load(id: String): AckReceipt =
        getVirtualAccountTransactionDetailUseCase(id).toAckReceipt()
}
