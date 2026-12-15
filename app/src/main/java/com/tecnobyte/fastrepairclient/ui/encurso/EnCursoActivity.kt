package com.tecnobyte.fastrepairclient.ui.encurso

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tecnobyte.fastrepairclient.R
import com.tecnobyte.fastrepairclient.data.local.DatabaseProvider
import com.tecnobyte.fastrepairclient.ui.adapter.IncidenciaAdapter
import kotlinx.coroutines.launch

class EnCursoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_en_curso)

        val prefs = getSharedPreferences("Sesion", MODE_PRIVATE)
        val nombre = prefs.getString("nombreCompleto", "Usuario")

        val rv = findViewById<RecyclerView>(R.id.rvEnCurso)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        //val db = Room.databaseBuilder(this, AppDatabase::class.java, "fastrepair.db").fallbackToDestructiveMigration().build()
        val db = DatabaseProvider.getDatabase(this)
        rv.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            // Traemos solo las incidencias que están pendientes o en revisión
            Log.d("Tabla incidencias en ROOM", "Total de incidencias almacenadas: ${db.incidenciaDao().getAll().size}")
            val lista = db.incidenciaDao().getIncidenciasporpersona(nombre)
            rv.adapter = IncidenciaAdapter(lista)
        }
    }
    //android:background="#FFF9C4"
}