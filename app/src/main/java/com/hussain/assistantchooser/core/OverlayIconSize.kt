package com.hussain.assistantchooser.core

enum class OverlayIconSize(val label: String) {
    SMALL("Small"),
    MEDIUM("Medium"),
    LARGE("Large");

    companion object {
        fun fromString(value: String?, default: OverlayIconSize = MEDIUM): OverlayIconSize {
            if (value == null) return default
            return entries.find { it.name.equals(value, ignoreCase = true) } ?: default
        }
    }
}
