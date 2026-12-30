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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.json.JSONArray
import org.lineageos.settings.R
import org.lineageos.settings.ui.ExpressiveDialog
import org.lineageos.settings.ui.ExpressiveFooter
import org.lineageos.settings.ui.ExpressiveGroup
import org.lineageos.settings.ui.ExpressiveRow
import org.lineageos.settings.ui.ExpressiveScaffold
import org.lineageos.settings.ui.ExpressiveScreen
import org.lineageos.settings.ui.ExpressiveSwitchRow
import org.lineageos.settings.ui.ExpressiveTextButton
import org.lineageos.settings.ui.ExpressiveTheme

class DynamicBarSettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            var enabled by remember { mutableStateOf(isEnabled(context)) }
            var centerIsland by remember { mutableStateOf(isCenterIsland(context)) }
            var keyguardEnabled by remember { mutableStateOf(isKeyguardEnabled(context)) }
            var compactNotifications by remember {
                mutableStateOf(isCompactNotificationsEnabled(context))
            }
            var hapticsEnabled by remember { mutableStateOf(isHapticsEnabled(context)) }
            var chipMorphEnabled by remember { mutableStateOf(isChipMorphEnabled(context)) }
            var cardStyle by remember { mutableIntStateOf(getCardStyle(context)) }
            var lyricsEnabled by remember { mutableStateOf(isLyricsEnabled(context)) }
            var lyricsLanguage by remember { mutableIntStateOf(getLyricsLanguage(context)) }
            var lyricsOnlineTranslation by remember {
                mutableStateOf(isLyricsOnlineTranslationEnabled(context))
            }
            var lyricsKeepScreenOn by remember {
                mutableStateOf(isLyricsKeepScreenOnEnabled(context))
            }
            var disabledEvents by remember { mutableStateOf(getDisabledEventTypes(context)) }

            var showCardStyleDialog by remember { mutableStateOf(false) }
            var showLyricsLanguageDialog by remember { mutableStateOf(false) }

            val lifecycleOwner = this@DynamicBarSettingsActivity
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        enabled = isEnabled(context)
                        centerIsland = isCenterIsland(context)
                        keyguardEnabled = isKeyguardEnabled(context)
                        compactNotifications = isCompactNotificationsEnabled(context)
                        hapticsEnabled = isHapticsEnabled(context)
                        chipMorphEnabled = isChipMorphEnabled(context)
                        cardStyle = getCardStyle(context)
                        lyricsEnabled = isLyricsEnabled(context)
                        lyricsLanguage = getLyricsLanguage(context)
                        lyricsOnlineTranslation = isLyricsOnlineTranslationEnabled(context)
                        lyricsKeepScreenOn = isLyricsKeepScreenOnEnabled(context)
                        disabledEvents = getDisabledEventTypes(context)
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val cardStyleEntries = stringArrayResource(R.array.dynamic_bar_card_style_entries)
            val cardStyleIndex = cardStyle.takeIf { it in cardStyleEntries.indices } ?: 0

            val lyricsLanguageEntries =
                stringArrayResource(R.array.dynamic_bar_lyrics_language_entries)
            val lyricsLanguageIndex =
                lyricsLanguage.takeIf { it in lyricsLanguageEntries.indices } ?: 0

            val lyricsControlsEnabled = enabled && lyricsEnabled

            ExpressiveTheme {
                ExpressiveScaffold(
                    title = stringResource(R.string.dynamic_bar_title),
                    onBack = { finish() },
                ) { padding ->
                    ExpressiveScreen(modifier = Modifier.padding(padding)) {
                        ExpressiveGroup(
                            title = stringResource(R.string.dynamic_bar_general_category),
                        ) {
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(R.string.dynamic_bar_title),
                                    summaryText = stringResource(R.string.dynamic_bar_summary),
                                    isChecked = enabled,
                                    onChange = { checked ->
                                        enabled = checked
                                        setEnabled(context, checked)
                                    },
                                )
                            }
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(
                                        R.string.dynamic_bar_center_island_title,
                                    ),
                                    summaryText = stringResource(
                                        R.string.dynamic_bar_center_island_summary,
                                    ),
                                    isChecked = centerIsland,
                                    isEnabled = enabled,
                                    onChange = { checked ->
                                        centerIsland = checked
                                        setCenterIsland(context, checked)
                                    },
                                )
                            }
                        }

                        ExpressiveGroup(
                            title = stringResource(R.string.dynamic_bar_behavior_category),
                        ) {
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(
                                        R.string.dynamic_bar_keyguard_title,
                                    ),
                                    summaryText = stringResource(
                                        R.string.dynamic_bar_keyguard_summary,
                                    ),
                                    isChecked = keyguardEnabled,
                                    isEnabled = enabled,
                                    onChange = { checked ->
                                        keyguardEnabled = checked
                                        setKeyguardEnabled(context, checked)
                                    },
                                )
                            }
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(
                                        R.string.dynamic_bar_compact_notifications_title,
                                    ),
                                    summaryText = stringResource(
                                        R.string.dynamic_bar_compact_notifications_summary,
                                    ),
                                    isChecked = compactNotifications,
                                    isEnabled = enabled,
                                    onChange = { checked ->
                                        compactNotifications = checked
                                        setCompactNotificationsEnabled(context, checked)
                                    },
                                )
                            }
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(
                                        R.string.dynamic_bar_haptics_title,
                                    ),
                                    summaryText = stringResource(
                                        R.string.dynamic_bar_haptics_summary,
                                    ),
                                    isChecked = hapticsEnabled,
                                    isEnabled = enabled,
                                    onChange = { checked ->
                                        hapticsEnabled = checked
                                        setHapticsEnabled(context, checked)
                                    },
                                )
                            }
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(
                                        R.string.dynamic_bar_chip_morph_title,
                                    ),
                                    summaryText = stringResource(
                                        R.string.dynamic_bar_chip_morph_summary,
                                    ),
                                    isChecked = chipMorphEnabled,
                                    isEnabled = enabled,
                                    onChange = { checked ->
                                        chipMorphEnabled = checked
                                        setChipMorphEnabled(context, checked)
                                    },
                                )
                            }
                            item {
                                ExpressiveRow(
                                    title = stringResource(
                                        R.string.dynamic_bar_card_style_title,
                                    ),
                                    summary = cardStyleEntries[cardStyleIndex],
                                    enabled = enabled,
                                    onClick = { showCardStyleDialog = true },
                                )
                            }
                        }

                        ExpressiveGroup(
                            title = stringResource(R.string.dynamic_bar_lyrics_category),
                        ) {
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(R.string.dynamic_bar_lyrics_title),
                                    summaryText = stringResource(
                                        R.string.dynamic_bar_lyrics_summary,
                                    ),
                                    isChecked = lyricsEnabled,
                                    isEnabled = enabled,
                                    onChange = { checked ->
                                        lyricsEnabled = checked
                                        setLyricsEnabled(context, checked)
                                    },
                                )
                            }
                            item {
                                ExpressiveRow(
                                    title = stringResource(
                                        R.string.dynamic_bar_lyrics_language_title,
                                    ),
                                    summary = lyricsLanguageEntries[lyricsLanguageIndex],
                                    enabled = lyricsControlsEnabled,
                                    onClick = { showLyricsLanguageDialog = true },
                                )
                            }
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(
                                        R.string.dynamic_bar_lyrics_online_translation_title,
                                    ),
                                    summaryText = stringResource(
                                        R.string.dynamic_bar_lyrics_online_translation_summary,
                                    ),
                                    isChecked = lyricsOnlineTranslation,
                                    isEnabled = lyricsControlsEnabled,
                                    onChange = { checked ->
                                        lyricsOnlineTranslation = checked
                                        setLyricsOnlineTranslationEnabled(context, checked)
                                    },
                                )
                            }
                            item {
                                ExpressiveSwitchRow(
                                    titleText = stringResource(
                                        R.string.dynamic_bar_lyrics_keep_screen_on_title,
                                    ),
                                    summaryText = stringResource(
                                        R.string.dynamic_bar_lyrics_keep_screen_on_summary,
                                    ),
                                    isChecked = lyricsKeepScreenOn,
                                    isEnabled = lyricsControlsEnabled,
                                    onChange = { checked ->
                                        lyricsKeepScreenOn = checked
                                        setLyricsKeepScreenOnEnabled(context, checked)
                                    },
                                )
                            }
                        }

                        ExpressiveGroup(
                            title = stringResource(R.string.dynamic_bar_events_category),
                        ) {
                            EVENT_ITEMS.forEach { eventItem ->
                                val isEventActive = eventItem.id !in disabledEvents
                                item {
                                    ExpressiveSwitchRow(
                                        titleText = stringResource(eventItem.titleRes),
                                        summaryText = stringResource(eventItem.summaryRes),
                                        isChecked = isEventActive,
                                        isEnabled = enabled,
                                        onChange = { checked ->
                                            disabledEvents = setEventTypeEnabled(
                                                context,
                                                eventItem.id,
                                                checked,
                                            )
                                        },
                                    )
                                }
                            }
                        }

                        ExpressiveFooter(stringResource(R.string.dynamic_bar_settings_footer))
                    }
                }

                if (showCardStyleDialog && enabled) {
                    ExpressiveDialog(
                        onDismissRequest = { showCardStyleDialog = false },
                        title = {
                            Text(
                                text = stringResource(R.string.dynamic_bar_card_style_title),
                                style = MaterialTheme.typography.headlineSmall,
                            )
                        },
                        text = {
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                cardStyleEntries.forEachIndexed { index, label ->
                                    ExpressiveRow(
                                        title = label,
                                        onClick = {
                                            cardStyle = index
                                            setCardStyle(context, index)
                                            showCardStyleDialog = false
                                        },
                                        trailing = {
                                            RadioButton(
                                                selected = cardStyleIndex == index,
                                                onClick = null,
                                            )
                                        },
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            ExpressiveTextButton(onClick = { showCardStyleDialog = false }) {
                                Text(stringResource(android.R.string.cancel))
                            }
                        },
                    )
                }

                if (showLyricsLanguageDialog && lyricsControlsEnabled) {
                    ExpressiveDialog(
                        onDismissRequest = { showLyricsLanguageDialog = false },
                        title = {
                            Text(
                                text = stringResource(R.string.dynamic_bar_lyrics_language_title),
                                style = MaterialTheme.typography.headlineSmall,
                            )
                        },
                        text = {
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                lyricsLanguageEntries.forEachIndexed { index, label ->
                                    ExpressiveRow(
                                        title = label,
                                        onClick = {
                                            lyricsLanguage = index
                                            setLyricsLanguage(context, index)
                                            showLyricsLanguageDialog = false
                                        },
                                        trailing = {
                                            RadioButton(
                                                selected = lyricsLanguageIndex == index,
                                                onClick = null,
                                            )
                                        },
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            ExpressiveTextButton(onClick = { showLyricsLanguageDialog = false }) {
                                Text(stringResource(android.R.string.cancel))
                            }
                        },
                    )
                }
            }
        }
    }

    private data class EventItem(
        val id: String,
        val titleRes: Int,
        val summaryRes: Int,
    )

    companion object {
        const val KEY_ENABLED = "ax_dynamic_bar_enabled"
        const val KEY_CENTER_ISLAND = "ax_dynamic_bar_center_island"
        const val KEY_KEYGUARD_ENABLED = "ax_dynamic_bar_keyguard_enabled"
        const val KEY_COMPACT_NOTIFICATIONS = "ax_dynamic_bar_compact_notifications"
        const val KEY_HAPTICS = "ax_dynamic_bar_haptics"
        const val KEY_CHIP_MORPH = "ax_dynamic_bar_chip_morph"
        const val KEY_CARD_STYLE = "ax_dynamic_bar_card_style"
        const val KEY_LYRICS = "ax_dynamic_bar_lyrics"
        const val KEY_LYRICS_LANGUAGE = "ax_dynamic_bar_lyrics_language"
        const val KEY_LYRICS_ONLINE_TRANSLATION = "ax_dynamic_bar_lyrics_online_translation"
        const val KEY_LYRICS_KEEP_SCREEN_ON = "ax_dynamic_bar_lyrics_keep_screen_on"
        const val KEY_EVENTS = "ax_dynamic_bar_events"

        private val EVENT_ITEMS = listOf(
            EventItem(
                "call",
                R.string.dynamic_bar_event_call_title,
                R.string.dynamic_bar_event_call_summary,
            ),
            EventItem(
                "media",
                R.string.dynamic_bar_event_media_title,
                R.string.dynamic_bar_event_media_summary,
            ),
            EventItem(
                "now_playing",
                R.string.dynamic_bar_event_now_playing_title,
                R.string.dynamic_bar_event_now_playing_summary,
            ),
            EventItem(
                "notification",
                R.string.dynamic_bar_event_notification_title,
                R.string.dynamic_bar_event_notification_summary,
            ),
            EventItem(
                "promoted_ongoing",
                R.string.dynamic_bar_event_promoted_ongoing_title,
                R.string.dynamic_bar_event_promoted_ongoing_summary,
            ),
            EventItem(
                "audio_recording",
                R.string.dynamic_bar_event_audio_recording_title,
                R.string.dynamic_bar_event_audio_recording_summary,
            ),
            EventItem(
                "timer",
                R.string.dynamic_bar_event_timer_title,
                R.string.dynamic_bar_event_timer_summary,
            ),
            EventItem(
                "stopwatch",
                R.string.dynamic_bar_event_stopwatch_title,
                R.string.dynamic_bar_event_stopwatch_summary,
            ),
            EventItem(
                "alarm",
                R.string.dynamic_bar_event_alarm_title,
                R.string.dynamic_bar_event_alarm_summary,
            ),
            EventItem(
                "charging",
                R.string.dynamic_bar_event_charging_title,
                R.string.dynamic_bar_event_charging_summary,
            ),
            EventItem(
                "bluetooth",
                R.string.dynamic_bar_event_bluetooth_title,
                R.string.dynamic_bar_event_bluetooth_summary,
            ),
            EventItem(
                "hotspot",
                R.string.dynamic_bar_event_hotspot_title,
                R.string.dynamic_bar_event_hotspot_summary,
            ),
            EventItem(
                "vpn",
                R.string.dynamic_bar_event_vpn_title,
                R.string.dynamic_bar_event_vpn_summary,
            ),
            EventItem(
                "ringer",
                R.string.dynamic_bar_event_ringer_title,
                R.string.dynamic_bar_event_ringer_summary,
            ),
            EventItem(
                "torch",
                R.string.dynamic_bar_event_torch_title,
                R.string.dynamic_bar_event_torch_summary,
            ),
            EventItem(
                "biometric_unlock",
                R.string.dynamic_bar_event_biometric_unlock_title,
                R.string.dynamic_bar_event_biometric_unlock_summary,
            ),
            EventItem(
                "clipboard",
                R.string.dynamic_bar_event_clipboard_title,
                R.string.dynamic_bar_event_clipboard_summary,
            ),
            EventItem(
                "sports",
                R.string.dynamic_bar_event_sports_title,
                R.string.dynamic_bar_event_sports_summary,
            ),
            EventItem(
                "app_switch",
                R.string.dynamic_bar_event_app_switch_title,
                R.string.dynamic_bar_event_app_switch_summary,
            ),
            EventItem(
                "aosp_chip",
                R.string.dynamic_bar_event_aosp_chip_title,
                R.string.dynamic_bar_event_aosp_chip_summary,
            ),
        )

        private fun getSecureBoolean(context: Context, key: String, defaultInt: Int): Boolean =
            Settings.Secure.getIntForUser(
                context.contentResolver,
                key,
                defaultInt,
                UserHandle.USER_CURRENT,
            ) == 1

        private fun putSecureBoolean(context: Context, key: String, enabled: Boolean) {
            Settings.Secure.putIntForUser(
                context.contentResolver,
                key,
                if (enabled) 1 else 0,
                UserHandle.USER_CURRENT,
            )
        }

        private fun getSecureInt(context: Context, key: String, defaultInt: Int): Int =
            Settings.Secure.getIntForUser(
                context.contentResolver,
                key,
                defaultInt,
                UserHandle.USER_CURRENT,
            )

        private fun putSecureInt(context: Context, key: String, value: Int) {
            Settings.Secure.putIntForUser(
                context.contentResolver,
                key,
                value,
                UserHandle.USER_CURRENT,
            )
        }

        fun isEnabled(context: Context): Boolean = getSecureBoolean(context, KEY_ENABLED, 0)
        fun setEnabled(context: Context, enabled: Boolean) =
            putSecureBoolean(context, KEY_ENABLED, enabled)

        fun isCenterIsland(context: Context): Boolean =
            getSecureBoolean(context, KEY_CENTER_ISLAND, 0)

        fun setCenterIsland(context: Context, enabled: Boolean) =
            putSecureBoolean(context, KEY_CENTER_ISLAND, enabled)

        fun isKeyguardEnabled(context: Context): Boolean =
            getSecureBoolean(context, KEY_KEYGUARD_ENABLED, 1)

        fun setKeyguardEnabled(context: Context, enabled: Boolean) =
            putSecureBoolean(context, KEY_KEYGUARD_ENABLED, enabled)

        fun isCompactNotificationsEnabled(context: Context): Boolean =
            getSecureBoolean(context, KEY_COMPACT_NOTIFICATIONS, 1)

        fun setCompactNotificationsEnabled(context: Context, enabled: Boolean) =
            putSecureBoolean(context, KEY_COMPACT_NOTIFICATIONS, enabled)

        fun isHapticsEnabled(context: Context): Boolean = getSecureBoolean(context, KEY_HAPTICS, 1)
        fun setHapticsEnabled(context: Context, enabled: Boolean) =
            putSecureBoolean(context, KEY_HAPTICS, enabled)

        fun isChipMorphEnabled(context: Context): Boolean =
            getSecureBoolean(context, KEY_CHIP_MORPH, 1)

        fun setChipMorphEnabled(context: Context, enabled: Boolean) =
            putSecureBoolean(context, KEY_CHIP_MORPH, enabled)

        fun getCardStyle(context: Context): Int = getSecureInt(context, KEY_CARD_STYLE, 0)
        fun setCardStyle(context: Context, style: Int) =
            putSecureInt(context, KEY_CARD_STYLE, style)

        fun isLyricsEnabled(context: Context): Boolean = getSecureBoolean(context, KEY_LYRICS, 1)
        fun setLyricsEnabled(context: Context, enabled: Boolean) =
            putSecureBoolean(context, KEY_LYRICS, enabled)

        fun getLyricsLanguage(context: Context): Int = getSecureInt(context, KEY_LYRICS_LANGUAGE, 0)
        fun setLyricsLanguage(context: Context, language: Int) =
            putSecureInt(context, KEY_LYRICS_LANGUAGE, language)

        fun isLyricsOnlineTranslationEnabled(context: Context): Boolean =
            getSecureBoolean(context, KEY_LYRICS_ONLINE_TRANSLATION, 0)

        fun setLyricsOnlineTranslationEnabled(context: Context, enabled: Boolean) =
            putSecureBoolean(context, KEY_LYRICS_ONLINE_TRANSLATION, enabled)

        fun isLyricsKeepScreenOnEnabled(context: Context): Boolean =
            getSecureBoolean(context, KEY_LYRICS_KEEP_SCREEN_ON, 0)

        fun setLyricsKeepScreenOnEnabled(context: Context, enabled: Boolean) =
            putSecureBoolean(context, KEY_LYRICS_KEEP_SCREEN_ON, enabled)

        fun getDisabledEventTypes(context: Context): Set<String> {
            val raw = Settings.Secure.getStringForUser(
                context.contentResolver,
                KEY_EVENTS,
                UserHandle.USER_CURRENT,
            ).orEmpty()
            if (raw.isBlank()) return emptySet()
            return try {
                val arr = JSONArray(raw)
                buildSet {
                    for (i in 0 until arr.length()) {
                        if (!arr.isNull(i)) {
                            val value = arr.optString(i, "").trim()
                            if (value.isNotEmpty()) add(value)
                        }
                    }
                }
            } catch (_: Exception) {
                emptySet()
            }
        }

        fun setEventTypeEnabled(
            context: Context,
            typeId: String,
            enabled: Boolean,
        ): Set<String> {
            val current = getDisabledEventTypes(context)
            val updated = if (enabled) current - typeId else current + typeId
            val json = if (updated.isEmpty()) {
                "[]"
            } else {
                JSONArray().apply {
                    updated.forEach { put(it) }
                }.toString()
            }
            Settings.Secure.putStringForUser(
                context.contentResolver,
                KEY_EVENTS,
                json,
                UserHandle.USER_CURRENT,
            )
            return updated
        }

        fun getSummary(context: Context): String {
            if (!isEnabled(context)) {
                return context.getString(R.string.tile_off)
            }
            val onLabel = context.getString(R.string.tile_on)
            return if (isCenterIsland(context)) {
                val islandLabel = context.getString(R.string.dynamic_bar_center_island_title)
                "$onLabel · $islandLabel"
            } else {
                onLabel
            }
        }
    }
}
