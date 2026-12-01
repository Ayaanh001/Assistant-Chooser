package com.hussain.assistantchooser.settings

import android.content.Context
import com.hussain.assistantchooser.core.AppFilterMode
import com.hussain.assistantchooser.core.KEY_ACTIVE_CUSTOM_LIST_ID
import com.hussain.assistantchooser.core.KEY_APP_FILTER_MODE
import com.hussain.assistantchooser.core.KEY_CLOSE_AFTER_LAUNCH
import com.hussain.assistantchooser.core.KEY_CUSTOM_APPS
import com.hussain.assistantchooser.core.KEY_CUSTOM_APP_LISTS
import com.hussain.assistantchooser.core.KEY_FIRST_LAUNCH
import com.hussain.assistantchooser.core.KEY_OPEN_APP
import com.hussain.assistantchooser.core.KEY_OVERLAY_SOURCE
import com.hussain.assistantchooser.core.KEY_OVERLAY_HEADER_BUTTON
import com.hussain.assistantchooser.core.KEY_OVERLAY_HEADER_BUTTON_LONG_PRESS
import com.hussain.assistantchooser.core.KEY_OVERLAY_THIRD_BUTTON
import com.hussain.assistantchooser.core.KEY_OVERLAY_THIRD_BUTTON_LONG_PRESS
import com.hussain.assistantchooser.core.KEY_SHOW_APP_NAME
import com.hussain.assistantchooser.core.KEY_SHOW_OVERLAY_SWITCH
import com.hussain.assistantchooser.core.KEY_SHOW_PACKAGE_NAME
import com.hussain.assistantchooser.core.KEY_SWIPE_TO_CHANGE_LIST
import com.hussain.assistantchooser.core.KEY_THEMED_ICONS
import com.hussain.assistantchooser.core.KEY_THEME_MODE
import com.hussain.assistantchooser.core.KEY_TILE_OPEN_OVERLAY
import com.hussain.assistantchooser.core.KEY_USE_SYSTEM_FONT
import com.hussain.assistantchooser.core.OverlayHeaderButtonAction
import com.hussain.assistantchooser.core.OverlaySource
import com.hussain.assistantchooser.core.OverlayThirdButtonAction
import com.hussain.assistantchooser.core.KEY_OVERLAY_GRID_COLUMNS
import com.hussain.assistantchooser.core.KEY_OVERLAY_ICON_SIZE
import com.hussain.assistantchooser.core.getTextSizeKey
import com.hussain.assistantchooser.core.OverlayIconSize
import com.hussain.assistantchooser.core.PREFS_NAME
import com.hussain.assistantchooser.core.ThemeMode
import com.hussain.assistantchooser.core.ThemedIconMode
import org.json.JSONArray
import org.json.JSONObject

object BackupUtils {

    private const val BACKUP_IDENTIFIER = "assistant_chooser_backup_id"
    private const val APP_ID_VALUE = "com.hussain.assistantchooser"

    fun createExportJson(
        context: Context,
        exportCustomApps: Boolean,
        exportSettings: Boolean
    ): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val root = JSONObject()

        // App identifier to prevent importing files from other apps
        root.put(BACKUP_IDENTIFIER, APP_ID_VALUE)

        if (exportCustomApps) {
            val customAppListsStr = prefs.getString(KEY_CUSTOM_APP_LISTS, null)
            if (customAppListsStr != null) {
                root.put(KEY_CUSTOM_APP_LISTS, JSONArray(customAppListsStr))
            }
            
            val activeListId = prefs.getString(KEY_ACTIVE_CUSTOM_LIST_ID, null)
            if (activeListId != null) {
                root.put(KEY_ACTIVE_CUSTOM_LIST_ID, activeListId)
            }
            
            // Still export the old one for backward compatibility if needed, or if it exists
            val customApps = prefs.getStringSet(KEY_CUSTOM_APPS, emptySet()) ?: emptySet()
            if (customApps.isNotEmpty()) {
                root.put(KEY_CUSTOM_APPS, JSONArray(customApps.toList()))
            }
        }

