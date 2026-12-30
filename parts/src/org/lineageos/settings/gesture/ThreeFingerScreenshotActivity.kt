/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.gesture

import android.content.Context
import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.lineageos.settings.R
import org.lineageos.settings.ui.ExpressiveFooter
import org.lineageos.settings.ui.ExpressiveGroup
import org.lineageos.settings.ui.ExpressiveScaffold
import org.lineageos.settings.ui.ExpressiveScreen
import org.lineageos.settings.ui.ExpressiveSwitchRow
import org.lineageos.settings.ui.ExpressiveTheme

class ThreeFingerScreenshotActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            var enabled by remember { mutableStateOf(isEnabled(context)) }

            val lifecycleOwner = this@ThreeFingerScreenshotActivity
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        enabled = isEnabled(context)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            ExpressiveTheme {
                ExpressiveScaffold(
                    title = stringResource(R.string.three_finger_screenshot_title),
                    onBack = { finish() },
                ) { padding ->
                    ExpressiveScreen(modifier = Modifier.padding(padding)) {
                        ExpressiveGroup(title = "") {
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(R.string.three_finger_screenshot_title),
                                    summaryText = stringResource(R.string.three_finger_screenshot_summary),
                                    isChecked = enabled,
                                    onChange = { checked ->
                                        enabled = checked
                                        setEnabled(context, checked)
                                    },
                                )
                            }
                        }
                        ExpressiveFooter(stringResource(R.string.three_finger_screenshot_footer))
                    }
                }
            }
        }
    }

    companion object {
        const val KEY_THREE_FINGER_GESTURE = "three_finger_gesture"

        fun isEnabled(context: Context): Boolean =
            Settings.System.getIntForUser(
                context.contentResolver,
                KEY_THREE_FINGER_GESTURE,
                0,
                UserHandle.USER_CURRENT,
            ) == 1

        fun setEnabled(context: Context, enabled: Boolean) {
            Settings.System.putIntForUser(
                context.contentResolver,
                KEY_THREE_FINGER_GESTURE,
                if (enabled) 1 else 0,
                UserHandle.USER_CURRENT,
            )
        }

        fun getSummary(context: Context): String =
            context.getString(
                if (isEnabled(context)) R.string.tile_on else R.string.tile_off,
            )
    }
}
