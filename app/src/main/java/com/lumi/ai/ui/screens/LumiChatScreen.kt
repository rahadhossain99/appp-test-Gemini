package com.lumi.ai.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lumi.ai.data.ChatMessage
import com.lumi.ai.data.LumiModel
import com.lumi.ai.data.MessageFeedback
import com.lumi.ai.data.SuggestionCardData
import com.lumi.ai.ui.components.ChatHistoryDrawerContent
import com.lumi.ai.ui.components.FloatingPillComposer
import com.lumi.ai.ui.components.MarkdownText
import com.lumi.ai.ui.components.MorphingLoadingIndicator
import com.lumi.ai.ui.components.SettingsSheet
import com.lumi.ai.ui.icons.LumiIcons
import com.lumi.ai.ui.state.ChatViewModel
import com.lumi.ai.ui.theme.LocalLumiColors
import com.lumi.ai.ui.theme.LumiRadii
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LumiChatApp(vm: ChatViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ChatHistoryDrawerContent(
                sessions = state.sessions,
                activeSessionId = state.activeSessionId,
                onNewChat = {
                    if (state.preferences.hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                    vm.startNewChat()
                    scope.launch { drawerState.close() }
                },
                onSelectSession = { id ->
                    if (state.preferences.hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                    vm.selectSession(id)
                    scope.launch { drawerState.close() }
                },
                onDeleteSession = { id ->
                    if (state.preferences.hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                    vm.deleteSession(id)
                }
            )
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                LumiTopBar(
                    selectedModel = state.preferences.selectedModel,
                    isOnlineMode = state.preferences.geminiApiKey.isNotBlank(),
                    showModelMenu = state.showModelMenu,
                    hapticsEnabled = state.preferences.hapticsEnabled,
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onModelPillClick = { vm.toggleModelMenu(!state.showModelMenu) },
                    onDismissModelMenu = { vm.toggleModelMenu(false) },
                    onSelectModel = { vm.selectModel(it) },
                    onSettingsClick = { vm.toggleSettings(true) }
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
                    AnimatedContent(
                        targetState = state.messages.isEmpty() && !state.isLoading,
                        transitionSpec = {
                            fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec())
                                .togetherWith(fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()))
                        },
                        modifier = Modifier.weight(1f),
                        label = "chatStage"
                    ) { isEmpty ->
                        if (isEmpty) {
                            HomeEmptyState(
                                onSuggestionClick = { prompt ->
                                    if (state.preferences.hapticsEnabled) {
                                        view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                                    }
                                    vm.sendPrompt(prompt)
                                }
                            )
                        } else {
                            ChatMessageList(
                                messages = state.messages,
                                isLoading = state.isLoading,
                                hapticsEnabled = state.preferences.hapticsEnabled,
                                onRegenerate = { vm.regenerateMessage(it) },
                                onFeedback = { id, fb -> vm.setFeedback(id, fb) }
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = state.statusBanner != null,
                        enter = fadeIn() + slideInVertically { it / 2 },
                        exit = fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = state.statusBanner.orEmpty(),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    FloatingPillComposer(
                        text = state.inputText,
                        isGenerating = state.isLoading || state.isStreaming,
                        hapticsEnabled = state.preferences.hapticsEnabled,
                        onTextChange = vm::onInputChange,
                        onSend = { vm.sendPrompt() },
                        onAttachClick = {
                            vm.showTransientBanner("ফাইল অ্যাটাচমেন্ট পরবর্তী আপডেটে যুক্ত হবে")
                        },
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .navigationBarsPadding()
                    )
                }
            }
        }
    }

    if (state.showSettings) {
        SettingsSheet(
            preferences = state.preferences,
            onDismiss = { vm.toggleSettings(false) },
            onUpdate = { vm.updatePreferences(it) }
        )
    }
}

@Composable
private fun LumiTopBar(
    selectedModel: LumiModel,
    isOnlineMode: Boolean,
    showModelMenu: Boolean,
    hapticsEnabled: Boolean,
    onMenuClick: () -> Unit,
    onModelPillClick: () -> Unit,
    onDismissModelMenu: () -> Unit,
    onSelectModel: (LumiModel) -> Unit,
    onSettingsClick: () -> Unit
) {
    val view = LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = {
                if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                onMenuClick()
            },
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = LumiIcons.Menu,
                contentDescription = "Menu",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }

        Box {
            Surface(
                onClick = {
                    if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                    onModelPillClick()
                },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                tonalElevation = 1.dp,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = LumiIcons.Sparkle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = selectedModel.title,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = if (isOnlineMode) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        }
                    ) {
                        Text(
                            text = if (isOnlineMode) "Live" else "Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Icon(
                        imageVector = LumiIcons.ChevronDown,
                        contentDescription = "Select model",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            DropdownMenu(
                expanded = showModelMenu,
                onDismissRequest = onDismissModelMenu,
                shape = RoundedCornerShape(LumiRadii.LargeIncreased),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ) {
                LumiModel.entries.forEach { model ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = model.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (model == selectedModel) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                                Text(
                                    text = model.subtitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        onClick = {
                            if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                            onSelectModel(model)
                        }
                    )
                }
            }
        }

        IconButton(
            onClick = {
                if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                onSettingsClick()
            },
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = LumiIcons.Settings,
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun HomeEmptyState(onSuggestionClick: (String) -> Unit) {
    val ext = LocalLumiColors.current
    val transition = rememberInfiniteTransition(label = "heroSparkle")
    val spin by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
        label = "sparkleTilt"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "sparkleScale"
    )

    val suggestions = remember {
        listOf(
            Pair(
                SuggestionCardData(
                    id = "code",
                    title = "কোডিং সহায়তা",
                    subtitle = "Kotlin Compose বা Python স্নিপেট",
                    prompt = "Jetpack Compose-এ স্প্রিং অ্যানিমেশন বাটনের কোড দাও"
                ),
                LumiIcons.Code
            ),
            Pair(
                SuggestionCardData(
                    id = "write",
                    title = "কবিতা ও লেখা",
                    subtitle = "ক্যাপশন, ইমেইল বা ছোট কবিতা",
                    prompt = "সকালের আলো নিয়ে ছোট একটি অনুপ্রেরণামূলক কবিতা লেখো"
                ),
                LumiIcons.Edit
            ),
            Pair(
                SuggestionCardData(
                    id = "study",
                    title = "HSC স্টাডি প্ল্যান",
                    subtitle = "কার্যকর রিভিশন রুটিন ও টিপস",
                    prompt = "HSC বিজ্ঞান বিভাগের জন্য দৈনিক পড়ার রুটিন দাও"
                ),
                LumiIcons.Book
            ),
            Pair(
                SuggestionCardData(
                    id = "idea",
                    title = "নতুন আইডিয়া",
                    subtitle = "অ্যাপ ও ক্রিয়েটিভ প্রজেক্ট ভাবনা",
                    prompt = "৩টি দারুণ Android অ্যাপ আইডিয়া দাও"
                ),
                LumiIcons.Lightbulb
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .graphicsLayer {
                    scaleX = pulse
                    scaleY = pulse
                    rotationZ = spin
                }
                .clip(RoundedCornerShape(LumiRadii.LargeIncreased))
                .background(Brush.linearGradient(colors = listOf(ext.gradientStart, ext.gradientEnd))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = LumiIcons.Sparkle,
                contentDescription = "Lumi AI",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "হ্যালো! আজ কীভাবে সাহায্য করতে পারি?",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "কোডিং, লেখালিখি, পড়াশোনা কিংবা নতুন আইডিয়া — যেকোনো প্রশ্ন করুন",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SuggestionCard(
                    data = suggestions[0].first,
                    icon = suggestions[0].second,
                    onClick = { onSuggestionClick(suggestions[0].first.prompt) },
                    modifier = Modifier.weight(1f)
                )
                SuggestionCard(
                    data = suggestions[1].first,
                    icon = suggestions[1].second,
                    onClick = { onSuggestionClick(suggestions[1].first.prompt) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SuggestionCard(
                    data = suggestions[2].first,
                    icon = suggestions[2].second,
                    onClick = { onSuggestionClick(suggestions[2].first.prompt) },
                    modifier = Modifier.weight(1f)
                )
                SuggestionCard(
                    data = suggestions[3].first,
                    icon = suggestions[3].second,
                    onClick = { onSuggestionClick(suggestions[3].first.prompt) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SuggestionCard(
    data: SuggestionCardData,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(LumiRadii.LargeIncreased),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(LumiRadii.Medium))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = data.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = data.subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun ChatMessageList(
    messages: List<ChatMessage>,
    isLoading: Boolean,
    hapticsEnabled: Boolean,
    onRegenerate: (String) -> Unit,
    onFeedback: (String, MessageFeedback) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length, isLoading) {
        val lastIdx = messages.size + (if (isLoading) 1 else 0) - 1
        if (lastIdx >= 0) {
            listState.animateScrollToItem(lastIdx)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(messages, key = { it.id }) { msg ->
            if (msg.isUser) {
                UserBubble(msg)
            } else {
                AiResponseBlock(
                    msg = msg,
                    hapticsEnabled = hapticsEnabled,
                    onRegenerate = { onRegenerate(msg.id) },
                    onFeedback = { onFeedback(msg.id, it) }
                )
            }
        }

        if (isLoading) {
            item(key = "loading_indicator") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    MorphingLoadingIndicator(
                        size = 30.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "চিন্তা করছি…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun UserBubble(msg: ChatMessage) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = LumiRadii.LargeIncreased,
                topEnd = LumiRadii.LargeIncreased,
                bottomStart = LumiRadii.LargeIncreased,
                bottomEnd = LumiRadii.ExtraSmall
            ),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Text(
                text = msg.text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun AiResponseBlock(
    msg: ChatMessage,
    hapticsEnabled: Boolean,
    onRegenerate: () -> Unit,
    onFeedback: (MessageFeedback) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = LumiIcons.Sparkle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MarkdownText(
                markdown = msg.text,
                hapticsEnabled = hapticsEnabled
            )

            AnimatedVisibility(visible = !msg.isStreaming && msg.text.isNotBlank()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Lumi reply", msg.text))
                            if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                            copied = true
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = if (copied) LumiIcons.Check else LumiIcons.Copy,
                            contentDescription = "Copy reply",
                            tint = if (copied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                            onRegenerate()
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = LumiIcons.Refresh,
                            contentDescription = "Regenerate",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                            onFeedback(MessageFeedback.LIKED)
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = LumiIcons.ThumbUp,
                            contentDescription = "Like",
                            tint = if (msg.feedback == MessageFeedback.LIKED) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                            onFeedback(MessageFeedback.DISLIKED)
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = LumiIcons.ThumbDown,
                            contentDescription = "Dislike",
                            tint = if (msg.feedback == MessageFeedback.DISLIKED) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }
    }
}
