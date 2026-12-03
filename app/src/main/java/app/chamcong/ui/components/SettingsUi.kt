package app.chamcong.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.chamcong.data.AppLanguage
import app.chamcong.ui.theme.LocalUiTheme
import app.chamcong.ui.theme.SettingsChrome
import app.chamcong.ui.theme.SheetInk
import app.chamcong.ui.theme.SheetLine
import app.chamcong.ui.theme.SheetMuted
import app.chamcong.ui.theme.AppUiStyle
import app.chamcong.ui.theme.UiThemes
import app.chamcong.ui.theme.liquidGlass
import app.chamcong.ui.theme.liquidGlassCapsule
import app.chamcong.ui.theme.rememberThemeIcons

/** Fallback when outside ChamCongTheme (tests / previews). */
val SettingsCardBg = Color(0xFFFFFFFF)
val SettingsPageBg = Color(0xFFF2F0EB)

@Composable
fun SettingsSectionLabel(text: String, modifier: Modifier = Modifier) {
    val theme = LocalUiTheme.current
    val padStart = when (theme.layout.settings) {
        SettingsChrome.GroupedInsetGlass -> 12.dp
        SettingsChrome.LargeSoftPanels -> 6.dp
        SettingsChrome.GeometricBlocks -> 4.dp
        SettingsChrome.HairlineList -> 0.dp
        SettingsChrome.SoftCards, SettingsChrome.ClassicDefault -> 4.dp
    }
    Text(
        text = if (theme.layout.settings == SettingsChrome.GeometricBlocks) text.uppercase() else text,
        modifier = modifier.padding(start = padStart, bottom = 2.dp, top = 2.dp),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = theme.muted,
        letterSpacing = if (theme.layout.settings == SettingsChrome.GeometricBlocks) 0.8.sp else 0.1.sp,
        fontSize = 12.sp,
    )
}

@Composable
fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val theme = LocalUiTheme.current
    val shape = when (theme.layout.settings) {
        SettingsChrome.HairlineList -> RoundedCornerShape(0.dp)
        SettingsChrome.GeometricBlocks -> RoundedCornerShape(4.dp)
        SettingsChrome.GroupedInsetGlass -> RoundedCornerShape(16.dp)
        else -> theme.cardShape
    }
    val cardBg = when (theme.layout.settings) {
        SettingsChrome.GroupedInsetGlass -> theme.settingsCardBg.copy(alpha = 0.55f)
        SettingsChrome.HairlineList -> Color.Transparent
        else -> theme.settingsCardBg
    }
    // Dense padding for all brands — settings must stay compact.
    val hPad = when (theme.layout.settings) {
        SettingsChrome.LargeSoftPanels -> 12.dp
        SettingsChrome.HairlineList -> 2.dp
        SettingsChrome.GroupedInsetGlass -> 10.dp
        SettingsChrome.GeometricBlocks -> 8.dp
        else -> 10.dp
    }
    val vPad = when (theme.layout.settings) {
        SettingsChrome.LargeSoftPanels -> 6.dp
        SettingsChrome.HairlineList -> 2.dp
        else -> 4.dp
    }
    val outerPad = when (theme.layout.settings) {
        SettingsChrome.GroupedInsetGlass -> Modifier.padding(horizontal = 10.dp)
        SettingsChrome.LargeSoftPanels -> Modifier.padding(horizontal = 4.dp)
        SettingsChrome.GeometricBlocks -> Modifier.padding(horizontal = 2.dp)
        else -> Modifier
    }
    val chrome = when (theme.layout.settings) {
        SettingsChrome.GroupedInsetGlass ->
            Modifier.liquidGlass(
                shape = shape,
                base = cardBg.copy(alpha = 0.5f),
                elevation = 10.dp,
            )
        SettingsChrome.HairlineList ->
            Modifier
                .clip(shape)
                .border(0.5.dp, theme.line)
        SettingsChrome.GeometricBlocks ->
            Modifier
                .clip(shape)
                .border(1.dp, theme.accent.copy(alpha = 0.35f), shape)
                .background(cardBg)
        SettingsChrome.LargeSoftPanels ->
            Modifier.clip(shape).background(cardBg)
        SettingsChrome.SoftCards, SettingsChrome.ClassicDefault ->
            Modifier
                .clip(shape)
                .then(if (theme.settingsHairline) Modifier.border(0.5.dp, theme.line, shape) else Modifier)
                .background(cardBg)
    }
    Column(
        modifier = modifier
            .then(outerPad)
            .fillMaxWidth()
            .then(chrome)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
            .padding(horizontal = hPad, vertical = vPad),
        content = content,
    )
}

@Composable
fun SettingsSwitchRow(
    title: String,
    hint: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = SheetInk,
                fontSize = 16.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.bodySmall,
                color = SheetMuted,
                lineHeight = 16.sp,
            )
        }
        val accent = LocalUiTheme.current.accent
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = SheetLine,
                uncheckedBorderColor = SheetLine,
            ),
        )
    }
}

@Composable
fun SettingsFolderRow(
    title: String,
    openTitle: String,
    open: Boolean,
    onToggle: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggle)
                .padding(vertical = 12.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val icons = rememberThemeIcons()
            Icon(
                imageVector = if (open) icons.folderOpen else icons.folder,
                contentDescription = null,
                tint = LocalUiTheme.current.accent,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = if (open) title else openTitle,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = SheetInk,
            )
            Icon(
                imageVector = if (open) icons.expandLess else icons.expandMore,
                contentDescription = null,
                tint = SheetMuted,
            )
        }
        AnimatedVisibility(
            visible = open,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content,
            )
        }
    }
}

