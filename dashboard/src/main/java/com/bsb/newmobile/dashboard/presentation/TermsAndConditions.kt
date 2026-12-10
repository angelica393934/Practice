package com.bsb.newmobile.dashboard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bsb.newmobile.core.utils.CommonUtils
import com.bsb.newmobile.coreui.atom.image.BsbImage
import com.bsb.newmobile.coreui.molecule.bullet.BsbBulletPoint
import com.bsb.newmobile.coreui.molecule.number.BsbNumberPoint
import com.bsb.newmobile.coreui.molecule.topbar.BsbTopBar
import com.bsb.newmobile.coreui.theme.Bsb
import com.bsb.newmobile.coreui.theme.BsbTheme
import com.bsb.newmobile.coreui.theme.primitives.Dimension
import com.bsb.newmobile.dashboard.R

private data class TermsAndConditionsItem(
    val text: String,
    val bullets: List<String> = emptyList(),
)

private data class TermsAndConditionsSection(
    val title: String,
    val items: List<TermsAndConditionsItem>,
)

@Composable
fun TermsAndConditionsScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CommonUtils.TransparentStatusBarEffect(darkIcons = true)

    val title = stringResource(R.string.syarat_ketentuan_title)
    val subtitle = stringResource(R.string.syarat_ketentuan_subtitle)

// Section A
    val secATitle = stringResource(R.string.terms_a_title)
    val secAItem1 = stringResource(R.string.terms_a_1)
    val secAItem2 = stringResource(R.string.terms_a_2)
    val secAItem3 = stringResource(R.string.terms_a_3)
    val secAItem4 = stringResource(R.string.terms_a_4)
    val secAItem5 = stringResource(R.string.terms_a_5)
    val secAItem6 = stringResource(R.string.terms_a_6)
    val secAItem7 = stringResource(R.string.terms_a_7)
    val secAItem8 = stringResource(R.string.terms_a_8)
    val secAItem9 = stringResource(R.string.terms_a_9)
    val secAItem10 = stringResource(R.string.terms_a_10)
    val secAItem11 = stringResource(R.string.terms_a_11)
    val secAItem12 = stringResource(R.string.terms_a_12)
    val secAItem13 = stringResource(R.string.terms_a_13)

// Section B
    val secBTitle = stringResource(R.string.terms_b_title)
    val secBItem1 = stringResource(R.string.terms_b_1)
    val secBItem2 = stringResource(R.string.terms_b_2)
    val secBItem2Bullet1 = stringResource(R.string.terms_b_2_bullet_1)
    val secBItem2Bullet2 = stringResource(R.string.terms_b_2_bullet_2)
    val secBItem2Bullet3 = stringResource(R.string.terms_b_2_bullet_3)
    val secBItem2Bullet4 = stringResource(R.string.terms_b_2_bullet_4)
    val secBItem2Bullet5 = stringResource(R.string.terms_b_2_bullet_5)

// Section C
    val secCTitle = stringResource(R.string.terms_c_title)
    val secCItem1 = stringResource(R.string.terms_c_1)
    val secCItem2 = stringResource(R.string.terms_c_2)
    val secCItem3 = stringResource(R.string.terms_c_3)
    val secCItem4 = stringResource(R.string.terms_c_4)
    val secCItem5 = stringResource(R.string.terms_c_5)
    val secCItem5Bullet1 = stringResource(R.string.terms_c_5_bullet_1)
    val secCItem5Bullet2 = stringResource(R.string.terms_c_5_bullet_2)
    val secCItem5Bullet3 = stringResource(R.string.terms_c_5_bullet_3)
    val secCItem6 = stringResource(R.string.terms_c_6)
    val secCItem7 = stringResource(R.string.terms_c_7)
    val secCItem8 = stringResource(R.string.terms_c_8)
    val secCItem9 = stringResource(R.string.terms_c_9)
    val secCItem10 = stringResource(R.string.terms_c_10)
    val secCItem11 = stringResource(R.string.terms_c_11)
    val secCItem12 = stringResource(R.string.terms_c_12)
    val secCItem13 = stringResource(R.string.terms_c_13)
    val secCItem14 = stringResource(R.string.terms_c_14)
    val secCItem15 = stringResource(R.string.terms_c_15)
    val secCItem16 = stringResource(R.string.terms_c_16)
    val secCItem17 = stringResource(R.string.terms_c_17)
    val secCItem18 = stringResource(R.string.terms_c_18)
    val secCItem19 = stringResource(R.string.terms_c_19)
    val secCItem20 = stringResource(R.string.terms_c_20)

