package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.ChatMessageEntity
import com.example.data.model.EducationalCurator
import com.example.data.model.StarterPrompt
import com.example.data.model.StudentProfile
import com.example.data.model.StudyLanguage
import com.example.ui.theme.IndiaGreenBrand
import com.example.ui.theme.SaffronBrand
import com.example.ui.viewmodel.ChatViewModel
import com.example.ui.viewmodel.StreamingUiState
import kotlinx.coroutines.launch

@Composable
fun IaioChatScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val activeSessionId by viewModel.activeSessionId.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val studentProfile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val customApiKey by viewModel.customApiKey.collectAsStateWithLifecycle()
    val hasConfiguredApiKey by viewModel.hasConfiguredApiKey.collectAsStateWithLifecycle()
    val composerText by viewModel.composerText.collectAsStateWithLifecycle()
    val streamingState by viewModel.streamingState.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showApiKeyDialog by remember { mutableStateOf(false) }
    var pendingPromptAfterKey by remember { mutableStateOf<String?>(null) }

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val inputFocusRequester = remember { FocusRequester() }

    val isGenerating = streamingState is StreamingUiState.Connecting ||
        streamingState is StreamingUiState.Streaming

    BackHandler(enabled = drawerState.isOpen) {
        coroutineScope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ChatDrawerContent(
                sessions = sessions,
                activeSessionId = activeSessionId,
                hasConfiguredApiKey = hasConfiguredApiKey,
                onNewChat = {
                    viewModel.startNewChat()
                    coroutineScope.launch { drawerState.close() }
                },
                onSelectSession = { sessionId ->
                    viewModel.selectSession(sessionId)
                    coroutineScope.launch { drawerState.close() }
                },
                onDeleteSession = { sessionId ->
                    viewModel.deleteSession(sessionId)
                },
                onOpenApiKeySettings = {
                    coroutineScope.launch { drawerState.close() }
                    showApiKeyDialog = true
                }
            )
        },
        modifier = modifier
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            ) {
                IaioTopBar(
                    studentProfile = studentProfile,
                    hasConfiguredApiKey = hasConfiguredApiKey,
                    onOpenDrawer = {
                        keyboardController?.hide()
                        coroutineScope.launch { drawerState.open() }
                    },
                    onOpenProfileSheet = {
                        keyboardController?.hide()
                        showProfileSheet = true
                    },
                    onOpenApiKeyDialog = {
                        keyboardController?.hide()
                        showApiKeyDialog = true
                    },
                    onNewChat = {
                        viewModel.startNewChat()
                    }
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val showWelcome = messages.isEmpty() &&
                        streamingState !is StreamingUiState.Connecting &&
                        streamingState !is StreamingUiState.Streaming

                    if (showWelcome) {
                        WelcomeEducationHome(
                            studentProfile = studentProfile,
                            hasConfiguredApiKey = hasConfiguredApiKey,
                            errorState = streamingState as? StreamingUiState.Error,
                            onSelectLanguage = { lang ->
                                viewModel.updateStudentProfile(studentProfile.copy(language = lang))
                            },
                            onOpenProfileSheet = { showProfileSheet = true },
                            onOpenApiKeyDialog = { showApiKeyDialog = true },
                            onStarterClick = { starter ->
                                keyboardController?.hide()
                                if (!hasConfiguredApiKey) {
                                    pendingPromptAfterKey = starter.prompt
                                    showApiKeyDialog = true
                                } else {
                                    viewModel.sendMessage(starter.prompt)
                                }
                            },
                            onDismissError = viewModel::dismissError
                        )
                    } else {
                        ChatConversationList(
                            messages = messages,
                            activeSessionId = activeSessionId,
                            studentProfile = studentProfile,
                            streamingState = streamingState,
                            onCopy = { text ->
                                clipboardManager.setText(AnnotatedString(text))
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Copied to clipboard")
                                }
                            },
                            onShare = { text ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "$text\n\n— Indian AI Organisation (IAIO)")
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, "Share IAIO answer")
                                )
                            },
                            onRegenerate = viewModel::regenerateLastResponse,
                            onRetryAfterError = viewModel::regenerateLastResponse,
                            onOpenApiKeyDialog = { showApiKeyDialog = true },
                            onDismissError = viewModel::dismissError
                        )
                    }
                }

                ChatInputBar(
                    text = composerText,
                    studentProfile = studentProfile,
                    hasConfiguredApiKey = hasConfiguredApiKey,
                    isGenerating = isGenerating,
                    focusRequester = inputFocusRequester,
                    onTextChange = viewModel::onComposerTextChange,
                    onSend = {
                        if (composerText.isBlank()) {
                            inputFocusRequester.requestFocus()
                            keyboardController?.show()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    "Type a question in Hindi or English to send"
                                )
                            }
                        } else if (!hasConfiguredApiKey) {
                            keyboardController?.hide()
                            pendingPromptAfterKey = composerText.trim()
                            showApiKeyDialog = true
                        } else {
                            keyboardController?.hide()
                            viewModel.sendMessage()
                        }
                    },
                    onStop = { viewModel.stopGenerating() },
                    onOpenProfileSheet = {
                        keyboardController?.hide()
                        showProfileSheet = true
                    },
                    onOpenApiKeyDialog = {
                        keyboardController?.hide()
                        showApiKeyDialog = true
                    }
                )
            }
        }
    }

    if (showProfileSheet) {
        StudentProfileSheet(
            currentProfile = studentProfile,
            onDismiss = { showProfileSheet = false },
            onSaveProfile = { updated ->
                viewModel.updateStudentProfile(updated)
            }
        )
    }

    if (showApiKeyDialog) {
        ApiKeyDialog(
            currentKey = customApiKey,
            onDismiss = {
                showApiKeyDialog = false
                pendingPromptAfterKey = null
            },
            onSaveKey = { key ->
                viewModel.saveApiKey(key)
                val queuedPrompt = pendingPromptAfterKey
                pendingPromptAfterKey = null
                if (!queuedPrompt.isNullOrBlank()) {
                    if (composerText.trim() == queuedPrompt) {
                        viewModel.onComposerTextChange("")
                    }
                    viewModel.sendMessage(queuedPrompt)
                }
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Gemini API key saved on this device")
                }
            },
            onClearKey = {
                pendingPromptAfterKey = null
                viewModel.clearApiKey()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Saved Gemini API key removed")
                }
            }
        )
    }
}

