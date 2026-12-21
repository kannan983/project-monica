package com.linhex.monica

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.util.Log
import org.json.JSONObject
import java.net.NetworkInterface
import java.net.ServerSocket
import kotlin.concurrent.thread

/** Always-on core of M.O.N.I.C.A. Starts on boot; hosts the local status API on :8765. */
class MonicaService : Service() {
    private var server: ServerSocket? = null
    private val startedAt = SystemClock.elapsedRealtime()

    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, BRAND_SHORT, NotificationManager.IMPORTANCE_MIN))
        startForeground(1, Notification.Builder(this, CHANNEL)
            .setContentTitle("$BRAND_SHORT core running")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build())
        thread(name = "monica-api", isDaemon = true) { serve() }
        Log.i(TAG, "core service started")
    }

    // ponytail: one-request-per-connection HTTP on a raw socket; swap for a real server when the API grows.
    private fun serve() = runCatching {
        ServerSocket(PORT).also { server = it }.use { ss ->
            while (!ss.isClosed) {
                ss.accept().use { sock ->
                    val path = sock.getInputStream().bufferedReader().readLine()?.split(" ")?.getOrNull(1)
                    val (code, body) = if (path == "/status") 200 to status().toString(2) else 404 to """{"error":"not found"}"""
                    sock.getOutputStream().write(
                        ("HTTP/1.1 $code ${if (code == 200) "OK" else "Not Found"}\r\n" +
                            "Content-Type: application/json\r\nContent-Length: ${body.toByteArray().size}\r\n" +
                            "Connection: close\r\n\r\n$body").toByteArray())
                }
            }
        }
    }.onFailure { if (server?.isClosed != true) Log.e(TAG, "api stopped", it) }

    private fun status() = JSONObject()
        .put("name", BRAND_SHORT)
        .put("version", packageManager.getPackageInfo(packageName, 0).versionName)
        .put("model", "${Build.MANUFACTURER} ${Build.MODEL}")
        .put("android", Build.VERSION.RELEASE)
        .put("uptime_s", SystemClock.elapsedRealtime() / 1000)
        .put("service_uptime_s", (SystemClock.elapsedRealtime() - startedAt) / 1000)
        .put("ip", NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            .filter { it.isUp && !it.isLoopback }.flatMap { it.inetAddresses.toList() }
            .firstOrNull { it.address.size == 4 }?.hostAddress)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() { server?.close(); super.onDestroy() }

    companion object {
        const val PORT = 8765
        private const val CHANNEL = "core"
        private const val TAG = "Monica"
        fun start(ctx: Context) = ctx.startForegroundService(Intent(ctx, MonicaService::class.java))
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) MonicaService.start(ctx)
    }
}
