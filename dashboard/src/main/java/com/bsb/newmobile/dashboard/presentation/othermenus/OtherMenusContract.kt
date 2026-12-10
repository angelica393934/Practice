package com.bsb.newmobile.dashboard.presentation.othermenus

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.bsb.newmobile.dashboard.R

enum class OtherMenuSection(@StringRes val titleRes: Int) {
    TOP(R.string.lainnya_section_menu_teratas),
    TOP_UP(R.string.lainnya_section_top_up),
    TAGIHAN(R.string.lainnya_section_tagihan),
    TRAVEL(R.string.lainnya_section_travel),
    PAJAK_PENDIDIKAN(R.string.lainnya_section_pajak_pendidikan),
    ZISWAF(R.string.lainnya_section_ziswaf);

    val items: List<OtherMenuItem>
        get() = OtherMenuItem.entries.filter { it.section == this }

    val isExpandable: Boolean get() = this != TOP
}

enum class OtherMenuItem(
    val section: OtherMenuSection,
    @StringRes val titleRes: Int,
    @DrawableRes val iconRes: Int? = null,
) {
    // ---- Menu Teratas ----
    TRANSFER(OtherMenuSection.TOP, R.string.menu_transfer, R.drawable.ic_menu_transfer),
    VIRTUAL_ACCOUNT(OtherMenuSection.TOP, R.string.menu_virtual_account, R.drawable.ic_menu_virtual_account),
    BSB_CASH(OtherMenuSection.TOP, R.string.menu_bsb_cash, R.drawable.ic_menu_bsb_cash),
    CARDLESS(OtherMenuSection.TOP, R.string.menu_cardless_transaction, R.drawable.ic_menu_cardless),

    // ---- Top Up ----
    PULSA(OtherMenuSection.TOP_UP, R.string.menu_pulsa, iconRes =R.drawable.ic_menu_pulsa ),
    PAKET_DATA(OtherMenuSection.TOP_UP, R.string.menu_paket_data, iconRes= R.drawable.ic_menu_paket_data),
    GOPAY(OtherMenuSection.TOP_UP, R.string.menu_gopay, R.drawable.ic_menu_gopay),
    TOP_UP_BSB_CASH(OtherMenuSection.TOP_UP, R.string.menu_bsb_cash, R.drawable.ic_menu_bsb_cash),
    OVO(OtherMenuSection.TOP_UP, R.string.menu_ovo, R.drawable.ic_menu_ovo),
    SHOPEE_PAY(OtherMenuSection.TOP_UP, R.string.menu_shopee_pay, R.drawable.ic_menu_shopee_pay),

    // ---- Tagihan ----
    PDAM(OtherMenuSection.TAGIHAN, R.string.menu_pdam, R.drawable.ic_menu_pdam),
    BPJS(OtherMenuSection.TAGIHAN, R.string.menu_bpjs, R.drawable.ic_menu_bpjs),
    TELKOM(OtherMenuSection.TAGIHAN, R.string.menu_telkom, R.drawable.ic_menu_telkom),
    MNC(OtherMenuSection.TAGIHAN, R.string.menu_mnc, R.drawable.ic_menu_mnc),
    TOKOPEDIA(OtherMenuSection.TAGIHAN, R.string.menu_tokopedia, R.drawable.ic_menu_tokopedia),
    MUSI(OtherMenuSection.TAGIHAN, R.string.menu_musi, R.drawable.ic_menu_musi),
    GAS_PETRO(OtherMenuSection.TAGIHAN, R.string.menu_gas_petro, R.drawable.ic_menu_gas),
    PUSRI(OtherMenuSection.TAGIHAN, R.string.menu_pusri, R.drawable.ic_menu_pusri),

    // ---- Travel dan Tiket ----
    KAI(OtherMenuSection.TRAVEL, R.string.menu_kai, R.drawable.ic_menu_kai),
    GARUDA(OtherMenuSection.TRAVEL, R.string.menu_garuda, R.drawable.ic_menu_garuda),
    LION_AIR(OtherMenuSection.TRAVEL, R.string.menu_lion_air, R.drawable.ic_menu_lion),

    // ---- Pajak dan Pendidikan ----
    SAMSAT(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_samsat,R.drawable.ic_menu_samsat),
    PBB(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_pbb,R.drawable.ic_menu_pbb),
    UNSRI(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_unsri,R.drawable.ic_menu_unsri),
    UMP(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_ump, R.drawable.ic_menu_ump),
    TRIDINANTI(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_tridinanti, R.drawable.ic_menu_tridinanti),
    UIN(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_uin, R.drawable.ic_menu_uin),
    PGRI(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_pgri, R.drawable.ic_menu_pgri),
    STIKP(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_stikp, R.drawable.ic_menu_stikp),
    STIK(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_stik, R.drawable.ic_menu_stik),
    IAIN(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_iain, R.drawable.ic_menu_iain),
    UB(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_ub, R.drawable.ic_menu_ub),
    UBD(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_ubd, R.drawable.ic_menu_ubd),
    IKEST(OtherMenuSection.PAJAK_PENDIDIKAN, R.string.menu_ikest, R.drawable.ic_menu_ikest),

    // ---- Ziswaf ----
    ZAKAT(OtherMenuSection.ZISWAF, R.string.menu_zakat, R.drawable.ic_menu_zakat),
    INFAQ(OtherMenuSection.ZISWAF, R.string.menu_infaq, R.drawable.ic_menu_infaq),
    WAKAF(OtherMenuSection.ZISWAF, R.string.menu_wakaf, R.drawable.ic_menu_wakaf);
}

sealed interface OtherMenusIntent {
    data class QueryChanged(val query: String) : OtherMenusIntent
    data object ClearQuery : OtherMenusIntent
    data class ToggleSection(val section: OtherMenuSection) : OtherMenusIntent
    data class ClickMenuItem(val item: OtherMenuItem) : OtherMenusIntent
    data object Back : OtherMenusIntent
}

sealed interface OtherMenusEvent {
    data class QueryUpdated(val query: String) : OtherMenusEvent
    data class SearchQueryUpdated(val query: String) : OtherMenusEvent
    data class SectionToggled(val section: OtherMenuSection) : OtherMenusEvent
}

data class OtherMenusState(
    val query: String = "",
    /** Debounced copy of [query] that the menu list is filtered by. */
    val searchQuery: String = "",
    val expandedSections: Set<OtherMenuSection> = emptySet(),
) {
    val isSearching: Boolean get() = searchQuery.isNotBlank()

    val sections: List<OtherMenuSection> get() = OtherMenuSection.entries

    fun queryChanged(query: String) = copy(query = query)

    fun searchQueryChanged(searchQuery: String) = copy(searchQuery = searchQuery)

    fun sectionToggled(section: OtherMenuSection) = copy(
        expandedSections = if (section in expandedSections) {
            expandedSections - section
        } else {
            expandedSections + section
        }
    )
}

sealed interface OtherMenusEffect {
    data object ShowComingSoon : OtherMenusEffect
    data object NavigateToTransfer : OtherMenusEffect
    data object NavigateToVirtualAccount : OtherMenusEffect
    data object NavigateBack : OtherMenusEffect
}