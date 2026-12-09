package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.UserAccount

interface GetPrimaryUserAccountUseCase {
    suspend operator fun invoke(): Result<UserAccount>
}
