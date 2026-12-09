package com.codandobots.gatinho

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

/** Desenha o gatinho (coordenadas de 360x300, escaladas para o tamanho da janela). */
class CatView(context: Context) : View(context) {

    // Estado vindo do serviço
    private var segE = 0           // teclas seguradas, mão esquerda
    private var segD = 0           // teclas seguradas, mão direita
    private var botoes = 0         // botões do mouse apertados
    private var bocaAte = 0L       // até quando a boca fica aberta

    // Estado animado (suavizado)
    private var pE = 0f; private var pD = 0f; private var pM = 0f
    private var ox = 0f; private var oy = 0f
    private var rodando = false

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val laranja = Color.parseColor("#F4A64A")
    private val borda = Color.parseColor("#C77A22")
    private val escuro = Color.parseColor("#7A3D12")

    // ---------- Chamadas do serviço ----------
    fun tecla(esquerda: Boolean, baixo: Boolean) {
        if (esquerda) segE = if (baixo) segE + 1 else maxOf(0, segE - 1)
        else segD = if (baixo) segD + 1 else maxOf(0, segD - 1)
        if (baixo) abrirBoca()
        acordar()
    }

    fun botoesMouse(estado: Int) {
        if (estado != 0 && botoes == 0) abrirBoca()
        botoes = estado
        acordar()
    }

    fun moverMouse(dx: Float, dy: Float) {
        ox = (ox + dx * 0.15f).coerceIn(-14f, 14f)
        oy = (oy + dy * 0.15f).coerceIn(-10f, 10f)
        acordar()
    }

    private fun abrirBoca() { bocaAte = SystemClock.uptimeMillis() + 150 }

    // ---------- Animação (só roda enquanto há movimento) ----------
    private val loop = object : Runnable {
        override fun run() {
            pE += ((if (segE > 0) 14f else 0f) - pE) * 0.5f
            pD += ((if (segD > 0) 14f else 0f) - pD) * 0.5f
            pM += ((if (botoes != 0) 6f else 0f) - pM) * 0.5f
            ox *= 0.9f; oy *= 0.9f
            invalidate()
            val mexendo = abs(pE - (if (segE > 0) 14f else 0f)) > 0.1f ||
                abs(pD - (if (segD > 0) 14f else 0f)) > 0.1f ||
                abs(pM - (if (botoes != 0) 6f else 0f)) > 0.1f ||
                abs(ox) > 0.1f || abs(oy) > 0.1f ||
                SystemClock.uptimeMillis() < bocaAte
            if (mexendo) postOnAnimation(this) else rodando = false
        }
    }

    private fun acordar() {
        if (!rodando) { rodando = true; postOnAnimation(loop) }
    }