        if (exportSettings) {
            val appSettings = JSONObject().apply {
                put(KEY_OPEN_APP, prefs.getBoolean(KEY_OPEN_APP, false))
                put(KEY_CLOSE_AFTER_LAUNCH, prefs.getBoolean(KEY_CLOSE_AFTER_LAUNCH, true))
                put(KEY_SHOW_PACKAGE_NAME, prefs.getBoolean(KEY_SHOW_PACKAGE_NAME, true))
                put(KEY_SHOW_APP_NAME, prefs.getBoolean(KEY_SHOW_APP_NAME, true))
                put(KEY_THEMED_ICONS, prefs.getString(KEY_THEMED_ICONS, ThemedIconMode.OFF.name))
                put(KEY_TILE_OPEN_OVERLAY, prefs.getBoolean(KEY_TILE_OPEN_OVERLAY, true))
                put(KEY_SWIPE_TO_CHANGE_LIST, prefs.getBoolean(KEY_SWIPE_TO_CHANGE_LIST, true))
                put(KEY_SHOW_OVERLAY_SWITCH, prefs.getBoolean(KEY_SHOW_OVERLAY_SWITCH, true))
                put(KEY_OVERLAY_HEADER_BUTTON, prefs.getString(KEY_OVERLAY_HEADER_BUTTON, OverlayHeaderButtonAction.APP.name))
                put(KEY_OVERLAY_HEADER_BUTTON_LONG_PRESS, prefs.getString(KEY_OVERLAY_HEADER_BUTTON_LONG_PRESS, OverlayHeaderButtonAction.SETTINGS.name))
                put(KEY_OVERLAY_GRID_COLUMNS, prefs.getInt(KEY_OVERLAY_GRID_COLUMNS, 4))
                put(KEY_OVERLAY_ICON_SIZE, prefs.getString(KEY_OVERLAY_ICON_SIZE, OverlayIconSize.MEDIUM.name))
                val textSizesObj = JSONObject()
                for (col in listOf(3, 4, 5)) {
                    for (size in OverlayIconSize.entries) {
                        val key = getTextSizeKey(col, size)
                        if (prefs.contains(key)) {
                            textSizesObj.put(key, prefs.getFloat(key, -1f).toDouble())
                        }
                    }
                }
                if (textSizesObj.length() > 0) {
                    put("text_sizes_by_combo", textSizesObj)
                }
                put(KEY_THEME_MODE, prefs.getString(KEY_THEME_MODE, ThemeMode.AUTO.name))
                put(KEY_USE_SYSTEM_FONT, prefs.getBoolean(KEY_USE_SYSTEM_FONT, false))
            }
            root.put("app_settings", appSettings)

            val globalSettings = JSONObject().apply {
                put(KEY_APP_FILTER_MODE, prefs.getString(KEY_APP_FILTER_MODE, AppFilterMode.VOICE_ASSISTANTS.name))
                put(KEY_OVERLAY_SOURCE, prefs.getString(KEY_OVERLAY_SOURCE, OverlaySource.ASSISTANT_APPS.name))
                put(KEY_FIRST_LAUNCH, prefs.getBoolean(KEY_FIRST_LAUNCH, false))
            }
            root.put("global_settings", globalSettings)
        }

