package com.poyka.ripdpi.data.strategy

import kotlinx.serialization.Serializable

@Serializable
data class NumericRangeModel(
    val start: Long? = null,
    val end: Long? = null,
) {
    val isEmpty: Boolean
        get() = start == null && end == null
}

@Serializable
data class ActivationFilterModel(
    val round: NumericRangeModel = NumericRangeModel(),
    val payloadSize: NumericRangeModel = NumericRangeModel(),
    val streamBytes: NumericRangeModel = NumericRangeModel(),
    val tcpHasTimestamp: Boolean? = null,
    val tcpHasEch: Boolean? = null,
    val tcpWindowBelow: Int? = null,
    val tcpMssBelow: Int? = null,
) {
    val isEmpty: Boolean
        get() =
            round.isEmpty &&
                payloadSize.isEmpty &&
                streamBytes.isEmpty &&
                tcpHasTimestamp == null &&
                tcpHasEch == null &&
                tcpWindowBelow == null &&
                tcpMssBelow == null

    val hasTcpStatePredicates: Boolean
        get() = tcpHasTimestamp != null || tcpHasEch != null || tcpWindowBelow != null || tcpMssBelow != null
}
