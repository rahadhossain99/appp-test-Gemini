package com.lumi.ai.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumi.ai.data.ChatMessage
import com.lumi.ai.data.ChatSession
import com.lumi.ai.data.LumiModelMode
import com.lumi.ai.data.LumiPalette
import com.lumi.ai.data.MessageFeedback
import com.lumi.ai.data.MessageRole
import com.lumi.ai.data.SuggestionPrompt
import com.lumi.ai.ui.ChatViewModel
import com.lumi.ai.ui.components.LumiMorphingLoadingIndicator
import com.lumi.ai.ui.components.MarkdownText
import com.lumi.ai.ui.icons.LumiIcons
import com.lumi.ai.ui.icons.LumiSparkleIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val HomeSuggestions = listOf(
    SuggestionPrompt(
        title = "বাংলা কবিতা",
        subtitle = "ছোট ও মিষ্টি ছন্দ",
        prompt = "সকালের আলো নিয়ে একটি ছোট বাংলা কবিতা লেখো"
    ),
    SuggestionPrompt(
        title = "Daily Plan",
        subtitle = "Focus & balance",
        prompt = "Create a calm, focused daily routine for productive work"
    ),
    SuggestionPrompt(
        title = "Kotlin UI",
        subtitle = "Compose snippet",
        prompt = "Show a clean Jetpack Compose M3 Expressive button card"
    ),
    SuggestionPrompt(
        title = "সারসংক্ষেপ",
        subtitle = "দ্রুত বুঝে নিতে",
        prompt = "একটি ভালো সারসংক্ষেপ লেখার ৩টি সহজ নিয়ম বলো"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val state by viewModel.uiState.collectAsState()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showSettingsSheet by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val showJumpToBottom by remember {
        derivedStateOf {
            val layout = listState.layoutInfo
            val lastVisible = layout.visibleItemsInfo.lastOrNull()?.index ?: 0
            layout.totalItemsCount > 0 && lastVisible < layout.totalItemsCount - 1
        }
    }

    LaunchedEffect(state.activeMessages.size, state.activeMessages.lastOrNull()?.content?.length) {
        if (state.activeMessages.isNotEmpty()) {
            val lastIndex = state.activeMessages.lastIndex
            if (!showJumpToBottom || state.isGenerating) {
                listState.scrollToItem(lastIndex)
            }
        }
    }

    LaunchedEffect(state.statusHint) {
        if (state.statusHint != null) {
            delay(3200)
            viewModel.clearStatusHint()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            LumiHistoryDrawer(
                sessions = state.sessions,
                activeSessionId = state.activeSessionId,
                onNewChat = {
                    viewModel.startNewChat()
                    scope.launch { drawerState.close() }
                },
                onSelectSession = { id ->
                    viewModel.selectSession(id)
                    scope.launch { drawerState.close() }
                },
                onDeleteSession = { id -> viewModel.deleteSession(id) },
                onClearAll = { viewModel.clearAllHistory() },
                onOpenSettings = {
                    scope.launch { drawerState.close() }
                    showSettingsSheet = true
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                LumiTopBar(
                    modelMode = state.modelMode,
                    reduceMotion = state.reduceMotion,
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onNewChatClick = { viewModel.startNewChat() },
                    onSettingsClick = { showSettingsSheet = true },
                    onToggleModel = {
                        val next = if (state.modelMode == LumiModelMode.FAST) {
                            LumiModelMode.DEEP
                        } else {
                            LumiModelMode.FAST
                        }
                        viewModel.setModelMode(next)
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.statusHint != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        state.statusHint?.let { hint ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = hint,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        if (state.activeMessages.isEmpty()) {
                            HomeEmptyState(
                                modelMode = state.modelMode,
                                reduceMotion = state.reduceMotion,
                                onSuggestionClick = { prompt -> viewModel.sendMessage(prompt) }
                            )
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 12.dp,
                                    bottom = 24.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(
                                    items = state.activeMessages,
                                    key = { it.id }
                                ) { message ->
                                    val isLastAssistant = message.role == MessageRole.ASSISTANT &&
                                        message.id == state.activeMessages.lastOrNull()?.id
                                    MessageRow(
                                        message = message,
                                        isLastAssistant = isLastAssistant,
                                        isGenerating = state.isGenerating,
                                        reduceMotion = state.reduceMotion,
                                        onRegenerate = { viewModel.regenerateLastReply() },
                                        onFeedback = { fb -> viewModel.setFeedback(message.id, fb) }
                                    )
                                }
                            }

                            androidx.compose.animation.AnimatedVisibility(
                                visible = showJumpToBottom,
                                enter = fadeIn() + scaleIn(),
                                exit = fadeOut() + scaleOut(),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 12.dp)
                            ) {
                                SmallFloatingActionButton(
                                    onClick = {
                                        scope.launch {
                                            listState.animateScrollToItem(state.activeMessages.lastIndex)
                                        }
                                    },
                                    shape = CircleShape,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                    elevation = FloatingActionButtonDefaults.elevation(2.dp)
                                ) {
                                    Icon(
                                        imageVector = LumiIcons.ArrowDown,
                                        contentDescription = "Jump to bottom",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    FloatingPillComposer(
                        text = state.inputText,
                        isGenerating = state.isGenerating,
                        reduceMotion = state.reduceMotion,
                        onTextChange = { viewModel.updateInput(it) },
                        onSend = { viewModel.sendMessage() },
                        onStop = { viewModel.stopGeneration() }
                    )
                }
            }
        }
    }

    if (showSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            SettingsSheetContent(
                selectedPalette = state.palette,
                darkMode = state.darkMode,
                reduceMotion = state.reduceMotion,
                modelMode = state.modelMode,
                apiKey = state.apiKey,
                onPaletteSelect = { viewModel.setPalette(it) },
                onDarkModeChange = { viewModel.setDarkMode(it) },
                onReduceMotionChange = { viewModel.setReduceMotion(it) },
                onModelSelect = { viewModel.setModelMode(it) },
                onSaveApiKey = { viewModel.setApiKey(it) },
                onClose = { showSettingsSheet = false }
            )
        }
    }
}

@Composable
private fun LumiTopBar(
    modelMode: LumiModelMode,
    reduceMotion: Boolean,
    onMenuClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onToggleModel: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = LumiIcons.Menu,
                contentDescription = "History drawer",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }

        Surface(
            onClick = onToggleModel,
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LumiSparkleIcon(
                    tint = MaterialTheme.colorScheme.primary,
                    size = 18.dp,
                    animated = false,
                    reduceMotion = reduceMotion
                )
                Text(
                    text = modelMode.displayName,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onNewChatClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = LumiIcons.NewChat,
                    contentDescription = "New chat",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = LumiIcons.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun HomeEmptyState(
    modelMode: LumiModelMode,
    reduceMotion: Boolean,
    onSuggestionClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            LumiSparkleIcon(
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                size = 38.dp,
                animated = true,
                reduceMotion = reduceMotion
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Hello, I'm Lumi",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${modelMode.displayName} • ${modelMode.subtitle}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(28.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SuggestionCard(
                    item = HomeSuggestions[0],
                    onClick = { onSuggestionClick(HomeSuggestions[0].prompt) },
                    modifier = Modifier.weight(1f)
                )
                SuggestionCard(
                    item = HomeSuggestions[1],
                    onClick = { onSuggestionClick(HomeSuggestions[1].prompt) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SuggestionCard(
                    item = HomeSuggestions[2],
                    onClick = { onSuggestionClick(HomeSuggestions[2].prompt) },
                    modifier = Modifier.weight(1f)
                )
                SuggestionCard(
                    item = HomeSuggestions[3],
                    onClick = { onSuggestionClick(HomeSuggestions[3].prompt) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    item: SuggestionPrompt,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.height(106.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun MessageRow(
    message: ChatMessage,
    isLastAssistant: Boolean,
    isGenerating: Boolean,
    reduceMotion: Boolean,
    onRegenerate: () -> Unit,
    onFeedback: (MessageFeedback) -> Unit
) {
    if (message.role == MessageRole.USER) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 22.dp,
                    topEnd = 22.dp,
                    bottomStart = 22.dp,
                    bottomEnd = 8.dp
                ),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
        }
    } else {
        val clipboard = LocalClipboardManager.current
        var copied by remember { mutableStateOf(false) }

        LaunchedEffect(copied) {
            if (copied) {
                delay(1500)
                copied = false
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                if (message.isStreaming && message.content.isEmpty()) {
                    LumiMorphingLoadingIndicator(
                        size = 20.dp,
                        color = MaterialTheme.colorScheme.primary,
                        reduceMotion = reduceMotion
                    )
                } else {
                    LumiSparkleIcon(
                        tint = if (message.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        size = 18.dp,
                        animated = message.isStreaming,
                        reduceMotion = reduceMotion
                    )
                }
                Text(
                    text = message.modelLabel.ifBlank { "Lumi" },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (message.content.isNotEmpty() || message.isStreaming) {
                MarkdownText(
                    markdown = message.content,
                    isStreaming = message.isStreaming,
                    modifier = Modifier.padding(start = 2.dp, end = 6.dp)
                )
            }

            if (!message.isStreaming && message.content.isNotEmpty()) {
                Row(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(message.content))
                            copied = true
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (copied) LumiIcons.Check else LumiIcons.Copy,
                            contentDescription = "Copy response",
                            tint = if (copied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { onFeedback(MessageFeedback.LIKED) },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = LumiIcons.ThumbUp,
                            contentDescription = "Like",
                            tint = if (message.feedback == MessageFeedback.LIKED) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = { onFeedback(MessageFeedback.DISLIKED) },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = LumiIcons.ThumbDown,
                            contentDescription = "Dislike",
                            tint = if (message.feedback == MessageFeedback.DISLIKED) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (isLastAssistant && !isGenerating) {
                        IconButton(
                            onClick = onRegenerate,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = LumiIcons.Refresh,
                                contentDescription = "Regenerate",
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

@Composable
private fun FloatingPillComposer(
    text: String,
    isGenerating: Boolean,
    reduceMotion: Boolean,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onStop: () -> Unit
) {
    val canSend = text.isNotBlank() && !isGenerating
    val targetScale = if (canSend || isGenerating) 1f else 0.92f
    val buttonScale by animateFloatAsState(
        targetValue = if (reduceMotion) 1f else targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "send_spring"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                TextField(
                    value = text,
                    onValueChange = onTextChange,
                    placeholder = {
                        Text(
                            text = "Ask Lumi anything…",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 5,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Surface(
                    onClick = { if (isGenerating) onStop() else if (canSend) onSend() },
                    enabled = isGenerating || canSend,
                    shape = CircleShape,
                    color = when {
                        isGenerating -> MaterialTheme.colorScheme.errorContainer
                        canSend -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .padding(2.dp)
                        .scale(buttonScale)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isGenerating) LumiIcons.Stop else LumiIcons.Send,
                            contentDescription = if (isGenerating) "Stop" else "Send",
                            tint = when {
                                isGenerating -> MaterialTheme.colorScheme.onErrorContainer
                                canSend -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LumiHistoryDrawer(
    sessions: List<ChatSession>,
    activeSessionId: String?,
    onNewChat: () -> Unit,
    onSelectSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenSettings: () -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(304.dp).fillMaxHeight(),
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LumiSparkleIcon(
                        tint = MaterialTheme.colorScheme.primary,
                        size = 24.dp,
                        animated = false
                    )
                    Text(
                        text = "Lumi AI",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = LumiIcons.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FilledTonalButton(
                onClick = onNewChat,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(
                    imageVector = LumiIcons.NewChat,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "New Chat", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Recent Chats",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (sessions.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text(text = "Clear", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (sessions.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Your conversations will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(sessions, key = { it.id }) { session ->
                        val index = sessions.indexOf(session)
                        val isFirst = index == 0
                        val isLast = index == sessions.lastIndex
                        val shape = RoundedCornerShape(
                            topStart = if (isFirst) 20.dp else 6.dp,
                            topEnd = if (isFirst) 20.dp else 6.dp,
                            bottomStart = if (isLast) 20.dp else 6.dp,
                            bottomEnd = if (isLast) 20.dp else 6.dp
                        )
                        val selected = session.id == activeSessionId

                        Surface(
                            onClick = { onSelectSession(session.id) },
                            shape = shape,
                            color = if (selected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = LumiIcons.ChatBubble,
                                    contentDescription = null,
                                    tint = if (selected) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = session.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onDeleteSession(session.id) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = LumiIcons.Delete,
                                        contentDescription = "Delete chat",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp)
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

@Composable
private fun SettingsSheetContent(
    selectedPalette: LumiPalette,
    darkMode: Boolean,
    reduceMotion: Boolean,
    modelMode: LumiModelMode,
    apiKey: String,
    onPaletteSelect: (LumiPalette) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onReduceMotionChange: (Boolean) -> Unit,
    onModelSelect: (LumiModelMode) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onClose: () -> Unit
) {
    var apiKeyDraft by remember(apiKey) { mutableStateOf(apiKey) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = LumiIcons.Close,
                    contentDescription = "Close",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            text = "Model Mode",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            LumiModelMode.entries.forEach { mode ->
                FilterChip(
                    selected = modelMode == mode,
                    onClick = { onModelSelect(mode) },
                    label = { Text(mode.displayName) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
            text = "Theme Palette",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LumiPalette.entries.forEach { palette ->
                val isSelected = palette == selectedPalette
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onPaletteSelect(palette) }
                        .padding(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(palette.previewHex))
                            .then(
                                if (isSelected) {
                                    Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = LumiIcons.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = palette.label.split(" ").first(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Dark Mode", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Switch between sunlit light and dark surface",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Reduce Motion", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Disable continuous sparkle and morphing animations",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = reduceMotion, onCheckedChange = onReduceMotionChange)
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Text(
            text = "Gemini API Key (Optional)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = apiKeyDraft,
            onValueChange = { apiKeyDraft = it },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            placeholder = { Text("Paste AIza… key for live replies") },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            if (apiKey.isNotBlank()) {
                TextButton(onClick = {
                    apiKeyDraft = ""
                    onSaveApiKey("")
                }) {
                    Text("Remove Key")
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = { onSaveApiKey(apiKeyDraft) },
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Save Key")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
