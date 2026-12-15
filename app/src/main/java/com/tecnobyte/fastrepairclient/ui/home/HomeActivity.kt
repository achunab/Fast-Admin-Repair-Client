package com.tecnobyte.fastrepairclient.ui.home

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import com.tecnobyte.fastrepairclient.R
import android.widget.Button
import android.widget.TextView
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import com.tecnobyte.fastrepairclient.BaseActivity
import com.tecnobyte.fastrepairclient.data.local.DatabaseProvider
import com.tecnobyte.fastrepairclient.data.local.entity.Incidencia
import com.tecnobyte.fastrepairclient.data.remote.RetrofitClient
import com.tecnobyte.fastrepairclient.ui.encurso.EnCursoActivity
import com.tecnobyte.fastrepairclient.ui.enespera.EnEsperaActivity
import com.tecnobyte.fastrepairclient.ui.finalizadas.FinalizadasActivity
import com.tecnobyte.fastrepairclient.ui.login.LoginActivity
import com.tecnobyte.fastrepairclient.ui.nueva.NuevaIncidenciaActivity

import kotlinx.coroutines.launch
import kotlin.jvm.java

class HomeActivity : BaseActivity() {
    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    // Función para saber si hay WiFi - solo WiFi, no datos
    private fun hasWifiavailable(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        val prefs = getSharedPreferences("Sesion", MODE_PRIVATE)
        val nombre = prefs.getString("nombreCompleto", "Usuario")

        //Controles
        val TextVNombreUsuario = findViewById<TextView>(R.id.tvNombreUsuario)
        TextVNombreUsuario.text = "Hola, $nombre"//prefs.getNombre()

        val btnNuevaIncidencia = findViewById<Button>(R.id.btnNueva)
        val btnIncidenciasEnEspera = findViewById<Button>(R.id.btnEnEspera)
        val btnIncidenciasEnCurso = findViewById<Button>(R.id.btnEnCurso)
        val btnIncidenciasFinalizadas = findViewById<Button>(R.id.btnFinalizadas)
        val btnLogout = findViewById<Button>(R.id.btnCerrarSesion)

        btnNuevaIncidencia.setOnClickListener { startActivity(Intent(this, NuevaIncidenciaActivity::class.java)) }
        btnIncidenciasEnEspera.setOnClickListener { startActivity(Intent(this, EnEsperaActivity::class.java)) }
        btnIncidenciasEnCurso.setOnClickListener { startActivity(Intent(this, EnCursoActivity::class.java)) }
        btnIncidenciasFinalizadas.setOnClickListener { startActivity(Intent(this, FinalizadasActivity::class.java)) }

        revisarYPushPendientes()
        rutinaRapidaRoom()
        btnLogout.setOnClickListener {
            getSharedPreferences("Sesion", MODE_PRIVATE).edit { clear() }
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    private fun revisarYPushPendientes() {
        try {
            //val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
            //val hasWifi = cm.getNetworkCapabilities(cm.activeNetwork)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

            if(hasWifiavailable()) {
                lifecycleScope.launch {
                    //val db = Room.databaseBuilder(this@HomeActivity, AppDatabase::class.java, "fastrepair.db").fallbackToDestructiveMigration().build()
                    //val db = DatabaseProvider.getDatabase(this as Context)
                    val db = DatabaseProvider.getDatabase(applicationContext)
                    db.incidenciaDao().deleteAll()
                    /*val pendientes = db.incidenciaDao().getPendientes()
                    for(inc in pendientes) {
                        try { RetrofitClient.api.enviarIncidencia(inc) } catch(e: Exception) {}
                    }*/
                }
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    private fun rutinaRapidaRoom() {
        lifecycleScope.launch {
            try {
                val db = DatabaseProvider.getDatabase(applicationContext)
                val dbFirestore = DatabaseProvider.getDatabase(applicationContext)

                Log.d("RUTINA_HOME", "========== INICIA RUTINA ==========")

                // 1. SELECT * FROM AREAS
                try {
                    val areas = db.areaDao().getAll()
                    Log.d("AREAS_HOME", "AREAS en Room: ${areas.size}")
                    for (a in areas) {
                        Log.d("Tabla areas", "AREA -> id=${a.id} | nombre=${a.nombre}")
                    }
                } catch (e: Exception) {
                    Log.d("Ar_HOME", "No pude leer AREAS: ${e.message}")
                }

                // 2. SELECT * FROM SOPORTE
                try {
                    val usuarios = db.soporteDao().getAll()
                    Log.d("SOPORTE_HOME", "SOPORTE en Room: ${usuarios.size}")
                    for (u in usuarios) {
                        Log.d("Tabla soporte", "SOPORTE -> idusuario=${u.id} | nombre=${u.nombre} perfil=${u.perfil}")
                    }
                } catch (e: Exception) {
                    Log.d("SOPORTE_HOME", "No pude leer SOPORTE: ${e.message}")
                }

                // 3. SELECT * FROM BACKUP
                try{
                    val listaBackup = dbFirestore.backupDao().getAllBackup()
                    Log.d("Ba_HOME", "BACKUP en Room: ${listaBackup.size}")
                    for (itemBackup in listaBackup) {
                        val incidencia = Incidencia(
                            id=itemBackup.id,
                            idFirestore = itemBackup.idFirestore,
                            idArea = itemBackup.idArea,
                            idSoporte = itemBackup.idSoporte,
                            nombreArea = itemBackup.nombreArea,
                            nombrePersona = itemBackup.nombrePersona,
                            descripcion = itemBackup.descripcion,
                            estado = itemBackup.estado,
                            fecha = itemBackup.fecha,
                            fechaatencion = itemBackup.fechaatencion,
                            fechafin = itemBackup.fechafin,
                            feedbacksoporte = itemBackup.feedbacksoporte
                        )
                        val criterioBusqueda = itemBackup.descripcion
                        val existe = db.incidenciaDao().buscarPorFiltro(criterioBusqueda)
                        if (existe.isEmpty()) {
                            // Si NO existe el registro en la tabla
                            // incidencias lo insertamos.
                            db.incidenciaDao().insertAll(incidencia)
                        } else {
                            // Si SI existe el registro en la tabla
                            // incidencias solo le hacemos update.
                            db.incidenciaDao().updateIncidencia(incidencia)
                        }
                        // Y SOLO SI TODO LO DE ARRIBA SALIÓ BIEN
                        // borramos el registro de la tabla backup
                        // y no tener respaldo de dicho registro.
                        dbFirestore.backupDao().deleteBackup(itemBackup)
                    }
                } catch (e: Exception){
                    Log.d("Ba_HOME","BACKUP en Room: ${e.message}")
                }
                // 4. SELECT * FROM INCIDENCIAS
                try {
                    val incidencias = db.incidenciaDao().getAll()
                    Log.d("INCIDENCIAS HOME", "INCIDENCIAS en Room: ${incidencias.size}")
                    for (i in incidencias) {
                        Log.d("In_HOME", "INCIDENCIA -> id=${i.id} | estado=${i.estado} | idSoporte=${i.idSoporte} | titulo=${i.descripcion}")
                    }
                } catch (e: Exception) {
                    Log.d("In_HOME", "No pude leer INCIDENCIAS: ${e.message}")
                }
                // 5. SELECT * FROM BACKUP(para corroborar que no existan registros
                try {
                    val registros = dbFirestore.backupDao().getAllBackup()
                    Log.d("CK_HOME", "BACKUP en Room: ${registros.size}")
                } catch (e: Exception) {
                    Log.d("CK_HOME", "No pude leer BACKUP: ${e.message}")
                }
                Log.d("RUTINA_HOME", "========== FIN RUTINA ==========")

            } catch (e: Exception) {
                Log.d("RUTINA_HOME", "Error rutina: ${e.message}")
            }
        }
    }
    //android:label="@string/app_name"
    //android:label="@string/app_name"
    //android:alpha="0.25"
}



