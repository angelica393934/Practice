package com.bsb.newmobile.shared.domain.strategy

import com.bsb.newmobile.navigation.utils.enums.OtpPurpose
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OtpStrategyProvider @Inject constructor(
    strategies: Set<@JvmSuppressWildcards OtpStrategy>
) {
    private val strategyMap: Map<OtpPurpose, OtpStrategy>

    init {
        val map = mutableMapOf<OtpPurpose, OtpStrategy>()
        for (strategy in strategies) {
            for (purpose in strategy.purposes) {
                check(!map.containsKey(purpose)) {
                    "Duplicate OtpStrategy registration for OtpPurpose: $purpose"
                }
                map[purpose] = strategy
            }
        }
        strategyMap = map
    }

    fun getStrategy(purpose: OtpPurpose): OtpStrategy =
        strategyMap[purpose] ?: error("Unknown OtpPurpose: $purpose")
}
