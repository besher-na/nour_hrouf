package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AppSettingsEntity
import com.example.ui.theme.CoralRedAccent
import com.example.ui.viewmodel.LearningUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    uiState: LearningUiState,
    onUpdateSettings: (AppSettingsEntity) -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    val settings = uiState.settings
    var showResetConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "إعدادات الأهل والمُعلّم ⚙️",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "خصّص الوسائل البصرية والاهتزاز والسمع المتبقي لطفلك",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SettingSwitchRow(
                icon = Icons.Rounded.Vibration,
                title = "الاهتزاز الحسي للإيقاع",
                subtitle = "نبضات لطيفة عند لمس الحروف والاحتفال",
                checked = settings.vibrationEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(vibrationEnabled = it)) },
                testTag = "setting_vibration"
            )

            SettingSwitchRow(
                icon = Icons.Rounded.PanTool,
                title = "إظهار تلميحات الفم ولغة الإشارة",
                subtitle = "عرض حركة الشفاه وإشارة اليد لكل حرف",
                checked = settings.showMouthAndSignGuides,
                onCheckedChange = { onUpdateSettings(settings.copy(showMouthAndSignGuides = it)) },
                testTag = "setting_sign_guides"
            )

            SettingSwitchRow(
                icon = Icons.Rounded.Dialpad,
                title = "الأرقام العربية المشرقية (١ ٢ ٣)",
                subtitle = "أوقفها لاستخدام الأرقام (1 2 3)",
                checked = settings.useEasternDigits,
                onCheckedChange = { onUpdateSettings(settings.copy(useEasternDigits = it)) },
                testTag = "setting_digits"
            )

            SettingSwitchRow(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                title = "دعم النطق البطيء (للسمع المتبقي)",
                subtitle = "مفيد مع سماعات الأذن أو زراعة القوقعة",
                checked = settings.soundAssistEnabled,
                onCheckedChange = { onUpdateSettings(settings.copy(soundAssistEnabled = it)) },
                testTag = "setting_sound_assist"
            )

            if (settings.soundAssistEnabled) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                        Text(
                            text = "سرعة النطق: ${"%.2f".format(settings.speechRate)}x",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = settings.speechRate,
                            onValueChange = { onUpdateSettings(settings.copy(speechRate = it)) },
                            valueRange = 0.55f..1.0f
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { showResetConfirm = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_progress_button")
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = CoralRedAccent)
                Text(
                    text = "إعادة ضبط النجوم والتقدم",
                    color = CoralRedAccent,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("إعادة ضبط التقدم؟") },
            text = { Text("سيتم مسح النجوم والأوسمة المكتسبة للبدء من جديد.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                        onDismiss()
                    }
                ) {
                    Text("نعم، ابدأ من جديد", color = CoralRedAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
