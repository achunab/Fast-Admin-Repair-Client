package com.tecnobyte.fastrepairclient.ui.finalizadas

import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.room.Room
import com.tecnobyte.fastrepairclient.R
import com.tecnobyte.fastrepairclient.data.local.AppDatabase
import com.tecnobyte.fastrepairclient.data.local.DatabaseProvider
import com.tecnobyte.fastrepairclient.ui.adapter.IncidenciaAdapter
import kotlinx.coroutines.launch

class FinalizadasActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_finalizadas)

        val rv = findViewById<RecyclerView>(R.id.rvFinalizadas)
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        btnBack.setOnClickListener { finish() }

        //val db = Room.databaseBuilder(this, AppDatabase::class.java, "fastrepair.db").fallbackToDestructiveMigration().build()
        val db = DatabaseProvider.getDatabase(this)
        rv.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            // Traemos solo las incidencias que están finalizadas
            val lista = db.incidenciaDao().getFinalizadas()
            rv.adapter = IncidenciaAdapter(lista)
        }
    }
    //android:background="#C8E6C9"
}