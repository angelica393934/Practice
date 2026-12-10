package com.bsb.newmobile.transfer.data.remote

import com.bsb.newmobile.core.model.BaseResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import com.bsb.newmobile.transfer.data.model.request.DeleteBeneficiariesRequest
import com.bsb.newmobile.transfer.data.model.request.ExecuteTransferRequest
import com.bsb.newmobile.transfer.data.model.request.GetBeneficiariesRequest
import com.bsb.newmobile.transfer.data.model.request.GetTransferStatusRequest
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
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

class TransferRemoteDataSourceImpl @Inject constructor(
    private val apiClient: TransferApiClient
) : TransferRemoteDataSource {

    override suspend fun getRecentRecipients(): BaseResponse<RecentRecipientsDataResponse> {
        return safeApiCall { apiClient.getRecentRecipients() }
    }

    override suspend fun getBeneficiaries(query: String?): BaseResponse<BeneficiariesDataResponse> {
        return safeApiCall { apiClient.getBeneficiaries(GetBeneficiariesRequest(q = query)) }
    }

    override suspend fun inquireRecipient(request: RecipientInquiryRequest): BaseResponse<RecipientInquiryResponse> {
        return safeApiCall { apiClient.inquireRecipient(request) }
    }

    override suspend fun quoteTransfer(request: TransferQuoteRequest): BaseResponse<TransferQuoteResponse> {
        return safeApiCall { apiClient.quoteTransfer(request) }
    }

    override suspend fun executeTransfer(
        idempotencyKey: String,
        request: ExecuteTransferRequest
    ): BaseResponse<ExecuteTransferResponse> {
        // TODO: replace with real device signature once device binding/signing is available
        val signature = UUID.randomUUID().toString().replace("-", "")
        return safeApiCall {
            apiClient.executeTransfer(
                timestamp = Instant.now().toString(),
                nonce = UUID.randomUUID().toString(),
                idempotencyKey = UUID.randomUUID().toString(),
                signature = signature,
                request = request
            )
        }
    }

    override suspend fun getTransferStatus(reference: String): BaseResponse<ExecuteTransferResponse> {
        return safeApiCall { apiClient.getTransferStatus(GetTransferStatusRequest(reference = reference)) }
    }

    override suspend fun getBanks(): BaseResponse<GetBanksDataResponse> {
        return safeApiCall { apiClient.getBanks() }
    }

    override suspend fun getTransferServices(request: TransferServicesRequest): BaseResponse<TransferServicesDataResponse> {
        return safeApiCall { apiClient.getTransferServices(request) }
    }

    override suspend fun updateBeneficiaryAlias(
        id: String,
        request: UpdateRecipientAliasRequest
    ): BaseResponse<UpdateRecipientAliasDataResponse> {
        return safeApiCall { apiClient.updateBeneficiaryAlias(UpdateRecipientAliasRequest(id = id, alias = request.alias)) }
    }

    override suspend fun deleteBeneficiaries(request: DeleteBeneficiariesRequest): BaseResponse<DeleteBeneficiariesDataResponse> {
        return safeApiCall { apiClient.deleteBeneficiaries(request) }
    }
}