// Section D
    val secDTitle = stringResource(R.string.terms_d_title)
    val secDItem1 = stringResource(R.string.terms_d_1)
    val secDItem2 = stringResource(R.string.terms_d_2)
    val secDItem2Bullet1 = stringResource(R.string.terms_d_2_bullet_1)
    val secDItem2Bullet2 = stringResource(R.string.terms_d_2_bullet_2)
    val secDItem2Bullet3 = stringResource(R.string.terms_d_2_bullet_3)
    val secDItem2Bullet4 = stringResource(R.string.terms_d_2_bullet_4)
    val secDItem3 = stringResource(R.string.terms_d_3)
    val secDItem3Bullet1 = stringResource(R.string.terms_d_3_bullet_1)
    val secDItem3Bullet2 = stringResource(R.string.terms_d_3_bullet_2)
    val secDItem3Bullet3 = stringResource(R.string.terms_d_3_bullet_3)
    val secDItem4 = stringResource(R.string.terms_d_4)
    val secDItem5 = stringResource(R.string.terms_d_5)
    val secDItem6 = stringResource(R.string.terms_d_6)
    val secDItem7 = stringResource(R.string.terms_d_7)

// Section E
    val secETitle = stringResource(R.string.terms_e_title)
    val secEItem1 = stringResource(R.string.terms_e_1)
    val secEItem1Bullet1 = stringResource(R.string.terms_e_1_bullet_1)
    val secEItem1Bullet2 = stringResource(R.string.terms_e_1_bullet_2)
    val secEItem2 = stringResource(R.string.terms_e_2)
    val secEItem3 = stringResource(R.string.terms_e_3)

// Section F
    val secFTitle = stringResource(R.string.terms_f_title)
    val secFItem1 = stringResource(R.string.terms_f_1)
    val secFItem2 = stringResource(R.string.terms_f_2)
    val secFItem3 = stringResource(R.string.terms_f_3)
    val secFItem4 = stringResource(R.string.terms_f_4)
    val secFItem5 = stringResource(R.string.terms_f_5)

// Section G
    val secGTitle = stringResource(R.string.terms_g_title)
    val secGItem1 = stringResource(R.string.terms_g_1)

