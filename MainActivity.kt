package com.codandobots.gatinho

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Tela simples com o passo a passo para ligar o serviço. */
class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val raiz = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(pad, pad, pad, pad) }

        raiz.addView(TextView(this).apply { text = "Gatinho Teclado"; textSize = 26f })
        status = TextView(this).apply { textSize = 16f; setPadding(0, pad / 2, 0, pad / 2) }
        raiz.addView(status)
        raiz.addView(TextView(this).apply {
            textSize = 15f
            text = "1. Se o botão de ativar estiver bloqueado (Android 13+), toque em \"Permitir configurações restritas\", " +
                "depois nos três pontinhos no canto e em \"Permitir configurações restritas\".\n\n" +
                "2. Toque em \"Ativar o gatinho\", escolha Gatinho Teclado e ligue.\n\n" +
                "3. Conecte teclado e mouse (USB-OTG ou Bluetooth) e abra seu jogo."
        })
        raiz.addView(Button(this).apply {
            text = "Permitir configurações restritas"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            }
        })
        raiz.addView(Button(this).apply {
            text = "Ativar o gatinho"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        setContentView(raiz)
    }

    override fun onResume() {
        super.onResume()
        val ligados = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
        status.text = if (ligados.contains(packageName)) "Gatinho ligado." else "Gatinho desligado."
    }
}
