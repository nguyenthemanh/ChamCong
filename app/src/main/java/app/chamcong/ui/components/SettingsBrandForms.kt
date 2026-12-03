package app.chamcong.ui.components

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.chamcong.cloud.CloudAccountState
import app.chamcong.data.AppLanguage
import app.chamcong.data.SheetLabels
import app.chamcong.ui.i18n.AppStrings
import app.chamcong.ui.theme.AccentRed
import app.chamcong.ui.theme.LocalUiTheme
import app.chamcong.ui.theme.SettingsChrome
import app.chamcong.ui.theme.SheetMuted
import app.chamcong.ui.theme.UiThemes
import app.chamcong.ui.theme.rememberThemeIcons

/** Snapshot of the settings draft for brand layouts (read-only; mutations via callbacks). */
data class SettingsDraft(
    val name: String,
    val kana: String,
    val salaryEnabled: Boolean,
    val overtimeEnabled: Boolean,
    val flagEnabled: Boolean,
    val salaryFolderOpen: Boolean,
    val flagFolderOpen: Boolean,
    val advancedFolderOpen: Boolean,
    val uiFolderOpen: Boolean,
    val wage: String,
    val ot: String,
    val flagBonus: String,
    val deduction: String,
    val flagOn: String,
    val flagOff: String,
    val language: AppLanguage,
    val sheetLanguage: AppLanguage,
    val sheetTitle: String,
    val uiStyle: app.chamcong.ui.theme.AppUiStyle,
)

@Composable
fun ColumnScope.SettingsBrandBody(
    draft: SettingsDraft,
    live: AppStrings,
    sheet: SheetLabels,
    cloud: CloudAccountState,
    nameDemo: String,
    currency: String,
    previewTitle: String,
    activity: Activity?,
    onName: (String) -> Unit,
    onKana: (String) -> Unit,
    onSalary: (Boolean) -> Unit,
    onOvertime: (Boolean) -> Unit,
    onFlag: (Boolean) -> Unit,
    onSalaryFolder: (Boolean) -> Unit,
    onFlagFolder: (Boolean) -> Unit,
    onAdvancedFolder: (Boolean) -> Unit,
    onUiFolder: (Boolean) -> Unit,
    onWage: (String) -> Unit,
    onOt: (String) -> Unit,
    onFlagBonus: (String) -> Unit,
    onDeduction: (String) -> Unit,
    onFlagOn: (String) -> Unit,
    onFlagOff: (String) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onSheetLanguage: (AppLanguage) -> Unit,
    onSheetTitle: (String) -> Unit,
    onUiStyle: (app.chamcong.ui.theme.AppUiStyle) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onGoogleSyncNow: () -> Unit,
    onClearRequest: () -> Unit,
) {
    when (LocalUiTheme.current.layout.settings) {
        SettingsChrome.ClassicDefault -> ClassicDefaultSettingsBody(
            draft, live, sheet, cloud, nameDemo, currency, previewTitle, activity,
            onName, onKana, onSalary, onOvertime, onFlag, onSalaryFolder, onFlagFolder,
            onAdvancedFolder, onUiFolder, onWage, onOt, onFlagBonus, onDeduction,
            onFlagOn, onFlagOff, onLanguage, onSheetLanguage, onSheetTitle, onUiStyle,
            onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow, onClearRequest,
        )
        SettingsChrome.GroupedInsetGlass -> IosSettingsBody(
            draft, live, sheet, cloud, nameDemo, currency, previewTitle, activity,
            onName, onKana, onSalary, onOvertime, onFlag, onSalaryFolder, onFlagFolder,
            onAdvancedFolder, onWage, onOt, onFlagBonus, onDeduction, onFlagOn, onFlagOff,
            onLanguage, onSheetLanguage, onSheetTitle, onUiStyle,
            onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow, onClearRequest,
        )
        SettingsChrome.LargeSoftPanels -> OneUiSettingsBody(
            draft, live, sheet, cloud, nameDemo, currency, previewTitle, activity,
            onName, onKana, onSalary, onOvertime, onFlag, onWage, onOt, onFlagBonus,
            onDeduction, onFlagOn, onFlagOff, onLanguage, onSheetLanguage, onSheetTitle,
            onUiStyle, onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow, onClearRequest,
        )
        SettingsChrome.GeometricBlocks -> HarmonySettingsBody(
            draft, live, sheet, cloud, nameDemo, currency, previewTitle, activity,
            onName, onKana, onSalary, onOvertime, onFlag, onWage, onOt, onFlagBonus,
            onDeduction, onFlagOn, onFlagOff, onLanguage, onSheetLanguage, onSheetTitle,
            onUiStyle, onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow, onClearRequest,
        )
        SettingsChrome.HairlineList -> MinimalSettingsBody(
            draft, live, sheet, cloud, nameDemo, currency, previewTitle, activity,
            onName, onKana, onSalary, onOvertime, onFlag, onWage, onOt, onFlagBonus,
            onDeduction, onFlagOn, onFlagOff, onLanguage, onSheetLanguage, onSheetTitle,
            onUiStyle, onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow, onClearRequest,
        )
        SettingsChrome.SoftCards -> SheetSettingsBody(
            draft, live, sheet, cloud, nameDemo, currency, previewTitle, activity,
            onName, onKana, onSalary, onOvertime, onFlag, onSalaryFolder, onFlagFolder,
            onAdvancedFolder, onUiFolder, onWage, onOt, onFlagBonus, onDeduction,
            onFlagOn, onFlagOff, onLanguage, onSheetLanguage, onSheetTitle, onUiStyle,
            onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow, onClearRequest,
        )
    }
}

