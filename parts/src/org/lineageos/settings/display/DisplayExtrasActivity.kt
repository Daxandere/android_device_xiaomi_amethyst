/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.lineageos.settings.R
import org.lineageos.settings.ui.ExpressiveDialog
import org.lineageos.settings.ui.ExpressiveFooter
import org.lineageos.settings.ui.ExpressiveGroup
import org.lineageos.settings.ui.ExpressiveNavRow
import org.lineageos.settings.ui.ExpressiveRow
import org.lineageos.settings.ui.ExpressiveScaffold
import org.lineageos.settings.ui.ExpressiveScreen
import org.lineageos.settings.ui.ExpressiveSwitchRow
import org.lineageos.settings.ui.ExpressiveTextButton
import org.lineageos.settings.ui.ExpressiveTheme

class DisplayExtrasActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            var threeFingerEnabled by remember { mutableStateOf(isThreeFingerEnabled(context)) }
            var edgeLightEnabled by remember { mutableStateOf(isEdgeLightEnabled(context)) }
            var dynamicBarEnabled by remember { mutableStateOf(isDynamicBarEnabled(context)) }
            var colorMode by remember { mutableStateOf(getEdgeLightColorMode(context)) }
            var customColor by remember { mutableIntStateOf(getEdgeLightCustomColor(context)) }
            var showColorModeDialog by remember { mutableStateOf(false) }
            var showCustomColorDialog by remember { mutableStateOf(false) }

            val lifecycleOwner = this@DisplayExtrasActivity
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        threeFingerEnabled = isThreeFingerEnabled(context)
                        edgeLightEnabled = isEdgeLightEnabled(context)
                        dynamicBarEnabled = isDynamicBarEnabled(context)
                        colorMode = getEdgeLightColorMode(context)
                        customColor = getEdgeLightCustomColor(context)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val colorModeEntries = stringArrayResource(R.array.edge_light_color_mode_entries)
            val colorModeValues = stringArrayResource(R.array.edge_light_color_mode_values)
            val selectedColorModeIndex = colorModeValues.indexOf(colorMode).let {
                if (it >= 0) it else 0
            }

            val customColorEntries = stringArrayResource(R.array.edge_light_custom_color_entries)
            val customColorIndex = CUSTOM_COLOR_VALUES.indexOf(customColor).let {
                if (it >= 0) it else 0
            }

            ExpressiveTheme {
                ExpressiveScaffold(
                    title = stringResource(R.string.display_extras_title),
                    onBack = { finish() },
                ) { padding ->
                    ExpressiveScreen(modifier = Modifier.padding(padding)) {
                        ExpressiveGroup(title = stringResource(R.string.gestures_category_title)) {
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(R.string.three_finger_screenshot_title),
                                    summaryText = stringResource(R.string.three_finger_screenshot_summary),
                                    isChecked = threeFingerEnabled,
                                    onChange = { enabled ->
                                        threeFingerEnabled = enabled
                                        setThreeFingerEnabled(context, enabled)
                                    },
                                )
                            }
                        }

                        ExpressiveGroup(title = stringResource(R.string.edge_light_category_title)) {
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(R.string.edge_light_title),
                                    summaryText = stringResource(R.string.edge_light_switch_summary),
                                    isChecked = edgeLightEnabled,
                                    onChange = { enabled ->
                                        edgeLightEnabled = enabled
                                        setEdgeLightEnabled(context, enabled)
                                    },
                                )
                            }
                            item {
                                ExpressiveRow(
                                    title = stringResource(R.string.edge_light_color_mode_title),
                                    summary = colorModeEntries.getOrElse(selectedColorModeIndex) {
                                        colorModeEntries[0]
                                    },
                                    enabled = edgeLightEnabled,
                                    onClick = { showColorModeDialog = true },
                                )
                            }
                            if (colorMode == COLOR_MODE_CUSTOM) {
                                item {
                                    ExpressiveRow(
                                        title = stringResource(R.string.edge_light_custom_color_title),
                                        summary = customColorEntries.getOrElse(customColorIndex) {
                                            customColorEntries[0]
                                        },
                                        enabled = edgeLightEnabled,
                                        onClick = { showCustomColorDialog = true },
                                        trailing = {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(ComposeColor(customColor)),
                                            )
                                        },
                                    )
                                }
                            }
                        }

                        ExpressiveGroup(title = stringResource(R.string.dynamic_bar_category_title)) {
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(R.string.dynamic_bar_title),
                                    summaryText = stringResource(R.string.dynamic_bar_summary),
                                    isChecked = dynamicBarEnabled,
                                    onChange = { enabled ->
                                        dynamicBarEnabled = enabled
                                        setDynamicBarEnabled(context, enabled)
                                    },
                                )
                            }
                            item {
                                ExpressiveNavRow(
                                    title = stringResource(R.string.dynamic_bar_configure_title),
                                    summary = stringResource(R.string.dynamic_bar_configure_summary),
                                    onClick = {
                                        context.startActivity(
                                            Intent(context, DynamicBarSettingsActivity::class.java),
                                        )
                                    },
                                )
                            }
                        }

                        ExpressiveFooter(stringResource(R.string.display_extras_footer))
                    }
                }

                if (showColorModeDialog) {
                    ExpressiveDialog(
                        onDismissRequest = { showColorModeDialog = false },
                        title = {
                            Text(
                                text = stringResource(R.string.edge_light_color_mode_title),
                                style = MaterialTheme.typography.headlineSmall,
                            )
                        },
                        text = {
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                colorModeEntries.forEachIndexed { index, label ->
                                    val value = colorModeValues.getOrElse(index) { COLOR_MODE_ACCENT }
                                    ExpressiveRow(
                                        title = label,
                                        onClick = {
                                            colorMode = value
                                            setEdgeLightColorMode(context, value)
                                            showColorModeDialog = false
                                        },
                                        trailing = {
                                            RadioButton(
                                                selected = colorMode == value,
                                                onClick = null,
                                            )
                                        },
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            ExpressiveTextButton(onClick = { showColorModeDialog = false }) {
                                Text(stringResource(android.R.string.cancel))
                            }
                        },
                    )
                }

                if (showCustomColorDialog) {
                    ExpressiveDialog(
                        onDismissRequest = { showCustomColorDialog = false },
                        title = {
                            Text(
                                text = stringResource(R.string.edge_light_custom_color_title),
                                style = MaterialTheme.typography.headlineSmall,
                            )
                        },
                        text = {
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                customColorEntries.forEachIndexed { index, label ->
                                    val colorInt = CUSTOM_COLOR_VALUES.getOrElse(index) { Color.WHITE }
                                    ExpressiveRow(
                                        title = label,
                                        onClick = {
                                            customColor = colorInt
                                            setEdgeLightCustomColor(context, colorInt)
                                            showCustomColorDialog = false
                                        },
                                        leading = {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(end = 4.dp),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(ComposeColor(colorInt)),
                                                )
                                                Spacer(Modifier.width(4.dp))
                                            }
                                        },
                                        trailing = {
                                            RadioButton(
                                                selected = customColor == colorInt,
                                                onClick = null,
                                            )
                                        },
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            ExpressiveTextButton(onClick = { showCustomColorDialog = false }) {
                                Text(stringResource(android.R.string.cancel))
                            }
                        },
                    )
                }
            }
        }
    }

    companion object {
        const val KEY_THREE_FINGER_GESTURE = "three_finger_gesture"
        const val KEY_EDGE_LIGHT_ENABLED = "edge_light_enabled"
        const val KEY_EDGE_LIGHT_COLOR_MODE = "edge_light_color_mode"
        const val KEY_EDGE_LIGHT_CUSTOM_COLOR = "edge_light_custom_color"
        const val KEY_DYNAMIC_BAR_ENABLED = "ax_dynamic_bar_enabled"

        private const val COLOR_MODE_ACCENT = "accent"
        private const val COLOR_MODE_CUSTOM = "custom"

        private val CUSTOM_COLOR_VALUES = intArrayOf(
            Color.WHITE,
            0xFF00E5FF.toInt(),
            0xFF2979FF.toInt(),
            0xFFAA00FF.toInt(),
            0xFF00E676.toInt(),
            0xFFFFAB00.toInt(),
            0xFFFF1744.toInt(),
        )

        fun isThreeFingerEnabled(context: Context): Boolean =
            Settings.System.getIntForUser(
                context.contentResolver,
                KEY_THREE_FINGER_GESTURE,
                0,
                UserHandle.USER_CURRENT,
            ) == 1

        fun setThreeFingerEnabled(context: Context, enabled: Boolean) {
            Settings.System.putIntForUser(
                context.contentResolver,
                KEY_THREE_FINGER_GESTURE,
                if (enabled) 1 else 0,
                UserHandle.USER_CURRENT,
            )
        }

        fun isEdgeLightEnabled(context: Context): Boolean =
            Settings.System.getIntForUser(
                context.contentResolver,
                KEY_EDGE_LIGHT_ENABLED,
                0,
                UserHandle.USER_CURRENT,
            ) != 0

        fun setEdgeLightEnabled(context: Context, enabled: Boolean) {
            Settings.System.putIntForUser(
                context.contentResolver,
                KEY_EDGE_LIGHT_ENABLED,
                if (enabled) 1 else 0,
                UserHandle.USER_CURRENT,
            )
        }

        fun getEdgeLightColorMode(context: Context): String =
            Settings.System.getStringForUser(
                context.contentResolver,
                KEY_EDGE_LIGHT_COLOR_MODE,
                UserHandle.USER_CURRENT,
            ) ?: COLOR_MODE_ACCENT

        fun setEdgeLightColorMode(context: Context, mode: String) {
            Settings.System.putStringForUser(
                context.contentResolver,
                KEY_EDGE_LIGHT_COLOR_MODE,
                mode,
                UserHandle.USER_CURRENT,
            )
        }

        fun getEdgeLightCustomColor(context: Context): Int =
            Settings.System.getIntForUser(
                context.contentResolver,
                KEY_EDGE_LIGHT_CUSTOM_COLOR,
                Color.WHITE,
                UserHandle.USER_CURRENT,
            )

        fun setEdgeLightCustomColor(context: Context, color: Int) {
            Settings.System.putIntForUser(
                context.contentResolver,
                KEY_EDGE_LIGHT_CUSTOM_COLOR,
                color,
                UserHandle.USER_CURRENT,
            )
        }

        fun isDynamicBarEnabled(context: Context): Boolean =
            Settings.Secure.getIntForUser(
                context.contentResolver,
                KEY_DYNAMIC_BAR_ENABLED,
                0,
                UserHandle.USER_CURRENT,
            ) == 1

        fun setDynamicBarEnabled(context: Context, enabled: Boolean) {
            Settings.Secure.putIntForUser(
                context.contentResolver,
                KEY_DYNAMIC_BAR_ENABLED,
                if (enabled) 1 else 0,
                UserHandle.USER_CURRENT,
            )
        }

        fun getSummary(context: Context): String {
            val active = mutableListOf<String>()
            if (isThreeFingerEnabled(context)) {
                active += context.getString(R.string.three_finger_screenshot_title)
            }
            if (isEdgeLightEnabled(context)) {
                active += context.getString(R.string.edge_light_title)
            }
            if (isDynamicBarEnabled(context)) {
                active += context.getString(R.string.dynamic_bar_title)
            }
            return if (active.isEmpty()) {
                context.getString(R.string.display_extras_summary_none)
            } else {
                active.joinToString(" · ")
            }
        }
    }
}
