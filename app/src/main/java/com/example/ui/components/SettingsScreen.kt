package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.model.AppIdentity
import com.example.data.model.EducationBoard
import com.example.data.model.EducationalCurator
import com.example.data.model.StudentProfile
import com.example.data.model.StudyLanguage
import com.example.ui.theme.NexonBlackBg
import com.example.ui.theme.NexonBlackSurface
import com.example.ui.theme.NexonBlackSurfaceVariant
import com.example.ui.theme.NexonBlueContainer
import com.example.ui.theme.NexonCyanBlue
import com.example.ui.theme.NexonElectricBlue
import com.example.ui.theme.NexonInkWhite
import com.example.ui.theme.NexonOnlineGreen
import com.example.ui.theme.NexonOutlineBlue
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    studentProfile: StudentProfile,
    currentApiKey: String,
    onUpdateProfile: (StudentProfile) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClearApiKey: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var apiKeyInput by remember(currentApiKey) { mutableStateOf(currentApiKey) }
    var showKey by remember { mutableStateOf(false) }
    val hasCustomKey = currentApiKey.isNotBlank()

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = NexonBlackBg,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
        ) {
            // Top Settings Header
            Surface(
                color = NexonBlackBg,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(tirangaHeaderBrush(true))
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(62.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                keyboardController?.hide()
                                onBack()
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("settings_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Nexon Ai",
                                tint = Color.White
                            )
                        }

                        IaioChakraAvatar(size = 32.dp)

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = Color.White
                            )
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = NexonCyanBlue, fontWeight = FontWeight.SemiBold)) {
                                        append("Nexon Ai")
                                    }
                                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) {
                                        append(" • App & API Settings")
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    TricolourAccentStrip(height = 2.5.dp)
                }
            }

            // Scrollable Settings Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(NexonBlackBg),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 1. Single Gemini API Key Section inside Settings
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = NexonBlackSurface,
                        border = BorderStroke(
                            1.3.dp,
                            if (hasCustomKey) NexonElectricBlue else NexonOutlineBlue
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = NexonBlueContainer,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Key,
                                            contentDescription = null,
                                            tint = NexonElectricBlue,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Gemini API Key",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "वैकल्पिक (Optional)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NexonCyanBlue
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = NexonBlueContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = if (hasCustomKey) NexonCyanBlue else NexonOnlineGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (hasCustomKey) "Custom Key" else "Built-in AI",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (hasCustomKey) NexonCyanBlue else NexonOnlineGreen
                                        )
                                    }
                                }
                            }

                            Text(
                                text = if (hasCustomKey) {
                                    "Your personal Gemini API key is active. You can update it below or remove it anytime to use built-in Nexon Ai."
                                } else {
                                    "Built-in Nexon Ai is already working automatically. If you want to use your own Gemini API Key, paste it below and tap Save. / बिना Key के भी AI काम करता है, चाहें तो नीचे अपनी Gemini API Key जोड़ें।"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = apiKeyInput,
                                onValueChange = { apiKeyInput = it },
                                label = { Text("Enter Gemini API Key (AIza...)") },
                                placeholder = { Text("Paste your API key here") },
                                singleLine = true,
                                visualTransformation = if (showKey) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                                trailingIcon = {
                                    IconButton(
                                        onClick = { showKey = !showKey },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (showKey) {
                                                Icons.Outlined.VisibilityOff
                                            } else {
                                                Icons.Outlined.Visibility
                                            },
                                            contentDescription = if (showKey) "Hide API key" else "Show API key",
                                            tint = NexonCyanBlue
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = NexonElectricBlue,
                                    unfocusedBorderColor = NexonOutlineBlue,
                                    focusedContainerColor = NexonBlackSurfaceVariant,
                                    unfocusedContainerColor = NexonBlackSurfaceVariant,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedLabelColor = NexonCyanBlue
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_api_key_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        keyboardController?.hide()
                                        val trimmed = apiKeyInput.trim()
                                        if (trimmed.isEmpty()) {
                                            onClearApiKey()
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Using built-in Nexon Ai")
                                            }
                                        } else {
                                            onSaveApiKey(trimmed)
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Gemini API Key saved!")
                                            }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NexonElectricBlue,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("settings_save_api_key_button")
                                ) {
                                    Text(
                                        text = "Save API Key",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }

                                if (hasCustomKey) {
                                    OutlinedButton(
                                        onClick = {
                                            keyboardController?.hide()
                                            apiKeyInput = ""
                                            onClearApiKey()
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Key removed • Built-in AI active")
                                            }
                                        },
                                        border = BorderStroke(1.dp, NexonCyanBlue.copy(alpha = 0.7f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("settings_clear_api_key_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove API Key",
                                            tint = NexonCyanBlue,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Remove",
                                            color = NexonCyanBlue,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Study & Language Settings Section
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = NexonBlackSurface,
                        border = BorderStroke(1.dp, NexonOutlineBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.School,
                                    contentDescription = null,
                                    tint = NexonCyanBlue
                                )
                                Text(
                                    text = "Class & Board (${EducationalCurator.classStageLabel(studentProfile.classLevel, studentProfile.language)})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                (1..12).chunked(4).forEach { rowClasses ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowClasses.forEach { cls ->
                                            val isSelected = studentProfile.classLevel == cls
                                            Surface(
                                                onClick = {
                                                    onUpdateProfile(studentProfile.copy(classLevel = cls))
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) NexonElectricBlue else NexonBlackSurfaceVariant,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (isSelected) NexonCyanBlue else NexonOutlineBlue.copy(alpha = 0.6f)
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("settings_class_chip_$cls")
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "Class $cls",
                                                        style = MaterialTheme.typography.labelLarge.copy(
                                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                        ),
                                                        color = if (isSelected) Color.White else NexonInkWhite
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Text(
                                text = "Education Board (बोर्ड चुनें)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                EducationBoard.entries.forEach { board ->
                                    val selected = studentProfile.board == board
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateProfile(studentProfile.copy(board = board))
                                        },
                                        label = {
                                            Text(
                                                text = if (studentProfile.language == StudyLanguage.HINDI) {
                                                    board.hindiName
                                                } else {
                                                    board.displayName
                                                }
                                            )
                                        },
                                        leadingIcon = if (selected) {
                                            { Icon(imageVector = Icons.Rounded.Check, contentDescription = null) }
                                        } else null,
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = NexonBlackSurfaceVariant,
                                            labelColor = NexonInkWhite,
                                            selectedContainerColor = NexonBlueContainer,
                                            selectedLabelColor = NexonCyanBlue,
                                            selectedLeadingIconColor = NexonCyanBlue
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = NexonOutlineBlue.copy(alpha = 0.6f),
                                            selectedBorderColor = NexonElectricBlue
                                        )
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = null,
                                    tint = NexonElectricBlue
                                )
                                Text(
                                    text = "Language (भाषा)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StudyLanguage.entries.forEach { lang ->
                                    val selected = studentProfile.language == lang
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateProfile(studentProfile.copy(language = lang))
                                        },
                                        label = { Text(lang.labelEn) },
                                        leadingIcon = if (selected) {
                                            { Icon(imageVector = Icons.Rounded.Check, contentDescription = null) }
                                        } else null,
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = NexonBlackSurfaceVariant,
                                            labelColor = NexonInkWhite,
                                            selectedContainerColor = NexonBlueContainer,
                                            selectedLabelColor = NexonCyanBlue,
                                            selectedLeadingIconColor = NexonCyanBlue
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = NexonOutlineBlue.copy(alpha = 0.6f),
                                            selectedBorderColor = NexonElectricBlue
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // 3. About Nexon Ai
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NexonBlackSurface,
                        border = BorderStroke(1.dp, NexonOutlineBlue.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = NexonCyanBlue
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "${AppIdentity.OFFICIAL_NAME} • v1.1",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                                Text(
                                    text = "${AppIdentity.COMPANY_NAME} • Created by CEO ${AppIdentity.CREATOR_NAME}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NexonCyanBlue
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
