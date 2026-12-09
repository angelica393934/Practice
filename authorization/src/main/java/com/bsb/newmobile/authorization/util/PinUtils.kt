package com.bsb.newmobile.authorization.util

const val WEAK_PIN_ERROR_MESSAGE =
    "PIN tidak boleh berupa angka berurutan, angka yang sama, nomor telepon atau tanggal lahir. Silakan buat PIN yang lebih aman."

fun isWeakPin(pin: String): Boolean {
    if (pin.length != 6) return false

    // 1. All same digits (e.g. 111111, 000000, 222222)
    if (pin.all { it == pin[0] }) return true

    // 2. Sequential ascending (e.g. 123456, 234567, 012345, 567890)
    val isAscending = (1 until pin.length).all { i ->
        val prev = pin[i - 1].digitToInt()
        val curr = pin[i].digitToInt()
        curr == (prev + 1) % 10
    }
    if (isAscending) return true

    // 3. Sequential descending (e.g. 654321, 543210, 987654)
    val isDescending = (1 until pin.length).all { i ->
        val prev = pin[i - 1].digitToInt()
        val curr = pin[i].digitToInt()
        curr == (prev - 1 + 10) % 10
    }
    if (isDescending) return true

    // 4. Repeating pattern (e.g. 121212, 123123)
    if (pin.take(3) == pin.drop(3)) return true
    if (pin.chunked(2).distinct().size == 1) return true

    return false
}