    // ---------- Desenho ----------
    private fun preencher(c: Int) { p.style = Paint.Style.FILL; p.color = c }
    private fun contorno(c: Int, w: Float) {
        p.style = Paint.Style.STROKE; p.color = c; p.strokeWidth = w; p.strokeCap = Paint.Cap.ROUND
    }
    private fun tri(c: Canvas, a: Float, b: Float, d: Float, e: Float, f: Float, g: Float) {
        val path = Path(); path.moveTo(a, b); path.lineTo(d, e); path.lineTo(f, g); path.close()
        c.drawPath(path, p)
    }
    private fun pata(c: Canvas, cx: Float, cy: Float, rx: Float, ry: Float) {
        preencher(laranja); c.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), p)
        contorno(borda, 3f); c.drawOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), p)
        preencher(borda)
        c.drawCircle(cx - 8f, cy + 4f, 3f, p); c.drawCircle(cx, cy + 7f, 3f, p); c.drawCircle(cx + 8f, cy + 4f, 3f, p)
    }

    override fun onDraw(c: Canvas) {
        val s = minOf(width / 360f, height / 300f)
        c.scale(s, s)

        // Teclado
        preencher(Color.parseColor("#3B3F4A")); c.drawRoundRect(RectF(30f, 215f, 240f, 277f), 8f, 8f, p)
        preencher(Color.parseColor("#5B6070"))
        for (i in 0 until 7) c.drawRoundRect(RectF(40f + i * 26f, 224f, 62f + i * 26f, 238f), 3f, 3f, p)
        for (i in 0 until 6) c.drawRoundRect(RectF(48f + i * 26f, 244f, 70f + i * 26f, 258f), 3f, 3f, p)
        c.drawRoundRect(RectF(70f, 262f, 180f, 272f), 3f, 3f, p)

        // Mouse (anda conforme o mouse real)
        c.save(); c.translate(ox, oy)
        preencher(Color.parseColor("#E8E8EE")); c.drawRoundRect(RectF(268f, 225f, 314f, 281f), 20f, 20f, p)
        contorno(Color.parseColor("#9A9AA8"), 2f); c.drawRoundRect(RectF(268f, 225f, 314f, 281f), 20f, 20f, p)
        c.drawLine(291f, 225f, 291f, 246f, p)
        preencher(laranja)
        if (botoes and MotionEvent.BUTTON_PRIMARY != 0) c.drawRoundRect(RectF(270f, 227f, 290f, 245f), 8f, 8f, p)
        if (botoes and MotionEvent.BUTTON_SECONDARY != 0) c.drawRoundRect(RectF(292f, 227f, 312f, 245f), 8f, 8f, p)
        c.restore()

        // Corpo
        preencher(laranja); c.drawOval(RectF(64f, 140f, 236f, 260f), p)

        // Orelhas
        preencher(laranja); tri(c, 92f, 92f, 106f, 40f, 140f, 78f); tri(c, 208f, 78f, 242f, 40f, 256f, 92f)
        preencher(Color.parseColor("#FFC9C9")); tri(c, 104f, 86f, 110f, 58f, 128f, 78f); tri(c, 220f, 78f, 238f, 58f, 244f, 86f)

        // Cabeça
        preencher(laranja); c.drawOval(RectF(92f, 58f, 256f, 182f), p)
        preencher(borda)
        c.drawRoundRect(RectF(168f, 62f, 172f, 78f), 2f, 2f, p)
        c.drawRoundRect(RectF(156f, 64f, 160f, 76f), 2f, 2f, p)
        c.drawRoundRect(RectF(180f, 64f, 184f, 76f), 2f, 2f, p)

        // Olhos e nariz
        preencher(Color.parseColor("#222222"))
        c.drawOval(RectF(136f, 106f, 156f, 130f), p); c.drawOval(RectF(192f, 106f, 212f, 130f), p)
        preencher(Color.WHITE); c.drawCircle(149f, 113f, 4f, p); c.drawCircle(205f, 113f, 4f, p)
        preencher(Color.parseColor("#E87A8A")); tri(c, 168f, 134f, 180f, 134f, 174f, 142f)

        // Boca (abre quando há atividade)
        c.save()
        if (SystemClock.uptimeMillis() < bocaAte) c.scale(1f, 1.6f, 174f, 142f)
        contorno(escuro, 3f)
        val boca = Path()
        boca.moveTo(174f, 142f); boca.quadTo(166f, 154f, 156f, 148f)
        boca.moveTo(174f, 142f); boca.quadTo(182f, 154f, 192f, 148f)
        c.drawPath(boca, p)
        c.restore()

        // Bigodes
        contorno(escuro, 2f)
        c.drawLine(112f, 136f, 86f, 130f, p); c.drawLine(112f, 144f, 86f, 148f, p)
        c.drawLine(236f, 136f, 262f, 130f, p); c.drawLine(236f, 144f, 262f, 148f, p)

        // Patas
        c.save(); c.translate(0f, pE); pata(c, 104f, 196f, 26f, 20f); c.restore()
        c.save(); c.translate(0f, pD); pata(c, 196f, 196f, 26f, 20f); c.restore()
        c.save(); c.translate(ox, oy + pM); pata(c, 291f, 238f, 22f, 16f); c.restore()
    }
}
