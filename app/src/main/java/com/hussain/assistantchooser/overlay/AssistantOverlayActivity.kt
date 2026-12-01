package com.hussain.assistantchooser.overlay

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hussain.assistantchooser.core.KEY_CLOSE_AFTER_LAUNCH
import com.hussain.assistantchooser.core.KEY_OPEN_APP
import com.hussain.assistantchooser.core.KEY_SHOW_APP_NAME
import com.hussain.assistantchooser.core.OverlayHeaderButtonAction
import com.hussain.assistantchooser.core.PREFS_NAME
import com.hussain.assistantchooser.core.ThemeMode
import com.hussain.assistantchooser.core.ThemedIconMode
import com.hussain.assistantchooser.data.launchAssistantForPackage
import com.hussain.assistantchooser.main.MainActivity
import com.hussain.assistantchooser.settings.SettingsActivity
import com.hussain.assistantchooser.ui.theme.AssistantChooserTheme

class AssistantOverlayActivity : ComponentActivity() {

    private val viewModel: OverlayViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.setBackgroundDrawableResource(android.R.color.transparent)

        val prefs      = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val showAppName = prefs.getBoolean(KEY_SHOW_APP_NAME, true)
        val openApp    = prefs.getBoolean(KEY_OPEN_APP, false)
        val closeAfter = prefs.getBoolean(KEY_CLOSE_AFTER_LAUNCH, true)

        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val useSystemFont by viewModel.useSystemFont.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.AUTO -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            AssistantChooserTheme(darkTheme = darkTheme, useSystemFont = useSystemFont, transparentBackground = true) {
                val apps               by viewModel.apps.collectAsStateWithLifecycle()
                val isLoading          by viewModel.isLoading.collectAsStateWithLifecycle()
                val overlaySource      by viewModel.overlaySource.collectAsStateWithLifecycle()
                val allApps            by viewModel.allApps.collectAsStateWithLifecycle()
                val themedIconMode     by viewModel.themedIconMode.collectAsStateWithLifecycle()

                val appLists by viewModel.customAppListManager.appLists.collectAsStateWithLifecycle()
                val activeListId by viewModel.customAppListManager.activeListId.collectAsStateWithLifecycle()
                val swipeToChangeList by viewModel.swipeToChangeList.collectAsStateWithLifecycle()
                val showOverlaySwitch by viewModel.showOverlaySwitch.collectAsStateWithLifecycle()
                val headerButtonAction by viewModel.headerButtonAction.collectAsStateWithLifecycle()
                val headerButtonLongPressAction by viewModel.headerButtonLongPressAction.collectAsStateWithLifecycle()
                val gridColumns by viewModel.gridColumns.collectAsStateWithLifecycle()
                val iconSize by viewModel.iconSize.collectAsStateWithLifecycle()
                val textSizeSp by viewModel.textSizeSp.collectAsStateWithLifecycle()

                AssistantOverlayScreen(
                    apps                        = apps,
                    isLoading                   = isLoading,
                    overlaySource               = overlaySource,
                    allApps                     = allApps,
                    appLists                    = appLists,
                    activeListId                = activeListId,
                    gridColumns                 = gridColumns,
                    iconSize                    = iconSize,
                    textSizeSp                  = textSizeSp,
                    swipeToChangeList           = swipeToChangeList,
                    showOverlaySwitch           = showOverlaySwitch,
                    headerButtonAction          = headerButtonAction,
                    headerButtonLongPressAction = headerButtonLongPressAction,
                    onOverlaySourceChange       = { source -> viewModel.setOverlaySource(source) },
                    onSaveAllLists              = { lists, activeId -> viewModel.customAppListManager.replaceAll(lists, activeId) },
                    onSetActiveListId           = { activeId -> viewModel.customAppListManager.setActiveListId(activeId) },
                    showAppName                 = showAppName,
                    themedIcons                 = themedIconMode == ThemedIconMode.OVERLAY_ONLY || themedIconMode == ThemedIconMode.BOTH,
                    onAppClick                  = { pkg ->
                        if (openApp) {
                            runCatching {
                                val launch = packageManager.getLaunchIntentForPackage(pkg)
                                if (launch != null) {
                                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    startActivity(launch)
                                } else launchAssistantForPackage(this, pkg)
                            }.onFailure { launchAssistantForPackage(this, pkg) }
                        } else {
                            launchAssistantForPackage(this, pkg)
                        }
                        if (closeAfter) finish()
                    },
                    onDismiss                   = { finish() },
                    onOpenApp                   = { openFullApp() },
                    onHeaderButtonClick         = { executeHeaderButtonAction(headerButtonAction) },
                    onHeaderButtonLongClick     = { executeHeaderButtonAction(headerButtonLongPressAction) }
                )
            }
        }
    }

    private fun executeHeaderButtonAction(action: OverlayHeaderButtonAction) {
        when (action) {
            OverlayHeaderButtonAction.APP -> openFullApp()
            OverlayHeaderButtonAction.SETTINGS -> openSettings()
            OverlayHeaderButtonAction.DIGITAL_ASSISTANT_SETTINGS -> openDigitalAssistantSettings()
            OverlayHeaderButtonAction.NONE -> {}
        }
    }

    private fun openFullApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            )
        }
        startActivity(intent)
        finish()
    }

    private fun openSettings() {
        val intent = Intent(this, SettingsActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            )
        }
        startActivity(intent)
        finish()
    }

    private fun openDigitalAssistantSettings() {
        runCatching {
            startActivity(
                Intent(android.provider.Settings.ACTION_VOICE_INPUT_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
        finish()
    }
}
