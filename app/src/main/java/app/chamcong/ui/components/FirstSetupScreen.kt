package app.chamcong.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chamcong.data.AppLanguage
import app.chamcong.data.PaySettings
import app.chamcong.data.SheetLabelFactory
import app.chamcong.ui.i18n.Strings
import app.chamcong.ui.theme.LocalUiTheme
import app.chamcong.ui.theme.SheetInk
import app.chamcong.ui.theme.SheetMuted
import app.chamcong.ui.theme.liquidPageBrush
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Full-screen first-run setup — One UI–style grouped cards. */
@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun FirstSetupScreen(
    initial: PaySettings,
    onFinish: (PaySettings) -> Unit,
) {
    val nameDemo = "NGUYEN VAN A"
    val kanaDemoDefault = PaySettings().employeeNameKana
    var name by remember {
        mutableStateOf(initial.employeeName.trim().ifBlank { nameDemo })
    }
    var kana by remember {
        mutableStateOf(
            initial.employeeNameKana.trim().let { raw ->
                if (raw.isBlank() || raw == kanaDemoDefault) {
                    SheetLabelFactory.of(initial.sheetLanguage).nameReadingExample
                } else {
                    raw
                }
            },
        )
    }
    var language by remember { mutableStateOf(initial.language) }
    var sheetLanguage by remember { mutableStateOf(initial.sheetLanguage) }
    var sheetTitle by remember { mutableStateOf(initial.sheetTitleCustom) }

    val live = Strings.of(language)
    val sheet = SheetLabelFactory.of(sheetLanguage)
    val imeVisible = WindowInsets.isImeVisible
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val titleBring = remember { BringIntoViewRequester() }
    val nameBring = remember { BringIntoViewRequester() }
    val kanaBring = remember { BringIntoViewRequester() }

    fun bringWhenFocused(requester: BringIntoViewRequester): Modifier =
        Modifier
            .bringIntoViewRequester(requester)
            .onFocusEvent { state ->
                if (state.isFocused) {
                    scope.launch {
                        delay(120)
                        requester.bringIntoView()
                    }
                }
            }

    fun applyRegionExamples(from: AppLanguage, to: AppLanguage) {
        if (from == to) return
        val prev = SheetLabelFactory.of(from)
        val next = SheetLabelFactory.of(to)
        if (kana.isBlank() || kana == prev.nameReadingExample || kana == kanaDemoDefault) {
            kana = next.nameReadingExample
        }
    }

    val theme = LocalUiTheme.current
    Column(
        // imePadding kept — prior bar/Fold cover keyboard fix.
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (theme.layout.glass) {
                    Modifier.background(liquidPageBrush(theme.settingsPageBg))
                } else {
                    Modifier.background(theme.settingsPageBg)
                },
            )
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = live.setupTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = SheetInk,
        )
        Text(
            text = live.setupSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = SheetMuted,
            modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scroll)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsSectionLabel(live.sectionLanguage)
            SettingsCard {
                Text(live.uiLanguage, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                Text(
                    live.uiLanguageHint,
                    color = SheetMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                SettingsLanguageRadios(
                    selected = language,
                    onSelect = { language = it },
                )

                SettingsCardDivider()
                Text(live.sheetRegion, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                Text(
                    live.sheetRegionHint,
                    color = SheetMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                SettingsLanguageRadios(
                    selected = sheetLanguage,
                    onSelect = { next ->
                        applyRegionExamples(sheetLanguage, next)
                        sheetLanguage = next
                    },
                    countryLabelIn = language,
                )

                SettingsCardDivider()
                SettingsTextField(
                    value = sheetTitle,
                    onValueChange = { sheetTitle = it },
                    label = live.sheetTitle,
                    placeholder = sheet.title,
                    supporting = live.sheetTitleHint.format(sheet.title),
                    modifier = bringWhenFocused(titleBring),
                )
            }

            SettingsSectionLabel(live.sectionProfile)
            SettingsCard {
                SettingsTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = live.name,
                    placeholder = nameDemo,
                    exampleValue = nameDemo,
                    modifier = bringWhenFocused(nameBring),
                )
                SettingsTextField(
                    value = kana,
                    onValueChange = { kana = it },
                    label = live.nameKana,
                    placeholder = sheet.nameReadingExample,
                    exampleValue = sheet.nameReadingExample,
                    modifier = bringWhenFocused(kanaBring),
                )
            }

        }

        // Same idea as timesheet footer: free vertical space while typing on bar phones.
        if (!imeVisible) {
            Button(
                onClick = {
                    val region = SheetLabelFactory.of(sheetLanguage)
                    onFinish(
                        PaySettings(
                            employeeName = name.trim().ifBlank { "NGUYEN VAN A" },
                            employeeNameKana = kana.trim().ifBlank { region.nameReadingExample },
                            salaryEnabled = false,
                            overtimeEnabled = false,
                            flagEnabled = false,
                            dailyWageYen = initial.dailyWageYen,
                            overtimeHourYen = initial.overtimeHourYen,
                            flagBonusYen = initial.flagBonusYen,
                            monthlyDeductionYen = initial.monthlyDeductionYen,
                            flagLabelOn = region.drivingOn,
                            flagLabelOff = region.driving,
                            language = language,
                            sheetLanguage = sheetLanguage,
                            sheetTitleCustom = sheetTitle.trim(),
                        ),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(top = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = theme.accent),
            ) {
                Text(live.setupContinue, fontWeight = FontWeight.Bold)
            }
        }
    }
}
