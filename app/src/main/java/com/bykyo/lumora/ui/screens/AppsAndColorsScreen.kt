package com.bykyo.lumora.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bykyo.lumora.core.model.AppColorRule
import com.bykyo.lumora.core.model.ContactColorRule
import com.bykyo.lumora.core.model.LightStyle
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.core.model.NotificationPriorityFilter
import com.bykyo.lumora.core.util.InstalledAppInfo
import com.bykyo.lumora.core.util.PermissionHelper
import com.bykyo.lumora.ui.components.ColorSwatchRow
import com.bykyo.lumora.ui.components.LumoraCard
import com.bykyo.lumora.ui.components.LumoraSectionHeader
import com.bykyo.lumora.ui.components.LumoraToggleRow
import com.bykyo.lumora.ui.components.RgbColorPickerPanel
import com.bykyo.lumora.ui.components.StatusPill
import com.bykyo.lumora.ui.i18n.LumoraStrings
import com.bykyo.lumora.ui.theme.BykyoColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppsAndColorsScreen(
    settings: LumoraSettings,
    strings: LumoraStrings,
    onUpdateSettings: ((LumoraSettings) -> LumoraSettings) -> Unit,
) {
    val context = LocalContext.current
    var installedApps by remember { mutableStateOf<List<InstalledAppInfo>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var showOnlyConfigured by remember { mutableStateOf(false) }
    var expandedPackage by remember { mutableStateOf<String?>(null) }
    var rgbOpenPackage by remember { mutableStateOf<String?>(null) }

    var newContactName by remember { mutableStateOf("") }
    var newContactColor by remember { mutableLongStateOf(0xFF38BDF8L) }
    var newContactStyle by remember { mutableStateOf<LightStyle?>(null) }

    LaunchedEffect(Unit) {
        installedApps = withContext(Dispatchers.IO) {
            PermissionHelper.loadInstalledApps(context)
        }
    }

    val filteredApps = remember(installedApps, searchQuery, showOnlyConfigured, settings.appRules) {
        val q = searchQuery.trim()
        installedApps.filter { app ->
            val matchesQuery = q.isEmpty() ||
                app.label.contains(q, ignoreCase = true) ||
                app.packageName.contains(q, ignoreCase = true)
            val matchesConfigured = !showOnlyConfigured ||
                settings.appRules.any { it.packageName == app.packageName }
            matchesQuery && matchesConfigured
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BykyoColors.BgPrimary)
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Spacer(Modifier.height(14.dp))
            Text(
                text = strings.cardAppsTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = BykyoColors.TextPrimary,
            )
        }

        // Priority filter, ongoing toggle, and Only Selected Apps mode
        item {
            LumoraCard {
                Text(
                    text = strings.priorityFilterTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = BykyoColors.TextPrimary,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NotificationPriorityFilter.entries.forEach { filter ->
                        val selected = settings.priorityFilter == filter
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) BykyoColors.AccentPrimary else BykyoColors.BgElevated,
                            border = BorderStroke(
                                1.dp,
                                if (selected) BykyoColors.AccentPrimary else BykyoColors.BorderSubtle,
                            ),
                            modifier = Modifier.clickable {
                                onUpdateSettings { it.copy(priorityFilter = filter) }
                            },
                        ) {
                            Text(
                                text = strings.priorityName(filter),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) BykyoColors.AccentOn else BykyoColors.TextPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                LumoraToggleRow(
                    title = strings.ignoreOngoingTitle,
                    description = strings.ignoreOngoingDesc,
                    checked = settings.ignoreOngoingNotifications,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(ignoreOngoingNotifications = enabled) }
                    },
                )
                Spacer(Modifier.height(8.dp))
                LumoraToggleRow(
                    title = strings.onlySelectedAppsTitle,
                    description = strings.onlySelectedAppsDesc,
                    checked = settings.onlySelectedAppsMode,
                    onCheckedChange = { enabled ->
                        onUpdateSettings { it.copy(onlySelectedAppsMode = enabled) }
                    },
                )
            }
        }

        // Contact-Based Colors & Shapes
        item {
            LumoraSectionHeader(strings.contactRulesTitle)
            LumoraCard {
                OutlinedTextField(
                    value = newContactName,
                    onValueChange = { newContactName = it },
                    placeholder = { Text(strings.contactNameHint, color = BykyoColors.TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BykyoColors.AccentPrimary,
                        unfocusedBorderColor = BykyoColors.BorderSubtle,
                        focusedTextColor = BykyoColors.TextPrimary,
                        unfocusedTextColor = BykyoColors.TextPrimary,
                    ),
                )
                Spacer(Modifier.height(10.dp))
                ColorSwatchRow(
                    selectedColorArgb = newContactColor,
                    onColorSelected = { newContactColor = it },
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StyleOptionChip(
                        label = strings.useGlobalStyle,
                        selected = newContactStyle == null,
                        onClick = { newContactStyle = null },
                    )
                    LightStyle.entries.forEach { style ->
                        StyleOptionChip(
                            label = strings.lightStyleName(style),
                            selected = newContactStyle == style,
                            onClick = { newContactStyle = style },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        val trimmed = newContactName.trim()
                        if (trimmed.isNotEmpty()) {
                            val rule = ContactColorRule(
                                id = UUID.randomUUID().toString(),
                                contactQuery = trimmed,
                                colorArgb = newContactColor,
                                enabled = true,
                                lightStyleOverride = newContactStyle,
                            )
                            onUpdateSettings { it.copy(contactRules = it.contactRules + rule) }
                            newContactName = ""
                            newContactStyle = null
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BykyoColors.AccentPrimary,
                        contentColor = BykyoColors.AccentOn,
                    ),
                ) {
                    Text(strings.addContactRule, style = MaterialTheme.typography.labelLarge)
                }

                Spacer(Modifier.height(10.dp))
                if (settings.contactRules.isEmpty()) {
                    Text(
                        text = strings.noContactsYet,
                        style = MaterialTheme.typography.bodySmall,
                        color = BykyoColors.TextSecondary,
                    )
                } else {
                    settings.contactRules.forEach { rule ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(rule.colorArgb)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rule.contactQuery,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BykyoColors.TextPrimary,
                                )
                                if (rule.lightStyleOverride != null) {
                                    Text(
                                        text = strings.lightStyleName(rule.lightStyleOverride!!),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BykyoColors.AccentPrimary,
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    onUpdateSettings { s ->
                                        s.copy(contactRules = s.contactRules.filterNot { it.id == rule.id })
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = BykyoColors.TextSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Installed Apps Search & Filter Chips
        item {
            LumoraSectionHeader("${strings.installedAppsTitle} (${filteredApps.size})")
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp),
            ) {
                StyleOptionChip(
                    label = strings.filterAllApps,
                    selected = !showOnlyConfigured,
                    onClick = { showOnlyConfigured = false },
                )
                StyleOptionChip(
                    label = "${strings.filterConfiguredApps} (${settings.appRules.size})",
                    selected = showOnlyConfigured,
                    onClick = { showOnlyConfigured = true },
                )
            }
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchAppsHint, color = BykyoColors.TextSecondary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BykyoColors.AccentPrimary,
                    unfocusedBorderColor = BykyoColors.BorderSubtle,
                    focusedTextColor = BykyoColors.TextPrimary,
                    unfocusedTextColor = BykyoColors.TextPrimary,
                ),
            )
        }

        items(filteredApps, key = { it.packageName }) { app ->
            val existingRule = settings.appRules.firstOrNull { it.packageName == app.packageName }
            val enabled = if (settings.onlySelectedAppsMode) {
                existingRule?.enabled ?: false
            } else {
                existingRule?.enabled ?: true
            }
            val colorArgb = existingRule?.colorArgb ?: settings.defaultColorArgb
            val styleOverride = existingRule?.lightStyleOverride
            val isExpanded = expandedPackage == app.packageName

            LumoraCard(onClick = {
                expandedPackage = if (isExpanded) null else app.packageName
            }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(if (enabled) Color(colorArgb) else BykyoColors.BorderSubtle),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = BykyoColors.TextPrimary,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.bodySmall,
                                color = BykyoColors.TextSecondary,
                                maxLines = 1,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            if (styleOverride != null) {
                                StatusPill(
                                    text = strings.lightStyleName(styleOverride),
                                    dotColor = Color(colorArgb),
                                )
                            }
                        }
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { nextEnabled ->
                            onUpdateSettings { s ->
                                val others = s.appRules.filterNot { it.packageName == app.packageName }
                                s.copy(
                                    appRules = others + AppColorRule(
                                        packageName = app.packageName,
                                        appLabel = app.label,
                                        colorArgb = colorArgb,
                                        enabled = nextEnabled,
                                        lightStyleOverride = styleOverride,
                                    ),
                                )
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = BykyoColors.AccentOn,
                            checkedTrackColor = BykyoColors.AccentPrimary,
                            uncheckedThumbColor = BykyoColors.TextSecondary,
                            uncheckedTrackColor = BykyoColors.BgElevated,
                        ),
                    )
                }

                if (isExpanded) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = strings.appCustomColorLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = BykyoColors.TextSecondary,
                    )
                    Spacer(Modifier.height(6.dp))
                    ColorSwatchRow(
                        selectedColorArgb = colorArgb,
                        onColorSelected = { nextColor ->
                            onUpdateSettings { s ->
                                val others = s.appRules.filterNot { it.packageName == app.packageName }
                                s.copy(
                                    appRules = others + AppColorRule(
                                        packageName = app.packageName,
                                        appLabel = app.label,
                                        colorArgb = nextColor,
                                        enabled = true,
                                        lightStyleOverride = styleOverride,
                                    ),
                                )
                            }
                        },
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            rgbOpenPackage = if (rgbOpenPackage == app.packageName) null else app.packageName
                        },
                        border = BorderStroke(1.dp, BykyoColors.BorderSubtle),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Text(strings.customRgbToggle, color = BykyoColors.AccentPrimary, style = MaterialTheme.typography.labelMedium)
                    }
                    if (rgbOpenPackage == app.packageName) {
                        Spacer(Modifier.height(8.dp))
                        RgbColorPickerPanel(
                            colorArgb = colorArgb,
                            onColorChanged = { nextColor ->
                                onUpdateSettings { s ->
                                    val others = s.appRules.filterNot { it.packageName == app.packageName }
                                    s.copy(
                                        appRules = others + AppColorRule(
                                            packageName = app.packageName,
                                            appLabel = app.label,
                                            colorArgb = nextColor,
                                            enabled = true,
                                            lightStyleOverride = styleOverride,
                                        ),
                                    )
                                }
                            },
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = strings.appCustomStyleLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = BykyoColors.TextSecondary,
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StyleOptionChip(
                            label = strings.useGlobalStyle,
                            selected = styleOverride == null,
                            onClick = {
                                onUpdateSettings { s ->
                                    val others = s.appRules.filterNot { it.packageName == app.packageName }
                                    s.copy(
                                        appRules = others + AppColorRule(
                                            packageName = app.packageName,
                                            appLabel = app.label,
                                            colorArgb = colorArgb,
                                            enabled = true,
                                            lightStyleOverride = null,
                                        ),
                                    )
                                }
                            },
                        )
                        LightStyle.entries.forEach { style ->
                            StyleOptionChip(
                                label = strings.lightStyleName(style),
                                selected = styleOverride == style,
                                onClick = {
                                    onUpdateSettings { s ->
                                        val others = s.appRules.filterNot { it.packageName == app.packageName }
                                        s.copy(
                                            appRules = others + AppColorRule(
                                                packageName = app.packageName,
                                                appLabel = app.label,
                                                colorArgb = colorArgb,
                                                enabled = true,
                                                lightStyleOverride = style,
                                            ),
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun StyleOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) BykyoColors.AccentPrimary else BykyoColors.BgElevated,
        border = BorderStroke(
            1.dp,
            if (selected) BykyoColors.AccentPrimary else BykyoColors.BorderSubtle,
        ),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) BykyoColors.AccentOn else BykyoColors.TextPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}
