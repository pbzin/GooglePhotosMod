package com.pbzin.googlephotosmod

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import java.io.File
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.color.DynamicColors
import com.google.android.material.materialswitch.MaterialSwitch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val preferences = try {
            @Suppress("DEPRECATION")
            getSharedPreferences(ModuleSettings.PREFS_NAME, Context.MODE_WORLD_READABLE)
        } catch (_: SecurityException) {
            getSharedPreferences(ModuleSettings.PREFS_NAME, Context.MODE_PRIVATE)
        }

        DynamicColors.applyToActivityIfAvailable(this)
        configureWindow()
        setContentView(R.layout.activity_main)

        val scroll = findViewById<android.widget.ScrollView>(R.id.settings_scroll)
        ViewCompat.setOnApplyWindowInsetsListener(scroll) { view, insets ->
            val safe = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(scroll)

        findViewById<MaterialSwitch>(R.id.hold_backup_job).apply {
            isChecked = preferences.getBoolean(ModuleSettings.HOLD_BACKUP_JOB, false)
            setOnCheckedChangeListener { _, enabled ->
                preferences.edit()
                    .putBoolean(ModuleSettings.HOLD_BACKUP_JOB, enabled)
                    .commit()
                makePreferencesReadable()
                broadcastSettings(enabled)
                Toast.makeText(
                    context,
                    if (enabled) getString(R.string.hold_backup_job_on) else getString(R.string.hold_backup_job_off),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        findViewById<MaterialButton>(R.id.author_link).setOnClickListener {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/pbzin")))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show()
            }
        }

        makePreferencesReadable()
        broadcastSettings(
            preferences.getBoolean(ModuleSettings.HOLD_BACKUP_JOB, false)
        )
    }

    @Suppress("DEPRECATION")
    private fun configureWindow() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val light = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK !=
            Configuration.UI_MODE_NIGHT_YES
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = light
            isAppearanceLightNavigationBars = light
        }
    }

    private fun makePreferencesReadable() {
        try {
            filesDir.parentFile?.setExecutable(true, false)
            File(filesDir.parentFile, "shared_prefs/${ModuleSettings.PREFS_NAME}.xml")
                .setReadable(true, false)
        } catch (_: Throwable) {
        }
    }

    private fun broadcastSettings(holdBackupJob: Boolean) {
        try {
            val intent = Intent(ModuleSettings.GET_SETTINGS_ACTION)
            intent.setPackage("com.google.android.apps.photos")
            @Suppress("WrongConstant")
            intent.addFlags(0x01000000) // FLAG_RECEIVER_INCLUDE_BACKGROUND
            intent.putExtra(ModuleSettings.HOLD_BACKUP_JOB_RESULT_KEY, holdBackupJob)
            sendBroadcast(intent)
        } catch (_: Throwable) {
        }
    }
}
