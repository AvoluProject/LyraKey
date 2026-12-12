package com.avolu.lyra.ui

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avolu.lyra.data.LyraPreferences
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight

private enum class LyraPage(val title: String, val subtitle: String, val icon: ImageVector) {
    HOME("LYRA", "Your keyboard, beautifully tuned", Icons.Rounded.Home),
    KEYBOARD("Keyboard", "Layout and key behaviour", Icons.Rounded.Keyboard),
    GLASS("Liquid Glass", "Material and visual effects", Icons.Rounded.WaterDrop),
    TYPING("Typing", "Language and input assistance", Icons.Rounded.TextFields),
    INFO("More", "System, privacy and upcoming features", Icons.Rounded.Info)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LyraApp() }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun LyraApp() {
    val context = LocalContext.current
    var page by remember { mutableStateOf(LyraPage.HOME) }
    var dark by remember { mutableStateOf(LyraPreferences.darkTheme(context)) }
    var glassEnabled by remember { mutableStateOf(LyraPreferences.blurEnabled(context)) }
    var blurRadius by remember { mutableFloatStateOf(LyraPreferences.blurRadius(context).toFloat()) }
    var dispersion by remember { mutableStateOf(LyraPreferences.dispersionEnabled(context)) }

    val backdrop = rememberLayerBackdrop()
    val scheme = if (dark) {
        darkColorScheme(
            primary = Color(0xFFB7D0FF),
            onPrimary = Color(0xFF132B50),
            background = Color(0xFF080D18),
            surface = Color(0xFF182235),
            onSurface = Color(0xFFF2F5FC),
            onSurfaceVariant = Color(0xFFB0BBD0)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF2867D8),
            onPrimary = Color.White,
            background = Color(0xFFE9F0FB),
            surface = Color(0xFFF8FAFF),
            onSurface = Color(0xFF111C30),
            onSurfaceVariant = Color(0xFF5F6D83)
        )
    }

    MaterialTheme(colorScheme = scheme) {
        Box(Modifier.fillMaxSize().background(scheme.background)) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            if (dark) listOf(Color(0xFF101A30), Color(0xFF080D18), Color(0xFF182642))
                            else listOf(Color(0xFFF7FAFF), Color(0xFFE7F0FF), Color(0xFFDDE9FF))
                        )
                    )
                    .layerBackdrop(backdrop)
            )

            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                Header(page, dark)
                AnimatedContent(
                    targetState = page,
                    modifier = Modifier.weight(1f),
                    transitionSpec = {
                        (fadeIn() + slideInHorizontally { it / 14 }) togetherWith
                            (fadeOut() + slideOutHorizontally { -it / 18 })
                    },
                    label = "lyra-page"
                ) { target ->
                    when (target) {
                        LyraPage.HOME -> HomePage(
                            backdrop, dark, glassEnabled, blurRadius, dispersion,
                            onDarkChange = {
                                dark = it
                                LyraPreferences.setDarkTheme(context, it)
                            },
                            onNavigate = { page = it }
                        )
                        LyraPage.KEYBOARD -> KeyboardPage(backdrop, dark, glassEnabled, blurRadius, dispersion)
                        LyraPage.GLASS -> GlassPage(
                            backdrop, dark, glassEnabled, blurRadius,
                            dispersion,
                            onGlassChange = {
                                glassEnabled = it
                                LyraPreferences.setBlurEnabled(context, it)
                            },
                            onBlurChange = {
                                blurRadius = it
                                LyraPreferences.setBlurRadius(context, it.toInt())
                            },
                            onDispersionChange = {
                                dispersion = it
                                LyraPreferences.setDispersionEnabled(context, it)
                            }
                        )
                        LyraPage.TYPING -> TypingPage(backdrop, dark, glassEnabled, blurRadius, dispersion)
                        LyraPage.INFO -> InfoPage(backdrop, dark, glassEnabled, blurRadius, dispersion)
                    }
                }
                Spacer(Modifier.height(10.dp))
                GlassNavigation(backdrop, dark, glassEnabled, blurRadius, dispersion, page) { page = it }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun Header(page: LyraPage, dark: Boolean) {
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                page.title.uppercase(),
                fontSize = 21.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.2.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(page.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(
            Modifier
                .clip(RoundedCornerShape(50))
                .background(if (dark) Color.White.copy(alpha = .10f) else Color.White.copy(alpha = .72f))
                .padding(horizontal = 12.dp, vertical = 7.dp)
        ) {
            Text("2.0 • GLASS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun GlassPanel(
    backdrop: Backdrop,
    dark: Boolean,
    glassEnabled: Boolean,
    blurRadius: Float,
    dispersion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .fillMaxWidth()
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(26.dp) },
                effects = {
                    if (glassEnabled) {
                        vibrancy()
                        blur(blurRadius.coerceAtLeast(0f).dp.toPx())
                        lens(10.dp.toPx(), 22.dp.toPx(), depthEffect = true, chromaticAberration = dispersion)
                    }
                },
                highlight = { Highlight.Ambient.copy(alpha = 0.82f) },
                onDrawSurface = {
                    drawRect(
                        if (dark) Color(0xFFCADBFF).copy(alpha = if (glassEnabled) .10f else .17f)
                        else Color.White.copy(alpha = if (glassEnabled) .34f else .66f)
                    )
                }
            )
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp),
        content = content
    )
}

