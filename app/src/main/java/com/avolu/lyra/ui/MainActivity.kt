package com.avolu.lyra.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import com.avolu.lyra.data.LyraPreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LyraSettings() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LyraSettings() {
    val context = LocalContext.current
    var dark by remember { mutableStateOf(LyraPreferences.darkTheme(context)) }
    val scheme = if (dark) darkColorScheme(
        primary = Color(0xFF78A8FF),
        background = Color(0xFF111318),
        surface = Color(0xFF202329)
    ) else lightColorScheme(
        primary = Color(0xFF3478F6),
        background = Color(0xFFF5F6F9),
        surface = Color.White
    )

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("LYRA", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                            Text("Keyboard settings", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding)
                    .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = .12f)
                ) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Typing, with a little more clarity.", fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "A native Android keyboard with a calm, iOS-inspired layout and offline-first suggestions.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("ANDROID 10+   •   LYRA 1.1", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }

                SectionTitle("GET STARTED", Icons.Rounded.Keyboard)
                SettingsCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Enable LYRA keyboard")
                        }
                        OutlinedButton(
                            onClick = {
                                (context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Choose LYRA as current keyboard") }
                        Text(
                            "Enable LYRA in Android settings, then select it from the keyboard picker.",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                SectionTitle("APPEARANCE", Icons.Rounded.Palette)
                SettingsCard {
                    SettingSwitch("Dark appearance", "Use LYRA's dark keyboard palette", dark, {
                        dark = it
                        LyraPreferences.setDarkTheme(context, it)
                    })
                    var blur by remember { mutableStateOf(LyraPreferences.blurEnabled(context)) }
                    SettingSwitch("Live background blur", "Uses Android's system blur when supported", blur, {
                        blur = it
                        LyraPreferences.setBlurEnabled(context, it)
                    })
                    var radius by remember { mutableFloatStateOf(LyraPreferences.blurRadius(context).toFloat()) }
                    Text("Blur radius · ${radius.toInt()}", fontWeight = FontWeight.Medium)
                    Slider(
                        value = radius, onValueChange = {
                            radius = it
                            LyraPreferences.setBlurRadius(context, it.toInt())
                        }, valueRange = 0f..80f
                    )
                    Text("On Android 10–11 or unsupported devices, LYRA falls back to a translucent surface.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                SectionTitle("TYPING", Icons.Rounded.Tune)
                SettingsCard {
                    var suggestions by remember { mutableStateOf(LyraPreferences.suggestionsEnabled(context)) }
                    SettingSwitch("Word suggestions", "Offline Indonesian and English starter lexicon", suggestions, {
                        suggestions = it; LyraPreferences.setSuggestionsEnabled(context, it)
                    })
                    var autocorrect by remember { mutableStateOf(LyraPreferences.autocorrectEnabled(context)) }
                    SettingSwitch("Basic autocorrect", "Conservative local correction when inserting a space", autocorrect, {
                        autocorrect = it; LyraPreferences.setAutocorrectEnabled(context, it)
                    })
                    var numberRow by remember { mutableStateOf(LyraPreferences.numberRowEnabled(context)) }
                    SettingSwitch("Number row", "Keep 1–0 above the letter keys", numberRow, {
                        numberRow = it; LyraPreferences.setNumberRowEnabled(context, it)
                    })
                    var haptics by remember { mutableStateOf(LyraPreferences.hapticsEnabled(context)) }
                    SettingSwitch("Key vibration", "Use the device's keyboard haptic feedback", haptics, {
                        haptics = it; LyraPreferences.setHapticsEnabled(context, it)
                    })
                    var sound by remember { mutableStateOf(LyraPreferences.soundEnabled(context)) }
                    SettingSwitch("Key sound", "Play the system key click", sound, {
                        sound = it; LyraPreferences.setSoundEnabled(context, it)
                    })
                }

                SectionTitle("LANGUAGE")
                SettingsCard {
                    var language by remember { mutableStateOf(LyraPreferences.language(context)) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        androidx.compose.material3.FilterChip(
                            selected = language == "id",
                            onClick = { language = "id"; LyraPreferences.setLanguage(context, "id") },
                            label = { Text("Bahasa Indonesia") }
                        )
                        androidx.compose.material3.FilterChip(
                            selected = language == "en",
                            onClick = { language = "en"; LyraPreferences.setLanguage(context, "en") },
                            label = { Text("English") }
                        )
                    }
                    Text("This selects the local starter dictionary used by suggestions and autocorrect.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                SectionTitle("ABOUT")
                SettingsCard {
                    Text("LYRA Keyboard 1.1.0", fontWeight = FontWeight.SemiBold)
                    Text("No account. No network permission. Suggestions run on-device. Password fields suppress the suggestion strip and autocorrection.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    Spacer(Modifier.height(2.dp))
                    Text("More language packs, swipe typing, voice input and media search are planned modules, not enabled features in this build.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (icon != null) androidx.compose.material3.Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}
