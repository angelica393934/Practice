package com.bsb.newmobile.transfer.data.remote

import com.bsb.newmobile.core.base.RemoteDataSource
import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.transfer.data.model.request.DeleteBeneficiariesRequest
import com.bsb.newmobile.transfer.data.model.request.ExecuteTransferRequest
import com.bsb.newmobile.transfer.data.model.request.RecipientInquiryRequest
import com.bsb.newmobile.transfer.data.model.request.TransferQuoteRequest
import com.bsb.newmobile.transfer.data.model.request.TransferServicesRequest
import com.bsb.newmobile.transfer.data.model.response.TransferServicesDataResponse
import com.bsb.newmobile.transfer.data.model.request.UpdateRecipientAliasRequest
import com.bsb.newmobile.transfer.data.model.response.BeneficiariesDataResponse
import com.bsb.newmobile.transfer.data.model.response.DeleteBeneficiariesDataResponse
import com.bsb.newmobile.transfer.data.model.response.ExecuteTransferResponse
import com.bsb.newmobile.transfer.data.model.response.GetBanksDataResponse
import com.bsb.newmobile.transfer.data.model.response.RecentRecipientsDataResponse
import com.bsb.newmobile.transfer.data.model.response.RecipientInquiryResponse
import com.bsb.newmobile.transfer.data.model.response.TransferQuoteResponse
import com.bsb.newmobile.transfer.data.model.response.UpdateRecipientAliasDataResponse

interface TransferRemoteDataSource : RemoteDataSource {
    suspend fun getRecentRecipients(): BaseResponse<RecentRecipientsDataResponse>
    suspend fun getBeneficiaries(query: String? = null): BaseResponse<BeneficiariesDataResponse>
    suspend fun inquireRecipient(request: RecipientInquiryRequest): BaseResponse<RecipientInquiryResponse>
    suspend fun quoteTransfer(request: TransferQuoteRequest): BaseResponse<TransferQuoteResponse>
    suspend fun executeTransfer(idempotencyKey: String, request: ExecuteTransferRequest): BaseResponse<ExecuteTransferResponse>
    suspend fun getTransferStatus(reference: String): BaseResponse<ExecuteTransferResponse>
    suspend fun getBanks(): BaseResponse<GetBanksDataResponse>
    suspend fun getTransferServices(request: TransferServicesRequest): BaseResponse<TransferServicesDataResponse>
    suspend fun updateBeneficiaryAlias(id: String, request: UpdateRecipientAliasRequest): BaseResponse<UpdateRecipientAliasDataResponse>
    suspend fun deleteBeneficiaries(request: DeleteBeneficiariesRequest): BaseResponse<DeleteBeneficiariesDataResponse>
}
