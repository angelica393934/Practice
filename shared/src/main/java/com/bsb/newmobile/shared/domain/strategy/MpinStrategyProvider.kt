package com.bsb.newmobile.shared.domain.strategy

import com.bsb.newmobile.navigation.utils.enums.MpinPurpose
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MpinStrategyProvider @Inject constructor(
    strategies: Set<@JvmSuppressWildcards MpinStrategy>
) {
    private val strategyMap: Map<MpinPurpose, MpinStrategy> =
        strategies.flatMap { strategy ->
            strategy.purposes.map { it to strategy }
        }.toMap()

    fun getStrategy(purpose: MpinPurpose): MpinStrategy =
        strategyMap[purpose] ?: error("Unknown MpinPurpose: $purpose")
}
