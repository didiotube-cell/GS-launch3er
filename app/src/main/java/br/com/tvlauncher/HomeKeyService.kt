package br.com.tvlauncher

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Captura o botão Home do controle e abre o GS Launcher.
 * No Google TV o sistema não deixa trocar o launcher padrão; este serviço resolve isso.
 */
class HomeKeyService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) { /* não lê a tela */ }

    override fun onInterrupt() {}

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_HOME) return false
        if (event.action == KeyEvent.ACTION_UP && event.eventTime - event.downTime < 700) {
            try {
                startActivity(
                    Intent(this, MainActivity::class.java).addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    )
                )
            } catch (x: Exception) { /* se falhar, o sistema trata o Home normalmente na próxima */ }
        }
        return true   // consome o Home (descer e subir), o Google TV não abre
    }
}
