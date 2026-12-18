package com.lumi.ai.ui.screens

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lumi.ai.data.AppSettings
import com.lumi.ai.data.ChatMessage
import com.lumi.ai.data.ChatSession
import com.lumi.ai.data.FeedbackState
import com.lumi.ai.data.LumiModel
import com.lumi.ai.data.LumiPalette
import com.lumi.ai.data.MessageRole
import com.lumi.ai.data.PromptSuggestion
import com.lumi.ai.ui.ChatViewModel
import com.lumi.ai.ui.components.LumiMorphingIndicator
import com.lumi.ai.ui.components.MarkdownText
import com.lumi.ai.ui.icons.LumiIcons
import com.lumi.ai.ui.icons.LumiSparkleBadge
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val state by viewModel.uiState.collectAsState()
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val listState = rememberLazyListState()

    var inputText by rememberSaveable { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    val reducedMotion = state.settings.reducedMotion

    val showJumpToBottom by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible < total - 2
        }
    }

    // Smart auto-scroll when new messages arrive or streaming expands
    val messageCount = state.messages.size
    val lastContentLength = state.messages.lastOrNull()?.content?.length ?: 0
    LaunchedEffect(messageCount, lastContentLength) {
        if (messageCount > 0 && !showJumpToBottom) {
            if (reducedMotion) {
                listState.scrollToItem(messageCount - 1)
            } else {
                listState.animateScrollToItem(messageCount - 1)
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            HistoryDrawerSheet(
                sessions = state.sessions,
                activeSessionId = state.activeSessionId,
                onNewChat = {
                    performTickHaptic(view)
                    viewModel.createNewSession()
                    scope.launch { drawerState.close() }
                },
                onSelectSession = { id ->
                    performTickHaptic(view)
                    viewModel.selectSession(id)
                    scope.launch { drawerState.close() }
                },
                onDeleteSession = { id ->
                    performTickHaptic(view)
                    viewModel.deleteSession(id)
                },
                onOpenSettings = {
                    performTickHaptic(view)
                    scope.launch { drawerState.close() }
                    showSettings = true
                },
                onRequestClearAll = {
                    performTickHaptic(view)
                    showClearDialog = true
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                LumiTopBar(
                    selectedModel = state.settings.selectedModel,
                    hasApiKey = state.settings.apiKey.isNotBlank(),
                    reducedMotion = reducedMotion,
                    onMenuClick = {
                        performTickHaptic(view)
                        scope.launch { drawerState.open() }
                    },
                    onToggleModel = {
                        performTickHaptic(view)
                        val next = if (state.settings.selectedModel == LumiModel.FAST) {
                            LumiModel.DEEP
                        } else {
                            LumiModel.FAST
                        }
                        viewModel.selectModel(next)
                    },
                    onNewChatClick = {
                        performConfirmHaptic(view)
                        viewModel.createNewSession()
                    },
                    onSettingsClick = {
                        performTickHaptic(view)
                        showSettings = true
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
                    // Optional status banner
                    AnimatedVisibility(visible = state.statusBanner != null) {
                        state.statusBanner?.let { bannerText ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = bannerText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { viewModel.clearBanner() },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = LumiIcons.Close,
                                            contentDescription = "বন্ধ করুন",
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Main conversation or empty state
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        if (state.messages.isEmpty()) {
                            HomeEmptyState(
                                suggestions = viewModel.suggestions,
                                selectedModel = state.settings.selectedModel,
                                isOfflineMode = state.settings.apiKey.isBlank(),
                                reducedMotion = reducedMotion,
                                onSuggestionClick = { suggestion ->
                                    performConfirmHaptic(view)
                                    viewModel.sendMessage(suggestion.prompt)
                                }
                            )
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 8.dp,
                                    bottom = 20.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                items(
                                    items = state.messages,
                                    key = { it.id }
                                ) { msg ->
                                    ChatMessageItem(
                                        message = msg,
                                        reducedMotion = reducedMotion,
                                        onRegenerate = {
                                            performTickHaptic(view)
                                            viewModel.regenerateFromMessage(msg.id)
                                        },
                                        onFeedback = { fb ->
                                            performTickHaptic(view)
                                            viewModel.toggleFeedback(msg.id, fb)
                                        }
                                    )
                                }
                            }
                        }

                        // Jump-to-Bottom FAB
                        androidx.compose.animation.AnimatedVisibility(
                            visible = showJumpToBottom && state.messages.isNotEmpty(),
                            enter = fadeIn() + scaleIn(),
                            exit = fadeOut() + scaleOut(),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 16.dp, bottom = 12.dp)
                        ) {
                            SmallFloatingActionButton(
                                onClick = {
                                    performTickHaptic(view)
                                    scope.launch {
                                        val lastIdx = (state.messages.size - 1).coerceAtLeast(0)
                                        if (reducedMotion) {
                                            listState.scrollToItem(lastIdx)
                                        } else {
                                            listState.animateScrollToItem(lastIdx)
                                        }
                                    }
                                },
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = LumiIcons.ArrowDown,
                                    contentDescription = "নিচে যান",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Floating Pill Composer
                    FloatingPillComposer(
                        text = inputText,
                        onTextChange = { inputText = it },
                        isGenerating = state.isGenerating,
                        reducedMotion = reducedMotion,
                        onSend = {
                            if (inputText.isNotBlank()) {
                                performConfirmHaptic(view)
                                viewModel.sendMessage(inputText)
                                inputText = ""
                            }
                        },
                        onStop = {
                            performTickHaptic(view)
                            viewModel.stopGeneration()
                        }
                    )
                }
            }
        }
    }

    if (showSettings) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSettings = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            SettingsSheetContent(
                settings = state.settings,
                onSelectPalette = { palette ->
                    performTickHaptic(view)
                    viewModel.updatePalette(palette)
                },
                onDarkModeChange = { enabled ->
                    performTickHaptic(view)
                    viewModel.setDarkMode(enabled)
                },
                onReducedMotionChange = { enabled ->
                    performTickHaptic(view)
                    viewModel.setReducedMotion(enabled)
                },
                onSelectModel = { model ->
                    performTickHaptic(view)
                    viewModel.selectModel(model)
                },
                onSaveApiKey = { key ->
                    performConfirmHaptic(view)
                    viewModel.updateApiKey(key)
                },
                onRequestClearAll = {
                    performTickHaptic(view)
                    showSettings = false
                    showClearDialog = true
                },
                onClose = { showSettings = false }
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("সব চ্যাট ইতিহাস মুছে ফেলবেন?") },
            text = {
                Text(
                    "এটি আপনার ডিভাইসে সংরক্ষিত সব কথোপকথন স্থায়ীভাবে মুছে ফেলবে। আপনার সেটিংস ও API Key অক্ষত থাকবে।",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        performConfirmHaptic(view)
                        viewModel.clearAllHistory()
                        showClearDialog = false
                        scope.launch { drawerState.close() }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("বাতিল")
                }
            }
        )
    }
}

@Composable
private fun LumiTopBar(
    selectedModel: LumiModel,
    hasApiKey: Boolean,
    reducedMotion: Boolean,
    onMenuClick: () -> Unit,
    onToggleModel: () -> Unit,
    onNewChatClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = LumiIcons.Menu,
                    contentDescription = "ইতিহাস খুলুন",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.width(2.dp))

            // Tonal Model Pill Selector
            Surface(
                onClick = onToggleModel,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.height(40.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LumiSparkleBadge(
                        size = 18.dp,
                        reducedMotion = reducedMotion
                    )
                    Text(
                        text = selectedModel.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!hasApiKey) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "অফলাইন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            IconButton(
                onClick = onNewChatClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = LumiIcons.Add,
                    contentDescription = "নতুন চ্যাট",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = LumiIcons.Settings,
                    contentDescription = "সেটিংস",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun HomeEmptyState(
    suggestions: List<PromptSuggestion>,
    selectedModel: LumiModel,
    isOfflineMode: Boolean,
    reducedMotion: Boolean,
    onSuggestionClick: (PromptSuggestion) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                LumiSparkleBadge(
                    size = 40.dp,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    secondaryTint = MaterialTheme.colorScheme.primary,
                    reducedMotion = reducedMotion
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "হ্যালো! আমি Lumi AI",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = if (isOfflineMode) {
                "${selectedModel.displayName} • অফলাইন স্মার্ট মোড চালু আছে"
            } else {
                "${selectedModel.displayName} • লাইভ Gemini API সংযুক্ত"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(28.dp))

        // 2x2 Tonal Suggestion Cards
        val rows = suggestions.chunked(2)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rows.forEachIndexed { rowIdx, rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEachIndexed { colIdx, item ->
                        val icon = when (rowIdx * 2 + colIdx) {
                            0 -> LumiIcons.Lightbulb
                            1 -> LumiIcons.Code
                            2 -> LumiIcons.Edit
                            else -> LumiIcons.Sparkle
                        }
                        SuggestionCard(
                            suggestion = item,
                            icon = icon,
                            onClick = { onSuggestionClick(item) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    suggestion: PromptSuggestion,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.height(126.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = suggestion.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = suggestion.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ChatMessageItem(
    message: ChatMessage,
    reducedMotion: Boolean,
    onRegenerate: () -> Unit,
    onFeedback: (FeedbackState) -> Unit
) {
    if (message.role == MessageRole.USER) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 8.dp, bottomStart = 22.dp, bottomEnd = 22.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.widthIn(max = 300.dp)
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
        @Suppress("DEPRECATION")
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
                if (message.isStreaming && message.content.isBlank()) {
                    LumiMorphingIndicator(
                        size = 24.dp,
                        color = MaterialTheme.colorScheme.primary,
                        reducedMotion = reducedMotion
                    )
                    Text(
                        text = "চিন্তা করছে...",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LumiSparkleBadge(
                        size = 20.dp,
                        reducedMotion = reducedMotion || !message.isStreaming
                    )
                    Text(
                        text = message.model.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (message.isOfflineReply) {
                        Text(
                            text = "• অফলাইন",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (message.content.isNotBlank()) {
                if (message.isError) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = message.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    MarkdownText(
                        markdown = message.content,
                        isStreaming = message.isStreaming,
                        reducedMotion = reducedMotion,
                        textColor = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Action row (48dp touch targets)
            if (!message.isStreaming && message.content.isNotBlank()) {
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(message.content))
                            copied = true
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (copied) LumiIcons.Check else LumiIcons.Copy,
                            contentDescription = "কপি করুন",
                            tint = if (copied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onRegenerate,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = LumiIcons.Refresh,
                            contentDescription = "আবার তৈরি করুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onFeedback(FeedbackState.LIKED) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = LumiIcons.ThumbUp,
                            contentDescription = "পছন্দ হয়েছে",
                            tint = if (message.feedback == FeedbackState.LIKED) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onFeedback(FeedbackState.DISLIKED) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = LumiIcons.ThumbDown,
                            contentDescription = "পছন্দ হয়নি",
                            tint = if (message.feedback == FeedbackState.DISLIKED) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingPillComposer(
    text: String,
    onTextChange: (String) -> Unit,
    isGenerating: Boolean,
    reducedMotion: Boolean,
    onSend: () -> Unit,
    onStop: () -> Unit
) {
    val canSend = text.isNotBlank() && !isGenerating
    val buttonScale by animateFloatAsState(
        targetValue = if (canSend || isGenerating) 1f else 0.92f,
        animationSpec = if (reducedMotion) spring(stiffness = Spring.StiffnessHigh)
        else spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "send_scale"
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
                    .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = "Lumi-কে কিছু জিজ্ঞাসা করুন...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = onTextChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.width(8.dp))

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
                        .scale(buttonScale)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isGenerating) LumiIcons.Stop else LumiIcons.Send,
                            contentDescription = if (isGenerating) "থামান" else "পাঠান",
                            tint = when {
                                isGenerating -> MaterialTheme.colorScheme.onErrorContainer
                                canSend -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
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
private fun HistoryDrawerSheet(
    sessions: List<ChatSession>,
    activeSessionId: String,
    onNewChat: () -> Unit,
    onSelectSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onRequestClearAll: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        modifier = Modifier.width(304.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                LumiSparkleBadge(size = 24.dp, reducedMotion = true)
                Text(
                    text = "Lumi AI",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Button(
                onClick = onNewChat,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = LumiIcons.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("নতুন কথোপকথন")
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "ইতিহাস",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
            )

            // Connected List Group for chat sessions
            val visibleSessions = sessions.filter { it.messages.isNotEmpty() || it.id == activeSessionId }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(
                    items = visibleSessions,
                    key = { it.id }
                ) { session ->
                    val index = visibleSessions.indexOf(session)
                    val isFirst = index == 0
                    val isLast = index == visibleSessions.lastIndex
                    val topRadius = if (isFirst) 18.dp else 6.dp
                    val bottomRadius = if (isLast) 18.dp else 6.dp
                    val isActive = session.id == activeSessionId

                    Surface(
                        onClick = { onSelectSession(session.id) },
                        shape = RoundedCornerShape(
                            topStart = topRadius,
                            topEnd = topRadius,
                            bottomStart = bottomRadius,
                            bottomEnd = bottomRadius
                        ),
                        color = if (isActive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = LumiIcons.ChatBubble,
                                contentDescription = null,
                                tint = if (isActive) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = session.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isActive) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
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
                                    contentDescription = "মুছে ফেলুন",
                                    tint = if (isActive) {
                                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onOpenSettings,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = LumiIcons.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("সেটিংস", style = MaterialTheme.typography.labelLarge)
                    }
                }

                IconButton(
                    onClick = onRequestClearAll,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.errorContainer)
                ) {
                    Icon(
                        imageVector = LumiIcons.Delete,
                        contentDescription = "সব ইতিহাস মুছুন",
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSheetContent(
    settings: AppSettings,
    onSelectPalette: (LumiPalette) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onSelectModel: (LumiModel) -> Unit,
    onSaveApiKey: (String) -> Unit,
    onRequestClearAll: () -> Unit,
    onClose: () -> Unit
) {
    var apiKeyDraft by remember(settings.apiKey) { mutableStateOf(settings.apiKey) }
    var showKey by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = "সেটিংস",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Color Palette Picker (5 Sunlit Pastel-Tonal palettes)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "থিম প্যালেট",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LumiPalette.entries.forEach { palette ->
                    val selected = settings.palette == palette
                    Surface(
                        onClick = { onSelectPalette(palette) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        border = if (selected) {
                            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                        } else null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(Color(palette.previewColorHex))
                            )
                            Text(
                                text = palette.displayNameBn,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }
        }

        // Model selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "মডেল নির্বাচন",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LumiModel.entries.forEach { model ->
                    FilterChip(
                        selected = settings.selectedModel == model,
                        onClick = { onSelectModel(model) },
                        label = { Text("${model.displayName} • ${model.subtitleBn}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        // Toggles
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDarkModeChange(!settings.darkMode) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ডার্ক মোড", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "রাতের জন্য আরামদায়ক ডার্ক টোন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.darkMode,
                        onCheckedChange = onDarkModeChange
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onReducedMotionChange(!settings.reducedMotion) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("রিডিউসড মোশন", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "অ্যানিমেশন ও স্ট্রিমিং গতি কমিয়ে রাখুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = settings.reducedMotion,
                        onCheckedChange = onReducedMotionChange
                    )
                }
            }
        }

        // Gemini API Key (stored privately, excluded from backup)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Gemini API Key (ঐচ্ছিক)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = apiKeyDraft,
                onValueChange = { apiKeyDraft = it },
                placeholder = { Text("খালি রাখলে অফলাইন মোডে চলবে") },
                singleLine = true,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(
                            imageVector = if (showKey) LumiIcons.EyeOff else LumiIcons.Eye,
                            contentDescription = if (showKey) "লুকান" else "দেখুন",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onSaveApiKey(apiKeyDraft)
                        onClose()
                    },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("সংরক্ষণ করুন")
                }
                TextButton(
                    onClick = onRequestClearAll,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        "সব ইতিহাস মুছুন",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

private fun performTickHaptic(view: View) {
    val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        HapticFeedbackConstants.SEGMENT_TICK
    } else {
        HapticFeedbackConstants.CLOCK_TICK
    }
    view.performHapticFeedback(constant)
}

private fun performConfirmHaptic(view: View) {
    val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        HapticFeedbackConstants.CONFIRM
    } else {
        HapticFeedbackConstants.CONTEXT_CLICK
    }
    view.performHapticFeedback(constant)
}