@Composable
private fun PageColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = content
    )
}

@Composable
private fun HomePage(
    backdrop: Backdrop,
    dark: Boolean,
    glassEnabled: Boolean,
    blurRadius: Float,
    dispersion: Boolean,
    onDarkChange: (Boolean) -> Unit,
    onNavigate: (LyraPage) -> Unit
) {
    val context = LocalContext.current
    PageColumn {
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            Text("A calmer way to type.", fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
            Text(
                "A native Android keyboard with a carefully tuned layout, offline typing tools and a real-time glass surface.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
            KeyboardMiniPreview(backdrop, dark, glassEnabled, blurRadius, dispersion)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) },
                    modifier = Modifier.weight(1f)
                ) { Text("Enable LYRA", fontSize = 12.sp) }
                OutlinedButton(
                    onClick = {
                        (context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
                            .showInputMethodPicker()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Choose keyboard", fontSize = 12.sp) }
            }
        }

        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Personalise", "Tweak the keyboard without digging through one long page.")
            SettingSwitch("Dark appearance", "Use LYRA's darker colour palette", dark, onDarkChange)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Keyboard layout", fontWeight = FontWeight.SemiBold)
                    Text("Key size, gaps and motion", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { onNavigate(LyraPage.KEYBOARD) }) { Text("Open") }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Liquid Glass engine", fontWeight = FontWeight.SemiBold)
                    Text("Blur, refraction and dispersion", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                OutlinedButton(onClick = { onNavigate(LyraPage.GLASS) }) { Text("Tune") }
            }
        }

        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Coming into LYRA", "Future modules are listed here, but are not active yet.")
            ComingSoon("Swipe typing", "Gesture-based word input")
            ComingSoon("Voice input", "On-device speech module")
            ComingSoon("Emoji studio", "A dedicated emoji and sticker panel")
        }
    }
}

