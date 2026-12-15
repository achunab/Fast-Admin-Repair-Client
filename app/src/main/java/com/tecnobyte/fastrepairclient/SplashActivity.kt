package com.tecnobyte.fastrepairclient

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore
import com.tecnobyte.fastrepairclient.data.local.DatabaseProvider
import com.tecnobyte.fastrepairclient.data.local.entity.Area
import com.tecnobyte.fastrepairclient.data.local.entity.Backup
import com.tecnobyte.fastrepairclient.data.local.entity.Soporte
import com.tecnobyte.fastrepairclient.ui.login.LoginActivity
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SplashActivity : ComponentActivity() {
    // Función para saber si hay WiFi - solo WiFi, no datos
    private fun hayWifi(): Boolean {
        val connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var texto by remember { mutableStateOf("Sincronizando datos...") }
            val scope = rememberCoroutineScope()

            LaunchedEffect(Unit) {
                scope.launch {
                    try {
                        val db = DatabaseProvider.getDatabase(applicationContext)
                        val firestore = FirebaseFirestore.getInstance()

                        // colección areas(Firestore) a Area(Room-BD Local)
                        try {
                            texto = "Sincronizando áreas..."
                            val areasSnap = firestore.collection("areas").get().await()
                            val areas = areasSnap.documents.mapNotNull { doc ->
                                try {
                                    Area(
                                        //id = doc.id.toIntOrNull() ?: 0,
                                        id = doc.getLong("id")?.toInt() ?: 0,
                                        nombre = doc.getString("nombre") ?: doc.getString("nombre") ?: "Sin area"
                                    )
                                } catch (e: Exception) { null }
                            }
                            if (areas.isNotEmpty()) db.areaDao().insertAll(areas)
                        } catch (e: Exception) {
                            android.util.Log.e("SPLASH", "Falló la sincronización de la tabla areas: ${e.message}", e)
                        }

                        // colección soporte(Firestore) a Soporte(Room-BD Local)
                        try {
                            texto = "Sincronizando soporte..."
                            val soporteSnap = firestore.collection("soporte").get().await()
                            val soporte = soporteSnap.documents.mapNotNull { doc ->
                                try {
                                    Soporte(
                                        //id = doc.id.toIntOrNull() ?: 0,
                                        id = doc.getLong("id")?.toInt() ?: 0,
                                        idUsuario = doc.getLong("idUsuario")?.toInt() ?: 0,
                                        nombre = doc.getString("nombre") ?: "Sin nombre",
                                        perfil = doc.getString("perfil") ?: "Sin perfil"
                                    )
                                } catch (e: Exception) { null }
                            }
                            if (soporte.isNotEmpty()) db.soporteDao().insertAll(soporte)
                        } catch (e: Exception) {
                            android.util.Log.e("SPLASH", "Falló la sincronización de la tabla soporte: ${e.message}", e)
                        }

                        // colección incidencias(Firestore) a Soporte(Room-BD Local)
                        try {
                            fun convertirFecha(millis: Long?): String {
                                if (millis == null || millis == 0L) return ""
                                return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(millis))
                            }
                            texto = "Sincronizando incidencias..."
                            //val incidenciasSnap = firestore.collection("incidencias").get().await()
                            //val incidencias = incidenciasSnap.documents.mapNotNull { doc ->
                            val backupSnap = firestore.collection("incidencias").get().await()
                            val backups = backupSnap.documents.mapNotNull { doc ->
                                try {
                                    Backup(
                                        //id = doc.getLong("id")?.toInt() ?: 0, //no poner sino reemplaza los ids
                                        idFirestore = doc.id,
                                        idArea = doc.getLong("idArea")?.toInt() ?: 1,
                                        idSoporte = doc.getLong("idSoporte")?.toInt() ?: 1,
                                        nombreArea = doc.getString("nombreArea"),
                                        nombrePersona = doc.getString("nombrePersona"),
                                        descripcion = doc.getString("descripcion") ?: "",
                                        estado = doc.getString("estado") ?: "Pendiente",
                                        fecha = convertirFecha(doc.getLong("fecha")),
                                        fechaatencion = convertirFecha(doc.getLong("fechaatencion")),
                                        fechafin = convertirFecha(doc.getLong("fechafin")),
                                        feedbacksoporte = doc.getString("feedbacksoporte") ?: ""
                                    )
                                } catch (e: Exception) {
                                    Log.e("SPLASH", "Falló doc ${doc.id} de ${doc.getString("nombrePersona")} error: ${e.message}")
                                    e.printStackTrace()
                                    null
                                }
                            }
                            //V1 if (backups.isNotEmpty()) db.backupDao().insertAll(backups)
                            // === BARRIDO SOLO CON WIFI ===
                            if (backups.isNotEmpty()) {
                                if (hayWifi()) {
                                    Log.d("SPLASH", "Hay WiFi - haciendo barrido local ROOM antes de insertar")
                                    // Borramos todos los registros de la tabla backup
                                    db.backupDao().deleteAll()
                                    // Borramos todos los registros de la tabla incidencias
                                    // db.incidenciaDao().deleteAll()
                                    // Se descarga la información más actual de Firestore
                                    db.backupDao().insertAll(backups)
                                }else {
                                    Log.d("SPLASH", "No hay WiFi - no se toca lo local, se mantienen los registros")
                                    // No borramos ni insertamos, para no quedarnos sin nada
                                }
                            }
                            val registros = db.backupDao().getAllBackup()
                            Log.d("Tabla Backup", "Tabla Backup en Room: ${registros.size}")
                        } catch (e: Exception) {
                            android.util.Log.e("SPLASH", "Falló la sincronización con la tabla backup: ${e.message}", e)
                        }

                    } catch (e: Exception) {
                        android.util.Log.e("SPLASH", "Falló general: ${e.message}", e)
                    } finally {
                        startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
                        finish()
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.bg_fastrepair),
                    contentDescription = "Logo",
                    modifier = Modifier.size(150.dp)
                )
                Spacer(modifier = Modifier.height(32.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                Text(texto, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}