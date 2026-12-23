package com.bsb.newmobile.transfer.presentation.detail.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.safeClickable
import com.bsb.newmobile.coreui.atom.button.BsbChangeButton
import com.bsb.newmobile.coreui.atom.switchs.BsbSwitch
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.transfer.R

/**
 * Visual states of the "Mau atur jadwal transfer?" card.
 * Only [Off] is used by the screen for now; the rest are prepared for the scheduled transfer phase.
 */
sealed interface ScheduleCardUi {
    data object Off : ScheduleCardUi
    data object OffWithWarning : ScheduleCardUi
    data class OnEmpty(val isError: Boolean = false) : ScheduleCardUi
    data class OnScheduled(
        val frequencyLabel: String,
        val dateLabel: String,
        val processingTime: String,
    ) : ScheduleCardUi
}

// TODO(transfer-schedule): enable the switch, add date picker / frequency, validation and execute with SCHEDULED
@Composable
fun ScheduledTransferCard(
    ui: ScheduleCardUi,
    onSwitchClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSwitchEnabled: Boolean = false,
    onSwitchChange: (Boolean) -> Unit = {},
    onSetDateClick: () -> Unit = {},
    onChangeScheduleClick: () -> Unit = {},
) {
    val isOn = ui is ScheduleCardUi.OnEmpty || ui is ScheduleCardUi.OnScheduled

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(Dimension.SIZE_16),
        color = Color.White,
        border = BorderStroke(Dimension.SIZE_1, Bsb.Color.Border.Light100),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimension.SIZE_16)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(id = Bsb.Icon.sys.calendarEvent),
                    contentDescription = null,
                    tint = if (isOn) Bsb.Color.Icons.Brand500 else Bsb.Color.Icons.Neutral800,
                    modifier = Modifier.size(Dimension.SIZE_20),
                )
                Spacer(modifier = Modifier.width(Dimension.SIZE_8))
                Text(
                    text = stringResource(R.string.label_schedule_transfer_prompt),
                    style = Bsb.Font.BodyS.Bold,
                    color = Bsb.Color.Text.Neutral950,
                    modifier = Modifier.weight(1f),
                )
                Box {
                    BsbSwitch(
                        checked = isOn,
                        onCheckedChange = onSwitchChange,
                        enabled = isSwitchEnabled,
                        width = Dimension.SIZE_44,
                        height = Dimension.SIZE_24,
                        thumbSize = Dimension.SIZE_20,
                        thumbPadding = Dimension.SIZE_2,
                    )
                    if (!isSwitchEnabled) {
                        // A disabled switch ignores taps, so this layer catches them instead
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(Dimension.SIZE_100))
                                .safeClickable { onSwitchClick() }
                        )
                    }
                }
            }

            when (ui) {
                ScheduleCardUi.Off -> Unit
                ScheduleCardUi.OffWithWarning -> {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dimension.SIZE_12))
                            .background(Bsb.Color.State.Warning50)
                            .padding(Dimension.SIZE_12),
                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_8),
                    ) {
                        Icon(
                            painter = painterResource(id = Bsb.Icon.sys.warningTriangle),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(Dimension.SIZE_16),
                        )
                        Text(
                            text = stringResource(R.string.message_transfer_sent_immediately),
                            style = Bsb.Font.BodyXS.Medium,
                            color = Bsb.Color.Text.Neutral800,
                        )
                    }
                }

                is ScheduleCardUi.OnEmpty -> {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                    val borderColor =
                        if (ui.isError) Bsb.Color.Border.Danger500 else Bsb.Color.Border.Brand500
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dimension.SIZE_12))
                            .border(
                                Dimension.SIZE_1,
                                borderColor,
                                RoundedCornerShape(Dimension.SIZE_12)
                            )
                            .safeClickable { onSetDateClick() }
                            .padding(horizontal = Dimension.SIZE_16, vertical = Dimension.SIZE_12),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(id = Bsb.Icon.sys.calendarDate),
                            contentDescription = null,
                            tint = Bsb.Color.Icons.Brand500,
                            modifier = Modifier.size(Dimension.SIZE_20),
                        )
                        Spacer(modifier = Modifier.width(Dimension.SIZE_12))
                        Text(
                            text = stringResource(R.string.action_set_transfer_date),
                            style = Bsb.Font.BodyS.Bold,
                            color = Bsb.Color.Text.Brand500,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            painter = painterResource(id = Bsb.Icon.sys.chevronRightOutline),
                            contentDescription = null,
                            tint = Bsb.Color.Icons.Brand500,
                            modifier = Modifier.size(Dimension.SIZE_20),
                        )
                    }
                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (ui.isError) Bsb.Icon.sys.alertCircle else Bsb.Icon.sys.infoCircle
                            ),
                            contentDescription = null,
                            tint = if (ui.isError) Color.Unspecified else Bsb.Color.Icons.Neutral400,
                            modifier = Modifier.size(Dimension.SIZE_16),
                        )
                        Text(
                            text = stringResource(R.string.message_set_date_to_continue),
                            style = Bsb.Font.BodyXS.Regular,
                            color = if (ui.isError) Bsb.Color.Text.Danger500 else Bsb.Color.Text.Neutral400,
                        )
                    }
                }

                is ScheduleCardUi.OnScheduled -> {
                    Spacer(modifier = Modifier.height(Dimension.SIZE_12))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(Dimension.SIZE_12))
                            .background(Bsb.Color.BG.Brand50)
                            .padding(Dimension.SIZE_12),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(
                                Dimension.SIZE_2
                            )
                        ) {
                            Text(
                                text = ui.frequencyLabel,
                                style = Bsb.Font.BodyXS.Medium,
                                color = Bsb.Color.Text.Neutral400,
                            )
                            Text(
                                text = ui.dateLabel,
                                style = Bsb.Font.BodyS.Bold,
                                color = Bsb.Color.Text.Neutral950,
                            )
                        }
                        BsbChangeButton(onClick = onChangeScheduleClick)
                    }
                    Spacer(modifier = Modifier.height(Dimension.SIZE_8))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimension.SIZE_4),
                    ) {
                        Icon(
                            painter = painterResource(id = Bsb.Icon.sys.clock),
                            contentDescription = null,
                            tint = Bsb.Color.Icons.Neutral400,
                            modifier = Modifier.size(Dimension.SIZE_14),
                        )
                        Text(
                            text = stringResource(
                                R.string.message_schedule_processing_time,
                                ui.processingTime
                            ),
                            style = Bsb.Font.BodyXS.Regular,
                            color = Bsb.Color.Text.Neutral400,
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "Schedule - Off", showBackground = true)
@Composable
private fun ScheduledTransferCardOffPreview() {
    ScheduledTransferCard(
        ui = ScheduleCardUi.Off,
        onSwitchClick = {},
        modifier = Modifier.padding(Dimension.SIZE_16)
    )
}

@Preview(name = "Schedule - Off with warning", showBackground = true)
@Composable
private fun ScheduledTransferCardOffWarningPreview() {
    ScheduledTransferCard(
        ui = ScheduleCardUi.OffWithWarning,
        onSwitchClick = {},
        modifier = Modifier.padding(Dimension.SIZE_16)
    )
}

@Preview(name = "Schedule - On, no date", showBackground = true)
@Composable
private fun ScheduledTransferCardOnEmptyPreview() {
    ScheduledTransferCard(
        ui = ScheduleCardUi.OnEmpty(),
        onSwitchClick = {},
        isSwitchEnabled = true,
        modifier = Modifier.padding(Dimension.SIZE_16),
    )
}

@Preview(name = "Schedule - On, no date, error", showBackground = true)
@Composable
private fun ScheduledTransferCardOnEmptyErrorPreview() {
    ScheduledTransferCard(
        ui = ScheduleCardUi.OnEmpty(isError = true),
        onSwitchClick = {},
        isSwitchEnabled = true,
        modifier = Modifier.padding(Dimension.SIZE_16),
    )
}

@Preview(name = "Schedule - On, scheduled", showBackground = true)
@Composable
private fun ScheduledTransferCardOnScheduledPreview() {
    ScheduledTransferCard(
        ui = ScheduleCardUi.OnScheduled(
            frequencyLabel = "Setiap bulan, tanggal 25",
            dateLabel = "Des 2026–Mei 2027 (6 kali)",
            processingTime = "06.00–09.00",
        ),
        onSwitchClick = {},
        isSwitchEnabled = true,
        modifier = Modifier.padding(Dimension.SIZE_16),
    )
}
