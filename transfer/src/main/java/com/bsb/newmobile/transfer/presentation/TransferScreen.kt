package com.bsb.newmobile.transfer.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bsb.newmobile.core.state.Render
import com.bsb.newmobile.core.state.ScreenState
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.button.BsbButton
import com.bsb.newmobile.coreui.atom.button.BsbButtonVariant
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.atom.loading.BsbCircularLoadingIndicator
import com.bsb.newmobile.coreui.atom.spacer.Spacer
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.BsbErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.error.GeneralErrorBottomSheet
import com.bsb.newmobile.coreui.molecule.bottomsheet.soon.ComingSoonBottomSheet
import com.bsb.newmobile.coreui.molecule.dialog.BsbLoadingDialog
import com.bsb.newmobile.coreui.molecule.selectable.BsbSelectableAccountCard
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarVariant
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBarVariant
import com.bsb.newmobile.coreui.screen.stateview.BsbStateView
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.coreui.theme.primitives.TextSize
import com.bsb.newmobile.transfer.R
import com.bsb.newmobile.transfer.domain.model.TransferRecipient
import com.bsb.newmobile.transfer.util.constants.TransferConstants
import kotlinx.coroutines.launch
import com.bsb.newmobile.coreui.R as CoreUiR

@Composable
fun TransferRoute(
    modifier: Modifier = Modifier,
    viewModel: TransferViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToTransferDetail: (TransferRecipient) -> Unit = {},
    onNavigateToNewTransfer: () -> Unit = {},
    onSkipToNewTransfer: () -> Unit = {},
    onNavigateToScheduledTransferIntro: () -> Unit = {},
    onNavigateToScheduledTransferList: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        val scope = this
        viewModel.effect.collect { effect ->
            when (effect) {
                is TransferEffect.ShowSnackbar -> {
                    scope.launch { snackbarHostState.showSnackbar(effect.message) }
                }

                TransferEffect.NavigateBack -> {
                    onNavigateBack()
                }

                is TransferEffect.NavigateToTransferDetail -> {
                    onNavigateToTransferDetail(effect.recipient)
                }

                TransferEffect.NavigateToNewTransfer -> {
                    onNavigateToNewTransfer()
                }

                TransferEffect.SkipToNewTransfer -> {
                    onSkipToNewTransfer()
                }

                TransferEffect.NavigateToScheduledTransferIntro -> {
                    onNavigateToScheduledTransferIntro()
                }

                TransferEffect.NavigateToScheduledTransferList -> {
                    onNavigateToScheduledTransferList()
                }
            }
        }
    }

    TransferScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )

    state.generalError?.let { error ->
        GeneralErrorBottomSheet(
            error = error,
            onRetry = viewModel::onIntent,
            onDismissRequest = { viewModel.onIntent(TransferIntent.DismissGeneralError) },
        )
    }
}

