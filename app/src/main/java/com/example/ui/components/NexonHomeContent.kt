package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.EducationalCurator
import com.example.data.model.StarterPrompt
import com.example.data.model.StudentProfile
import com.example.data.model.StudyLanguage
import com.example.ui.theme.NexonBlackBg
import com.example.ui.theme.NexonBlackSurface
import com.example.ui.theme.NexonBlackSurfaceVariant
import com.example.ui.theme.NexonBlueContainer
import com.example.ui.theme.NexonCyanBlue
import com.example.ui.theme.NexonDeepBlue
import com.example.ui.theme.NexonElectricBlue
import com.example.ui.theme.NexonOnlineGreen
import com.example.ui.theme.NexonOutlineBlue
import com.example.ui.viewmodel.StreamingUiState

private data class QuickCapability(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val prompt: String
)

@Composable
fun NexonWelcomeHome(
    studentProfile: StudentProfile,
    hasCustomApiKey: Boolean,
    errorState: StreamingUiState.Error?,
    onSelectLanguage: (StudyLanguage) -> Unit,
    onOpenProfileSheet: () -> Unit,
    onOpenApiKeyDialog: () -> Unit,
    onQuickPromptClick: (String) -> Unit,
    onDismissError: () -> Unit
) {
    val starters = remember(studentProfile) {
        EducationalCurator.getStarterPrompts(studentProfile)
    }

    val quickCapabilities = remember(studentProfile.language) {
        val isHindi = studentProfile.language == StudyLanguage.HINDI
        listOf(
            QuickCapability(
                id = "write",
                title = if (isHindi) "लेखन सहायता" else "Write Anything",
                icon = Icons.Rounded.EditNote,
                prompt = if (isHindi) {
                    "मुझे एक प्रभावी निबंध / एप्लिकेशन लिखने में मदद करें। विषय पूछें।"
                } else {
                    "Help me write an impressive essay, email, or application. Ask me for my topic!"
                }
            ),
            QuickCapability(
                id = "info",
                title = if (isHindi) "जानकारी पाएं" else "Get Information",
                icon = Icons.Rounded.Public,
                prompt = if (isHindi) {
                    "विज्ञान और सामान्य ज्ञान के 5 रोचक तथ्य सरल हिन्दी में बताएं।"
                } else {
                    "Share 5 fascinating facts in science and world knowledge in simple clear language."
                }
            ),
            QuickCapability(
                id = "solve",
                title = if (isHindi) "सवाल हल करें" else "Solve Problems",
                icon = Icons.Rounded.Lightbulb,
                prompt = if (isHindi) {
                    "कक्षा ${studentProfile.classLevel} के गणित या विज्ञान का एक महत्वपूर्ण प्रश्न हल सहित समझाएं।"
                } else {
                    "Show me how to solve a key Class ${studentProfile.classLevel} Maths or Science problem step by step."
                }
            ),
            QuickCapability(
                id = "ideas",
                title = if (isHindi) "नए आइडिया" else "Generate Ideas",
                icon = Icons.Rounded.Psychology,
                prompt = if (isHindi) {
                    "विज्ञान प्रदर्शनी (Science Exhibition) के लिए 5 शानदार प्रोजेक्ट आइडिया बताएं।"
                } else {
                    "Give me 5 creative, practical project ideas for a school science or tech exhibition."
                }
            ),
            QuickCapability(
                id = "summarize",
                title = if (isHindi) "सारांश बनाएं" else "Summarize Text",
                icon = Icons.Rounded.Description,
                prompt = if (isHindi) {
                    "मैं आपको एक लंबा अनुच्छेद दूंगा, उसका मुख्य सारांश बिंदुवार (bullet points) बनाकर दें।"
                } else {
                    "I want to summarize a long chapter or paragraph into crisp bullet points. Ask me to paste it!"
                }
            ),
            QuickCapability(
                id = "translate",
                title = if (isHindi) "अनुवाद करें" else "Translate Language",
                icon = Icons.Rounded.Translate,
                prompt = if (isHindi) {
                    "हिन्दी से English और English से हिन्दी में सही व्याकरण के साथ अनुवाद करने में मेरी मदद करें।"
                } else {
                    "Help me translate sentences accurately between Hindi and English with grammar tips."
                }
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NexonBlackBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (errorState != null) {
                ErrorBannerCard(
                    message = errorState.message,
                    onRetry = null,
                    onDismiss = onDismissError
                )
            }

            // Hero Robot Card in Deep Black & Electric Blue
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF01040D),
                border = BorderStroke(
                    1.4.dp,
                    Brush.linearGradient(
                        colors = listOf(
                            NexonElectricBlue,
                            NexonCyanBlue,
                            NexonDeepBlue
                        )
                    )
                ),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 8.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_nexon_robot),
                            contentDescription = stringResource(R.string.cd_welcome_banner),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(width = 122.dp, height = 142.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Hello! \uD83D\uDC4B",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White
                            )
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                        append("I'm ")
                                    }
                                    withStyle(SpanStyle(color = NexonElectricBlue, fontWeight = FontWeight.ExtraBold)) {
                                        append("Nexon ")
                                    }
                                    withStyle(SpanStyle(color = NexonCyanBlue, fontWeight = FontWeight.ExtraBold)) {
                                        append("Ai")
                                    }
                                },
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Created by Shivanshu • Nexon Technologies",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = NexonCyanBlue
                            )
                            Text(
                                text = if (studentProfile.language == StudyLanguage.HINDI) {
                                    "आपका स्मार्ट AI सहायक। बताइए आज मैं आपकी क्या मदद कर सकता हूँ?"
                                } else {
                                    "Your Intelligent AI Assistant.\nHow can I help you today?"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(2.dp))

                            Surface(
                                onClick = onOpenProfileSheet,
                                shape = RoundedCornerShape(12.dp),
                                color = NexonBlueContainer,
                                border = BorderStroke(1.dp, NexonElectricBlue.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .height(38.dp)
                                    .testTag("welcome_class_board_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = NexonCyanBlue,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = studentProfile.shortLabel(),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    TricolourAccentStrip(height = 2.5.dp)
                }
            }

            // Quick Black & Blue Language Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudyLanguage.entries.forEach { lang ->
                    val selected = studentProfile.language == lang
                    Surface(
                        onClick = { onSelectLanguage(lang) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) NexonBlueContainer else NexonBlackSurface,
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) NexonElectricBlue else NexonOutlineBlue.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("welcome_lang_${lang.code}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = lang.shortBadge,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) NexonCyanBlue else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Gemini API Key Option Pill (Black & Electric Blue)
            Surface(
                onClick = onOpenApiKeyDialog,
                shape = RoundedCornerShape(14.dp),
                color = NexonBlackSurface,
                border = BorderStroke(
                    1.2.dp,
                    if (hasCustomApiKey) NexonElectricBlue else NexonOutlineBlue
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("welcome_api_key_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = NexonElectricBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (studentProfile.language == StudyLanguage.HINDI) {
                            "Gemini API Key जोड़ें / बदलें"
                        } else {
                            "Gemini API Key"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NexonBlueContainer
                    ) {
                        Text(
                            text = if (hasCustomApiKey) "Custom Key Active" else "Optional • AI Ready",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (hasCustomApiKey) NexonCyanBlue else NexonOnlineGreen,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 2-Column Glowing Blue Quick Action Cards (matching screenshot layout)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                quickCapabilities.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            Surface(
                                onClick = { onQuickPromptClick(item.prompt) },
                                shape = RoundedCornerShape(16.dp),
                                color = NexonBlackSurface,
                                border = BorderStroke(1.2.dp, NexonElectricBlue.copy(alpha = 0.72f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(84.dp)
                                    .testTag("quick_card_${item.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = NexonElectricBlue,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = Color.White,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Curated Class 1-12 / UP Board Study Starters
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = NexonCyanBlue,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (studentProfile.language == StudyLanguage.HINDI) {
                        "कक्षा ${studentProfile.classLevel} (${studentProfile.board.displayName}) के लिए प्रश्न:"
                    } else {
                        "Study Prompts • Class ${studentProfile.classLevel} (${studentProfile.board.displayName}):"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                starters.forEachIndexed { idx, starter ->
                    val accentColor = if (idx % 2 == 0) NexonElectricBlue else NexonCyanBlue
                    NexonStarterPromptCard(
                        starter = starter,
                        accentColor = accentColor,
                        onClick = { onQuickPromptClick(starter.prompt) }
                    )
                }
            }

            Text(
                text = "Smarter  •  Faster  •  Better\nPowered by Nexon Technologies • CEO: Shivanshu",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = NexonCyanBlue.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun NexonStarterPromptCard(
    starter: StarterPrompt,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = NexonBlackSurfaceVariant
        ),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("starter_card_${starter.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(4.5.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = starter.subjectTag,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )
                Text(
                    text = starter.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
            }
        }
    }
}
