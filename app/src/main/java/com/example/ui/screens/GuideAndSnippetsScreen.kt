package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.KeyboardPreferences
import com.example.ime.engine.SuggestionEngine
import com.example.ui.theme.KeyoraCyanGlow
import com.example.ui.theme.KeyoraIndigo
import com.example.ui.theme.KeyoraMidnight

private val sampleWords = listOf(
    "ami",
    "bangladesh",
    "dhonnobad",
    "kemon achen",
    "prothom",
    "sundor",
)

private val phoneticCheatSheet = listOf(
    "a → আ / া" to "i → ই / ি",
    "I / ee → ঈ / ী" to "u → উ / ু",
    "e → এ / ে" to "O → ও / ো",
    "k, kh → ক, খ" to "g, gh → গ, ঘ",
    "c, chh → চ, ছ" to "j, jh → জ, ঝ",
    "t, th → ত, থ" to "T, Th → ট, ঠ",
    "d, dh → দ, ধ" to "D, Dh → ড, ঢ",
    "p, ph/f → প, ফ" to "b, bh/v → ব, ভ",
    "sh, Sh, s → শ, ষ, স" to "ng, x → ং, ক্ষ",
    "rri → ঋ / ৃ" to "` → যুক্তবর্ণ ভাঙুন",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuideAndSnippetsScreen(
    preferences: KeyboardPreferences,
    sandboxInput: String,
    newSnippetInput: String,
    onSandboxInputChange: (String) -> Unit,
    onNewSnippetInputChange: (String) -> Unit,
    onAddSnippet: () -> Unit,
    onRemoveSnippet: (String) -> Unit,
    onOpenPrivacyPolicy: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val convertedSandbox = remember(sandboxInput) {
        sandboxInput.split(" ").joinToString(" ") { token ->
            if (token.isEmpty()) "" else SuggestionEngine.getPhoneticPrimaryAndSuggestions(token).first
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Live Phonetic Sandbox
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Bangla Phonetic Live Converter",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "ইংরেজি অক্ষরে লিখুন বা নিচের উদাহরণে ট্যাপ করে দেখুন:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    OutlinedTextField(
                        value = sandboxInput,
                        onValueChange = onSandboxInputChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phonetic_sandbox_input"),
                        singleLine = true,
                        label = { Text("Romanized Input (e.g., ami bangla)") },
                        shape = RoundedCornerShape(16.dp),
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(KeyoraMidnight, KeyoraIndigo)
                                )
                            )
                            .padding(14.dp),
                    ) {
                        Column {
                            Text(
                                text = "LIVE BANGLA OUTPUT • বাংলা আউটপুট",
                                style = MaterialTheme.typography.labelSmall,
                                color = KeyoraCyanGlow,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = convertedSandbox.ifBlank { "…" },
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        sampleWords.forEach { sample ->
                            AssistChip(
                                onClick = { onSandboxInputChange(sample) },
                                label = { Text(sample) },
                            )
                        }
                    }
                }
            }
        }

        // Quick Phonetic Mapping Reference
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Phonetic Cheat Sheet",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    phoneticCheatSheet.forEach { (left, right) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = left,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = right,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Clipboard Snippets Manager
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Quick Keyboard Snippets",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Add phrases here to paste them in one tap from the keyboard's Clipboard panel.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = newSnippetInput,
                            onValueChange = onNewSnippetInputChange,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("new_snippet_input"),
                            singleLine = true,
                            placeholder = { Text("Add quick phrase…") },
                            shape = RoundedCornerShape(16.dp),
                        )
                        Button(
                            onClick = onAddSnippet,
                            enabled = newSnippetInput.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                            modifier = Modifier.testTag("add_snippet_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Add snippet",
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save")
                        }
                    }

                    if (preferences.pinnedSnippets.isEmpty()) {
                        Text(
                            text = "No saved phrases yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            preferences.pinnedSnippets.forEach { snippet ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = snippet,
                                            style = MaterialTheme.typography.bodyLarge,
                                            modifier = Modifier.weight(1f),
                                        )
                                        IconButton(onClick = { onRemoveSnippet(snippet) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Remove phrase",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Developer & Privacy Policy Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Developer & Privacy Policy",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "${PrivacyPolicyConstants.APP_TITLE} • ${PrivacyPolicyConstants.LAST_UPDATED}\nDeveloper: ${PrivacyPolicyConstants.DEVELOPER_NAME}\nEmail: ${PrivacyPolicyConstants.DEVELOPER_EMAIL}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilledTonalButton(
                            onClick = onOpenPrivacyPolicy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("guide_privacy_policy_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PrivacyTip,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Privacy Policy")
                        }
                        OutlinedButton(
                            onClick = {
                                PrivacyPolicyConstants.openUrl(
                                    context,
                                    PrivacyPolicyConstants.PRIVACY_POLICY_URL,
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("guide_privacy_web_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open Privacy Policy website",
                                modifier = Modifier.size(16.dp),
                            )
                        }
                        OutlinedButton(
                            onClick = { PrivacyPolicyConstants.sendContactEmail(context) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("guide_privacy_email_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = "Email Developer",
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
