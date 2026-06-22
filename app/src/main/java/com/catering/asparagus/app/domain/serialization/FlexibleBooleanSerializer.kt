package com.catering.asparagus.app.domain.serialization

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull

/**
 * Decodes API booleans sent as `true`/`false`, `1`/`0`, or `null`.
 * Treats missing/null/0/false as disabled; only `true` and `1` are enabled.
 */
object FlexibleBooleanSerializer : KSerializer<Boolean?> {
    override val descriptor: SerialDescriptor =
        PrimitiveSerialDescriptor("FlexibleBoolean", PrimitiveKind.BOOLEAN)

    override fun deserialize(decoder: Decoder): Boolean? {
        if (decoder !is JsonDecoder) return decoder.decodeBoolean()
        return when (val element = decoder.decodeJsonElement()) {
            JsonNull -> null
            is JsonPrimitive -> when {
                element.isString -> element.content.equals("true", ignoreCase = true) ||
                    element.content == "1"
                else -> element.booleanOrNull ?: (element.intOrNull?.let { it != 0 })
            }
            else -> null
        }
    }

    override fun serialize(encoder: Encoder, value: Boolean?) {
        if (value == null) {
            encoder.encodeNull()
        } else {
            encoder.encodeBoolean(value)
        }
    }
}

fun Boolean?.isEnabledFlag(): Boolean = this == true
