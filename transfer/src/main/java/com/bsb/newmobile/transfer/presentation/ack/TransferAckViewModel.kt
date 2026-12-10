package com.bsb.newmobile.transfer.presentation.ack

import com.bsb.newmobile.coreui.screen.ack.AckViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TransferAckViewModel @Inject constructor(
    strategy: TransferAckStrategy,
) : AckViewModel(strategy)
