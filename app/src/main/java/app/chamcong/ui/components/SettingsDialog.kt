package app.chamcong.ui.components

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.chamcong.cloud.CloudAccountState
import app.chamcong.data.AppLanguage
import app.chamcong.data.PaySettings
import app.chamcong.data.SheetLabelFactory
import app.chamcong.ui.i18n.Strings
import app.chamcong.ui.theme.AccentRed
import app.chamcong.ui.theme.LocalUiTheme
import app.chamcong.ui.theme.SheetMuted
import app.chamcong.ui.theme.UiThemes
import app.chamcong.ui.theme.liquidPageBrush
import app.chamcong.ui.theme.themedDialogContainerColor
import app.chamcong.ui.theme.themedDialogShape

@Composable
fun SettingsDialog(
    settings: PaySettings,
    cloud: CloudAccountState,
    onDismiss: () -> Unit,
    onSave: (PaySettings) -> Unit,
    onClearAllData: () -> Unit,
    onGoogleSignIn: (Activity) -> Unit,
    onGoogleSignOut: () -> Unit,
    onGoogleSyncNow: () -> Unit,
) {
    val activity = LocalContext.current as? Activity
    val nameDemo = "NGUYEN VAN A"
    val kanaDemoDefault = PaySettings().employeeNameKana
    // Keep sample visible (muted) until user focuses — then it clears in one tap.
    var name by remember(settings) {
        mutableStateOf(settings.employeeName.trim().ifBlank { nameDemo })
    }
    var kana by remember(settings) {
        mutableStateOf(
            settings.employeeNameKana.trim().let { raw ->
                if (raw.isBlank() || raw == kanaDemoDefault) {
                    SheetLabelFactory.of(settings.sheetLanguage).nameReadingExample
                } else {
                    raw
                }
            },
        )
    }
    var salaryEnabled by remember(settings) { mutableStateOf(settings.salaryEnabled) }
    var overtimeEnabled by remember(settings) { mutableStateOf(settings.overtimeEnabled) }
    var flagEnabled by remember(settings) { mutableStateOf(settings.flagEnabled) }
    var salaryFolderOpen by remember(settings) { mutableStateOf(false) }
    var flagFolderOpen by remember(settings) { mutableStateOf(false) }
    var advancedFolderOpen by remember(settings) {
        mutableStateOf(
            settings.salaryEnabled || settings.flagEnabled || settings.overtimeEnabled,
        )
    }
    var wage by remember(settings) { mutableStateOf(settings.dailyWageYen.toString()) }
    var ot by remember(settings) { mutableStateOf(settings.overtimeHourYen.toString()) }
    var flagBonus by remember(settings) { mutableStateOf(settings.flagBonusYen.toString()) }
    var deduction by remember(settings) { mutableStateOf(settings.monthlyDeductionYen.toString()) }
    var flagOn by remember(settings) { mutableStateOf(settings.flagLabelOn) }
    var flagOff by remember(settings) { mutableStateOf(settings.flagLabelOff) }
    var language by remember(settings) { mutableStateOf(settings.language) }
    var sheetLanguage by remember(settings) { mutableStateOf(settings.sheetLanguage) }
    var sheetTitle by remember(settings) { mutableStateOf(settings.sheetTitleCustom) }
    var uiStyle by remember(settings) { mutableStateOf(settings.uiStyle) }
    var uiFolderOpen by remember(settings) { mutableStateOf(false) }
    /** 0 = none, 1 = first warning, 2 = second warning. */
    var clearStep by remember { mutableIntStateOf(0) }
    val live = Strings.of(language)
    val sheet = SheetLabelFactory.of(sheetLanguage)
    val currency = sheet.currencySuffix
    val previewTitle = sheetTitle.trim().ifBlank { sheet.title }
    val theme = LocalUiTheme.current
    val pageBg = theme.settingsPageBg
    val accent = theme.accent

    fun applyRegionExamples(from: AppLanguage, to: AppLanguage) {
        if (from == to) return
        val prev = SheetLabelFactory.of(from)
        val next = SheetLabelFactory.of(to)
        if (flagOn.isBlank() || flagOn == prev.drivingOn) flagOn = next.drivingOn
        if (flagOff.isBlank() || flagOff == prev.driving) flagOff = next.driving
        if (kana.isBlank() || kana == prev.nameReadingExample || kana == kanaDemoDefault) {
            kana = next.nameReadingExample
        }
    }

    fun buildSettings(): PaySettings {
        val region = SheetLabelFactory.of(sheetLanguage)
        return PaySettings(
            // Blank in the form = still show sample on the sheet until user types a real name.
            employeeName = name.trim().ifBlank { nameDemo },
            employeeNameKana = kana.trim().ifBlank { sheet.nameReadingExample },
            salaryEnabled = salaryEnabled,
            overtimeEnabled = overtimeEnabled,
            flagEnabled = flagEnabled,
            dailyWageYen = wage.toLongOrNull() ?: settings.dailyWageYen,
            overtimeHourYen = ot.toLongOrNull() ?: settings.overtimeHourYen,
            flagBonusYen = flagBonus.toLongOrNull() ?: settings.flagBonusYen,
            monthlyDeductionYen = deduction.toLongOrNull() ?: settings.monthlyDeductionYen,
            flagLabelOn = flagOn.trim().ifBlank { region.drivingOn },
            flagLabelOff = flagOff.trim().ifBlank { region.driving },
            language = language,
            sheetLanguage = sheetLanguage,
            sheetTitleCustom = sheetTitle,
            uiStyle = uiStyle,
        )
    }

    val draft = SettingsDraft(
        name = name,
        kana = kana,
        salaryEnabled = salaryEnabled,
        overtimeEnabled = overtimeEnabled,
        flagEnabled = flagEnabled,
        salaryFolderOpen = salaryFolderOpen,
        flagFolderOpen = flagFolderOpen,
        advancedFolderOpen = advancedFolderOpen,
        uiFolderOpen = uiFolderOpen,
        wage = wage,
        ot = ot,
        flagBonus = flagBonus,
        deduction = deduction,
        flagOn = flagOn,
        flagOff = flagOff,
        language = language,
        sheetLanguage = sheetLanguage,
        sheetTitle = sheetTitle,
        uiStyle = uiStyle,
    )

    val glass = theme.layout.glass
    AlertDialog(
        onDismissRequest = { onSave(buildSettings()) },
        containerColor = themedDialogContainerColor(),
        shape = themedDialogShape(),
        tonalElevation = if (glass) 0.dp else 6.dp,
        // iOS Liquid Glass uses large title inside body; others keep dialog title.
        title = {
            if (theme.layout.settings != app.chamcong.ui.theme.SettingsChrome.GroupedInsetGlass) {
                Text(live.settings, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                // Keep imePadding — prior bar/Fold cover keyboard fix.
                modifier = Modifier
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .then(
                        if (glass) {
                            Modifier.background(liquidPageBrush(pageBg))
                        } else {
                            Modifier.background(pageBg)
                        },
                    ),
                verticalArrangement = Arrangement.spacedBy(if (glass) 10.dp else 8.dp),
            ) {
                SettingsBrandBody(
                    draft = draft,
                    live = live,
                    sheet = sheet,
                    cloud = cloud,
                    nameDemo = nameDemo,
                    currency = currency,
                    previewTitle = previewTitle,
                    activity = activity,
                    onName = { name = it },
                    onKana = { kana = it },
                    onSalary = { salaryEnabled = it },
                    onOvertime = { overtimeEnabled = it },
                    onFlag = { flagEnabled = it },
                    onSalaryFolder = { salaryFolderOpen = it },
                    onFlagFolder = { flagFolderOpen = it },
                    onAdvancedFolder = { advancedFolderOpen = it },
                    onUiFolder = { uiFolderOpen = it },
                    onWage = { wage = it },
                    onOt = { ot = it },
                    onFlagBonus = { flagBonus = it },
                    onDeduction = { deduction = it },
                    onFlagOn = { flagOn = it },
                    onFlagOff = { flagOff = it },
                    onLanguage = { language = it },
                    onSheetLanguage = { next ->
                        applyRegionExamples(sheetLanguage, next)
                        sheetLanguage = next
                    },
                    onSheetTitle = { sheetTitle = it },
                    onUiStyle = { uiStyle = it },
                    onGoogleSignIn = onGoogleSignIn,
                    onGoogleSignOut = onGoogleSignOut,
                    onGoogleSyncNow = onGoogleSyncNow,
                    onClearRequest = { clearStep = 1 },
                )
            }
        },
        confirmButton = {
            if (glass) {
                Button(
                    onClick = { onSave(buildSettings()) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent.copy(alpha = 0.92f),
                        contentColor = Color.White,
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                ) {
                    Text(live.save, fontWeight = FontWeight.SemiBold)
                }
            } else {
                TextButton(onClick = { onSave(buildSettings()) }) { Text(live.save) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(live.cancel, color = if (glass) accent else Color.Unspecified)
            }
        },
    )

    if (clearStep == 1) {
        AlertDialog(
            onDismissRequest = { clearStep = 0 },
            title = { Text(live.clearDataWarn1Title, fontWeight = FontWeight.Bold) },
            text = { Text(live.clearDataWarn1Body) },
            confirmButton = {
                TextButton(onClick = { clearStep = 2 }) {
                    Text(live.clearDataWarn1Confirm, color = AccentRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { clearStep = 0 }) { Text(live.cancel) }
            },
        )
    }
    if (clearStep == 2) {
        AlertDialog(
            onDismissRequest = { clearStep = 0 },
            title = { Text(live.clearDataWarn2Title, fontWeight = FontWeight.Bold, color = AccentRed) },
            text = { Text(live.clearDataWarn2Body) },
            confirmButton = {
                TextButton(
                    onClick = {
                        clearStep = 0
                        onClearAllData()
                    },
                ) {
                    Text(live.clearDataWarn2Confirm, color = AccentRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { clearStep = 0 }) { Text(live.cancel) }
            },
        )
    }
}