@Composable
fun TransferScreen(
    state: TransferState,
    onIntent: (TransferIntent) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {

    val isPreview = androidx.compose.ui.platform.LocalInspectionMode.current
    val recentList = (state.recipientsState as? ScreenState.Success)?.data
    val savedList = (state.savedRecipientsState as? ScreenState.Success)?.data

    val hasAnyRecipients = !recentList.isNullOrEmpty() || !savedList.isNullOrEmpty()
    val isChecking = state.recipientsState is ScreenState.Loading || state.recipientsState is ScreenState.Default ||
            state.savedRecipientsState is ScreenState.Loading || state.savedRecipientsState is ScreenState.Default

    // ponytail: never render transfer history scaffold when user has no recipients and must skip
    val shouldShowHistory = isPreview || hasAnyRecipients || (!isChecking && (state.recipientsState is ScreenState.Error || state.savedRecipientsState is ScreenState.Error))

    CommonUtils.TransparentStatusBarEffect()

    // ponytail: keep dialog visible and suppress tabs/bottom bar until recipient existence is confirmed
    BsbLoadingDialog(isVisible = state.isSelectingRecipient || !shouldShowHistory)

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.White,
            topBar = {
                BsbTopBar(
                    title = stringResource(R.string.title_transfer),
                    variant = BsbTopBarVariant.BRANDED,
                    onBackClick = { onIntent(TransferIntent.ClickBack) }
                )
            },
            bottomBar = {
                if (shouldShowHistory) {
                    if (state.selectedTab == TransferTab.SAVED && state.isDeleteMode) {
                        DeleteBottomBar(
                            hasSelectedItems = state.selectedDeleteRecipientKeys.isNotEmpty(),
                            onDeleteClick = { onIntent(TransferIntent.ClickDeleteSelectedRecipients) }
                        )
                    } else {
                        TransferBottomBar(
                            onButtonClicked = { onIntent(TransferIntent.ClickTransferNow) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            if (shouldShowHistory) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (TransferConstants.IS_SCHEDULED_TRANSFER_ENABLED) {
                        ScheduledTransferCard(
                            onClick = { onIntent(TransferIntent.ClickScheduledTransfer) },
                            modifier = Modifier.padding(
                                start = Dimension.SIZE_16,
                                end = Dimension.SIZE_16,
                                top = Dimension.SIZE_24
                            ),
                            activeScheduleCount = state.activeScheduleCount,
                        )
                        Spacer(Dimension.SIZE_8)
                    } else {
                        Spacer(Dimension.SIZE_24)
                    }
                    TransferTabSwitcher(
                        selectedTab = state.selectedTab,
                        onTabSelected = { tab -> onIntent(TransferIntent.SelectTab(tab)) },
                        modifier = Modifier.padding(
                            start = Dimension.SIZE_16,
                            end = Dimension.SIZE_16
                        )
                    )

                when (state.selectedTab) {
                    TransferTab.RECENT -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            state.recipientsState.Render(
                                onLoading = {
                                    BsbLoadingDialog()
                                },
                                onError = { _, message ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(Dimension.SIZE_24),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = message.ifEmpty { stringResource(R.string.error_failed_to_load_recipients) },
                                            style = Bsb.Font.BodyM.Medium,
                                            color = Bsb.Color.Primitive.Neutral700,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(Dimension.SIZE_16))
                                        BsbButton(
                                            text = stringResource(R.string.action_retry),
                                            variant = BsbButtonVariant.SECONDARY,
                                            onClick = { onIntent(TransferIntent.LoadRecentRecipients) }
                                        )
                                    }
                                },
                                onSuccess = { recipients ->
                                    if (recipients.isEmpty()) {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.TopCenter
                                        ) {
                                            BsbStateView(
                                                icon = Bsb.Illustration.Empty.data,
                                                title = stringResource(R.string.label_empty_recent_recipients),
                                                subtitle = stringResource(R.string.label_empty_message_recent_recipients)
                                            )
                                        }
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize(),
                                            contentPadding = PaddingValues(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_20),
                                            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_12)
                                        ) {
                                            items(
                                                items = recipients,
                                                key = { it.accountNumber + it.bankCode }
                                            ) { recipient ->
                                                TransferRecipientItem(
                                                    item = recipient,
                                                    onClick = {
                                                        onIntent(TransferIntent.SelectRecipient(recipient))
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }

                    TransferTab.SAVED -> {
                        val savedRecipients = (state.savedRecipientsState as? ScreenState.Success)?.data.orEmpty()
                        val hasSavedRecipients = savedRecipients.isNotEmpty()
                        val filteredRecipients = if (state.searchQuery.isBlank()) {
                            savedRecipients
                        } else {
                            val query = state.searchQuery.trim().lowercase()
                            savedRecipients.filter {
                                it.name.lowercase().contains(query) ||
                                it.bankName.lowercase().contains(query) ||
                                it.accountNumber.contains(query) ||
                                it.alias.lowercase().contains(query)
                            }
                        }

                        Column(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            // Search Box
                            if (hasSavedRecipients) {
                                BsbInputField(
                                    value = state.searchQuery,
                                    onValueChange = { onIntent(TransferIntent.UpdateSearchQuery(it)) },
                                    placeholder = stringResource(R.string.search_transfer_list),
                                    leadingIcon = {
                                        Icon(
                                            painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_search),
                                            contentDescription = null,
                                            tint = Bsb.Color.Icons.Neutral400,
                                            modifier = Modifier.size(Dimension.SIZE_20)
                                        )
                                    },
                                    contentPadding = PaddingValues(
                                        horizontal = Dimension.SIZE_10,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = Dimension.SIZE_24,
                                            vertical = Dimension.SIZE_8
                                        )
                                )
                            }

                            // Delete / Clear Button
                            if (filteredRecipients.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = Dimension.SIZE_24,
                                            vertical = Dimension.SIZE_4
                                        ),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (state.isDeleteMode) {
                                        Row(
                                            modifier = Modifier.safeClickable {
                                                onIntent(
                                                    TransferIntent.ClickToggleDeleteMode
                                                )
                                            },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = com.bsb.newmobile.coreui.R.drawable.ic_clear),
                                                contentDescription = stringResource(R.string.cancel),
                                                tint = Bsb.Color.Icons.Danger500,
                                                modifier = Modifier.size(Dimension.SIZE_16)
                                            )
                                            Text(
                                                text = stringResource(R.string.cancel),
                                                style = Bsb.Font.BodyS.Bold,
                                                color = Bsb.Color.Text.Danger500
                                            )
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.safeClickable {
                                                onIntent(
                                                    TransferIntent.ClickToggleDeleteMode
                                                )
                                            },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = Bsb.Icon.sys.deleteList),
                                                contentDescription = stringResource(R.string.delete_list),
                                                tint = Bsb.Color.Icons.Brand500,
                                                modifier = Modifier.size(Dimension.SIZE_16)
                                            )
                                            Text(
                                                text = stringResource(R.string.delete_list),
                                                style = Bsb.Font.BodyS.Bold,
                                                color = Bsb.Color.Text.Brand500
                                            )
                                        }
                                    }
                                }
                            }

                            Box(modifier = Modifier.fillMaxSize()) {
                                state.savedRecipientsState.Render(
                                    onLoading = {
                                        BsbCircularLoadingIndicator()
                                    },
                                    onError = { _, message ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(Dimension.SIZE_24),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = message.ifEmpty { stringResource(R.string.failed_load_saved_list) },
                                                style = Bsb.Font.BodyM.Medium,
                                                color = Bsb.Color.Primitive.Neutral700,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(Dimension.SIZE_16))
                                            BsbButton(
                                                text = stringResource(R.string.action_retry),
                                                variant = BsbButtonVariant.SECONDARY,
                                                onClick = { onIntent(TransferIntent.LoadSavedRecipients) }
                                            )
                                        }
                                    },
                                    onSuccess = {
                                        if (filteredRecipients.isEmpty()) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize(),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                BsbStateView(
                                                    icon = Bsb.Illustration.Empty.filter,
                                                    title = stringResource(CoreUiR.string.title_empty_filter),
                                                    subtitle = stringResource(CoreUiR.string.message_empty_filter)
                                                )
                                            }
                                        } else {
                                            LazyColumn(
                                                modifier = Modifier.fillMaxSize(),
                                                contentPadding = PaddingValues(vertical = Dimension.SIZE_8),
                                                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_8)
                                            ) {
                                                items(
                                                    items = filteredRecipients,
                                                    key = { it.accountNumber + it.bankCode + it.id }
                                                ) { recipient ->
                                                    val recipientKey = recipient.id.ifEmpty { recipient.accountNumber + recipient.bankCode }
                                                    val isSelected = state.selectedDeleteRecipientKeys.contains(recipientKey)

                                                    if (state.isDeleteMode) {
                                                        BsbSelectableAccountCard(
                                                            name = recipient.alias,
                                                            bankName = recipient.bankName,
                                                            accountNumber = recipient.accountNumber,
                                                            initials = recipient.displayInitials,
                                                            checked = isSelected,
                                                            onCheckedChange = {
                                                                onIntent(TransferIntent.ToggleSelectRecipientForDelete(recipientKey))
                                                            },
                                                            onEditClick = null
                                                        )
                                                    } else {
                                                        SavedRecipientItem(
                                                            item = recipient,
                                                            onClick = {
                                                                onIntent(TransferIntent.SelectRecipient(recipient))
                                                            },
                                                            onEditClick = {
                                                                onIntent(TransferIntent.ClickEditRecipient(recipient))
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

        // Top-anchored Snackbar Host below BsbTopBar
        BsbSnackbarHost(
            hostState = snackbarHostState,
            variant = BsbSnackbarVariant.SUCCESS,
        )
    }

    if (state.isEditBottomSheetVisible && state.editingRecipient != null) {
        com.bsb.newmobile.transfer.presentation.recipient.EditRecipientBottomSheet(
            recipient = state.editingRecipient,
            aliasInput = state.aliasInput,
            isLoading = state.isUpdatingAlias,
            aliasErrorMessage = state.aliasErrorMessage,
            onAliasChanged = { onIntent(TransferIntent.UpdateAliasInput(it)) },
            onSave = {
                onIntent(
                    TransferIntent.SaveRecipientAlias(
                        recipientId = state.editingRecipient.id,
                        newAlias = state.aliasInput
                    )
                )
            },
            onDismiss = { onIntent(TransferIntent.DismissEditBottomSheet) }
        )
    }

    if (state.isDeleteConfirmBottomSheetVisible) {
        com.bsb.newmobile.transfer.presentation.recipient.DeleteSavedRecipientsBottomSheet(
            isLoading = state.isDeletingRecipients,
            onConfirmDelete = {
                onIntent(TransferIntent.ConfirmDeleteSelectedRecipients)
            },
            onDismiss = {
                onIntent(TransferIntent.DismissDeleteConfirmBottomSheet)
            }
        )
    }

    state.transferErrorBottomSheetMessage?.let { errorMessage ->
        BsbErrorBottomSheet(
            title = stringResource(R.string.title_transfer_cannot_be_processed),
            description = errorMessage,
            illustrationRes = Bsb.Illustration.TransferError,
            primaryButtonText = stringResource(R.string.action_ok),
            onDismissRequest = { onIntent(TransferIntent.DismissTransferErrorBottomSheet) },
        )
    }

    if (state.isComingSoonSheetVisible) {
        ComingSoonBottomSheet(
            onDismissRequest = { onIntent(TransferIntent.DismissComingSoonSheet) }
        )
    }
}

@Composable
fun ScheduledTransferCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeScheduleCount: Int = 0,
) {
    val cardShape = RoundedCornerShape(Dimension.SIZE_16)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(color = Bsb.Color.BG.Brand50, shape = cardShape)
            .border(width = Dimension.SIZE_1, color = Bsb.Color.Border.Brand500, shape = cardShape)
            .safeClickable(onClick = onClick)
            .padding(Dimension.SIZE_16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_12)
    ) {
        Image(
            painter = painterResource(id = Bsb.Icon.sys.scheduleTransfer),
            contentDescription = null,
            modifier = Modifier.size(Dimension.SIZE_44)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_4)
        ) {
            Text(
                text = stringResource(R.string.title_scheduled_transfer),
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (activeScheduleCount > 0) {
                Text(
                    text = stringResource(R.string.label_active_schedules_count, activeScheduleCount),
                    style = Bsb.Font.BodyXS.Bold,
                    color = Bsb.Color.Text.Brand500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = stringResource(R.string.subtitle_scheduled_transfer),
                    style = Bsb.Font.BodyXS.Regular,
                    color = Bsb.Color.Text.Neutral400,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Icon(
            painter = painterResource(id = Bsb.Icon.sys.chevronRightSmall),
            contentDescription = null,
            tint = Bsb.Color.Icons.Brand500,
            modifier = Modifier.size(Dimension.SIZE_20)
        )
    }
}

@Composable
fun TransferTabSwitcher(
    selectedTab: TransferTab,
    onTabSelected: (TransferTab) -> Unit,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isRecentSelected = selectedTab == TransferTab.RECENT
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(Dimension.SIZE_12))
                .background(if (isRecentSelected) Bsb.Color.BG.Brand100 else Color.Transparent)
                .safeClickable { onTabSelected(TransferTab.RECENT) }
                .padding(vertical = Dimension.SIZE_12),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.label_recent_transfer),
                style = Bsb.Font.BodyM.Bold,
                color = if (isRecentSelected) Bsb.Color.Primitive.LegacyPrimary1 else Bsb.Color.Text.Neutral400,
                textAlign = TextAlign.Center
            )
        }

        val isSavedSelected = selectedTab == TransferTab.SAVED
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(Dimension.SIZE_12))
                .background(if (isSavedSelected) Bsb.Color.BG.Brand100 else Color.Transparent)
                .safeClickable { onTabSelected(TransferTab.SAVED) }
                .padding(vertical = Dimension.SIZE_12),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.label_saved_list),
                style = Bsb.Font.BodyM.Bold.copy(
                    fontWeight = FontWeight.W700,
                    fontSize = TextSize.SIZE_16
                ),
                color = if (isSavedSelected) Bsb.Color.Primitive.LegacyPrimary1 else Bsb.Color.Text.Neutral400,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun TransferRecipientItem(
    item: TransferRecipient,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(Dimension.SIZE_16)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(color = Color.White, shape = cardShape)
            .border(width = Dimension.SIZE_1, color = Bsb.Color.Border.Light200, shape = cardShape)
            .safeClickable(onClick = onClick)
            .padding(Dimension.SIZE_16),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)
    ) {
        Box(
            modifier = Modifier
                .size(Dimension.SIZE_60)
                .background(color = Bsb.Color.BG.Brand50, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.nameInitials,
                style = Bsb.Font.Heading6.Bold,
                color = Bsb.Color.Text.Brand500
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_1)
        ) {
            Text(
                text = item.name,
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(Dimension.SIZE_1))
            Text(
                text = item.bankName.uppercase(),
                style = Bsb.Font.BodyXS.Regular,
                color = Bsb.Color.Text.Neutral400,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(Dimension.SIZE_1))
            Text(
                text = item.accountNumber,
                style = Bsb.Font.BodyXS.Medium,
                color = Bsb.Color.Text.Neutral400,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            painter = painterResource(id = Bsb.Icon.sys.chevronRightSmall),
            contentDescription = null,
            tint = Bsb.Color.Icons.Brand500,
            modifier = Modifier.size(Dimension.SIZE_20)
        )
    }
}

@Composable
fun SavedRecipientItem(
    item: TransferRecipient,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .safeClickable(onClick = onClick)
            .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_8),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_16)
    ) {
        // Initials Avatar Circle
        Box(
            modifier = Modifier
                .size(Dimension.SIZE_60)
                .background(color = Bsb.Color.BG.Brand50, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.displayInitials,
                style = Bsb.Font.Heading6.Bold,
                color = Bsb.Color.Text.Brand500
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_1)
        ) {
            Text(
                text = item.alias,
                style = Bsb.Font.BodyS.Bold,
                color = Bsb.Color.Text.Neutral950,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.bankName,
                style = Bsb.Font.BodyS.Regular,
                color = Bsb.Color.Text.Neutral400,
                maxLines = 1
            )
            Text(
                text = item.accountNumber,
                style = Bsb.Font.BodyS.Medium,
                color = Bsb.Color.Text.Neutral400,
                maxLines = 1
            )
        }

        // Edit / Pencil Icon
        Box(
            modifier = Modifier
                .size(Dimension.SIZE_32)
                .clip(CircleShape)
                .safeClickable(onClick = onEditClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = CoreUiR.drawable.ic_edit),
                contentDescription = "Edit",
                tint = Bsb.Color.Icons.Brand500,
                modifier = Modifier.size(Dimension.SIZE_20)
            )
        }
    }
}

