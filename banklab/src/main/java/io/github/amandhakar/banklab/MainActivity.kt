package io.github.amandhakar.banklab

import android.app.Activity
import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.net.Uri
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.accessibility.AccessibilityManager
import android.accessibilityservice.AccessibilityServiceInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Bank Lab: shows which accessibility services are on and actually running on this phone (the
 * same list a bank app can read) and where each of their apps was installed from. Diagnosis only:
 * it does not hide anything from a bank app or change what it sees.
 */
class MainActivity : Activity() {
    private lateinit var report: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val column = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }
        setContentView(ScrollView(this).apply { fitsSystemWindows = true; addView(column) })

        column.addView(text("Bank Lab", 24f, bold = true))
        column.addView(text(
            "Turn off every Mindscroll accessibility entry first. Then switch on ONE Bank Lab " +
                "entry (A, B or C), come back here and tap Refresh, then open your bank app. " +
                "Switch it off again before trying the next one.", 14f))
        column.addView(button("Open accessibility settings") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        column.addView(button("Open Bank Lab's app info (battery, autostart)") {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        })
        column.addView(button("Refresh") { refresh() })
        column.addView(button("Copy report") { copy() })
        report = text("", 13f).apply { setTextIsSelectable(true); typeface = Typeface.MONOSPACE }
        column.addView(report)
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        report.text = buildReport()
    }

    private fun buildReport(): String {
        val out = StringBuilder()
        out.appendLine("Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}), ${Build.MANUFACTURER} ${Build.MODEL}")
        out.appendLine("Bank Lab installed from: ${installer(packageName)}")
        out.appendLine()

        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val running = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
        val enabledSetting = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        out.appendLine("Bank Lab entries:")
        for ((key, cls) in listOf("A" to EmptyService::class.java, "B" to ContactsLikeService::class.java, "C" to ScreenReadingService::class.java)) {
            val on = enabledSetting.contains("$packageName/${cls.name}") || enabledSetting.contains("$packageName/.${cls.simpleName}")
            val isRunning = running.any { it.resolveInfo.serviceInfo.packageName == packageName && it.resolveInfo.serviceInfo.name == cls.name }
            val state = when {
                isRunning -> "on, running"
                on -> "on, NOT running (Android stopped it: switch it off and on)"
                else -> "off"
            }
            out.appendLine("  $key: $state")
        }
        out.appendLine()

        // The list below is what AccessibilityManager gives any app, a bank app included: only
        // services that are switched on AND connected.
        out.appendLine("Running accessibility services a bank app can see (${running.size}):")
        if (running.isEmpty()) out.appendLine("  none")
        for (info in running) {
            val pkg = info.resolveInfo.serviceInfo.packageName
            out.appendLine("  ${info.resolveInfo.serviceInfo.name.substringAfterLast('.')}")
            out.appendLine("    app: $pkg")
            out.appendLine("    installed from: ${installer(pkg)}")
            out.appendLine("    reads screen: ${info.capabilities and AccessibilityServiceInfo.CAPABILITY_CAN_RETRIEVE_WINDOW_CONTENT != 0}")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) out.appendLine("    accessibility tool: ${info.isAccessibilityTool}")
        }
        out.appendLine()

        val listed = enabledSetting.split(':').filter { it.isNotBlank() }
        out.appendLine("Switched on in Settings (${listed.size}):")
        if (listed.isEmpty()) out.appendLine("  none")
        for (entry in listed) out.appendLine("  $entry")
        out.appendLine()

        out.appendLine("Why Bank Lab's processes stopped lately (newest first):")
        val exits = exitReasons()
        if (exits.isEmpty()) out.appendLine("  none recorded")
        for (line in exits) out.appendLine("  $line")
        return out.toString()
    }

    /** What Android recorded about this app's processes stopping (Android 11+). ":a11y" is the services' process. */
    private fun exitReasons(): List<String> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return listOf("needs Android 11 or newer")
        return try {
            val time = java.text.SimpleDateFormat("MM-dd HH:mm:ss", java.util.Locale.US)
            (getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager)
                .getHistoricalProcessExitReasons(packageName, 0, 10)
                .map { info ->
                    val process = info.processName.removePrefix(packageName).ifEmpty { "main" }
                    val why = info.description?.takeIf { it.isNotBlank() }?.let { ", $it" } ?: ""
                    "${time.format(java.util.Date(info.timestamp))} $process: ${exitReason(info.reason)}$why"
                }
        } catch (e: Exception) {
            listOf("couldn't read: ${e.javaClass.simpleName}")
        }
    }

    private fun exitReason(reason: Int): String = when (reason) {
        ApplicationExitInfo.REASON_EXIT_SELF -> "exited by itself"
        ApplicationExitInfo.REASON_SIGNALED -> "killed by a signal"
        ApplicationExitInfo.REASON_LOW_MEMORY -> "low memory"
        ApplicationExitInfo.REASON_CRASH -> "CRASH"
        ApplicationExitInfo.REASON_CRASH_NATIVE -> "native CRASH"
        ApplicationExitInfo.REASON_ANR -> "not responding"
        ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "failed to start"
        ApplicationExitInfo.REASON_PERMISSION_CHANGE -> "permission changed"
        ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "used too many resources"
        ApplicationExitInfo.REASON_USER_REQUESTED -> "closed by you (recents, force stop)"
        ApplicationExitInfo.REASON_USER_STOPPED -> "stopped by you"
        ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "something it depended on stopped"
        ApplicationExitInfo.REASON_OTHER -> "killed by the system (other)"
        else -> "reason $reason"
    }

    private fun installer(pkg: String): String = try {
        val name = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            packageManager.getInstallSourceInfo(pkg).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstallerPackageName(pkg)
        }
        when (name) {
            null -> "unknown (no installer recorded)"
            "com.android.vending" -> "Google Play ($name)"
            else -> name
        }
    } catch (_: PackageManager.NameNotFoundException) {
        "can't see this app"
    } catch (_: IllegalArgumentException) {
        "can't see this app"
    }

    private fun copy() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Bank Lab report", buildReport()))
        Toast.makeText(this, "Report copied", Toast.LENGTH_SHORT).show()
    }

    private fun text(value: String, sp: Float, bold: Boolean = false) = TextView(this).apply {
        text = value
        textSize = sp
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(0, (8 * resources.displayMetrics.density).toInt(), 0, (4 * resources.displayMetrics.density).toInt())
    }

    private fun button(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener { _: View -> onClick() }
    }
}
