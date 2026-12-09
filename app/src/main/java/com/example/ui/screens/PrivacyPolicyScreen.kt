package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.KeyoraCyanGlow
import com.example.ui.theme.KeyoraIndigo
import com.example.ui.theme.KeyoraMidnight
import com.example.ui.theme.KeyoraRoyalBlue

object PrivacyPolicyConstants {
    const val APP_TITLE = "Typely Keyboard"
    const val LAST_UPDATED = "Effective Date: December 9, 2026"
    const val DEVELOPER_NAME = "H M Eyasin Howlader"
    const val DEVELOPER_EMAIL = "mdeyasinhowlader2255@gmail.com"
    const val PRIVACY_POLICY_URL =
        "https://lipikeyboard.blogspot.com/p/privacy-policy_01120894817.html"
    const val UNITY_PRIVACY_POLICY_URL = "https://unity.com/legal/privacy-policy"
    const val COPYRIGHT_NOTICE = "Thank you for using Typely Keyboard."
    const val TAGLINE = "Your Language. Your Keyboard. Your Privacy."

    data class SubSection(
        val heading: String,
        val bullets: List<String>,
    )

    data class Section(
        val title: String,
        val paragraphs: List<String>,
        val bullets: List<String> = emptyList(),
        val subSections: List<SubSection> = emptyList(),
        val footerNote: String? = null,
    )

    val sections: List<Section> = listOf(
        Section(
            title = "1. Introduction",
            paragraphs = listOf(
                "Welcome to Typely Keyboard. Your privacy is important to us. This Privacy Policy explains how Typely Keyboard handles information when you use our keyboard application.",
                "Developer: $DEVELOPER_NAME",
                "Contact Email: $DEVELOPER_EMAIL",
            ),
        ),
        Section(
            title = "2. Information We Collect",
            paragraphs = listOf(
                "Typely Keyboard does not intentionally collect, store, or transmit the text you type through our keyboard to our own servers.",
                "However, certain features may process information locally on your device.",
            ),
            subSections = listOf(
                SubSection(
                    heading = "Clipboard History",
                    bullets = listOf(
                        "Clipboard history is stored locally on your device.",
                        "Recent clipboard entries are automatically removed after 30 minutes.",
                        "Pinned clipboard entries remain until you delete them.",
                    ),
                ),
                SubSection(
                    heading = "Voice Typing",
                    bullets = listOf(
                        "Voice typing requires microphone permission.",
                        "Speech recognition is handled through Android speech recognition services.",
                    ),
                ),
            ),
        ),
        Section(
            title = "3. Permissions We Use",
            paragraphs = listOf(
                "Typely Keyboard may request the following permissions:",
            ),
            bullets = listOf(
                "Internet: To load advertisements and related services.",
                "Microphone: To support voice typing when you use this feature.",
            ),
        ),
        Section(
            title = "4. Advertising",
            paragraphs = listOf(
                "Typely Keyboard uses Unity Ads to display advertisements.",
                "Unity Ads may collect certain information, including:",
            ),
            bullets = listOf(
                "Device identifiers.",
                "Approximate location.",
                "Advertising interactions.",
                "Ad views and clicks.",
                "App usage information.",
                "Diagnostic information.",
            ),
            footerNote = "Unity Ads processes information according to its own privacy policy.\nUnity Privacy Policy: $UNITY_PRIVACY_POLICY_URL",
        ),
        Section(
            title = "5. Third-Party Services",
            paragraphs = listOf(
                "Our application uses third-party services, including Unity Ads and Android speech recognition services.",
                "These services may process information according to their respective privacy policies.",
            ),
        ),
        Section(
            title = "6. Data Security",
            paragraphs = listOf(
                "We take reasonable steps to protect your information. Clipboard history is stored locally on your device.",
                "We do not intentionally send your typed keyboard content to our own servers.",
            ),
        ),
        Section(
            title = "7. Children's Privacy",
            paragraphs = listOf(
                "Typely Keyboard is not specifically designed for children under the age of 13. We do not knowingly collect personal information from children.",
            ),
        ),
        Section(
            title = "8. Changes to This Privacy Policy",
            paragraphs = listOf(
                "We may update this Privacy Policy from time to time. Any changes will be published on this page with an updated effective date.",
            ),
        ),
        Section(
            title = "9. Contact Us",
            paragraphs = listOf(
                "If you have any questions or concerns about this Privacy Policy, please contact us:",
                "Developer: $DEVELOPER_NAME",
                "Email: $DEVELOPER_EMAIL",
                "App Name: $APP_TITLE",
                "Privacy Policy Website: $PRIVACY_POLICY_URL",
            ),
        ),
    )

    fun openUrl(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Safe fallback if no browser is installed
        }
    }

    fun sendContactEmail(context: Context) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$DEVELOPER_EMAIL")
                putExtra(Intent.EXTRA_SUBJECT, "Typely Keyboard Privacy Inquiry")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Safe fallback if no email client is configured
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    BackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("privacy_policy_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                title = {
                    Text(
                        text = "Privacy Policy",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("privacy_policy_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            PrivacyPolicyConstants.openUrl(
                                context,
                                PrivacyPolicyConstants.PRIVACY_POLICY_URL,
                            )
                        },
                        modifier = Modifier.testTag("privacy_policy_open_web_top"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open Privacy Policy website",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(KeyoraMidnight, KeyoraIndigo, KeyoraRoyalBlue)
                            )
                        )
                        .padding(20.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = KeyoraCyanGlow,
                                modifier = Modifier.size(26.dp),
                            )
                            Text(
                                text = "Privacy Policy – Typely Keyboard",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                        }
                        Text(
                            text = PrivacyPolicyConstants.LAST_UPDATED,
                            style = MaterialTheme.typography.labelLarge,
                            color = KeyoraCyanGlow.copy(alpha = 0.9f),
                        )
                        Text(
                            text = PrivacyPolicyConstants.TAGLINE,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFE2E8F0),
                        )
                    }
                }
            }

            items(PrivacyPolicyConstants.sections) { section ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )

                        section.paragraphs.forEach { paragraph ->
                            Text(
                                text = paragraph,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        if (section.bullets.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                section.bullets.forEach { bullet ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Text(
                                            text = "•",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary,
                                        )
                                        Text(
                                            text = bullet,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        section.subSections.forEach { sub ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = sub.heading,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    sub.bullets.forEach { bullet ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top,
                                        ) {
                                            Text(
                                                text = "•",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary,
                                            )
                                            Text(
                                                text = bullet,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (!section.footerNote.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = section.footerNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        if (section.title.startsWith("4.")) {
                            OutlinedButton(
                                onClick = {
                                    PrivacyPolicyConstants.openUrl(
                                        context,
                                        PrivacyPolicyConstants.UNITY_PRIVACY_POLICY_URL,
                                    )
                                },
                                modifier = Modifier.testTag("unity_privacy_link_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PrivacyTip,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Read Unity Privacy Policy")
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = {
                                PrivacyPolicyConstants.openUrl(
                                    context,
                                    PrivacyPolicyConstants.PRIVACY_POLICY_URL,
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("privacy_website_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Open Privacy Policy Website")
                        }

                        FilledTonalButton(
                            onClick = { PrivacyPolicyConstants.sendContactEmail(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("privacy_contact_email_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Email Developer (${PrivacyPolicyConstants.DEVELOPER_NAME})")
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${PrivacyPolicyConstants.COPYRIGHT_NOTICE}\n${PrivacyPolicyConstants.TAGLINE}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