@Composable
fun TransferBottomBar(
    onButtonClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_12)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.08f)
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
                .padding(
                    top = Dimension.SIZE_16,
                    start = Dimension.SIZE_24,
                    bottom = Dimension.SIZE_16,
                    end = Dimension.SIZE_24
                )
        ) {
            BsbButton(
                text = stringResource(R.string.action_transfer_now),
                onClick = onButtonClicked,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_50),
                variant = BsbButtonVariant.PRIMARY
            )
        }
    }
}

@Composable
fun DeleteBottomBar(
    hasSelectedItems: Boolean,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimension.SIZE_12)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.08f)
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .navigationBarsPadding()
                .height(Dimension.SIZE_110)
                .padding(
                    top = Dimension.SIZE_20,
                    start = Dimension.SIZE_24,
                    bottom = Dimension.SIZE_40,
                    end = Dimension.SIZE_24
                )
        ) {
            BsbButton(
                text = stringResource(R.string.delete_account_list),
                leadingIconRes = R.drawable.ic_trash,
                iconTint = if (hasSelectedItems) Color.White else Bsb.Color.Icons.Neutral400,
                onClick = onDeleteClick,
                enabled = hasSelectedItems,
                variant = BsbButtonVariant.PRIMARY,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimension.SIZE_50)
            )
        }
    }
}

