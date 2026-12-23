package com.bsb.newmobile.transaction.presentation.virtualaccount.list.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import com.bsb.newmobile.coreui.atom.input.BsbInputField
import com.bsb.newmobile.coreui.atom.loading.BsbShimmerBox
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transaction.domain.model.VirtualAccountService
import com.bsb.newmobile.transaction.presentation.virtualaccount.components.VirtualAccountItemCard

private val SearchFieldShape = RoundedCornerShape(Bsb.Radius.Rounded)

@Composable
internal fun VirtualAccountSearchField(
    query: String,
    hint: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
) {
    BsbInputField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        focusRequester = focusRequester,
        placeholder = hint,
        isClearTextEnable = true,
        textStyle = Bsb.Font.BodyS.Regular,
        placeholderColor = Bsb.Color.Text.Neutral400,
        shape = SearchFieldShape,
        contentPadding = PaddingValues(Dimension.SIZE_12),
        leadingIcon = {
            Icon(
                painter = painterResource(Bsb.Icon.sys.search),
                contentDescription = null,
                tint = Bsb.Color.Text.Neutral800,
                modifier = Modifier.size(Dimension.SIZE_20),
            )
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
    )
}

@Composable
internal fun VirtualAccountGroupHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title,
        style = Bsb.Font.BodyS.SemiBold,
        color = Bsb.Color.Text.Neutral950,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
internal fun VirtualAccountServiceItem(
    service: VirtualAccountService,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    VirtualAccountItemCard(
        logoUrl = service.logoUrl,
        categoryIconUrl = service.categoryIconUrl,
        title = service.name,
        subtitle = service.format.prefixCode,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
internal fun VirtualAccountSearchFieldShimmer(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(Dimension.SIZE_1, Bsb.Color.Border.Light300, SearchFieldShape)
            .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_12),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BsbShimmerBox(modifier = Modifier.size(Dimension.SIZE_20), shape = CircleShape)
        Spacer(modifier = Modifier.width(Dimension.SIZE_12))
        BsbShimmerBox(
            modifier = Modifier
                .fillMaxWidth(SHIMMER_SEARCH_LINE_FRACTION)
                .height(Dimension.SIZE_10),
            shape = CircleShape,
        )
    }
}

private const val SHIMMER_SEARCH_LINE_FRACTION = 0.6f