// Section H
    val secHTitle = stringResource(R.string.terms_h_title)
    val secHItem1 = stringResource(R.string.terms_h_1)
    val secHItem2 = stringResource(R.string.terms_h_2)
    val secHItem3 = stringResource(R.string.terms_h_3)

    val sections =
        listOf(
            TermsAndConditionsSection(
                title = secATitle,
                items = listOf(
                    TermsAndConditionsItem(text = secAItem1),
                    TermsAndConditionsItem(text = secAItem2),
                    TermsAndConditionsItem(text = secAItem3),
                    TermsAndConditionsItem(text = secAItem4),
                    TermsAndConditionsItem(text = secAItem5),
                    TermsAndConditionsItem(text = secAItem6),
                    TermsAndConditionsItem(text = secAItem7),
                    TermsAndConditionsItem(text = secAItem8),
                    TermsAndConditionsItem(text = secAItem9),
                    TermsAndConditionsItem(text = secAItem10),
                    TermsAndConditionsItem(text = secAItem11),
                    TermsAndConditionsItem(text = secAItem12),
                    TermsAndConditionsItem(text = secAItem13),
                ),
            ),
            TermsAndConditionsSection(
                title = secBTitle,
                items = listOf(
                    TermsAndConditionsItem(text = secBItem1),
                    TermsAndConditionsItem(
                        text = secBItem2,
                        bullets = listOf(
                            secBItem2Bullet1,
                            secBItem2Bullet2,
                            secBItem2Bullet3,
                            secBItem2Bullet4,
                            secBItem2Bullet5,
                        ),
                    ),
                ),
            ),
            TermsAndConditionsSection(
                title = secCTitle,
                items = listOf(
                    TermsAndConditionsItem(text = secCItem1),
                    TermsAndConditionsItem(text = secCItem2),
                    TermsAndConditionsItem(text = secCItem3),
                    TermsAndConditionsItem(text = secCItem4),
                    TermsAndConditionsItem(
                        text = secCItem5,
                        bullets = listOf(
                            secCItem5Bullet1,
                            secCItem5Bullet2,
                            secCItem5Bullet3,
                        ),
                    ),
                    TermsAndConditionsItem(text = secCItem6),
                    TermsAndConditionsItem(text = secCItem7),
                    TermsAndConditionsItem(text = secCItem8),
                    TermsAndConditionsItem(text = secCItem9),
                    TermsAndConditionsItem(text = secCItem10),
                    TermsAndConditionsItem(text = secCItem11),
                    TermsAndConditionsItem(text = secCItem12),
                    TermsAndConditionsItem(text = secCItem13),
                    TermsAndConditionsItem(text = secCItem14),
                    TermsAndConditionsItem(text = secCItem15),
                    TermsAndConditionsItem(text = secCItem16),
                    TermsAndConditionsItem(text = secCItem17),
                    TermsAndConditionsItem(text = secCItem18),
                    TermsAndConditionsItem(text = secCItem19),
                    TermsAndConditionsItem(text = secCItem20),
                ),
            ),
            TermsAndConditionsSection(
                title = secDTitle,
                items = listOf(
                    TermsAndConditionsItem(text = secDItem1),
                    TermsAndConditionsItem(
                        text = secDItem2,
                        bullets = listOf(
                            secDItem2Bullet1,
                            secDItem2Bullet2,
                            secDItem2Bullet3,
                            secDItem2Bullet4,
                        ),
                    ),
                    TermsAndConditionsItem(
                        text = secDItem3,
                        bullets = listOf(
                            secDItem3Bullet1,
                            secDItem3Bullet2,
                            secDItem3Bullet3,
                        ),
                    ),
                    TermsAndConditionsItem(text = secDItem4),
                    TermsAndConditionsItem(text = secDItem5),
                    TermsAndConditionsItem(text = secDItem6),
                    TermsAndConditionsItem(text = secDItem7),
                ),
            ),
            TermsAndConditionsSection(
                title = secETitle,
                items = listOf(
                    TermsAndConditionsItem(
                        text = secEItem1,
                        bullets = listOf(
                            secEItem1Bullet1,
                            secEItem1Bullet2,
                        ),
                    ),
                    TermsAndConditionsItem(text = secEItem2),
                    TermsAndConditionsItem(text = secEItem3),
                ),
            ),
            TermsAndConditionsSection(
                title = secFTitle,
                items = listOf(
                    TermsAndConditionsItem(text = secFItem1),
                    TermsAndConditionsItem(text = secFItem2),
                    TermsAndConditionsItem(text = secFItem3),
                    TermsAndConditionsItem(text = secFItem4),
                    TermsAndConditionsItem(text = secFItem5),
                ),
            ),
            TermsAndConditionsSection(
                title = secGTitle,
                items = listOf(
                    TermsAndConditionsItem(text = secGItem1),
                ),
            ),
            TermsAndConditionsSection(
                title = secHTitle,
                items = listOf(
                    TermsAndConditionsItem(text = secHItem1),
                    TermsAndConditionsItem(text = secHItem2),
                    TermsAndConditionsItem(text = secHItem3),
                ),
            ),
        )

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Bsb.Color.BG.Light50),
    ) {
        BsbImage(
            imageResId = Bsb.Background.Onboarding,
            modifier = Modifier.fillMaxWidth(),
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
        ) {

            BsbTopBar(
                title = "",
                onBackClick = onBackClick,
            )

            // Konten scroll
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(horizontal = Dimension.SIZE_24, vertical = Dimension.SIZE_16),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(Dimension.SIZE_40))

                // Bank Sumselbabel Logo
                Icon(
                    painter = painterResource(id = Bsb.Icon.sys.bsbLogoLong),
                    contentDescription = "Bank Sumsel Babel Logo",
                    tint = Bsb.Color.Primitive.LegacyPrimary1,
                    modifier = Modifier.height(Dimension.SIZE_40),
                )
                Spacer(modifier = Modifier.height(Dimension.SIZE_8))

                Text(
                    text = title,
                    style = Bsb.Font.BodyXL.Bold,
                    color = Bsb.Color.Primitive.LegacyPrimary1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_8))

                Text(
                    text = subtitle,
                    style = Bsb.Font.BodyS.Medium,
                    color = Bsb.Color.Primitive.LegacyPrimary1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(modifier = Modifier.height(Dimension.SIZE_24))

                sections.forEach { section ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_10),
                    ) {
                        Text(
                            text = section.title,
                            style = Bsb.Font.BodyM.Bold,
                            color = Bsb.Color.Text.Neutral950,
                            )

                        section.items.forEachIndexed { index, item ->
                            Column(
                                modifier = Modifier.padding(top = Dimension.SIZE_10),
                                verticalArrangement = Arrangement.spacedBy(Dimension.SIZE_10)
                            ) {
                                BsbNumberPoint(number = "${index + 1}.", text = item.text)
                                item.bullets.forEach { bullet ->
                                    BsbBulletPoint(text = bullet)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(Dimension.SIZE_24))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TermsAndConditionsScreenPreview() {
    BsbTheme {
        TermsAndConditionsScreen(onBackClick = {})
    }
}