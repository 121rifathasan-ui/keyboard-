package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
    const val APP_TITLE = "Keyora Keyboard"
    const val LAST_UPDATED = "Last Updated: December 4, 2026"
    const val DEVELOPER_NAME = "H M Eyasin Howlader"
    const val DEVELOPER_EMAIL = "mdeyasinhowlader2255@gmail.com"
    const val PRIVACY_POLICY_URL =
        "https://lipikeyboard.blogspot.com/p/privacy-policy_01730534744.html"
    const val UNITY_PRIVACY_POLICY_URL = "https://unity.com/legal/privacy-policy"
    const val COPYRIGHT_NOTICE = "© 2026 Keyora Keyboard. All Rights Reserved."
    const val TAGLINE = "Your Language. Your Keyboard. Your Privacy."

    data class Section(
        val title: String,
        val paragraphs: List<String>,
        val bullets: List<String> = emptyList(),
        val footerNote: String? = null,
    )

    val sections: List<Section> = listOf(
        Section(
            title = "1. Introduction",
            paragraphs = listOf(
                "Welcome to Keyora Keyboard. We respect your privacy and are committed to protecting your information. This Privacy Policy explains how our application handles information when you use our keyboard.",
                "Keyora Keyboard provides multilingual typing, emoji support, and customizable keyboard themes.",
            ),
        ),
        Section(
            title = "2. Keyboard Input and Typed Text",
            paragraphs = listOf(
                "Keyora Keyboard processes keystrokes to provide typing functionality in different languages.",
            ),
            bullets = listOf(
                "We do not intentionally collect, store, or transmit the text you type to our own servers.",
                "We do not intentionally store your passwords, private messages, or personal conversations on our servers.",
                "The text you type is delivered to the application in which you are typing.",
                "Other applications may independently collect information you enter into them.",
            ),
            footerNote = "Important: Android keyboards require access to the text input process to provide typing functionality. Please use caution when entering sensitive information.",
        ),
        Section(
            title = "3. Information We Collect",
            paragraphs = listOf(
                "Keyora Keyboard does not require users to create an account.",
                "Our application does not intentionally collect your name, email address, phone number, or typed messages.",
                "However, third-party advertising services may collect certain information through their SDKs, including:",
            ),
            bullets = listOf(
                "Approximate location information.",
                "Device identifiers and advertising identifiers.",
                "Advertising interactions and app activity.",
                "Certain purchase-related information.",
                "Advertising and app diagnostics information.",
            ),
            footerNote = "This information may be collected and shared by third-party service providers according to their privacy policies.",
        ),
        Section(
            title = "4. How We Use Your Information",
            paragraphs = listOf(
                "Information processed by third-party services may be used for:",
            ),
            bullets = listOf(
                "Displaying advertisements.",
                "Improving advertising relevance.",
                "Measuring advertisement performance.",
                "Understanding app usage and engagement.",
                "Preventing fraud and maintaining security.",
                "Improving advertising services.",
            ),
        ),
        Section(
            title = "5. Third-Party Services & SDKs",
            paragraphs = listOf(
                "Keyora Keyboard uses the following third-party service: Unity Ads",
                "Purpose:",
            ),
            bullets = listOf(
                "Advertising and monetization.",
                "Advertisement performance measurement.",
                "Fraud prevention and security.",
                "Advertising-related analytics.",
            ),
            footerNote = "Unity Ads may collect and share certain device, advertising, and app activity information. Unity Ads SDK data practices may vary depending on the SDK version and configuration.",
        ),
        Section(
            title = "6. Internet Access",
            paragraphs = listOf(
                "Keyora Keyboard uses an internet connection to support advertising and other application-related services.",
                "The application does not use internet access to intentionally upload your typed text to our own servers.",
            ),
        ),
        Section(
            title = "7. Data Security",
            paragraphs = listOf(
                "We take reasonable measures to protect information handled by our application.",
                "However, no electronic transmission or storage system can be guaranteed to be completely secure.",
                "Third-party services maintain their own security practices and privacy policies.",
            ),
        ),
        Section(
            title = "8. Children's Privacy",
            paragraphs = listOf(
                "Keyora Keyboard is not specifically designed to collect personal information from children under the age of 13.",
                "We do not intentionally collect children's personal information through our own servers.",
            ),
        ),
        Section(
            title = "9. Your Privacy Choices",
            paragraphs = listOf(
                "You can manage certain advertising and privacy preferences through your Android device settings and available advertising privacy controls.",
                "You can also stop using Keyora Keyboard or uninstall the application at any time.",
                "For information about data collected by Unity Ads, please refer to Unity's privacy policy.",
            ),
        ),
        Section(
            title = "10. Changes to This Privacy Policy",
            paragraphs = listOf(
                "We may update this Privacy Policy from time to time.",
                "Any changes will be published on this page with an updated revision date.",
                "We encourage users to review this page periodically.",
            ),
        ),
        Section(
            title = "11. Contact Us",
            paragraphs = listOf(
                "If you have any questions, concerns, or requests regarding this Privacy Policy, please contact us:",
                "Developer: $DEVELOPER_NAME",
                "App Name: $APP_TITLE",
                "Email: $DEVELOPER_EMAIL",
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
                putExtra(Intent.EXTRA_SUBJECT, "Keyora Keyboard Privacy Inquiry")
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
                                text = "Keyora Keyboard – Privacy Policy",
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
                    border = CardDefaults.outlinedCardBorder(),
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

                        if (section.title.startsWith("5.")) {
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