@Composable
fun SettingsTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String? = null,
    supporting: String? = null,
    /**
     * Sample text shown in the field (muted). On focus it clears in one tap —
     * no manual select/delete. Leave null for normal fields.
     */
    exampleValue: String? = null,
    singleLine: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val showingExample = !exampleValue.isNullOrEmpty() && value == exampleValue
    val theme = LocalUiTheme.current
    val glass = theme.layout.glass
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it, color = SheetMuted.copy(alpha = 0.55f)) } },
        supportingText = supporting?.let { { Text(it) } },
        singleLine = singleLine,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = if (showingExample) SheetMuted.copy(alpha = 0.55f) else SheetInk,
        ),
        shape = theme.fieldShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (glass) Color.White.copy(alpha = 0.85f) else theme.accent,
            focusedLabelColor = theme.accent,
            cursorColor = theme.accent,
            unfocusedBorderColor = if (glass) Color.White.copy(alpha = 0.55f) else theme.line,
            unfocusedContainerColor = if (glass) Color.White.copy(alpha = 0.35f) else theme.surfaceAlt.copy(alpha = 0.45f),
            focusedContainerColor = if (glass) Color.White.copy(alpha = 0.55f) else theme.surface,
            focusedTextColor = if (showingExample) SheetMuted.copy(alpha = 0.55f) else SheetInk,
            unfocusedTextColor = if (showingExample) SheetMuted.copy(alpha = 0.55f) else SheetInk,
            focusedPlaceholderColor = SheetMuted.copy(alpha = 0.55f),
            unfocusedPlaceholderColor = SheetMuted.copy(alpha = 0.55f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (exampleValue.isNullOrEmpty()) {
                    Modifier
                } else {
                    Modifier.onFocusChanged { state ->
                        if (state.isFocused && value == exampleValue) {
                            onValueChange("")
                        }
                    }
                },
            ),
    )
}

@Composable
fun SettingsNumberField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    supporting: String? = null,
) {
    val theme = LocalUiTheme.current
    val glass = theme.layout.glass
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter { ch -> ch.isDigit() }) },
        label = { Text(label) },
        supportingText = supporting?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = theme.fieldShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (glass) Color.White.copy(alpha = 0.85f) else theme.accent,
            focusedLabelColor = theme.accent,
            cursorColor = theme.accent,
            unfocusedBorderColor = if (glass) Color.White.copy(alpha = 0.55f) else theme.line,
            unfocusedContainerColor = if (glass) Color.White.copy(alpha = 0.35f) else theme.surfaceAlt.copy(alpha = 0.45f),
            focusedContainerColor = if (glass) Color.White.copy(alpha = 0.55f) else theme.surface,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
fun SettingsLanguageRadios(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    /**
     * When set, show country/region names translated in this UI language.
     * Null = show app-language names (Tiếng Việt, 日本語, …).
     */
    countryLabelIn: AppLanguage? = null,
) {
    val accent = LocalUiTheme.current.accent
    Column {
        AppLanguage.entries.forEachIndexed { index, lang ->
            if (index > 0) {
                HorizontalDivider(color = SheetLine.copy(alpha = 0.55f), thickness = 0.5.dp)
            }
            val itemLabel = if (countryLabelIn != null) {
                lang.countryLabel(countryLabelIn)
            } else {
                lang.label
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = selected == lang,
                        onClick = { onSelect(lang) },
                        role = Role.RadioButton,
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = selected == lang,
                    onClick = { onSelect(lang) },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = accent,
                        unselectedColor = SheetMuted,
                    ),
                )
                Text(
                    text = itemLabel,
                    color = if (selected == lang) accent else SheetInk,
                    fontWeight = if (selected == lang) FontWeight.SemiBold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
fun SettingsCardDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 2.dp),
        color = SheetLine.copy(alpha = 0.6f),
        thickness = 0.5.dp,
    )
}

/** Compact theme picker — color chip + short label, no long blurbs (saves space). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsUiStyleChips(
    selected: app.chamcong.ui.theme.AppUiStyle,
    language: AppLanguage,
    onSelect: (app.chamcong.ui.theme.AppUiStyle) -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        UiThemes.all.forEach { tokens ->
            val on = selected == tokens.style
            val label = if (language == AppLanguage.VI) tokens.labelVi else tokens.labelEn
            val chipShape = RoundedCornerShape(16.dp)
            val isLiquid = tokens.style == AppUiStyle.IOS
            Row(
                modifier = Modifier
                    .then(
                        if (isLiquid) {
                            Modifier.liquidGlassCapsule(
                                shape = chipShape,
                                tint = if (on) tokens.accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.42f),
                                elevation = if (on) 8.dp else 4.dp,
                            )
                        } else {
                            Modifier
                                .clip(chipShape)
                                .background(if (on) tokens.accent else tokens.chipIdle)
                                .border(
                                    width = if (on) 0.dp else 0.5.dp,
                                    color = tokens.line,
                                    shape = chipShape,
                                )
                        },
                    )
                    .clickable { onSelect(tokens.style) }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Spacer(
                    Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            when {
                                isLiquid && on -> tokens.accent
                                isLiquid -> tokens.accent.copy(alpha = 0.7f)
                                on -> tokens.accentOn
                                else -> tokens.accent
                            },
                        ),
                )
                Text(
                    text = label,
                    color = when {
                        isLiquid -> if (on) Color.White else tokens.ink
                        on -> tokens.accentOn
                        else -> tokens.ink
                    },
                    fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
        }
    }
}
