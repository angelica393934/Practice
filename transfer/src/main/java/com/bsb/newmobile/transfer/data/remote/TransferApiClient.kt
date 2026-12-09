package com.bsb.newmobile.transfer.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.utils.HeaderKeys
import com.bsb.newmobile.transfer.data.model.request.DeleteBeneficiariesRequest
import com.bsb.newmobile.transfer.data.model.request.ExecuteTransferRequest
import com.bsb.newmobile.transfer.data.model.request.RecipientInquiryRequest
import com.bsb.newmobile.transfer.data.model.request.TransferQuoteRequest
import com.bsb.newmobile.transfer.data.model.request.UpdateRecipientAliasRequest
import com.bsb.newmobile.transfer.data.model.response.BeneficiariesDataResponse
import com.bsb.newmobile.transfer.data.model.response.DeleteBeneficiariesDataResponse
import com.bsb.newmobile.transfer.data.model.response.ExecuteTransferResponse
import com.bsb.newmobile.transfer.data.model.response.GetBanksDataResponse
import com.bsb.newmobile.transfer.data.model.response.RecentRecipientsDataResponse
import com.bsb.newmobile.transfer.data.model.response.RecipientInquiryResponse
import com.bsb.newmobile.transfer.data.model.response.TransferQuoteResponse
import com.bsb.newmobile.transfer.data.model.response.UpdateRecipientAliasDataResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TransferApiClient {

    @GET("v1/transfers/recent-recipients")
    suspend fun getRecentRecipients(

    ): Response<BaseResponse<RecentRecipientsDataResponse>>

    @GET("v1/beneficiaries")
    suspend fun getBeneficiaries(
        @Query("q") query: String? = null,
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

    @GET("v1/transfers/{reference}")
    suspend fun getTransferStatus(
        @Path("reference") reference: String,
    ): Response<BaseResponse<ExecuteTransferResponse>>

    @GET("v1/transfers/banks")
    suspend fun getBanks(): Response<BaseResponse<GetBanksDataResponse>>

    @PATCH("v1/beneficiaries/{id}")
    suspend fun updateBeneficiaryAlias(
        @Path("id") id: String,
        @Body request: UpdateRecipientAliasRequest,
    ): Response<BaseResponse<UpdateRecipientAliasDataResponse>>

    @HTTP(method = "DELETE", path = "v1/beneficiaries", hasBody = true)
    suspend fun deleteBeneficiaries(
        @Body request: DeleteBeneficiariesRequest,
    ): Response<BaseResponse<DeleteBeneficiariesDataResponse>>
}