@Composable
private fun KeyboardMiniPreview(
    backdrop: Backdrop,
    dark: Boolean,
    glassEnabled: Boolean,
    blurRadius: Float,
    dispersion: Boolean
) {
    val rows = listOf("qwertyuiop", "asdfghjkl", "⇧zxcvbnm⌫")
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(if (dark) Color(0xFF0D1626).copy(.34f) else Color(0xFFB9D0F4).copy(.28f))
            .padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("LYRA", "English", "•••").forEach { label ->
                Text(label, Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { key ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(34.dp)
                            .drawBackdrop(
                                backdrop = backdrop,
                                shape = { RoundedCornerShape(10.dp) },
                                effects = {
                                    if (glassEnabled) {
                                        vibrancy()
                                        blur((blurRadius * .45f).dp.toPx())
                                        lens(5.dp.toPx(), 12.dp.toPx(), chromaticAberration = dispersion)
                                    }
                                },
                                highlight = { Highlight.Plain.copy(alpha = .75f) },
                                onDrawSurface = {
                                    drawRect(if (dark) Color.White.copy(alpha = .13f) else Color.White.copy(alpha = .72f))
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(key.toString(), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("?123", ",", "English · ID", "↵").forEachIndexed { index, key ->
                Box(
                    Modifier
                        .weight(if (index == 2) 3f else 1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (index == 3) MaterialTheme.colorScheme.primary.copy(alpha = .84f) else if (dark) Color.White.copy(alpha = .15f) else Color.White.copy(alpha = .76f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(key, fontSize = 10.sp, color = if (index == 3) Color.White else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
private fun KeyboardPage(
    backdrop: Backdrop,
    dark: Boolean,
    glassEnabled: Boolean,
    blurRadius: Float,
    dispersion: Boolean
) {
    val context = LocalContext.current
    var keyHeight by remember { mutableFloatStateOf(LyraPreferences.keyHeight(context).toFloat()) }
    var keyGap by remember { mutableFloatStateOf(LyraPreferences.keyGap(context).toFloat()) }
    var keyCorner by remember { mutableFloatStateOf(LyraPreferences.keyCorner(context).toFloat()) }
    var motionSpeed by remember { mutableFloatStateOf(LyraPreferences.motionSpeed(context).toFloat()) }
    var keyAnimation by remember { mutableStateOf(LyraPreferences.keyAnimationEnabled(context)) }
    var numberRow by remember { mutableStateOf(LyraPreferences.numberRowEnabled(context)) }
    PageColumn {
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Live layout", "A quick visual sample of the keyboard surface.")
            KeyboardMiniPreview(backdrop, dark, glassEnabled, blurRadius, dispersion)
        }
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Key geometry", "Changes are saved and used by the keyboard.")
            SettingSlider("Key height", keyHeight, 40f..58f, "${keyHeight.toInt()} dp") {
                keyHeight = it
                LyraPreferences.setKeyHeight(context, it.toInt())
            }
            SettingSlider("Key spacing", keyGap, 2f..8f, "${keyGap.toInt()} dp") {
                keyGap = it
                LyraPreferences.setKeyGap(context, it.toInt())
            }
            SettingSlider("Corner radius", keyCorner, 4f..18f, "${keyCorner.toInt()} dp") {
                keyCorner = it
                LyraPreferences.setKeyCorner(context, it.toInt())
            }
            SettingSwitch("Number row", "Show 1–0 above the letters", numberRow) {
                numberRow = it
                LyraPreferences.setNumberRowEnabled(context, it)
            }
        }
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Motion & feedback", "Subtle spring feedback, never an overdone bounce.")
            SettingSwitch("Key press animation", "Scale and release animation for each pressed key", keyAnimation) {
                keyAnimation = it
                LyraPreferences.setKeyAnimationEnabled(context, it)
            }
            SettingSlider("Motion intensity", motionSpeed, 0f..100f, "${motionSpeed.toInt()}%") {
                motionSpeed = it
                LyraPreferences.setMotionSpeed(context, it.toInt())
            }
            Text("Animation follows the device's reduced-motion preference in a future accessibility pass.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun GlassPage(
    backdrop: Backdrop,
    dark: Boolean,
    enabled: Boolean,
    blur: Float,
    dispersion: Boolean,
    onGlassChange: (Boolean) -> Unit,
    onBlurChange: (Float) -> Unit,
    onDispersionChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    PageColumn {
        GlassPanel(backdrop, dark, enabled, blur, dispersion) {
            SectionHeading("Backdrop engine", "Powered by Kyant's original Backdrop Compose library.")
            SettingSwitch("Liquid Glass", "Enable live backdrop effects where supported", enabled, onGlassChange)
            SettingSlider("Backdrop blur", blur, 0f..80f, "${blur.toInt()} px", onBlurChange)
            SettingSwitch("Chromatic dispersion", "Separate colour at the refracted edge (API 33+)", dispersion, onDispersionChange)
        }
        GlassPanel(backdrop, dark, enabled, blur, dispersion) {
            SectionHeading("Capability notes", "The app keeps the Android 10 minimum.")
            CapabilityLine("Android 10–11", "Tinted translucent surface fallback")
            CapabilityLine("Android 12+", "Compose RenderEffect blur when supported")
            CapabilityLine("Android 13+", "RuntimeShader lens refraction and dispersion")
            Text(
                "Refraction is not simulated on unsupported devices. The screen falls back to a translucent, highlighted surface instead.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        GlassPanel(backdrop, dark, enabled, blur, dispersion) {
            SectionHeading("Keyboard window", "IME blur is a separate Android compositor feature.")
            Text(
                "When the device allows cross-window blur, LYRA also uses the system blur behind the keyboard. This does not pretend that the IME window is the same backdrop source as the settings screen.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Open display settings") }
        }
    }
}

@Composable
private fun TypingPage(
    backdrop: Backdrop,
    dark: Boolean,
    glassEnabled: Boolean,
    blurRadius: Float,
    dispersion: Boolean
) {
    val context = LocalContext.current
    var language by remember { mutableStateOf(LyraPreferences.language(context)) }
    var suggestions by remember { mutableStateOf(LyraPreferences.suggestionsEnabled(context)) }
    var autocorrect by remember { mutableStateOf(LyraPreferences.autocorrectEnabled(context)) }
    var haptics by remember { mutableStateOf(LyraPreferences.hapticsEnabled(context)) }
    var sound by remember { mutableStateOf(LyraPreferences.soundEnabled(context)) }
    PageColumn {
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Language", "Choose the offline starter dictionary.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = language == "id",
                    onClick = { language = "id"; LyraPreferences.setLanguage(context, "id") },
                    label = { Text("Bahasa Indonesia") }
                )
                FilterChip(
                    selected = language == "en",
                    onClick = { language = "en"; LyraPreferences.setLanguage(context, "en") },
                    label = { Text("English") }
                )
            }
        }
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Typing assistance", "All current suggestions stay on-device.")
            SettingSwitch("Word suggestions", "Local Indonesian and English starter lexicon", suggestions) {
                suggestions = it
                LyraPreferences.setSuggestionsEnabled(context, it)
            }
            SettingSwitch("Basic autocorrect", "Conservative local correction on space", autocorrect) {
                autocorrect = it
                LyraPreferences.setAutocorrectEnabled(context, it)
            }
        }
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Key feedback", "Use the device's native feedback services.")
            SettingSwitch("Haptic feedback", "Short system keyboard vibration", haptics) {
                haptics = it
                LyraPreferences.setHapticsEnabled(context, it)
            }
            SettingSwitch("Key sound", "Play the system key click", sound) {
                sound = it
                LyraPreferences.setSoundEnabled(context, it)
            }
        }
    }
}

@Composable
private fun InfoPage(
    backdrop: Backdrop,
    dark: Boolean,
    glassEnabled: Boolean,
    blurRadius: Float,
    dispersion: Boolean
) {
    val context = LocalContext.current
    val manager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.getSystemService(WindowManager::class.java) else null
    val crossWindow = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager?.isCrossWindowBlurEnabled == true
    val runtimeShader = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    PageColumn {
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Device diagnostics", "Capability snapshot for this device.")
            CapabilityLine("Android", "Android ${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}")
            CapabilityLine("Manufacturer", Build.MANUFACTURER.replaceFirstChar { it.uppercase() })
            CapabilityLine("Backdrop lens", if (runtimeShader) "RuntimeShader available" else "Fallback surface")
            CapabilityLine("System IME blur", if (crossWindow) "Enabled by system" else "Unavailable or disabled")
            CapabilityLine("App package", context.packageName)
        }
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Privacy", "LYRA is designed to keep typing local.")
            Text(
                "No account, no typed-text upload, and no online dictionary in the current build. Password fields continue to suppress suggestions and autocorrection.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("Clipboard access is not used by the current keyboard flow.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            SectionHeading("Future modules", "These entries are placeholders, not working controls.")
            ComingSoon("Swipe typing", "Gesture decoder")
            ComingSoon("Voice input", "Speech-to-text module")
            ComingSoon("Emoji & sticker panel", "Dedicated media drawer")
            ComingSoon("Custom themes", "Per-key and wallpaper-aware themes")
            ComingSoon("Downloadable language packs", "More offline dictionaries")
            ComingSoon("Cloud sync", "Optional encrypted preferences sync")
        }
        GlassPanel(backdrop, dark, glassEnabled, blurRadius, dispersion) {
            Text("LYRA Keyboard 2.0.0", fontWeight = FontWeight.Bold)
            Text("Built for Android 10 and newer.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            Text("Liquid Glass powered by Backdrop 2.0.1 · Apache-2.0", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
    }
}

@Composable
private fun GlassNavigation(
    backdrop: Backdrop,
    dark: Boolean,
    glassEnabled: Boolean,
    blurRadius: Float,
    dispersion: Boolean,
    selected: LyraPage,
    onSelect: (LyraPage) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(24.dp) },
                effects = {
                    if (glassEnabled) {
                        vibrancy()
                        blur(blurRadius.dp.toPx())
                        lens(8.dp.toPx(), 18.dp.toPx(), chromaticAberration = dispersion)
                    }
                },
                highlight = { Highlight.Ambient },
                onDrawSurface = { drawRect(if (dark) Color.White.copy(.12f) else Color.White.copy(.58f)) }
            )
            .padding(horizontal = 4.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        LyraPage.entries.forEach { item ->
            val active = selected == item
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = .16f) else Color.Transparent)
                    .clickable { onSelect(item) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(item.icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                Text(item.title, fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, description: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingSwitch(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SettingSlider(
    title: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(valueLabel, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(value = value.coerceIn(range), onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun CapabilityLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ComingSoon(title: String, description: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        OutlinedButton(onClick = {}, enabled = false) {
            Text("SOON", fontSize = 9.sp)
        }
    }
}
