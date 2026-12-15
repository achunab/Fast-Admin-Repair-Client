package com.tecnobyte.fastrepairclient

import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.tecnobyte.fastrepairclient.ui.logout.SesionCerradaActivity
import kotlin.jvm.java

open class BaseActivity : AppCompatActivity() {

    private val tiempoInactividad: Long = 30 * 60 * 1000 // 30 minutos de inactividad
    //private val tiempoInactividad: Long = 30 * 1000 // para pruebas 30 segundos prueba de inactividad
    private val handler = Handler(Looper.getMainLooper())

    private val cerrarAppRunnable = Runnable {
        irASesionCerrada()
    }

    override fun onResume() {
        super.onResume()
        // Checamos si ya pasó mucho tiempo desde
        // la última vez que tocaron la pantalla por el usuario
        val prefs = getSharedPreferences("Sesion", MODE_PRIVATE)
        val ultimaActividad = prefs.getLong("ultima_actividad", System.currentTimeMillis())
        val tiempoPasado = System.currentTimeMillis() - ultimaActividad

        if (tiempoPasado >= tiempoInactividad) {
            irASesionCerrada()
        } else {
            reiniciarTemporizador()
        }
    }

    override fun onPause() {
        super.onPause()
        // YA NO detenemos el contador de tiempo.
        // Solo guardamos la hora en que no hay touch del usuario.
        guardarUltimaActividad()
    }

    override fun onUserInteraction() {
        super.onUserInteraction()
        guardarUltimaActividad()
        reiniciarTemporizador()
    }

    private fun guardarUltimaActividad() {
        val prefs = getSharedPreferences("Sesion", MODE_PRIVATE)
        prefs.edit().putLong("ultima_actividad", System.currentTimeMillis()).apply()
    }

    private fun reiniciarTemporizador() {
        handler.removeCallbacks(cerrarAppRunnable)
        handler.postDelayed(cerrarAppRunnable, tiempoInactividad)
    }

    private fun irASesionCerrada() {
        handler.removeCallbacks(cerrarAppRunnable)

        val prefs = getSharedPreferences("Sesion", MODE_PRIVATE)
        val nombre = prefs.getString("nombreCompleto", "") ?: ""
        prefs.edit().clear().apply()
        // Volvemos a guardar el nombre para mostrarlo
        prefs.edit().putString("nombreCompleto", nombre).apply()

        val intent = Intent(this, SesionCerradaActivity::class.java)
        intent.putExtra("nombre", nombre)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}