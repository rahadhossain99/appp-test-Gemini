package com.lumi.ai.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.lumi.ai.data.AppPreferences
import com.lumi.ai.data.LumiPalette
import com.lumi.ai.ui.theme.LumiRadii

@Composable
fun SettingsSheet(
    preferences: AppPreferences,
    onDismiss: () -> Unit,
    onUpdate: (AppPreferences) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val view = LocalView.current
    var apiKeyDraft by remember(preferences.geminiApiKey) { mutableStateOf(preferences.geminiApiKey) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = LumiRadii.ExtraLarge, topEnd = LumiRadii.ExtraLarge),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "সেটিংস ও থিম",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "রঙের প্যালেট (Sunlit Pastel-Tonal)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LumiPalette.entries.forEach { palette ->
                        val selected = palette == preferences.palette
                        Surface(
                            shape = RoundedCornerShape(LumiRadii.LargeIncreased),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            },
                            modifier = Modifier
                                .clip(RoundedCornerShape(LumiRadii.LargeIncreased))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                    shape = RoundedCornerShape(LumiRadii.LargeIncreased)
                                )
                                .clickable {
                                    if (preferences.hapticsEnabled) {
                                        view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                                    }
                                    onUpdate(preferences.copy(palette = palette))
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Canvas(modifier = Modifier.size(30.dp)) {
                                    drawArc(
                                        color = palette.primary,
                                        startAngle = 90f,
                                        sweepAngle = 180f,
                                        useCenter = true
                                    )
                                    drawArc(
                                        color = palette.gradientEnd,
                                        startAngle = 270f,
                                        sweepAngle = 180f,
                                        useCenter = true
                                    )
                                }
                                Text(
                                    text = palette.labelBn,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ToggleRow(
                    title = "ডার্ক মোড",
                    subtitle = "রাতের জন্য আরামদায়ক অন্ধকার থিম",
                    checked = preferences.darkMode,
                    shape = RoundedCornerShape(
                        topStart = LumiRadii.LargeIncreased,
                        topEnd = LumiRadii.LargeIncreased,
                        bottomStart = LumiRadii.ExtraSmall,
                        bottomEnd = LumiRadii.ExtraSmall
                    ),
                    onCheckedChange = {
                        if (preferences.hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                        onUpdate(preferences.copy(darkMode = it))
                    }
                )
                ToggleRow(
                    title = "হ্যাপটিক ফিডব্যাক",
                    subtitle = "ট্যাপ ও মেসেজ সেন্ডে সূক্ষ্ম ভাইব্রেশন",
                    checked = preferences.hapticsEnabled,
                    shape = RoundedCornerShape(LumiRadii.ExtraSmall),
                    onCheckedChange = {
                        onUpdate(preferences.copy(hapticsEnabled = it))
                    }
                )
                ToggleRow(
                    title = "টাইপিং সাউন্ড",
                    subtitle = "উত্তর স্ট্রিমিংয়ের সময় হালকা টিক সাউন্ড",
                    checked = preferences.typingSoundEnabled,
                    shape = RoundedCornerShape(
                        topStart = LumiRadii.ExtraSmall,
                        topEnd = LumiRadii.ExtraSmall,
                        bottomStart = LumiRadii.LargeIncreased,
                        bottomEnd = LumiRadii.LargeIncreased
                    ),
                    onCheckedChange = {
                        if (preferences.hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_TICK)
                        onUpdate(preferences.copy(typingSoundEnabled = it))
                    }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(LumiRadii.LargeIncreased))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Gemini API Key (ঐচ্ছিক)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "ফাঁকা রাখলে Lumi সম্পূর্ণ অফলাইনে স্মার্ট উত্তর দেবে। নিজের key দিলে লাইভ Gemini API চালু হবে।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = apiKeyDraft,
                    onValueChange = { apiKeyDraft = it },
                    placeholder = { Text("AIza...") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(LumiRadii.Medium),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            if (preferences.hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                            onUpdate(preferences.copy(geminiApiKey = apiKeyDraft.trim()))
                        },
                        shape = CircleShape
                    ) {
                        Text("সংরক্ষণ করুন")
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    shape: RoundedCornerShape,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
