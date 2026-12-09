package com.bsb.newmobile.membership.data.remote

import com.bsb.newmobile.corenetwork.model.ApiResponse
import com.bsb.newmobile.corenetwork.utils.safeApiCall
import com.bsb.newmobile.membership.data.model.request.CreateCredentialsRequest
import com.bsb.newmobile.membership.data.model.request.LoginRequest
import com.bsb.newmobile.membership.data.model.request.SetLoginPinRequest
import com.bsb.newmobile.membership.data.model.response.CreateCredentialsDataResponse
import com.bsb.newmobile.membership.data.model.response.LoginDataResponse
import com.bsb.newmobile.membership.data.model.response.SetLoginPinDataResponse
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

class MembershipRemoteDataSourceImpl @Inject constructor(
    private val apiClient: MembershipApiClient
) : MembershipRemoteDataSource {

    override suspend fun login(request: LoginRequest): ApiResponse<LoginDataResponse> {
        // TODO: replace with real device signature once device binding/signing is available
        val signature = UUID.randomUUID().toString().replace("-", "")
        return safeApiCall {
            apiClient.login(
                timestamp = Instant.now().toString(),
                nonce = UUID.randomUUID().toString(),
                signature = signature,
                request = request
            )
        }
    }

    override suspend fun createCredentials(
        userId: String,
        password: String
    ): ApiResponse<CreateCredentialsDataResponse> {
        return safeApiCall {
            apiClient.createCredentials(
                CreateCredentialsRequest(
                    password = password
                )
            )
        }
    }

    override suspend fun setLoginPin(pin: String): ApiResponse<SetLoginPinDataResponse> {
        // TODO: replace with real device signature once device binding/signing is available
        val signature = UUID.randomUUID().toString().replace("-", "")
        return safeApiCall {
            apiClient.setLoginPin(
                timestamp = Instant.now().toString(),
                nonce = UUID.randomUUID().toString(),
                signature = signature,
                request = SetLoginPinRequest(pin = pin)
            )
        }
    }
}
