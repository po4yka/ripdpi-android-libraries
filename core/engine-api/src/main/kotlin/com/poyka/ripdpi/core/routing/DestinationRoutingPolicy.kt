package com.poyka.ripdpi.core.routing

import com.poyka.ripdpi.core.LocalSocksCredentials
import java.util.Collections

class DestinationRoutingPolicy(
    rules: List<DestinationRoutingRule> = emptyList(),
    val defaultAction: DestinationRoutingAction = DestinationRoutingAction.TUNNELED,
    val canonicalDigest: String,
    upstreams: List<DestinationRoutingUpstream> = emptyList(),
) {
    val rules: List<DestinationRoutingRule> = rules.immutableCopy()
    val upstreams: List<DestinationRoutingUpstream> = upstreams.immutableCopy()

    val upstreamIds: Set<Long> get() = rules.mapNotNullTo(linkedSetOf(), DestinationRoutingRule::upstreamId)

    fun withUpstreams(upstreams: List<DestinationRoutingUpstream>): DestinationRoutingPolicy =
        DestinationRoutingPolicy(rules, defaultAction, canonicalDigest, upstreams)

    override fun equals(other: Any?): Boolean =
        this === other ||
            (
                other is DestinationRoutingPolicy &&
                    rules == other.rules &&
                    defaultAction == other.defaultAction &&
                    canonicalDigest == other.canonicalDigest &&
                    upstreams == other.upstreams
            )

    override fun hashCode(): Int {
        var result = rules.hashCode()
        result = HashMultiplier * result + defaultAction.hashCode()
        result = HashMultiplier * result + canonicalDigest.hashCode()
        return HashMultiplier * result + upstreams.hashCode()
    }

    override fun toString(): String =
        "DestinationRoutingPolicy(rules=$rules, defaultAction=$defaultAction, " +
            "canonicalDigest=$canonicalDigest, upstreams=${upstreams.size})"
}

class DestinationRoutingRule(
    val action: DestinationRoutingAction,
    val network: DestinationRoutingNetwork,
    domains: List<DestinationDomainMatcher> = emptyList(),
    ipRanges: List<DestinationIpMatcher> = emptyList(),
    destinationPorts: List<DestinationPortRange> = emptyList(),
    appTags: List<String> = emptyList(),
    val upstreamId: Long? = null,
) {
    val domains: List<DestinationDomainMatcher> = domains.immutableCopy()
    val ipRanges: List<DestinationIpMatcher> = ipRanges.immutableCopy()
    val destinationPorts: List<DestinationPortRange> = destinationPorts.immutableCopy()
    val appTags: List<String> = appTags.immutableCopy()

    override fun equals(other: Any?): Boolean =
        this === other ||
            (
                other is DestinationRoutingRule &&
                    action == other.action &&
                    network == other.network &&
                    domains == other.domains &&
                    ipRanges == other.ipRanges &&
                    destinationPorts == other.destinationPorts &&
                    appTags == other.appTags &&
                    upstreamId == other.upstreamId
            )

    override fun hashCode(): Int {
        var result = action.hashCode()
        result = HashMultiplier * result + network.hashCode()
        result = HashMultiplier * result + domains.hashCode()
        result = HashMultiplier * result + ipRanges.hashCode()
        result = HashMultiplier * result + destinationPorts.hashCode()
        result = HashMultiplier * result + appTags.hashCode()
        return HashMultiplier * result + upstreamId.hashCode()
    }

    override fun toString(): String =
        "DestinationRoutingRule(action=$action, network=$network, domains=$domains, " +
            "ipRanges=$ipRanges, destinationPorts=$destinationPorts, appTags=${appTags.size}, " +
            "upstreamId=$upstreamId)"
}

data class DestinationRoutingUpstream(
    val id: Long,
    val port: Int,
    val credentials: LocalSocksCredentials,
)

enum class DestinationRoutingAction {
    TUNNELED,
    DIRECT,
    BLOCK,
    UPSTREAM,
}

enum class DestinationRoutingNetwork {
    TCP,
    UDP,
    BOTH,
}

data class DestinationDomainMatcher(
    val kind: DestinationDomainMatcherKind,
    val value: String,
)

enum class DestinationDomainMatcherKind {
    EXACT,
    SUFFIX,
    GEOSITE,
}

data class DestinationIpMatcher(
    val kind: DestinationIpMatcherKind,
    val value: String,
)

enum class DestinationIpMatcherKind {
    CIDR,
    GEO_IP,
}

data class DestinationPortRange(
    val start: Int,
    val endInclusive: Int,
)

private fun <T> List<T>.immutableCopy(): List<T> = Collections.unmodifiableList(ArrayList(this))

private const val HashMultiplier = 31
