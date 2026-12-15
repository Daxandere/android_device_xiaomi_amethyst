/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.display

import android.content.Context
import android.os.Bundle
import android.os.UserHandle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import org.lineageos.settings.R
import org.lineageos.settings.ui.ExpressiveFooter
import org.lineageos.settings.ui.ExpressiveGroup
import org.lineageos.settings.ui.ExpressiveRow
import org.lineageos.settings.ui.ExpressiveScaffold
import org.lineageos.settings.ui.ExpressiveScreen
import org.lineageos.settings.ui.ExpressiveTheme

class ScreenOffAnimationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val entries = stringArrayResource(R.array.screen_off_animation_entries)
            var selected by remember { mutableIntStateOf(getMode(context)) }

            ExpressiveTheme {
                ExpressiveScaffold(
                    title = stringResource(R.string.screen_off_animation_title),
                    onBack = { finish() },
                ) { padding ->
                    ExpressiveScreen(modifier = Modifier.padding(padding)) {
                        ExpressiveGroup(title = "") {
                            entries.forEachIndexed { index, label ->
                                item {
                                    ExpressiveRow(
                                        title = label,
                                        onClick = {
                                            selected = index
                                            setMode(context, index)
                                        },
                                        trailing = {
                                            RadioButton(
                                                selected = selected == index,
                                                onClick = null,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                        ExpressiveFooter(stringResource(R.string.screen_off_animation_footer))
                    }
                }
            }
        }
    }

    companion object {
        const val KEY_SCREEN_OFF_ANIMATION = "screen_off_animation"

        fun getMode(context: Context): Int =
            Settings.System.getIntForUser(
                context.contentResolver,
                KEY_SCREEN_OFF_ANIMATION,
                0,
                UserHandle.USER_CURRENT,
            )

        fun setMode(context: Context, mode: Int) {
            Settings.System.putIntForUser(
                context.contentResolver,
                KEY_SCREEN_OFF_ANIMATION,
                mode,
                UserHandle.USER_CURRENT,
            )
        }

        fun getSummary(context: Context): String {
            val entries = context.resources.getStringArray(R.array.screen_off_animation_entries)
            val mode = getMode(context)
            return entries.getOrElse(mode) { entries[0] }
        }
    }
}
