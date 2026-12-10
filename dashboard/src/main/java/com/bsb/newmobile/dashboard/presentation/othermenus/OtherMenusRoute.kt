package com.bsb.newmobile.dashboard.presentation.othermenus

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.coreui.molecule.bottomsheet.soon.ComingSoonBottomSheet

@Composable
fun OtherMenusRoute(
    onBack: () -> Unit,
    onNavigateToTransfer: () -> Unit,
    onNavigateToVirtualAccount: () -> Unit,
    viewModel: OtherMenusViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showComingSoonSheet by remember { mutableStateOf(false) }
    val currentOnBack by rememberUpdatedState(onBack)
    val currentOnNavigateToTransfer by rememberUpdatedState(onNavigateToTransfer)
    val currentOnNavigateToVirtualAccount by rememberUpdatedState(onNavigateToVirtualAccount)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                OtherMenusEffect.ShowComingSoon -> showComingSoonSheet = true
                OtherMenusEffect.NavigateToTransfer -> currentOnNavigateToTransfer()
                OtherMenusEffect.NavigateToVirtualAccount -> currentOnNavigateToVirtualAccount()
                OtherMenusEffect.NavigateBack -> currentOnBack()
            }
        }
    }

    if (showComingSoonSheet) {
        ComingSoonBottomSheet(
            onDismissRequest = { showComingSoonSheet = false }
        )
    }

    OtherMenusScreen(
        state = state,
        onIntent = viewModel::onIntent,
    )
}