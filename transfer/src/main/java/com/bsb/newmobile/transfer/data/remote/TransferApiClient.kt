package com.bsb.newmobile.transfer.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.utils.HeaderKeys
import com.bsb.newmobile.transfer.data.model.request.DeleteBeneficiariesRequest
import com.bsb.newmobile.transfer.data.model.request.ExecuteTransferRequest
import com.bsb.newmobile.transfer.data.model.request.GetBeneficiariesRequest
import com.bsb.newmobile.transfer.data.model.request.GetTransferStatusRequest
import com.bsb.newmobile.transfer.data.model.request.RecipientInquiryRequest
import com.bsb.newmobile.transfer.data.model.request.TransferQuoteRequest
import com.bsb.newmobile.transfer.data.model.request.TransferServicesRequest
import com.bsb.newmobile.transfer.data.model.request.UpdateRecipientAliasRequest
import com.bsb.newmobile.transfer.data.model.response.BeneficiariesDataResponse
import com.bsb.newmobile.transfer.data.model.response.DeleteBeneficiariesDataResponse
import com.bsb.newmobile.transfer.data.model.response.ExecuteTransferResponse
import com.bsb.newmobile.transfer.data.model.response.GetBanksDataResponse
import com.bsb.newmobile.transfer.data.model.response.RecentRecipientsDataResponse
import com.bsb.newmobile.transfer.data.model.response.RecipientInquiryResponse
import com.bsb.newmobile.transfer.data.model.response.TransferQuoteResponse
import com.bsb.newmobile.transfer.data.model.response.TransferServicesDataResponse
import com.bsb.newmobile.transfer.data.model.response.UpdateRecipientAliasDataResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface TransferApiClient {

    @POST("v2/transfers/recent-recipients")
    suspend fun getRecentRecipients(): Response<BaseResponse<RecentRecipientsDataResponse>>

    @POST("v2/beneficiaries/list")
    suspend fun getBeneficiaries(
        @Body request: GetBeneficiariesRequest = GetBeneficiariesRequest(),
    ): Response<BaseResponse<BeneficiariesDataResponse>>

    @POST("v1/transfers/recipient-inquiry")
    suspend fun inquireRecipient(
        @Body request: RecipientInquiryRequest,
    ): Response<BaseResponse<RecipientInquiryResponse>>

    @POST("v1/transfers/quote")
    suspend fun quoteTransfer(
        @Body request: TransferQuoteRequest,
    ): Response<BaseResponse<TransferQuoteResponse>>

    @POST("v1/transfers")
    suspend fun executeTransfer(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Header(HeaderKeys.TIMESTAMP) timestamp: String,
        @Header(HeaderKeys.NONCE) nonce: String,
        @Header(HeaderKeys.SIGNATURE) signature: String,
        @Body request: ExecuteTransferRequest,
    ): Response<BaseResponse<ExecuteTransferResponse>>

    @POST("v2/transfers/status")
    suspend fun getTransferStatus(
        @Body request: GetTransferStatusRequest,
    ): Response<BaseResponse<ExecuteTransferResponse>>

    @POST("v2/transfers/banks")
    suspend fun getBanks(): Response<BaseResponse<GetBanksDataResponse>>

    @POST("v2/transfers/services")
    suspend fun getTransferServices(
        @Body request: TransferServicesRequest,
    ): Response<BaseResponse<TransferServicesDataResponse>>

    @POST("v2/beneficiaries/alias")
    suspend fun updateBeneficiaryAlias(
        @Body request: UpdateRecipientAliasRequest,
    ): Response<BaseResponse<UpdateRecipientAliasDataResponse>>

    @POST("v2/beneficiaries/delete")
    suspend fun deleteBeneficiaries(
        @Body request: DeleteBeneficiariesRequest,
    ): Response<BaseResponse<DeleteBeneficiariesDataResponse>>
}
