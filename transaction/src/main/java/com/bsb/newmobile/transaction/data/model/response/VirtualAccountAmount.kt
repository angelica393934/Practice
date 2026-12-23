package com.bsb.newmobile.transaction.data.model.response

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonPrimitive

// The VA API sends amounts as decimal strings ("350000.00"), which a plain Long can't parse
typealias VirtualAccountAmount = @Serializable(with = VirtualAccountAmountSerializer::class) Long

// Reads "350000.00" and 350000. Anything else fails the response instead of showing a wrong amount
// Writes "350000.00", the format the VA API expects in requests
object VirtualAccountAmountSerializer : KSerializer<Long> {

    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("VirtualAccountAmount", PrimitiveKind.STRING)

    override fun deserialize(decoder: Decoder): Long {
        val element = (decoder as JsonDecoder).decodeJsonElement()
        return (element as? JsonPrimitive)?.content?.toBigDecimalOrNull()?.toLong()
            ?: throw SerializationException("Invalid VA amount")
    }

    override fun serialize(encoder: Encoder, value: Long) =
        encoder.encodeString(value.toBigDecimal().setScale(2).toPlainString())
}
