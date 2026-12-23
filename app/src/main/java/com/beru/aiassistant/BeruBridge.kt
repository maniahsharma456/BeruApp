package com.beru.aiassistant

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
import android.webkit.WebView
import java.util.Locale

class BeruBridge(
    private val context: Context,
    private val webView: WebView,
    private val tts: TextToSpeech
) {
    @JavascriptInterface
    fun startWakeWord() {
        val intent = Intent(context, WakeWordService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
        else context.startService(intent)
    }

    @JavascriptInterface
    fun stopWakeWord() {
        context.stopService(Intent(context, WakeWordService::class.java))
    }

    @JavascriptInterface
    fun showFloatingBubble() {
        context.startService(Intent(context, FloatingBeruService::class.java))
    }

    @JavascriptInterface
    fun hideFloatingBubble() {
        context.stopService(Intent(context, FloatingBeruService::class.java))
    }

    @JavascriptInterface
    fun openOverlaySettings() {
        context.startActivity(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    @JavascriptInterface
    fun openAccessibilitySettings() {
        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    @JavascriptInterface
    fun openNotificationListenerSettings() {
        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    @JavascriptInterface
    fun openNotificationSettings() {
        context.startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    @JavascriptInterface
    fun openBatterySettings() {
        context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    @JavascriptInterface
    fun openPhoneSettings() {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    @JavascriptInterface
    fun openAppSettings() = openPhoneSettings()

    @JavascriptInterface
    fun speakWithOptions(text: String, gender: String, style: String, pitch: Float, rate: Float, langCode: String) {
        tts.language = Locale.forLanguageTag(langCode)
        tts.setPitch(pitch.coerceIn(0.5f, 2.0f))
        tts.setSpeechRate(rate.coerceIn(0.5f, 2.0f))
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "beru_utt")
    }

    @JavascriptInterface
    fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "beru_utt")
    }

    @JavascriptInterface
    fun stopSpeaking() {
        tts.stop()
    }
}

class OfflineBridge(private val context: Context, private val webView: WebView) {
    @JavascriptInterface
    fun retry(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val caps = cm.getNetworkCapabilities(network)
        val isOnline = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        if (isOnline) {
            webView.post { webView.loadUrl("file:///android_asset/beru.html") }
        }
        return isOnline
    }
}
