package dev.thegreat.bypass

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import kotlin.concurrent.thread

/**
 * Home-screen widget that toggles Samsung "slate mode" (bypass charging: the phone runs off the
 * charger and the battery is not charged). Tap = flip the kernel flag; the icon is orange while it
 * is on and black while it is off.
 */
class BypassWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) =
        runAndShow(context, CMD_READ)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == TOGGLE) runAndShow(context, CMD_TOGGLE) else super.onReceive(context, intent)
    }

    /** Runs the root command off the main thread (the Magisk prompt can take seconds), then redraws. */
    private fun runAndShow(context: Context, cmd: String) {
        val pending = goAsync()
        val app = context.applicationContext
        // Attach the tap handler right away: if su hangs (e.g. on a Magisk prompt) and the process is
        // killed, the widget must still be tappable.
        show(app, false)
        thread {
            try {
                show(app, su(cmd) == "1")
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        private const val TAG = "BypassWidget"
        private const val TOGGLE = "dev.thegreat.bypass.TOGGLE"
        private const val F = "/sys/class/power_supply/battery/batt_slate_mode"

        // Toggle and read back in one root shell, so the widget always shows the kernel's real value.
        private const val CMD_TOGGLE = "if [ \"$(cat $F)\" = 1 ]; then echo 0 > $F; else echo 1 > $F; fi; cat $F"
        private const val CMD_READ = "cat $F"

        /** Returns the command's trimmed output, or null if root failed. */
        private fun su(cmd: String): String? = try {
            val p = ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start()
            val out = p.inputStream.bufferedReader().use { it.readText() }.trim()
            val code = p.waitFor()
            if (code == 0) out else null.also { Log.e(TAG, "su exited $code: $out") }
        } catch (e: Exception) {
            Log.e(TAG, "su failed", e)
            null
        }

        private fun show(context: Context, on: Boolean) {
            val v = RemoteViews(context.packageName, R.layout.widget)
            v.setImageViewResource(R.id.icon, if (on) R.drawable.ic_on else R.drawable.ic_off)
            val toggle = Intent(context, BypassWidget::class.java).setAction(TOGGLE)
            v.setOnClickPendingIntent(
                R.id.root, PendingIntent.getBroadcast(context, 0, toggle, PendingIntent.FLAG_IMMUTABLE)
            )
            AppWidgetManager.getInstance(context)
                .updateAppWidget(ComponentName(context, BypassWidget::class.java), v)
        }
    }
}
