/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import org.lineageos.settings.charge.ChargeBoostUtils
import org.lineageos.settings.display.DisplayExtrasActivity
import org.lineageos.settings.display.DynamicBarSettingsActivity
import org.lineageos.settings.display.ScreenOffAnimationActivity
import org.lineageos.settings.gesture.ThreeFingerScreenshotActivity
import org.lineageos.settings.saturation.SaturationUtils
import org.lineageos.settings.thermal.ThermalUtils

/**
 * Live subtitles for the Parts entries in Settings. Settings calls the method named by the first
 * path segment of the `com.android.settings.summary_uri` meta-data and shows the returned
 * `com.android.settings.summary` instead of the static summary.
 */
class SummaryProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        val context = context ?: return null
        val summary = when (method) {
            METHOD_THERMAL -> context.getString(
                if (ThermalUtils.getInstance(context).enabled) R.string.tile_on else R.string.tile_off
            )
            METHOD_CHARGE_BOOST -> context.getString(
                if (ChargeBoostUtils.isSupported() && ChargeBoostUtils.isEnabled(context)) {
                    R.string.tile_on
                } else {
                    R.string.tile_off
                }
            )
            METHOD_SATURATION -> "${SaturationUtils.get(context)}%"
            METHOD_SCREEN_OFF_ANIMATION -> ScreenOffAnimationActivity.getSummary(context)
            METHOD_DISPLAY_EXTRAS -> DisplayExtrasActivity.getSummary(context)
            METHOD_DYNAMIC_BAR -> DynamicBarSettingsActivity.getSummary(context)
            METHOD_THREE_FINGER -> ThreeFingerScreenshotActivity.getSummary(context)
            else -> return null
        }
        return Bundle().apply { putString(KEY_SUMMARY, summary) }
    }

    override fun query(
        uri: Uri, projection: Array<String>?, selection: String?,
        selectionArgs: Array<String>?, sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0

    override fun update(
        uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?
    ): Int = 0

    companion object {
        private const val KEY_SUMMARY = "com.android.settings.summary"
        private const val METHOD_THERMAL = "thermalSummary"
        private const val METHOD_SATURATION = "saturationSummary"
        private const val METHOD_CHARGE_BOOST = "chargeBoostSummary"
        private const val METHOD_SCREEN_OFF_ANIMATION = "screenOffAnimationSummary"
        private const val METHOD_DISPLAY_EXTRAS = "displayExtrasSummary"
        private const val METHOD_DYNAMIC_BAR = "dynamicBarSummary"
        private const val METHOD_THREE_FINGER = "threeFingerSummary"
    }
}
