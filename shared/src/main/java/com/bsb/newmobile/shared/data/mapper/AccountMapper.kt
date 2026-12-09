package com.bsb.newmobile.shared.data.mapper

import com.bsb.newmobile.shared.data.model.response.SetPrimaryAccountResponse
import com.bsb.newmobile.shared.data.model.response.UserAccountItemResponse
import com.bsb.newmobile.shared.domain.model.SetPrimaryAccountResult
import com.bsb.newmobile.shared.domain.model.UserAccount
import java.text.NumberFormat
import java.util.Locale

fun SetPrimaryAccountResponse.toDomain(): SetPrimaryAccountResult =
    SetPrimaryAccountResult(
        accountNumber = accountNumber.orEmpty(),
        isPrimary = isPrimary ?: false,
    )

fun UserAccountItemResponse.toDomain(): UserAccount {
    val cleanBalance = balance?.replace("Rp", "")?.replace(" ", "")?.trim()
    val parsedBalance = cleanBalance?.toDoubleOrNull() ?: 0.0
    val numberFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    val formatted = "Rp${numberFormat.format(parsedBalance)}"

    return UserAccount(
        accountNumber = accountNumber.orEmpty(),
        ownerName = ownerName.orEmpty(),
        accountType = accountType.orEmpty(),
        productName = productName.orEmpty(),
        currency = currency ?: "IDR",
        balance = parsedBalance,
        formattedBalance = formatted,
        isPrimary = isPrimary ?: false,
        cardImageUrl = cardImageUrl,
        isTransferable = isTransferable ?: true,
    )
}
