package com.bsb.newmobile.transfer.domain.model

data class TransferRecipient(
    val name: String,
    val bankCode: String,
    val bankName: String,
    val accountNumber: String,
    val lastTransferAt: String = "",
    val nameInitials: String = extractInitials(name),
    val id: String = "",
    val alias: String = "",
) {
    val displayName: String
        get() = alias.ifBlank { name }

    val displayInitials: String
        get() = extractInitials(displayName)

    val displayInitialsName: String
        get() = extractInitials(name)

    companion object {
        fun extractInitials(name: String): String {
            val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> "RT"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
            }
        }
    }
}
