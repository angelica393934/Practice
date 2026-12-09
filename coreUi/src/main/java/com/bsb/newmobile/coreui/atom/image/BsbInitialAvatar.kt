package com.bsb.newmobile.coreui.atom.image

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension

/**
 * Circular avatar showing up to two initials of [name], e.g. "Robet Davis Chaniago" -> "RD".
 */
@Composable
fun BsbInitialAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = Dimension.SIZE_40,
    textStyle: TextStyle = Bsb.Font.heading2,
    backgroundColor: Color = Bsb.Color.baseColor.primary8,
) {
    val colors = Bsb.Color.baseColor
    val initials = remember(name) { name.toInitials() }

    Box(
        modifier = modifier
            .size(size)
            .background(backgroundColor, CircleShape)
            .semantics { contentDescription = name },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = textStyle,
            color = colors.primary2,
            maxLines = 1
        )
    }
}

private fun String.toInitials(): String =
    trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

@Preview(showBackground = true)
@Composable
private fun BsbInitialAvatarPreview() {
    BsbTheme {
        BsbInitialAvatar(name = "Robet Davis Chaniago")
    }
}
