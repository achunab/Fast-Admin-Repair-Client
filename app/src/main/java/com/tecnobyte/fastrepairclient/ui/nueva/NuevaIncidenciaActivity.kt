package com.tecnobyte.fastrepairclient.ui.nueva

import android.content.Context
import android.os.Bundle
import android.graphics.Color
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.tecnobyte.fastrepairclient.data.local.entity.Incidencia
import com.tecnobyte.fastrepairclient.databinding.ActivityNuevaIncidenciaBinding
import android.util.Log
import android.view.View
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.google.android.material.snackbar.Snackbar

class NuevaIncidenciaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNuevaIncidenciaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNuevaIncidenciaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener {
            finish() // Regresa al Home
        }

        val rootView = findViewById<View>(android.R.id.content)

        val snackbar = Snackbar.make(rootView, "", Snackbar.LENGTH_LONG)
        /*snackbar.setTextColor(Color.WHITE)
        snackbar.setActionTextColor(Color.CYAN)
        snackbar.anchorView = binding.btnGuardar
        snackbar.show()*/

        val fechaActual = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        binding.etFecha.setText(fechaActual)

        val textoDefault = "Ej: mi impresora no imprime"
        binding.etDescripcion.setText(textoDefault)

        //binding.etDescripcion.setText("Ej: mi impresora no imprime")

        // Si el usuario desea escribir su incidencia se borra el texto por default.
        binding.etDescripcion.setOnFocusChangeListener { _, tieneFoco ->
            if (tieneFoco && binding.etDescripcion.text.toString() == textoDefault) {
                binding.etDescripcion.setText("")
            }
        }

        // Si el usuario desea cancelar la acción de guardar
        // regresamos el texto por default Ej: mi impresora no imprime.
        binding.btnCancelar.setOnClickListener {
            binding.etDescripcion.setText(textoDefault)
        }

        binding.btnGuardar.setOnClickListener {
            val descripcion = binding.etDescripcion.text.toString()
            val fechaIncidencia = binding.etFecha.text.toString()

            if (descripcion.isEmpty() || descripcion.isEmpty()) {
                Toast.makeText(this, "No dejar campos vacíos!!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val prefs = getSharedPreferences("Sesion", Context.MODE_PRIVATE)
            val idAreaDelUsuarioLogeado = prefs.getLong("idarea", 0).toInt() // .toInt() porque la Incidencia lo espera como Int
            val areaUsuario = prefs.getString("nombrearea","")
            val nombreUsuario = prefs.getString("nombreCompleto","")
            //val fechaIncidencia = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

            // 1. Guardar local (Room)
            val incidencia = Incidencia(
                idFirestore = "",
                idArea = idAreaDelUsuarioLogeado, //1,//prefs.getIdArea(),
                idSoporte = 1,
                nombreArea = areaUsuario,
                nombrePersona = nombreUsuario,
                descripcion = descripcion,
                estado = "en espera",
                fecha = fechaIncidencia,
                fechaatencion = "",
                fechafin = "",
                feedbacksoporte ="en espera"
            )

            lifecycleScope.launch {
                val db = com.tecnobyte.fastrepairclient.data.local.DatabaseProvider.getDatabase(applicationContext)
                /*db.areaDao().insert(
                    Area(
                        id =3,
                        nombre = "Finanzas"
                    )
                )
                db.soporteDao().insert(
                    Soporte(
                        id = 3,
                        nombreAsesor = "Taisa Farmiga",
                        puesto = "Jefe Técnico"
                    )
                )*/
                //Insertamos la incidencia en base local(tabla incidencia)
                db.incidenciaDao().insert(incidencia)
                Log.d("INCIDENCIAS NUEVA", "Total de incidencias guardadas: ${db.incidenciaDao().getAll().size}")
                Log.d("INCIDENCIAS NUEVA", "DB Path: ${getDatabasePath("fastrepair.db").absolutePath}")

                val tamanio = (db.incidenciaDao().getAll().size + 1)
                // 2. Subir a Firebase
                val firestore = Firebase.firestore
                val data = hashMapOf(
                    "id" to tamanio,
                    //"idArea" to idAreaDelUsuarioLogeado,
                    "idArea" to idAreaDelUsuarioLogeado,
                    "nombreArea" to areaUsuario,
                    "nombrePersona" to nombreUsuario,
                    "idSoporte" to 1,
                    "descripcion" to descripcion,
                    "estado" to "en espera",
                    "fecha" to System.currentTimeMillis(),
                    "fechaatencion" to 0L,
                    "fechafin" to 0L,
                    "feedbacksoporte" to "en espera"
                )
                firestore.collection("incidencias").add(data).addOnSuccessListener {
                    //V1
                    //Toast.makeText(this@NuevaIncidenciaActivity, "Incidencia enviada \n al área de soporte técnico ⚒\uFE0F \n y subido a nube ☁️", Toast.LENGTH_LONG).show()
                    //Toast.makeText(this@NuevaIncidenciaActivity, "Subido a nube ☁️", Toast.LENGTH_SHORT).show()

                    //V2 SnackBar
                    // Texto con saltos de línea
                    snackbar.setText("Incidencia enviada al área de soporte técnico ⚒️ y subido a la nube ☁️")

                    // Color personalizable
                    //snackbar.setBackgroundTint(getColor(R.color.black)) // o tu color primario
                    snackbar.setTextColor(Color.WHITE)
                    snackbar.setActionTextColor(Color.CYAN)
                    snackbar.anchorView = binding.btnGuardar
                    snackbar.show()
                }
                binding.root.postDelayed({ finish() }, 1500)
                //finish()
            }
        }
    }
}