@Preview(showBackground = true, name = "Transfer Screen - Recent Tab")
@Composable
private fun TransferScreenPreview() {
    TransferScreen(
        state = TransferState(
            selectedTab = TransferTab.RECENT,
            recipientsState = ScreenState.success(
                listOf(
                    TransferRecipient(
                        name = "Muhammad Yahya",
                        bankCode = "BSB",
                        bankName = "Bank Sumselbabel",
                        accountNumber = "1988877771",
                        lastTransferAt = "2025-08-20T04:20:00+07:00",
                        nameInitials = "MY"
                    ),
                    TransferRecipient(
                        name = "Mustofa Ibrahim",
                        bankCode = "MANDIRI",
                        bankName = "Bank Mandiri",
                        accountNumber = "176619726561521",
                        lastTransferAt = "2025-08-19T10:15:00+07:00",
                        nameInitials = "MI"
                    )
                )
            )
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, name = "Transfer Screen - Saved Tab")
@Composable
private fun TransferScreenSavedTabPreview() {
    TransferScreen(
        state = TransferState(
            selectedTab = TransferTab.SAVED,
            savedRecipientsState = ScreenState.success(
                listOf(
                    TransferRecipient(
                        name = "Muhammad Yahya",
                        bankCode = "BSB",
                        bankName = "Bank Sumselbabel",
                        accountNumber = "1988877771",
                        nameInitials = "MY",
                        id = "bnf_1",
                        alias = "Yahya Kantor"
                    ),
                    TransferRecipient(
                        name = "Mustofa Ibrahim",
                        bankCode = "MANDIRI",
                        bankName = "Bank Mandiri",
                        accountNumber = "176619726561521",
                        nameInitials = "MI",
                        id = "bnf_2",
                        alias = "Mustofa"
                    ),
                    TransferRecipient(
                        name = "Asep Kusen",
                        bankCode = "BRI",
                        bankName = "Bank BRI",
                        accountNumber = "12002764872891",
                        nameInitials = "AK",
                        id = "bnf_3",
                        alias = "Asep"
                    ),
                    TransferRecipient(
                        name = "Maman Driver",
                        bankCode = "BRI",
                        bankName = "Bank BRI",
                        accountNumber = "12002764872891",
                        nameInitials = "MD",
                        id = "bnf_4",
                        alias = "Maman"
                    ),
                    TransferRecipient(
                        name = "Yanto Kebun",
                        bankCode = "BSB",
                        bankName = "Bank Sumselbabel",
                        accountNumber = "1988877734",
                        nameInitials = "YK",
                        id = "bnf_5",
                        alias = "Yanto"
                    ),
                    TransferRecipient(
                        name = "Slamet Tukang",
                        bankCode = "BCA",
                        bankName = "Bank BCA",
                        accountNumber = "98642904",
                        nameInitials = "ST",
                        id = "bnf_6",
                        alias = "Slamet"
                    )
                )
            )
        ),
        onIntent = {}
    )
}

@Preview(showBackground = true, name = "Transfer Screen - Saved Tab Empty")
@Composable
private fun TransferScreenSavedTabEmptyPreview() {
    TransferScreen(
        state = TransferState(
            selectedTab = TransferTab.SAVED,
            savedRecipientsState = ScreenState.success(emptyList())
        ),
        onIntent = {}
    )
}