/* ——— Classic Default: original ChamCong order + folders + compact theme chips ——— */

@Composable
private fun ColumnScope.ClassicDefaultSettingsBody(
    d: SettingsDraft,
    live: AppStrings,
    sheet: SheetLabels,
    cloud: CloudAccountState,
    nameDemo: String,
    currency: String,
    previewTitle: String,
    activity: Activity?,
    onName: (String) -> Unit,
    onKana: (String) -> Unit,
    onSalary: (Boolean) -> Unit,
    onOvertime: (Boolean) -> Unit,
    onFlag: (Boolean) -> Unit,
    onSalaryFolder: (Boolean) -> Unit,
    onFlagFolder: (Boolean) -> Unit,
    onAdvancedFolder: (Boolean) -> Unit,
    onUiFolder: (Boolean) -> Unit,
    onWage: (String) -> Unit,
    onOt: (String) -> Unit,
    onFlagBonus: (String) -> Unit,
    onDeduction: (String) -> Unit,
    onFlagOn: (String) -> Unit,
    onFlagOff: (String) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onSheetLanguage: (AppLanguage) -> Unit,
    onSheetTitle: (String) -> Unit,
    onUiStyle: (app.chamcong.ui.theme.AppUiStyle) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onGoogleSyncNow: () -> Unit,
    onClearRequest: () -> Unit,
) {
    SettingsSectionLabel(live.sectionCloud)
    SettingsCard { CloudBlock(live, cloud, activity, onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow) }

    SettingsSectionLabel(live.sectionProfile)
    SettingsCard {
        SettingsTextField(d.name, onName, live.name, nameDemo, exampleValue = nameDemo)
        SettingsTextField(d.kana, onKana, live.nameKana, sheet.nameReadingExample, exampleValue = sheet.nameReadingExample)
    }

    SettingsSectionLabel(live.sectionAdvanced)
    SettingsCard {
        SettingsFolderRow(live.advancedFolder, live.advancedFolderOpen, d.advancedFolderOpen, { onAdvancedFolder(!d.advancedFolderOpen) }) {
            SettingsSwitchRow(live.overtimeEnabled, live.overtimeEnabledHint, d.overtimeEnabled, onOvertime)
            SettingsCardDivider()
            SettingsSwitchRow(live.salaryEnabled, live.salaryEnabledHint, d.salaryEnabled) {
                onSalary(it); onSalaryFolder(it)
            }
            if (d.salaryEnabled) {
                SettingsFolderRow(live.salaryFolder, live.salaryFolderOpen, d.salaryFolderOpen, { onSalaryFolder(!d.salaryFolderOpen) }) {
                    SettingsNumberField(d.wage, onWage, live.dailyWageLabel(currency))
                    if (d.overtimeEnabled) SettingsNumberField(d.ot, onOt, live.overtimeHourLabel(currency))
                    SettingsNumberField(d.deduction, onDeduction, live.monthlyDeductionLabel(currency), live.monthlyDeductionHintText(currency))
                    if (d.flagEnabled) {
                        SettingsNumberField(d.flagBonus, onFlagBonus, live.flagBonusLabel(currency), live.flagBonusHint.format(d.flagOn.ifBlank { sheet.drivingOn }))
                    }
                }
            }
            SettingsCardDivider()
            SettingsSwitchRow(live.flagEnabled, live.flagEnabledHint, d.flagEnabled) {
                onFlag(it); onFlagFolder(it)
            }
            if (d.flagEnabled) {
                SettingsFolderRow(live.flagFolder, live.flagFolderOpen, d.flagFolderOpen, { onFlagFolder(!d.flagFolderOpen) }) {
                    SettingsTextField(d.flagOn, onFlagOn, live.flagLabelOn, sheet.drivingOn, supporting = live.flagLabelOnHint.format(sheet.drivingOn))
                    SettingsTextField(d.flagOff, onFlagOff, live.flagLabelOff, sheet.driving, supporting = live.flagLabelOffHint.format(sheet.driving))
                }
            }
        }
    }

    SettingsSectionLabel(live.sectionUi)
    SettingsCard {
        SettingsUiStyleChips(selected = d.uiStyle, language = d.language, onSelect = onUiStyle)
    }

    SettingsSectionLabel(live.sectionLanguage)
    SettingsCard {
        SettingsLanguageRadios(d.language, onLanguage)
        SettingsCardDivider()
        SettingsLanguageRadios(d.sheetLanguage, onSheetLanguage, countryLabelIn = d.language)
        SettingsCardDivider()
        SettingsTextField(d.sheetTitle, onSheetTitle, live.sheetTitle, sheet.title, supporting = live.sheetTitleHint.format(sheet.title))
        Text("→ $previewTitle", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 6.dp))
    }

    SettingsSectionLabel(live.sectionAbout)
    SettingsCard { AboutUpdateBlock(strings = live) }
    SettingsSectionLabel(live.sectionDanger)
    SettingsCard { DangerBlock(live, onClearRequest) }
}

