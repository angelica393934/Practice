package com.bsb.newmobile.shared.domain.usecase

import com.bsb.newmobile.shared.domain.model.UserAccount

interface GetAccountsUseCase {
    suspend operator fun invoke(): Result<List<UserAccount>>
}
