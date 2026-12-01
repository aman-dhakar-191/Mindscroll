package io.github.amandhakar.banklab

import android.app.Activity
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

        val connected = LabService.prefs(this)
        val enabledSetting = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        out.appendLine("Bank Lab entries:")
        for ((key, cls) in listOf("A" to EmptyService::class.java, "B" to ContactsLikeService::class.java, "C" to ScreenReadingService::class.java)) {
            val on = enabledSetting.contains("$packageName/${cls.name}") || enabledSetting.contains("$packageName/.${cls.simpleName}")
            val running = connected.contains(key)
            out.appendLine("  $key: ${if (on) "switched on" else "off"}${if (on) if (running) ", running" else ", NOT running" else ""}")
        }
        out.appendLine()

        // The list below is what AccessibilityManager gives any app, a bank app included: only
        // services that are switched on AND connected.
        val am = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val running = am.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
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
        return out.toString()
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
