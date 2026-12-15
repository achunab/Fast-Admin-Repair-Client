package com.tecnobyte.fastrepairclient.ui.logout

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.tecnobyte.fastrepairclient.R
import com.tecnobyte.fastrepairclient.ui.login.LoginActivity

class SesionCerradaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sesion_cerrada)

        // Botón atrás moderno, sin Deprecated
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                irALogin()
            }
        })

        val tvMensaje = findViewById<TextView>(R.id.tvMensaje)
        val btnIniciarSesion = findViewById<Button>(R.id.btnIniciarSesion)

        // El nombre nos llega desde com.tecnobyte.fastrepairclient.BaseActivity
        val nombre = intent.getStringExtra("nombre") ?: ""

        tvMensaje.text = if (nombre.isNotEmpty()) {
            "Hola $nombre, por tu seguridad cerramos tu sesión por inactividad."
        } else {
            "Hola, por tu seguridad cerramos tu sesión por inactividad."
        }

        btnIniciarSesion.setOnClickListener {
            irALogin()
        }
    }

    private fun irALogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}