package com.bsb.newmobile.transaction.presentation.virtualaccount.ack

import com.bsb.newmobile.coreui.screen.ack.AckViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class VirtualAccountAckViewModel @Inject constructor(
    strategy: VirtualAccountAckStrategy,
) : AckViewModel(strategy)
