package com.lumi.ai.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import com.lumi.ai.ui.icons.LumiIcons
import com.lumi.ai.ui.theme.LumiRadii

@Composable
fun FloatingPillComposer(
    text: String,
    isGenerating: Boolean,
    hapticsEnabled: Boolean,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onAttachClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    var micListening by remember { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val micScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (micListening) 1.18f else 1f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "micScale"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(LumiRadii.ExtraLarge),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 6.dp,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = {
                    if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                    onAttachClick()
                },
                modifier = Modifier.size(44.dp)
            ) {
                Icon(
                    imageVector = LumiIcons.Attach,
                    contentDescription = "Attach",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(21.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (text.isEmpty()) {
                    Text(
                        text = "Lumi-কে যেকোনো প্রশ্ন করুন…",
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

            val canSend = text.isNotBlank() && !isGenerating
            AnimatedContent(
                targetState = canSend,
                transitionSpec = {
                    (fadeIn(MaterialTheme.motionScheme.fastEffectsSpec()) +
                        scaleIn(MaterialTheme.motionScheme.fastSpatialSpec(), initialScale = 0.7f))
                        .togetherWith(
                            fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                scaleOut(MaterialTheme.motionScheme.fastSpatialSpec(), targetScale = 0.7f)
                        )
                },
                label = "composerAction"
            ) { showSend ->
                if (showSend) {
                    Surface(
                        onClick = {
                            if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                            onSend()
                        },
                        shape = RoundedCornerShape(LumiRadii.Large),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = LumiIcons.Send,
                                contentDescription = "Send",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        onClick = {
                            if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                            micListening = !micListening
                        },
                        shape = CircleShape,
                        color = if (micListening) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .graphicsLayer {
                                scaleX = micScale
                                scaleY = micScale
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = LumiIcons.Mic,
                                contentDescription = "Voice input",
                                tint = if (micListening) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
