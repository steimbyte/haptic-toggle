package com.haptictoggle

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import kotlinx.coroutines.*
import rikka.shizuku.Shizuku

class WidgetProvider : AppWidgetProvider() {

    companion object {
        private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

        fun updateAll(context: Context) {
            val intent = Intent(context, WidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            }
            val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(
                ComponentName(context, WidgetProvider::class.java)
            )
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
            context.sendBroadcast(intent)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)

            val intent = Intent(context, WidgetProvider::class.java).apply {
                action = "com.haptictoggle.TOGGLE"
            }
            val pending = PendingIntent.getBroadcast(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_button, pending)
            appWidgetManager.updateAppWidget(id, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == "com.haptictoggle.TOGGLE") {
            scope.launch(Dispatchers.IO) {
                toggleHaptic()
            }
        }
    }

    private suspend fun toggleHaptic() = withContext(Dispatchers.IO) {
        try {
            if (!Shizuku.pingBinder() || Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                return@withContext
            }

            val script = """
                KEY="haptic_feedback_enabled"
                STORE="system"
                current=$(settings get ${'$'}STORE ${'$'}KEY 2>/dev/null | tr -d '[:space:]')
                if [ "${'$'}current" = "1" ]; then settings put ${'$'}STORE ${'$'}KEY 0
                elif [ "${'$'}current" = "0" ]; then settings put ${'$'}STORE ${'$'}KEY 1
                fi
            """.trimIndent()

            Runtime.getRuntime().exec(arrayOf("su", "-c", script)).waitFor()
        } catch (e: Exception) {
            // silent
        }
    }
}
