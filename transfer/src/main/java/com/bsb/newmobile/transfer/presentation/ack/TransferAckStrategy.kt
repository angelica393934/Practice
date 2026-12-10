package com.bsb.newmobile.transfer.presentation.ack

import com.bsb.newmobile.coreui.screen.ack.AckReceipt
import com.bsb.newmobile.coreui.screen.ack.AckStatus
import com.bsb.newmobile.coreui.screen.ack.AckStrategy
import com.bsb.newmobile.transfer.domain.model.TransferReceipt
import com.bsb.newmobile.transfer.domain.usecase.GetTransferReceiptUseCase
import com.bsb.newmobile.transfer.domain.usecase.SaveRecentRecipientUseCase
import javax.inject.Inject

class TransferAckStrategy @Inject constructor(
    private val getTransferReceiptUseCase: GetTransferReceiptUseCase,
    private val saveRecentRecipientUseCase: SaveRecentRecipientUseCase,
) : AckStrategy {

    override suspend fun load(id: String): AckReceipt {
        val receipt = getTransferReceiptUseCase(id)
        saveRecentRecipientIfSuccess(receipt)
        return receipt.toAckReceipt()
    }

    private suspend fun saveRecentRecipientIfSuccess(receipt: TransferReceipt) {
        if (AckStatus.from(receipt.status) != AckStatus.SUCCESS) return
        // Saving recent recipient is best-effort, it must not affect the ack screen.
        runCatching { saveRecentRecipientUseCase(receipt) }
    }
}
