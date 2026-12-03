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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.ChatMessageEntity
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
    val composerText by viewModel.composerText.collectAsStateWithLifecycle()
    val streamingState by viewModel.streamingState.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showApiKeyDialog by remember { mutableStateOf(false) }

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
                hasCustomApiKey = customApiKey.isNotBlank(),
                onGoHome = {
                    viewModel.startNewChat()
                    coroutineScope.launch { drawerState.close() }
                },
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
                onOpenProfileSheet = {
                    coroutineScope.launch { drawerState.close() }
                    showProfileSheet = true
                },
                onOpenApiKeyDialog = {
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
            containerColor = NexonBlackBg
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            ) {
                NexonTopBar(
                    studentProfile = studentProfile,
                    hasCustomApiKey = customApiKey.isNotBlank(),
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
                        NexonWelcomeHome(
                            studentProfile = studentProfile,
                            hasCustomApiKey = customApiKey.isNotBlank(),
                            errorState = streamingState as? StreamingUiState.Error,
                            onSelectLanguage = { lang ->
                                viewModel.updateStudentProfile(studentProfile.copy(language = lang))
                            },
                            onOpenProfileSheet = { showProfileSheet = true },
                            onOpenApiKeyDialog = { showApiKeyDialog = true },
                            onQuickPromptClick = { promptText ->
                                keyboardController?.hide()
                                viewModel.sendMessage(promptText)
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
                                    putExtra(Intent.EXTRA_TEXT, "$text\n\n— NEXON AI")
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, "Share NEXON AI answer")
                                )
                            },
                            onRegenerate = viewModel::regenerateLastResponse,
                            onRetryAfterError = viewModel::regenerateLastResponse,
                            onDismissError = viewModel::dismissError
                        )
                    }
                }

                ChatInputBar(
                    text = composerText,
                    studentProfile = studentProfile,
                    isGenerating = isGenerating,
                    focusRequester = inputFocusRequester,
                    onTextChange = viewModel::onComposerTextChange,
                    onSend = {
                        if (composerText.isBlank()) {
                            inputFocusRequester.requestFocus()
                            keyboardController?.show()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    "Type a message in Hindi or English to send"
                                )
                            }
                        } else {
                            keyboardController?.hide()
                            viewModel.sendMessage()
                        }
                    },
                    onStop = { viewModel.stopGenerating() },
                    onOpenProfileSheet = {
                        keyboardController?.hide()
                        showProfileSheet = true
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
            currentApiKey = customApiKey,
            onDismiss = { showApiKeyDialog = false },
            onSaveApiKey = { key ->
                viewModel.saveApiKey(key)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Custom Gemini API key saved")
                }
            },
            onClearApiKey = {
                viewModel.clearApiKey()
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Switched back to built-in Nexon AI")
                }
            }
        )
    }
}

@Composable
private fun NexonTopBar(
    studentProfile: StudentProfile,
    hasCustomApiKey: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenProfileSheet: () -> Unit,
    onOpenApiKeyDialog: () -> Unit,
    onNewChat: () -> Unit
) {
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
                        tint = Color.White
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
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                    append("Nexon ")
                                }
                                withStyle(SpanStyle(color = NexonElectricBlue, fontWeight = FontWeight.ExtraBold)) {
                                    append("Ai")
                                }
                            },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(NexonOnlineGreen)
                            )
                            Text(
                                text = "Online • by Shivanshu",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = NexonCyanBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Class selector pill in Black & Electric Blue
                Surface(
                    onClick = onOpenProfileSheet,
                    shape = RoundedCornerShape(20.dp),
                    color = NexonBlueContainer,
                    border = BorderStroke(1.dp, NexonElectricBlue.copy(alpha = 0.75f)),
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
                            color = Color.White,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Change Class or Board",
                            tint = NexonCyanBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onOpenApiKeyDialog,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("top_api_key_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Key,
                        contentDescription = "Add or manage Gemini API key",
                        tint = if (hasCustomApiKey) NexonElectricBlue else NexonCyanBlue
                    )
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
                        tint = NexonCyanBlue
                    )
                }
            }

            TricolourAccentStrip(height = 2.5.dp)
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
        modifier = Modifier
            .fillMaxSize()
            .background(NexonBlackBg),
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
            color = NexonDeepBlue,
            contentColor = Color.White,
            border = BorderStroke(1.dp, NexonElectricBlue.copy(alpha = 0.85f)),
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
        color = NexonBlackSurface,
        border = BorderStroke(1.dp, NexonOutlineBlue),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TricolourAccentStrip(height = 2.dp)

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
                        text = "Nexon Ai",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NexonCyanBlue
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NexonBlueContainer
                    ) {
                        Text(
                            text = profileLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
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
                                tint = NexonCyanBlue,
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
                                tint = NexonCyanBlue,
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
                                    tint = NexonCyanBlue,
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
    val transition = rememberInfiniteTransition(label = "nexon_pulse")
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
        color = NexonBlackSurface,
        border = BorderStroke(1.dp, NexonElectricBlue.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            TricolourAccentStrip(height = 2.dp)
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
                        text = "Nexon Ai",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NexonCyanBlue
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NexonBlueContainer
                    ) {
                        Text(
                            text = profileLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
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
                            .background(NexonElectricBlue)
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
fun ErrorBannerCard(
    message: String,
    onRetry: (() -> Unit)?,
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
            if (onRetry != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NexonElectricBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Retry • पुनः प्रयास करें")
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
    isGenerating: Boolean,
    focusRequester: FocusRequester,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit,
    onOpenProfileSheet: () -> Unit
) {
    val pillInteraction = remember { MutableInteractionSource() }

    Surface(
        color = NexonBlackBg,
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
                            tint = NexonCyanBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Class ${studentProfile.classLevel} • ${studentProfile.board.displayName} • ${studentProfile.language.shortBadge}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "Nexon Ai",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = NexonElectricBlue
                    )
                }

                // Glowing Black & Electric Blue pill input
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = NexonBlackSurface,
                    border = BorderStroke(
                        1.3.dp,
                        if (text.isNotBlank()) {
                            NexonElectricBlue
                        } else {
                            NexonOutlineBlue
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
                                color = Color.White
                            ),
                            cursorBrush = SolidColor(NexonElectricBlue),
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
                                                "यहाँ अपना संदेश या प्रश्न लिखें..."
                                            } else {
                                                "Type your message here..."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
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
                                    containerColor = NexonCyanBlue,
                                    contentColor = NexonBlackBg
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
                                        NexonElectricBlue
                                    } else {
                                        NexonBlackSurfaceVariant
                                    },
                                    contentColor = if (hasText) {
                                        Color.White
                                    } else {
                                        NexonCyanBlue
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