/* ——— iOS: Appearance → Profile → Language → Features (disclosure) → iCloud-like → About ——— */

@Composable
private fun ColumnScope.IosSettingsBody(
    d: SettingsDraft,
    live: AppStrings,
    sheet: SheetLabels,
    cloud: CloudAccountState,
    nameDemo: String,
    currency: String,
    previewTitle: String,
    activity: Activity?,
    onName: (String) -> Unit,
    onKana: (String) -> Unit,
    onSalary: (Boolean) -> Unit,
    onOvertime: (Boolean) -> Unit,
    onFlag: (Boolean) -> Unit,
    onSalaryFolder: (Boolean) -> Unit,
    onFlagFolder: (Boolean) -> Unit,
    onAdvancedFolder: (Boolean) -> Unit,
    onWage: (String) -> Unit,
    onOt: (String) -> Unit,
    onFlagBonus: (String) -> Unit,
    onDeduction: (String) -> Unit,
    onFlagOn: (String) -> Unit,
    onFlagOff: (String) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onSheetLanguage: (AppLanguage) -> Unit,
    onSheetTitle: (String) -> Unit,
    onUiStyle: (app.chamcong.ui.theme.AppUiStyle) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onGoogleSyncNow: () -> Unit,
    onClearRequest: () -> Unit,
) {
    val icons = rememberThemeIcons()
    val theme = LocalUiTheme.current
    Text(
        live.settings,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .padding(start = 10.dp, bottom = 8.dp)
            .then(
                if (theme.layout.glass) {
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.35f))
                        .border(1.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                } else {
                    Modifier
                },
            ),
    )

    SettingsSectionLabel(live.sectionUi)
    SettingsCard {
        SettingsUiStyleChips(selected = d.uiStyle, language = d.language, onSelect = onUiStyle)
    }

    SettingsSectionLabel(live.sectionProfile)
    SettingsCard {
        SettingsTextField(d.name, onName, live.name, nameDemo, exampleValue = nameDemo)
        SettingsTextField(d.kana, onKana, live.nameKana, sheet.nameReadingExample, exampleValue = sheet.nameReadingExample)
    }

    SettingsSectionLabel(live.sectionLanguage)
    SettingsCard {
        SettingsLanguageRadios(d.language, onLanguage)
        SettingsCardDivider()
        SettingsLanguageRadios(d.sheetLanguage, onSheetLanguage, countryLabelIn = d.language)
        SettingsCardDivider()
        SettingsTextField(d.sheetTitle, onSheetTitle, live.sheetTitle, sheet.title, supporting = live.sheetTitleHint.format(sheet.title))
        Text("→ $previewTitle", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 8.dp))
    }

    SettingsSectionLabel(live.sectionAdvanced)
    SettingsCard {
        IosDisclosure(
            title = live.advancedFolder,
            open = d.advancedFolderOpen,
            onToggle = { onAdvancedFolder(!d.advancedFolderOpen) },
            trailing = icons.expandMore,
        ) {
            SettingsSwitchRow(live.overtimeEnabled, live.overtimeEnabledHint, d.overtimeEnabled, onOvertime)
            SettingsCardDivider()
            SettingsSwitchRow(live.salaryEnabled, live.salaryEnabledHint, d.salaryEnabled) {
                onSalary(it); onSalaryFolder(it)
            }
            if (d.salaryEnabled) {
                SettingsNumberField(d.wage, onWage, live.dailyWageLabel(currency))
                if (d.overtimeEnabled) SettingsNumberField(d.ot, onOt, live.overtimeHourLabel(currency))
                SettingsNumberField(d.deduction, onDeduction, live.monthlyDeductionLabel(currency), live.monthlyDeductionHintText(currency))
                if (d.flagEnabled) {
                    SettingsNumberField(d.flagBonus, onFlagBonus, live.flagBonusLabel(currency), live.flagBonusHint.format(d.flagOn.ifBlank { sheet.drivingOn }))
                }
            }
            SettingsCardDivider()
            SettingsSwitchRow(live.flagEnabled, live.flagEnabledHint, d.flagEnabled) {
                onFlag(it); onFlagFolder(it)
            }
            if (d.flagEnabled) {
                SettingsTextField(d.flagOn, onFlagOn, live.flagLabelOn, sheet.drivingOn, supporting = live.flagLabelOnHint.format(sheet.drivingOn))
                SettingsTextField(d.flagOff, onFlagOff, live.flagLabelOff, sheet.driving, supporting = live.flagLabelOffHint.format(sheet.driving))
            }
        }
    }

    SettingsSectionLabel(live.sectionCloud)
    SettingsCard { CloudBlock(live, cloud, activity, onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow) }

    SettingsSectionLabel(live.sectionAbout)
    SettingsCard { AboutUpdateBlock(strings = live) }

    SettingsSectionLabel(live.sectionDanger)
    SettingsCard { DangerBlock(live, onClearRequest) }
}