@Composable
private fun IaioTopBar(
    studentProfile: StudentProfile,
    hasConfiguredApiKey: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenProfileSheet: () -> Unit,
    onOpenApiKeyDialog: () -> Unit,
    onNewChat: () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(tirangaHeaderBrush(isDark))
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("open_drawer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = stringResource(R.string.cd_open_drawer),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    IaioChakraAvatar(size = 34.dp)
                    Column {
                        Text(
                            text = "IAIO",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Indian AI Org",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Class & Board selector pill in Tiranga accent
                Surface(
                    onClick = onOpenProfileSheet,
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        SaffronBrand.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("top_profile_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Class ${studentProfile.classLevel}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Change Class or Board",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Labeled API Key pill button so users can always spot it immediately
                Surface(
                    onClick = onOpenApiKeyDialog,
                    shape = RoundedCornerShape(20.dp),
                    color = if (hasConfiguredApiKey) {
                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.9f)
                    } else {
                        SaffronBrand.copy(alpha = 0.16f)
                    },
                    border = BorderStroke(
                        1.2.dp,
                        if (hasConfiguredApiKey) IndiaGreenBrand else SaffronBrand
                    ),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("top_api_key_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = "Set Gemini API Key",
                            tint = if (hasConfiguredApiKey) IndiaGreenBrand else SaffronBrand,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (hasConfiguredApiKey) "Key ✓" else "API Key",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (hasConfiguredApiKey) IndiaGreenBrand else SaffronBrand,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onNewChat,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("top_new_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddComment,
                        contentDescription = stringResource(R.string.cd_new_chat),
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            TricolourAccentStrip(height = 3.5.dp)
        }
    }
}

@Composable
private fun WelcomeEducationHome(
    studentProfile: StudentProfile,
    hasConfiguredApiKey: Boolean,
    errorState: StreamingUiState.Error?,
    onSelectLanguage: (StudyLanguage) -> Unit,
    onOpenProfileSheet: () -> Unit,
    onOpenApiKeyDialog: () -> Unit,
    onStarterClick: (StarterPrompt) -> Unit,
    onDismissError: () -> Unit
) {
    val starters = remember(studentProfile) {
        EducationalCurator.getStarterPrompts(studentProfile)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (errorState != null) {
                ErrorBannerCard(
                    message = errorState.message,
                    onRetry = null,
                    onOpenApiKey = onOpenApiKeyDialog,
                    onDismiss = onDismissError
                )
            }

            Surface(
                onClick = onOpenApiKeyDialog,
                shape = RoundedCornerShape(16.dp),
                color = if (hasConfiguredApiKey) {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                },
                border = BorderStroke(
                    1.3.dp,
                    if (hasConfiguredApiKey) IndiaGreenBrand.copy(alpha = 0.65f) else SaffronBrand
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("welcome_set_api_key_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = null,
                        tint = if (hasConfiguredApiKey) IndiaGreenBrand else SaffronBrand,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasConfiguredApiKey) {
                                "Gemini API Key Saved • कुंजी सेव है"
                            } else {
                                "Add Gemini API Key • कुंजी जोड़ें"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = if (hasConfiguredApiKey) {
                                "Tap here to view, update, or remove your Gemini API key."
                            } else {
                                "Tap here to paste your Gemini API key and start chatting."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (hasConfiguredApiKey) IndiaGreenBrand else SaffronBrand
                    ) {
                        Text(
                            text = if (hasConfiguredApiKey) "Edit Key" else "Add Key",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Tiranga Hero Banner Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = BorderStroke(
                    1.dp,
                    SaffronBrand.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_iaio_tiranga_banner),
                            contentDescription = stringResource(R.string.cd_welcome_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(164.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, SaffronBrand.copy(alpha = 0.5f)),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IaioChakraAvatar(size = 22.dp)
                                Text(
                                    text = "IAIO • भारतीय AI",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    TricolourAccentStrip(height = 3.5.dp)

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (studentProfile.language == StudyLanguage.HINDI) {
                                "नमस्ते! Indian AI Organisation (IAIO) में आपका स्वागत है"
                            } else {
                                "Namaste! Welcome to Indian AI Organisation (IAIO)"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (studentProfile.language == StudyLanguage.HINDI) {
                                "कक्षा 1 से 12 और यूपी बोर्ड के लिए आपका द्विभाषी भारतीय AI ट्यूटर।"
                            } else {
                                "Your bilingual Hindi & English AI tutor for Class 1–12 & UP Board."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onOpenProfileSheet,
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, SaffronBrand.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .height(42.dp)
                                    .testTag("welcome_class_board_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = studentProfile.shortLabel(),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                border = BorderStroke(1.dp, IndiaGreenBrand.copy(alpha = 0.45f)),
                                modifier = Modifier.height(42.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Class 1–12",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Tiranga-accented language switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StudyLanguage.entries.forEachIndexed { index, lang ->
                    val selected = studentProfile.language == lang
                    val (selectedContainer, selectedBorder, selectedText) = when (index) {
                        0 -> Triple(
                            MaterialTheme.colorScheme.secondaryContainer,
                            SaffronBrand,
                            MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        1 -> Triple(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        else -> Triple(
                            MaterialTheme.colorScheme.tertiaryContainer,
                            IndiaGreenBrand,
                            MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }

                    Surface(
                        onClick = { onSelectLanguage(lang) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) selectedContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) selectedBorder else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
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
                                color = if (selected) selectedText else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Starter Prompts Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (studentProfile.language == StudyLanguage.HINDI) {
                        "कक्षा ${studentProfile.classLevel} (${studentProfile.board.displayName}) के लिए प्रश्न:"
                    } else {
                        "Try asking for Class ${studentProfile.classLevel} (${studentProfile.board.displayName}):"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                starters.forEachIndexed { idx, starter ->
                    val accentColor = when (idx % 3) {
                        0 -> SaffronBrand
                        1 -> MaterialTheme.colorScheme.primary
                        else -> IndiaGreenBrand
                    }
                    StarterPromptCard(
                        starter = starter,
                        accentColor = accentColor,
                        onClick = { onStarterClick(starter) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StarterPromptCard(
    starter: StarterPrompt,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            accentColor.copy(alpha = 0.28f)
        ),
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
                    .width(5.dp)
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
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun ChatConversationList(
    messages: List<ChatMessageEntity>,
    activeSessionId: String?,
    studentProfile: StudentProfile,
    streamingState: StreamingUiState,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onRegenerate: () -> Unit,
    onRetryAfterError: () -> Unit,
    onOpenApiKeyDialog: () -> Unit,
    onDismissError: () -> Unit
) {
    val listState = rememberLazyListState()
    val streamingText = (streamingState as? StreamingUiState.Streaming)
        ?.takeIf { it.sessionId == activeSessionId }
        ?.partialText
    val isConnecting = (streamingState as? StreamingUiState.Connecting)
        ?.sessionId == activeSessionId
    val errorBanner = (streamingState as? StreamingUiState.Error)
        ?.takeIf { it.sessionId == null || it.sessionId == activeSessionId }

    val totalItems = messages.size +
        (if (isConnecting || streamingText != null) 1 else 0) +
        (if (errorBanner != null) 1 else 0)

    LaunchedEffect(totalItems, streamingText?.length) {
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            itemsIndexed(
                items = messages,
                key = { _, item -> item.id }
            ) { index, message ->
                if (message.role == "user") {
                    UserChatBubble(text = message.content)
                } else {
                    val isLastModelMessage = index == messages.lastIndex &&
                        !isConnecting &&
                        streamingText == null
                    AssistantChatMessage(
                        content = message.content,
                        profileLabel = studentProfile.shortLabel(),
                        isStreaming = false,
                        showActions = true,
                        showRegenerate = isLastModelMessage,
                        onCopy = { onCopy(message.content) },
                        onShare = { onShare(message.content) },
                        onRegenerate = onRegenerate
                    )
                }
            }

            if (isConnecting) {
                item(key = "streaming_connecting") {
                    ConnectingAssistantPlaceholder(profileLabel = studentProfile.shortLabel())
                }
            } else if (streamingText != null) {
                item(key = "streaming_active") {
                    AssistantChatMessage(
                        content = streamingText,
                        profileLabel = studentProfile.shortLabel(),
                        isStreaming = true,
                        showActions = false,
                        showRegenerate = false,
                        onCopy = {},
                        onShare = {},
                        onRegenerate = {}
                    )
                }
            }

            if (errorBanner != null) {
                item(key = "streaming_error") {
                    ErrorBannerCard(
                        message = errorBanner.message,
                        onRetry = onRetryAfterError,
                        onOpenApiKey = onOpenApiKeyDialog,
                        onDismiss = onDismissError
                    )
                }
            }
        }
    }
}

@Composable
private fun UserChatBubble(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            border = BorderStroke(1.dp, SaffronBrand.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = 20.dp,
                bottomEnd = 6.dp
            ),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
            )
        }
    }
}

@Composable
private fun AssistantChatMessage(
    content: String,
    profileLabel: String,
    isStreaming: Boolean,
    showActions: Boolean,
    showRegenerate: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onRegenerate: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TricolourAccentStrip(height = 2.5.dp)

            Column(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IaioChakraAvatar(size = 30.dp)
                    Text(
                        text = "IAIO",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                    ) {
                        Text(
                            text = profileLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                MarkdownMessageText(
                    markdown = content,
                    isStreaming = isStreaming,
                    modifier = Modifier.fillMaxWidth()
                )

                if (showActions) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = stringResource(R.string.cd_copy_response),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = stringResource(R.string.cd_share_response),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (showRegenerate) {
                            IconButton(
                                onClick = onRegenerate,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = stringResource(R.string.cd_regenerate_response),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectingAssistantPlaceholder(profileLabel: String) {
    val transition = rememberInfiniteTransition(label = "iaio_pulse")
    val pulseAlpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, SaffronBrand.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TricolourAccentStrip(height = 2.5.dp)
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IaioChakraAvatar(size = 30.dp)
                    Text(
                        text = "IAIO",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = profileLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.alpha(pulseAlpha),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SaffronBrand)
                    )
                    Text(
                        text = "Thinking... / उत्तर तैयार हो रहा है...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorBannerCard(
    message: String,
    onRetry: (() -> Unit)?,
    onOpenApiKey: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss error",
                        tint = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            if (onRetry != null || onOpenApiKey != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    if (onOpenApiKey != null && message.contains("API key", ignoreCase = true)) {
                        Button(
                            onClick = onOpenApiKey,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("error_set_api_key_button")
                        ) {
                            Text("Set API Key • कुंजी जोड़ें")
                        }
                    }
                    if (onRetry != null) {
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Retry • पुनः प्रयास करें")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatInputBar(
    text: String,
    studentProfile: StudentProfile,
    hasConfiguredApiKey: Boolean,
    isGenerating: Boolean,
    focusRequester: FocusRequester,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    onOpenProfileSheet: () -> Unit,
    onOpenApiKeyDialog: () -> Unit
) {
    val pillInteraction = remember { MutableInteractionSource() }

    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TricolourAccentStrip(height = 2.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Subtle Class / Board / Language status row above composer
                Row(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenProfileSheet)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Class ${studentProfile.classLevel} • ${studentProfile.board.displayName} • ${studentProfile.language.shortBadge}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        onClick = onOpenApiKeyDialog,
                        shape = RoundedCornerShape(10.dp),
                        color = if (hasConfiguredApiKey) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                        } else {
                            SaffronBrand.copy(alpha = 0.14f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (hasConfiguredApiKey) IndiaGreenBrand.copy(alpha = 0.45f) else SaffronBrand.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("composer_api_key_pill")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = if (hasConfiguredApiKey) IndiaGreenBrand else SaffronBrand,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (hasConfiguredApiKey) "API Key ✓" else "Add API Key",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (hasConfiguredApiKey) IndiaGreenBrand else SaffronBrand
                            )
                        }
                    }
                }

                // Rounded ChatGPT-style pill input with Tiranga accent border
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.2.dp,
                        if (text.isNotBlank()) {
                            SaffronBrand.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                        }
                    ),
                    tonalElevation = 2.dp,
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = pillInteraction,
                            indication = null
                        ) {
                            focusRequester.requestFocus()
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        BasicTextField(
                            value = text,
                            onValueChange = onTextChange,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Send
                            ),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (!isGenerating) {
                                        onSend()
                                    }
                                }
                            ),
                            maxLines = 5,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .focusRequester(focusRequester)
                                .testTag("chat_message_input"),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (text.isEmpty()) {
                                        Text(
                                            text = if (studentProfile.language == StudyLanguage.HINDI) {
                                                "कक्षा ${studentProfile.classLevel} का कोई भी प्रश्न हिन्दी या English में पूछें..."
                                            } else {
                                                "Ask Class ${studentProfile.classLevel} / UP Board question in Hindi or English..."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        AnimatedVisibility(
                            visible = isGenerating,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            FilledIconButton(
                                onClick = onStop,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("stop_generating_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = stringResource(R.string.cd_stop_generating)
                                )
                            }
                        }

                        if (!isGenerating) {
                            val hasText = text.isNotBlank()
                            FilledIconButton(
                                onClick = onSend,
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = if (hasText) {
                                        IndiaGreenBrand
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    contentColor = if (hasText) {
                                        Color.White
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                ),
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("send_message_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = stringResource(R.string.cd_send_message)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
