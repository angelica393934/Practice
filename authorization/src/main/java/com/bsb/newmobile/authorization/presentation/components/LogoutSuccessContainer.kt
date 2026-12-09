package com.bsb.newmobile.authorization.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.result.ResultEffect
import com.bsb.newmobile.authorization.R
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarHost
import com.bsb.newmobile.coreui.molecule.snackbar.BsbSnackbarVariant

/** Result key sent right before navigating away after a logout, consumed by [LogoutSuccessContainer]. */
const val LOGOUT_SUCCESS_RESULT_KEY = "LogoutSuccessResultKey"

/**
 * Wraps the screen a logout lands on and shows the logout success snackbar when the user arrives
 * from a logout.
 */
@Composable
fun LogoutSuccessContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = stringResource(R.string.message_logout_success)

    ResultEffect<Boolean>(resultKey = LOGOUT_SUCCESS_RESULT_KEY) { loggedOut ->
        if (loggedOut) snackbarHostState.showSnackbar(message)
    }

    Box(modifier = modifier.fillMaxSize()) {
        content()

        BsbSnackbarHost(
            hostState = snackbarHostState,
            variant = BsbSnackbarVariant.SUCCESS,
        )
    }
}
