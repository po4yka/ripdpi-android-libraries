package com.poyka.ripdpi.data.strategy

val TcpChainStepKind.isTlsPrelude: Boolean
    get() = this == TcpChainStepKind.TlsRec || this == TcpChainStepKind.TlsRandRec

fun primaryTcpChainStep(tcpSteps: List<TcpChainStepModel>): TcpChainStepModel? =
    tcpSteps.firstOrNull { !it.kind.isTlsPrelude }

fun primaryDesyncMethod(tcpSteps: List<TcpChainStepModel>): String =
    primaryTcpChainStep(tcpSteps)?.kind?.desyncMethodLabel() ?: "none"

fun tlsPreludeTcpChainStep(tcpSteps: List<TcpChainStepModel>): TcpChainStepModel? =
    tcpSteps.firstOrNull { it.kind.isTlsPrelude }

fun replaceTlsPreludeTcpChainSteps(
    tcpSteps: List<TcpChainStepModel>,
    newPreludeSteps: List<TcpChainStepModel>,
): List<TcpChainStepModel> {
    val updated =
        newPreludeSteps.map(::normalizeTcpChainStepModel) +
            tcpSteps.filterNot { it.kind.isTlsPrelude }
    validateTcpChain(updated)
    return updated
}

@Suppress("ReturnCount")
fun rewritePrimaryTcpMarker(
    tcpSteps: List<TcpChainStepModel>,
    marker: String,
): List<TcpChainStepModel> {
    val index = tcpSteps.indexOfFirst { !it.kind.isTlsPrelude }
    if (index < 0) {
        return tcpSteps
    }
    val step = tcpSteps[index]
    if (!step.kind.supportsAdaptiveMarker) {
        return tcpSteps
    }
    return tcpSteps.toMutableList().apply {
        this[index] = normalizeTcpChainStepModel(step.copy(marker = marker))
    }
}
