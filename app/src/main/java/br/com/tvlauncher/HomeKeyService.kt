package br.com.tvlauncher

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Captura o botão Home do controle e abre o GS Launcher.
 * No Google TV o sistema não deixa trocar o launcher padrão; este serviço resolve isso.
 */
class HomeKeyService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        try {
            val info = serviceInfo ?: AccessibilityServiceInfo()
            info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            info.flags = info.flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
            info.notificationTimeout = 100
            serviceInfo = info
        } catch (x: Exception) { /* a configuração do XML continua valendo */ }
        try {
            Repo.prefs(this).edit()
                .putLong("svc_connected", System.currentTimeMillis())
                .putBoolean("svc_on", true)
                .apply()
        } catch (x: Exception) { }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) { /* não lê a tela */ }

    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        try { Repo.prefs(this).edit().putBoolean("svc_on", false).apply() } catch (x: Exception) { }
        return super.onUnbind(intent)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        try {
            if (event.keyCode != KeyEvent.KEYCODE_HOME) return false
            if (event.action == KeyEvent.ACTION_UP && event.eventTime - event.downTime < 700) {
                startActivity(
                    Intent(this, MainActivity::class.java).addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    )
                )
            }
            return true   // consome o Home (descer e subir), o Google TV não abre
        } catch (x: Exception) {
            return false  // se algo falhar, o Home normal do sistema continua funcionando
        }
    }
}
