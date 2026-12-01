package com.hussain.assistantchooser.core

const val PREFS_NAME               = "assistant_prefs"
const val KEY_OPEN_APP             = "open_app"
const val KEY_CLOSE_AFTER_LAUNCH   = "close_after_launch"
const val KEY_APP_FILTER_MODE      = "app_filter_mode"
const val KEY_CUSTOM_APPS          = "custom_apps"
const val KEY_CUSTOM_APP_LISTS     = "custom_app_lists"
const val KEY_ACTIVE_CUSTOM_LIST_ID= "active_custom_list_id"
const val KEY_SHOW_PACKAGE_NAME    = "show_package_name"
const val KEY_OVERLAY_SOURCE       = "overlay_source"
const val KEY_SHOW_APP_NAME        = "show_app_name"
const val KEY_FIRST_LAUNCH         = "first_launch"
const val KEY_TILE_OPEN_OVERLAY    = "tile_open_overlay"
const val KEY_THEME_MODE           = "theme_mode"
const val KEY_THEMED_ICONS         = "themed_icons"
const val KEY_USE_SYSTEM_FONT      = "use_system_font"
const val KEY_SWIPE_TO_CHANGE_LIST = "swipe_to_change_list"
const val KEY_SHOW_OVERLAY_SWITCH  = "show_overlay_switch"
const val KEY_OVERLAY_HEADER_BUTTON            = "overlay_header_button"
const val KEY_OVERLAY_HEADER_BUTTON_LONG_PRESS = "overlay_header_button_long_press"
const val KEY_OVERLAY_THIRD_BUTTON            = KEY_OVERLAY_HEADER_BUTTON
const val KEY_OVERLAY_THIRD_BUTTON_LONG_PRESS = KEY_OVERLAY_HEADER_BUTTON_LONG_PRESS
const val KEY_OVERLAY_GRID_COLUMNS            = "overlay_grid_columns"
const val KEY_OVERLAY_ICON_SIZE               = "overlay_icon_size"
const val KEY_OVERLAY_TEXT_SIZE               = "overlay_text_size"

fun getTextSizeKey(columns: Int, iconSize: OverlayIconSize): String =
    "${KEY_OVERLAY_TEXT_SIZE}_${columns}_${iconSize.name}"

fun getDefaultTextSizeSp(columns: Int, iconSize: OverlayIconSize): Float {
    return when (columns) {
        5 -> when (iconSize) {
            OverlayIconSize.LARGE -> 8.5f
            OverlayIconSize.MEDIUM -> 9.5f
            OverlayIconSize.SMALL -> 10f
        }
        4 -> when (iconSize) {
            OverlayIconSize.LARGE -> 10f
            OverlayIconSize.MEDIUM -> 11f
            OverlayIconSize.SMALL -> 11.5f
        }
        else -> when (iconSize) { // 3 columns
            OverlayIconSize.LARGE -> 11.5f
            OverlayIconSize.MEDIUM -> 12f
            OverlayIconSize.SMALL -> 12.5f
        }
    }
}
