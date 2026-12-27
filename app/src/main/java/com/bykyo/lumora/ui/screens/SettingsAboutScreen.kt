package com.bykyo.lumora.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bykyo.lumora.BuildConfig
import com.bykyo.lumora.core.model.AppLanguage
import com.bykyo.lumora.core.model.LumoraSettings
import com.bykyo.lumora.ui.components.BrandLogoHeader
import com.bykyo.lumora.ui.components.LumoraCard
import com.bykyo.lumora.ui.components.LumoraSectionHeader
import com.bykyo.lumora.ui.i18n.LumoraStrings
import com.bykyo.lumora.ui.theme.BykyoColors

private const val BUY_ME_A_COFFEE_URL = "https://buymeacoffee.com/bykyo"
private const val GITHUB_ISSUES_URL = "https://github.com/conquERROR76/Lumora/issues"

@Composable
fun SettingsAboutScreen(
    settings: LumoraSettings,
    strings: LumoraStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onReopenSetupWizard: () -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BykyoColors.BgPrimary)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        BrandLogoHeader(subtitle = "${strings.versionLabel} v${BuildConfig.VERSION_NAME} · bykyo")

        // Instant TR | EN Language Switcher
        LumoraCard {
            Text(
                text = strings.languageTitle,
                style = MaterialTheme.typography.titleMedium,
                color = BykyoColors.TextPrimary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = strings.languageSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = BykyoColors.TextSecondary,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LanguageChip(
                    label = "Türkçe (TR)",
                    selected = settings.language == AppLanguage.TR,
                    onClick = { onSelectLanguage(AppLanguage.TR) },
                    modifier = Modifier.weight(1f),
                )
                LanguageChip(
                    label = "English (EN)",
                    selected = settings.language == AppLanguage.EN,
                    onClick = { onSelectLanguage(AppLanguage.EN) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Reopen Setup Wizard
        LumoraCard(onClick = onReopenSetupWizard) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Default.Tune, contentDescription = null, tint = BykyoColors.AccentPrimary)
                Text(
                    text = strings.reopenSetupWizard,
                    style = MaterialTheme.typography.titleMedium,
                    color = BykyoColors.TextPrimary,
                )
            }
        }

        // Mandatory bykyo Standard Buttons: Buy Me a Coffee & GitHub Issues
        LumoraSectionHeader(strings.supportSection)
        LumoraCard {
            Button(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BUY_ME_A_COFFEE_URL)))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BykyoColors.AccentPrimary,
                    contentColor = BykyoColors.AccentOn,
                ),
            ) {
                Icon(Icons.Default.LocalCafe, contentDescription = null)
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text(strings.buyMeACoffee, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.buyMeACoffeeDesc,
                style = MaterialTheme.typography.bodySmall,
                color = BykyoColors.TextSecondary,
            )

            Spacer(Modifier.height(14.dp))

            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_ISSUES_URL)))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BykyoColors.BorderSubtle),
            ) {
                Icon(Icons.Default.BugReport, contentDescription = null, tint = BykyoColors.AccentPrimary)
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text(strings.githubIssues, style = MaterialTheme.typography.labelLarge, color = BykyoColors.TextPrimary)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.githubIssuesDesc,
                style = MaterialTheme.typography.bodySmall,
                color = BykyoColors.TextSecondary,
            )
        }

        // Privacy Statement
        LumoraCard {
            Text(
                text = strings.privacyTitle,
                style = MaterialTheme.typography.titleMedium,
                color = BykyoColors.TextPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.privacyBody,
                style = MaterialTheme.typography.bodySmall,
                color = BykyoColors.TextSecondary,
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun LanguageChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) BykyoColors.AccentPrimary else BykyoColors.BgElevated,
        border = BorderStroke(
            1.dp,
            if (selected) BykyoColors.AccentPrimary else BykyoColors.BorderSubtle,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) BykyoColors.AccentOn else BykyoColors.TextPrimary,
            )
        }
    }
}
