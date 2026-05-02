package com.haptictoggle

import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import kotlinx.coroutines.*
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

class HapticTileService : TileService() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onClick() {
        super.onClick()
        qsTile.state = Tile.STATE_ACTIVE
        qsTile.updateTile()

        scope.launch {
            runScript()
            qsTile.state = Tile.STATE_INACTIVE
            qsTile.updateTile()
        }
    }

    private suspend fun runScript() = withContext(Dispatchers.IO) {
        try {
            if (!Shizuku.pingBinder()) {
                return@withContext
            }
            
            if (Shizuku.checkSelfPermission() != android.content.pm.PackageManager.PERMISSION_GRANTED) {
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
            
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", script))
            process.waitFor()
        } catch (e: Exception) {
            // silent fail
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