        return root.toString(4)
    }

    fun importFromJson(context: Context, jsonString: String): Boolean = runCatching {
        val root = JSONObject(jsonString)
        
        // Validation: Check if this file belongs to Assistant Chooser
        if (root.optString(BACKUP_IDENTIFIER) != APP_ID_VALUE) {
            return false
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val edit = prefs.edit()

        if (root.has(KEY_CUSTOM_APP_LISTS)) {
            val arr = root.getJSONArray(KEY_CUSTOM_APP_LISTS)
            edit.putString(KEY_CUSTOM_APP_LISTS, arr.toString())
        }

        if (root.has(KEY_ACTIVE_CUSTOM_LIST_ID)) {
            edit.putString(KEY_ACTIVE_CUSTOM_LIST_ID, root.getString(KEY_ACTIVE_CUSTOM_LIST_ID))
        }

        // Backward compatibility: If the backup only has the old KEY_CUSTOM_APPS and not the new lists,
        // we can still import it into the old key, and CustomAppListManager will migrate it on next load.
        if (root.has(KEY_CUSTOM_APPS) && !root.has(KEY_CUSTOM_APP_LISTS)) {
            val arr = root.getJSONArray(KEY_CUSTOM_APPS)
            val set = mutableSetOf<String>()
            for (i in 0 until arr.length()) {
                set.add(arr.getString(i))
            }
            edit.putStringSet(KEY_CUSTOM_APPS, set)
        }

        if (root.has("app_settings")) {
            val appSettings = root.getJSONObject("app_settings")
            if (appSettings.has(KEY_OPEN_APP)) edit.putBoolean(KEY_OPEN_APP, appSettings.getBoolean(KEY_OPEN_APP))
            if (appSettings.has(KEY_CLOSE_AFTER_LAUNCH)) edit.putBoolean(KEY_CLOSE_AFTER_LAUNCH, appSettings.getBoolean(KEY_CLOSE_AFTER_LAUNCH))
            if (appSettings.has(KEY_SHOW_PACKAGE_NAME)) edit.putBoolean(KEY_SHOW_PACKAGE_NAME, appSettings.getBoolean(KEY_SHOW_PACKAGE_NAME))
            if (appSettings.has(KEY_SHOW_APP_NAME)) edit.putBoolean(KEY_SHOW_APP_NAME, appSettings.getBoolean(KEY_SHOW_APP_NAME))
            if (appSettings.has(KEY_THEMED_ICONS)) {
                val value = appSettings.get(KEY_THEMED_ICONS)
                if (value is Boolean) {
                    edit.putString(KEY_THEMED_ICONS, if (value) ThemedIconMode.BOTH.name else ThemedIconMode.OFF.name)
                } else {
                    edit.putString(KEY_THEMED_ICONS, value.toString())
                }
            }
            if (appSettings.has(KEY_TILE_OPEN_OVERLAY)) edit.putBoolean(KEY_TILE_OPEN_OVERLAY, appSettings.getBoolean(KEY_TILE_OPEN_OVERLAY))
            if (appSettings.has(KEY_SWIPE_TO_CHANGE_LIST)) edit.putBoolean(KEY_SWIPE_TO_CHANGE_LIST, appSettings.getBoolean(KEY_SWIPE_TO_CHANGE_LIST))
            if (appSettings.has(KEY_SHOW_OVERLAY_SWITCH)) edit.putBoolean(KEY_SHOW_OVERLAY_SWITCH, appSettings.getBoolean(KEY_SHOW_OVERLAY_SWITCH))
            if (appSettings.has(KEY_OVERLAY_HEADER_BUTTON)) edit.putString(KEY_OVERLAY_HEADER_BUTTON, appSettings.getString(KEY_OVERLAY_HEADER_BUTTON))
            else if (appSettings.has(KEY_OVERLAY_THIRD_BUTTON)) edit.putString(KEY_OVERLAY_HEADER_BUTTON, appSettings.getString(KEY_OVERLAY_THIRD_BUTTON))
            if (appSettings.has(KEY_OVERLAY_HEADER_BUTTON_LONG_PRESS)) edit.putString(KEY_OVERLAY_HEADER_BUTTON_LONG_PRESS, appSettings.getString(KEY_OVERLAY_HEADER_BUTTON_LONG_PRESS))
            else if (appSettings.has(KEY_OVERLAY_THIRD_BUTTON_LONG_PRESS)) edit.putString(KEY_OVERLAY_HEADER_BUTTON_LONG_PRESS, appSettings.getString(KEY_OVERLAY_THIRD_BUTTON_LONG_PRESS))
            if (appSettings.has(KEY_OVERLAY_GRID_COLUMNS)) edit.putInt(KEY_OVERLAY_GRID_COLUMNS, appSettings.getInt(KEY_OVERLAY_GRID_COLUMNS))
            if (appSettings.has(KEY_OVERLAY_ICON_SIZE)) edit.putString(KEY_OVERLAY_ICON_SIZE, appSettings.getString(KEY_OVERLAY_ICON_SIZE))
            if (appSettings.has("text_sizes_by_combo")) {
                val obj = appSettings.getJSONObject("text_sizes_by_combo")
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    edit.putFloat(key, obj.getDouble(key).toFloat())
                }
            }
            if (appSettings.has(KEY_USE_SYSTEM_FONT)) edit.putBoolean(KEY_USE_SYSTEM_FONT, appSettings.getBoolean(KEY_USE_SYSTEM_FONT))

            if (appSettings.has(KEY_THEME_MODE)) edit.putString(KEY_THEME_MODE, appSettings.getString(KEY_THEME_MODE))
        }

        if (root.has("global_settings")) {
            val globalSettings = root.getJSONObject("global_settings")
            if (globalSettings.has(KEY_APP_FILTER_MODE)) edit.putString(KEY_APP_FILTER_MODE, globalSettings.getString(KEY_APP_FILTER_MODE))
            if (globalSettings.has(KEY_OVERLAY_SOURCE)) edit.putString(KEY_OVERLAY_SOURCE, globalSettings.getString(KEY_OVERLAY_SOURCE))
            if (globalSettings.has(KEY_FIRST_LAUNCH)) edit.putBoolean(KEY_FIRST_LAUNCH, globalSettings.getBoolean(KEY_FIRST_LAUNCH))
        }

        edit.apply()
        true
    }.getOrDefault(false)
}
