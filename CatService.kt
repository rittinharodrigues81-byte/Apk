package com.codandobots.gatinho

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

/**
 * Serviço de acessibilidade: recebe as teclas físicas (e, no Android 14+, o mouse)
 * em QUALQUER app ou jogo e anima o gatinho, que fica numa janela por cima de tudo.
 */
class CatService : AccessibilityService() {

    // ===== CONFIGURAÇÕES (mexa aqui) =====
    private val larguraDp = 220     // tamanho do gatinho
    private val alturaDp = 183
    private val margemDp = 12       // distância do canto inferior direito
    // =====================================

    private var wm: WindowManager? = null
    private var gato: CatView? = null
    private var ultimoX = Float.NaN
    private var ultimoY = Float.NaN

    // Teclas da mão ESQUERDA (o resto vai para a direita)
    private val maoEsquerda = setOf(
        KeyEvent.KEYCODE_GRAVE, KeyEvent.KEYCODE_1, KeyEvent.KEYCODE_2, KeyEvent.KEYCODE_3,
        KeyEvent.KEYCODE_4, KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_TAB,
        KeyEvent.KEYCODE_Q, KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_E, KeyEvent.KEYCODE_R, KeyEvent.KEYCODE_T,
        KeyEvent.KEYCODE_CAPS_LOCK, KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_D,
        KeyEvent.KEYCODE_F, KeyEvent.KEYCODE_G, KeyEvent.KEYCODE_SHIFT_LEFT,
        KeyEvent.KEYCODE_Z, KeyEvent.KEYCODE_X, KeyEvent.KEYCODE_C, KeyEvent.KEYCODE_V, KeyEvent.KEYCODE_B,
        KeyEvent.KEYCODE_CTRL_LEFT, KeyEvent.KEYCODE_ALT_LEFT, KeyEvent.KEYCODE_ESCAPE,
        KeyEvent.KEYCODE_F1, KeyEvent.KEYCODE_F2, KeyEvent.KEYCODE_F3, KeyEvent.KEYCODE_F4, KeyEvent.KEYCODE_F5
    )

    override fun onServiceConnected() {
        super.onServiceConnected()

        // Android 14+: também receber o movimento e os botões do mouse
        if (Build.VERSION.SDK_INT >= 34) {
            val info = serviceInfo
            info.setMotionEventSources(InputDevice.SOURCE_MOUSE)
            serviceInfo = info
        }

        // Janela do gatinho: por cima de tudo, sem foco e sem captar toque (o jogo continua jogável)
        val d = resources.displayMetrics.density
        val lp = WindowManager.LayoutParams(
            (larguraDp * d).toInt(), (alturaDp * d).toInt(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.BOTTOM or Gravity.END
        lp.x = (margemDp * d).toInt()
        lp.y = (margemDp * d).toInt()

        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        gato = CatView(this).also { wm?.addView(it, lp) }
    }

    // Teclas físicas. Retornar false = a tecla continua indo normalmente para o jogo.
    override fun onKeyEvent(event: KeyEvent): Boolean {
        val esquerda = event.keyCode in maoEsquerda
        when (event.action) {
            KeyEvent.ACTION_DOWN -> if (event.repeatCount == 0) gato?.tecla(esquerda, true)
            KeyEvent.ACTION_UP -> gato?.tecla(esquerda, false)
        }
        return false
    }

    // Mouse (só chega no Android 14+). Guardamos o deslocamento e o estado dos botões.
    override fun onMotionEvent(event: MotionEvent) {
        if (!ultimoX.isNaN()) gato?.moverMouse(event.x - ultimoX, event.y - ultimoY)
        ultimoX = event.x
        ultimoY = event.y
        gato?.botoesMouse(event.buttonState)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) { /* não usado */ }
    override fun onInterrupt() { /* não usado */ }

    override fun onDestroy() {
        try { gato?.let { wm?.removeView(it) } } catch (_: Exception) { }
        gato = null
        super.onDestroy()
    }
}
