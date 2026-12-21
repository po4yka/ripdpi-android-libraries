package com.poyka.ripdpi.data.strategy

const val TlsFingerprintProfileChromeDesktopStable = "chrome_desktop_stable"
const val TlsFingerprintProfileFirefoxStable = "firefox_stable"
const val TlsFingerprintProfileFirefoxEchStable = "firefox_ech_stable"
const val TlsFingerprintProfileSafariStable = "safari_stable"
const val TlsFingerprintProfileEdgeStable = "edge_stable"

const val EntropyModePopcount = "popcount"
const val EntropyModeShannon = "shannon"
const val EntropyModeCombined = "combined"

fun normalizeTlsFingerprintProfile(value: String): String =
    when (value.trim().lowercase()) {
        TlsFingerprintProfileChromeStable -> TlsFingerprintProfileChromeStable
        TlsFingerprintProfileChromeDesktopStable -> TlsFingerprintProfileChromeDesktopStable
        TlsFingerprintProfileFirefoxStable -> TlsFingerprintProfileFirefoxStable
        TlsFingerprintProfileFirefoxEchStable -> TlsFingerprintProfileFirefoxEchStable
        TlsFingerprintProfileSafariStable -> TlsFingerprintProfileSafariStable
        TlsFingerprintProfileEdgeStable -> TlsFingerprintProfileEdgeStable
        "native_default" -> TlsFingerprintProfileChromeStable
        else -> TlsFingerprintProfileChromeStable
    }

/** Maps imported uTLS fingerprint aliases to supported native profile ids, or rejects unknown aliases. */
fun normalizeImportedTlsFingerprint(value: String): String? =
    when (value.trim().lowercase()) {
        "chrome", TlsFingerprintProfileChromeStable -> TlsFingerprintProfileChromeStable
        "chrome_desktop", TlsFingerprintProfileChromeDesktopStable -> TlsFingerprintProfileChromeDesktopStable
        "firefox", TlsFingerprintProfileFirefoxStable -> TlsFingerprintProfileFirefoxStable
        "firefox_ech", TlsFingerprintProfileFirefoxEchStable -> TlsFingerprintProfileFirefoxEchStable
        "safari", TlsFingerprintProfileSafariStable -> TlsFingerprintProfileSafariStable
        "edge", TlsFingerprintProfileEdgeStable -> TlsFingerprintProfileEdgeStable
        else -> null
    }

fun tlsFingerprintProfileSummary(value: String): String =
    when (normalizeTlsFingerprintProfile(value)) {
        TlsFingerprintProfileChromeStable -> "Chrome stable"
        TlsFingerprintProfileChromeDesktopStable -> "Chrome desktop stable"
        TlsFingerprintProfileFirefoxStable -> "Firefox stable"
        TlsFingerprintProfileFirefoxEchStable -> "Firefox stable (ECH)"
        TlsFingerprintProfileSafariStable -> "Safari stable"
        TlsFingerprintProfileEdgeStable -> "Edge stable"
        else -> "Chrome stable"
    }

fun normalizeEntropyMode(value: String): String =
    when (value.trim().lowercase()) {
        EntropyModePopcount -> EntropyModePopcount
        EntropyModeShannon -> EntropyModeShannon
        EntropyModeCombined -> EntropyModeCombined
        else -> EntropyModeDisabled
    }

private const val EntropyModeCombinedProto = 3

fun entropyModeFromProto(value: Int): String =
    when (value) {
        1 -> EntropyModePopcount
        2 -> EntropyModeShannon
        EntropyModeCombinedProto -> EntropyModeCombined
        else -> EntropyModeDisabled
    }

fun entropyModeToProto(value: String): Int =
    when (normalizeEntropyMode(value)) {
        EntropyModePopcount -> 1
        EntropyModeShannon -> 2
        EntropyModeCombined -> EntropyModeCombinedProto
        else -> 0
    }
