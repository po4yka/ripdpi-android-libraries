package com.poyka.ripdpi.data.strategy

const val DefaultAdaptiveFakeTtlDelta = -1
const val DefaultAdaptiveFakeTtlMin = 3
const val DefaultAdaptiveFakeTtlMax = 12
const val DefaultAdaptiveFakeTtlFallback = 8
const val DefaultAdaptiveFallbackCacheTtlSeconds = 90
const val DefaultAdaptiveFallbackCachePrefixV4 = 24
const val DefaultFakeSni = "www.iana.org"
const val FakePayloadProfileCompatDefault = "compat_default"
const val QuicInitialModeRouteAndCache = "route_and_cache"
const val QuicFakeProfileDisabled = "disabled"
const val FakeTlsSourceProfile = "profile"

const val CanonicalDefaultSplitMarker = "host+1"
const val DefaultFakeOffsetMarker = "0"

const val FakeOrderDefault = "0"
const val FakeSeqModeDuplicate = "duplicate"

const val TlsFingerprintProfileChromeStable = "chrome_stable"
const val EntropyModeDisabled = "disabled"
const val DefaultEntropyPaddingTargetPermil = 3400
const val DefaultEntropyPaddingMax = 256
const val DefaultShannonEntropyTargetPermil = 7920
const val DefaultEvolutionEpsilon = 0.1
const val DefaultEvolutionExperimentTtlMs: Long = 30_000L
const val DefaultEvolutionDecayHalfLifeMs: Long = 3_600_000L
const val DefaultEvolutionCooldownAfterFailures: Int = 3
const val DefaultEvolutionCooldownMs: Long = 300_000L