@Composable
private fun IosDisclosure(
    title: String,
    open: Boolean,
    onToggle: () -> Unit,
    trailing: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = LocalUiTheme.current
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, Modifier.weight(1f), fontWeight = FontWeight.SemiBold, color = theme.ink)
        Icon(
            trailing,
            null,
            tint = theme.muted,
            modifier = Modifier.padding(end = 4.dp),
        )
        Text(if (open) "▲" else "›", color = theme.muted, fontSize = 18.sp)
    }
    if (open) {
        Column(content = content)
    }
}

/* ——— One UI: Profile hero → Feature cards → Appearance → Language → Cloud ——— */

@Composable
private fun ColumnScope.OneUiSettingsBody(
    d: SettingsDraft,
    live: AppStrings,
    sheet: SheetLabels,
    cloud: CloudAccountState,
    nameDemo: String,
    currency: String,
    previewTitle: String,
    activity: Activity?,
    onName: (String) -> Unit,
    onKana: (String) -> Unit,
    onSalary: (Boolean) -> Unit,
    onOvertime: (Boolean) -> Unit,
    onFlag: (Boolean) -> Unit,
    onWage: (String) -> Unit,
    onOt: (String) -> Unit,
    onFlagBonus: (String) -> Unit,
    onDeduction: (String) -> Unit,
    onFlagOn: (String) -> Unit,
    onFlagOff: (String) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onSheetLanguage: (AppLanguage) -> Unit,
    onSheetTitle: (String) -> Unit,
    onUiStyle: (app.chamcong.ui.theme.AppUiStyle) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onGoogleSyncNow: () -> Unit,
    onClearRequest: () -> Unit,
) {
    SettingsCard {
        Text(live.sectionProfile, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        SettingsTextField(d.name, onName, live.name, nameDemo, exampleValue = nameDemo)
        SettingsTextField(d.kana, onKana, live.nameKana, sheet.nameReadingExample, exampleValue = sheet.nameReadingExample)
    }

    SettingsCard {
        SettingsSwitchRow(live.overtimeEnabled, live.overtimeEnabledHint, d.overtimeEnabled, onOvertime)
    }
    SettingsCard {
        SettingsSwitchRow(live.salaryEnabled, live.salaryEnabledHint, d.salaryEnabled, onSalary)
        if (d.salaryEnabled) {
            SettingsNumberField(d.wage, onWage, live.dailyWageLabel(currency))
            if (d.overtimeEnabled) SettingsNumberField(d.ot, onOt, live.overtimeHourLabel(currency))
            SettingsNumberField(d.deduction, onDeduction, live.monthlyDeductionLabel(currency), live.monthlyDeductionHintText(currency))
            if (d.flagEnabled) {
                SettingsNumberField(d.flagBonus, onFlagBonus, live.flagBonusLabel(currency), live.flagBonusHint.format(d.flagOn.ifBlank { sheet.drivingOn }))
            }
        }
    }
    SettingsCard {
        SettingsSwitchRow(live.flagEnabled, live.flagEnabledHint, d.flagEnabled, onFlag)
        if (d.flagEnabled) {
            SettingsTextField(d.flagOn, onFlagOn, live.flagLabelOn, sheet.drivingOn, supporting = live.flagLabelOnHint.format(sheet.drivingOn))
            SettingsTextField(d.flagOff, onFlagOff, live.flagLabelOff, sheet.driving, supporting = live.flagLabelOffHint.format(sheet.driving))
        }
    }

    SettingsSectionLabel(live.sectionUi)
    SettingsCard {
        SettingsUiStyleChips(selected = d.uiStyle, language = d.language, onSelect = onUiStyle)
    }

    SettingsSectionLabel(live.sectionLanguage)
    SettingsCard {
        SettingsLanguageRadios(d.language, onLanguage)
        SettingsCardDivider()
        SettingsLanguageRadios(d.sheetLanguage, onSheetLanguage, countryLabelIn = d.language)
        SettingsTextField(d.sheetTitle, onSheetTitle, live.sheetTitle, sheet.title)
        Text("→ $previewTitle", modifier = Modifier.padding(bottom = 8.dp))
    }

    SettingsSectionLabel(live.sectionCloud)
    SettingsCard { CloudBlock(live, cloud, activity, onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow) }
    SettingsSectionLabel(live.sectionAbout)
    SettingsCard { AboutUpdateBlock(strings = live) }
    SettingsSectionLabel(live.sectionDanger)
    SettingsCard { DangerBlock(live, onClearRequest) }
}

/* ——— Harmony: UI grid first → language chips → profile → features blocks ——— */

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.HarmonySettingsBody(
    d: SettingsDraft,
    live: AppStrings,
    sheet: SheetLabels,
    cloud: CloudAccountState,
    nameDemo: String,
    currency: String,
    previewTitle: String,
    activity: Activity?,
    onName: (String) -> Unit,
    onKana: (String) -> Unit,
    onSalary: (Boolean) -> Unit,
    onOvertime: (Boolean) -> Unit,
    onFlag: (Boolean) -> Unit,
    onWage: (String) -> Unit,
    onOt: (String) -> Unit,
    onFlagBonus: (String) -> Unit,
    onDeduction: (String) -> Unit,
    onFlagOn: (String) -> Unit,
    onFlagOff: (String) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onSheetLanguage: (AppLanguage) -> Unit,
    onSheetTitle: (String) -> Unit,
    onUiStyle: (app.chamcong.ui.theme.AppUiStyle) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onGoogleSyncNow: () -> Unit,
    onClearRequest: () -> Unit,
) {
    val theme = LocalUiTheme.current
    SettingsSectionLabel(live.sectionUi)
    SettingsUiStyleChips(selected = d.uiStyle, language = d.language, onSelect = onUiStyle)

    SettingsSectionLabel(live.sectionLanguage)
    SettingsCard {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            AppLanguage.entries.forEach { lang ->
                val selected = d.language == lang
                Box(
                    Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (selected) theme.accent else theme.chipIdle)
                        .clickable { onLanguage(lang) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(lang.label, color = if (selected) theme.accentOn else theme.ink, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        SettingsLanguageRadios(d.sheetLanguage, onSheetLanguage, countryLabelIn = d.language)
        SettingsTextField(d.sheetTitle, onSheetTitle, live.sheetTitle, sheet.title)
        Text("→ $previewTitle")
    }

    SettingsSectionLabel(live.sectionProfile)
    SettingsCard {
        SettingsTextField(d.name, onName, live.name, nameDemo, exampleValue = nameDemo)
        SettingsTextField(d.kana, onKana, live.nameKana, sheet.nameReadingExample, exampleValue = sheet.nameReadingExample)
    }

    SettingsSectionLabel(live.sectionAdvanced)
    SettingsCard {
        SettingsSwitchRow(live.overtimeEnabled, live.overtimeEnabledHint, d.overtimeEnabled, onOvertime)
        SettingsSwitchRow(live.salaryEnabled, live.salaryEnabledHint, d.salaryEnabled, onSalary)
        if (d.salaryEnabled) {
            SettingsNumberField(d.wage, onWage, live.dailyWageLabel(currency))
            if (d.overtimeEnabled) SettingsNumberField(d.ot, onOt, live.overtimeHourLabel(currency))
            SettingsNumberField(d.deduction, onDeduction, live.monthlyDeductionLabel(currency), live.monthlyDeductionHintText(currency))
        }
        SettingsSwitchRow(live.flagEnabled, live.flagEnabledHint, d.flagEnabled, onFlag)
        if (d.flagEnabled) {
            SettingsTextField(d.flagOn, onFlagOn, live.flagLabelOn, sheet.drivingOn)
            SettingsTextField(d.flagOff, onFlagOff, live.flagLabelOff, sheet.driving)
            if (d.salaryEnabled) {
                SettingsNumberField(d.flagBonus, onFlagBonus, live.flagBonusLabel(currency))
            }
        }
    }

    SettingsSectionLabel(live.sectionCloud)
    SettingsCard { CloudBlock(live, cloud, activity, onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow) }
    SettingsSectionLabel(live.sectionAbout)
    SettingsCard { AboutUpdateBlock(strings = live) }
    SettingsSectionLabel(live.sectionDanger)
    SettingsCard { DangerBlock(live, onClearRequest) }
}

/* ——— Minimal: flat list, no folders, profile → lang → ui → features → cloud ——— */

@Composable
private fun ColumnScope.MinimalSettingsBody(
    d: SettingsDraft,
    live: AppStrings,
    sheet: SheetLabels,
    cloud: CloudAccountState,
    nameDemo: String,
    currency: String,
    previewTitle: String,
    activity: Activity?,
    onName: (String) -> Unit,
    onKana: (String) -> Unit,
    onSalary: (Boolean) -> Unit,
    onOvertime: (Boolean) -> Unit,
    onFlag: (Boolean) -> Unit,
    onWage: (String) -> Unit,
    onOt: (String) -> Unit,
    onFlagBonus: (String) -> Unit,
    onDeduction: (String) -> Unit,
    onFlagOn: (String) -> Unit,
    onFlagOff: (String) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onSheetLanguage: (AppLanguage) -> Unit,
    onSheetTitle: (String) -> Unit,
    onUiStyle: (app.chamcong.ui.theme.AppUiStyle) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onGoogleSyncNow: () -> Unit,
    onClearRequest: () -> Unit,
) {
    Text(live.sectionProfile, color = SheetMuted, fontSize = 11.sp)
    SettingsTextField(d.name, onName, live.name, nameDemo, exampleValue = nameDemo)
    SettingsTextField(d.kana, onKana, live.nameKana, sheet.nameReadingExample, exampleValue = sheet.nameReadingExample)
    SettingsCardDivider()

    Text(live.sectionLanguage, color = SheetMuted, fontSize = 11.sp)
    SettingsLanguageRadios(d.language, onLanguage)
    SettingsLanguageRadios(d.sheetLanguage, onSheetLanguage, countryLabelIn = d.language)
    SettingsTextField(d.sheetTitle, onSheetTitle, live.sheetTitle, sheet.title)
    Text("→ $previewTitle")
    SettingsCardDivider()

    Text(live.sectionUi, color = SheetMuted, fontSize = 11.sp)
    SettingsUiStyleChips(selected = d.uiStyle, language = d.language, onSelect = onUiStyle)
    SettingsCardDivider()

    SettingsSwitchRow(live.overtimeEnabled, live.overtimeEnabledHint, d.overtimeEnabled, onOvertime)
    SettingsSwitchRow(live.salaryEnabled, live.salaryEnabledHint, d.salaryEnabled, onSalary)
    if (d.salaryEnabled) {
        SettingsNumberField(d.wage, onWage, live.dailyWageLabel(currency))
        if (d.overtimeEnabled) SettingsNumberField(d.ot, onOt, live.overtimeHourLabel(currency))
        SettingsNumberField(d.deduction, onDeduction, live.monthlyDeductionLabel(currency), live.monthlyDeductionHintText(currency))
    }
    SettingsSwitchRow(live.flagEnabled, live.flagEnabledHint, d.flagEnabled, onFlag)
    if (d.flagEnabled) {
        SettingsTextField(d.flagOn, onFlagOn, live.flagLabelOn, sheet.drivingOn)
        SettingsTextField(d.flagOff, onFlagOff, live.flagLabelOff, sheet.driving)
        if (d.salaryEnabled) SettingsNumberField(d.flagBonus, onFlagBonus, live.flagBonusLabel(currency))
    }
    SettingsCardDivider()

    Text(live.sectionCloud, color = SheetMuted, fontSize = 11.sp)
    CloudBlock(live, cloud, activity, onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow)
    SettingsCardDivider()
    AboutUpdateBlock(strings = live)
    SettingsCardDivider()
    DangerBlock(live, onClearRequest)
}

/* ——— Sheet / Default: paper folders (legacy filing metaphor) ——— */

@Composable
private fun ColumnScope.SheetSettingsBody(
    d: SettingsDraft,
    live: AppStrings,
    sheet: SheetLabels,
    cloud: CloudAccountState,
    nameDemo: String,
    currency: String,
    previewTitle: String,
    activity: Activity?,
    onName: (String) -> Unit,
    onKana: (String) -> Unit,
    onSalary: (Boolean) -> Unit,
    onOvertime: (Boolean) -> Unit,
    onFlag: (Boolean) -> Unit,
    onSalaryFolder: (Boolean) -> Unit,
    onFlagFolder: (Boolean) -> Unit,
    onAdvancedFolder: (Boolean) -> Unit,
    onUiFolder: (Boolean) -> Unit,
    onWage: (String) -> Unit,
    onOt: (String) -> Unit,
    onFlagBonus: (String) -> Unit,
    onDeduction: (String) -> Unit,
    onFlagOn: (String) -> Unit,
    onFlagOff: (String) -> Unit,
    onLanguage: (AppLanguage) -> Unit,
    onSheetLanguage: (AppLanguage) -> Unit,
    onSheetTitle: (String) -> Unit,
    onUiStyle: (app.chamcong.ui.theme.AppUiStyle) -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onGoogleSyncNow: () -> Unit,
    onClearRequest: () -> Unit,
) {
    // Paper workflow: profile & sheet title first, then filing folders.
    SettingsSectionLabel(live.sectionProfile)
    SettingsCard {
        SettingsTextField(d.name, onName, live.name, nameDemo, exampleValue = nameDemo)
        SettingsTextField(d.kana, onKana, live.nameKana, sheet.nameReadingExample, exampleValue = sheet.nameReadingExample)
        SettingsTextField(d.sheetTitle, onSheetTitle, live.sheetTitle, sheet.title, supporting = live.sheetTitleHint.format(sheet.title))
        Text("→ $previewTitle", modifier = Modifier.padding(bottom = 8.dp))
    }

    SettingsSectionLabel(live.sectionLanguage)
    SettingsCard {
        SettingsLanguageRadios(d.language, onLanguage)
        SettingsCardDivider()
        SettingsLanguageRadios(d.sheetLanguage, onSheetLanguage, countryLabelIn = d.language)
    }

    SettingsSectionLabel(live.sectionAdvanced)
    SettingsCard {
        SettingsFolderRow(live.advancedFolder, live.advancedFolderOpen, d.advancedFolderOpen, { onAdvancedFolder(!d.advancedFolderOpen) }) {
            SettingsSwitchRow(live.overtimeEnabled, live.overtimeEnabledHint, d.overtimeEnabled, onOvertime)
            SettingsCardDivider()
            SettingsSwitchRow(live.salaryEnabled, live.salaryEnabledHint, d.salaryEnabled) {
                onSalary(it); onSalaryFolder(it)
            }
            if (d.salaryEnabled) {
                SettingsFolderRow(live.salaryFolder, live.salaryFolderOpen, d.salaryFolderOpen, { onSalaryFolder(!d.salaryFolderOpen) }) {
                    SettingsNumberField(d.wage, onWage, live.dailyWageLabel(currency))
                    if (d.overtimeEnabled) SettingsNumberField(d.ot, onOt, live.overtimeHourLabel(currency))
                    SettingsNumberField(d.deduction, onDeduction, live.monthlyDeductionLabel(currency), live.monthlyDeductionHintText(currency))
                    if (d.flagEnabled) {
                        SettingsNumberField(d.flagBonus, onFlagBonus, live.flagBonusLabel(currency), live.flagBonusHint.format(d.flagOn.ifBlank { sheet.drivingOn }))
                    }
                }
            }
            SettingsCardDivider()
            SettingsSwitchRow(live.flagEnabled, live.flagEnabledHint, d.flagEnabled) {
                onFlag(it); onFlagFolder(it)
            }
            if (d.flagEnabled) {
                SettingsFolderRow(live.flagFolder, live.flagFolderOpen, d.flagFolderOpen, { onFlagFolder(!d.flagFolderOpen) }) {
                    SettingsTextField(d.flagOn, onFlagOn, live.flagLabelOn, sheet.drivingOn, supporting = live.flagLabelOnHint.format(sheet.drivingOn))
                    SettingsTextField(d.flagOff, onFlagOff, live.flagLabelOff, sheet.driving, supporting = live.flagLabelOffHint.format(sheet.driving))
                }
            }
        }
    }

    SettingsSectionLabel(live.sectionUi)
    SettingsCard {
        SettingsFolderRow(live.uiFolder, live.uiFolderOpen, d.uiFolderOpen, { onUiFolder(!d.uiFolderOpen) }) {
            SettingsUiStyleChips(selected = d.uiStyle, language = d.language, onSelect = onUiStyle)
        }
    }

    SettingsSectionLabel(live.sectionCloud)
    SettingsCard { CloudBlock(live, cloud, activity, onGoogleSignIn, onGoogleSignOut, onGoogleSyncNow) }
    SettingsSectionLabel(live.sectionAbout)
    SettingsCard { AboutUpdateBlock(strings = live) }
    SettingsSectionLabel(live.sectionDanger)
    SettingsCard { DangerBlock(live, onClearRequest) }
}

@Composable
private fun CloudBlock(
    live: AppStrings,
    cloud: CloudAccountState,
    activity: Activity?,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onGoogleSyncNow: () -> Unit,
) {
    val accent = LocalUiTheme.current.accent
    Text(live.cloudHint, color = SheetMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 8.dp))
    if (cloud.signedIn) {
        Text(live.cloudSignedInAs.format(cloud.email ?: cloud.displayName ?: "Google"), fontWeight = FontWeight.SemiBold)
    }
    if (cloud.busy) {
        CircularProgressIndicator(color = accent, modifier = Modifier.padding(vertical = 8.dp))
        Text(live.cloudBusy, color = SheetMuted, style = MaterialTheme.typography.bodySmall)
    }
    cloud.message?.let { Text(it, color = SheetMuted, style = MaterialTheme.typography.bodySmall) }
    if (!cloud.signedIn) {
        Button(
            onClick = { activity?.let(onGoogleSignIn) },
            enabled = !cloud.busy && activity != null,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
        ) { Text(live.cloudSignIn, fontWeight = FontWeight.Bold) }
    } else {
        TextButton(onClick = onGoogleSyncNow, enabled = !cloud.busy, modifier = Modifier.fillMaxWidth()) {
            Text(live.cloudSyncNow, color = accent, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onGoogleSignOut, enabled = !cloud.busy, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Text(live.cloudSignOut)
        }
    }
}

@Composable
private fun DangerBlock(live: AppStrings, onClearRequest: () -> Unit) {
    Text(live.clearData, fontWeight = FontWeight.SemiBold, color = AccentRed, modifier = Modifier.padding(top = 10.dp))
    Text(live.clearDataHint, color = SheetMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))
    Button(
        onClick = onClearRequest,
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AccentRed),
    ) { Text(live.clearData, fontWeight = FontWeight.Bold) }
}
