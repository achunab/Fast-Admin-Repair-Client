package com.tecnobyte.fastrepairclient.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.tecnobyte.fastrepairclient.R
import com.tecnobyte.fastrepairclient.data.PrefsManager
import com.tecnobyte.fastrepairclient.data.local.AppDatabase
import com.tecnobyte.fastrepairclient.ui.home.HomeActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //Si el usuario ya se logeo y nunca cerró su sesión
        //Mostramos el dashboard
        val prefs = getSharedPreferences("Sesion", MODE_PRIVATE)
        val estaLogueado = prefs.getBoolean("logueado", false)

        if(estaLogueado){
            // Ya hay sesión iniciada, mostramos el Dashboard
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
            return // Importante para que no siga cargando el login
        }
        setContentView(R.layout.activity_login)
        //val prefs = PrefsManager(this)

        //UI
        val etUser = findViewById<EditText>(R.id.etUsuario)
        val etPass = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnCancel = findViewById<Button>(R.id.btnCancelar)

        etUser.setText("Escriba su usuario")

        etUser.setOnFocusChangeListener { _, tieneFoco ->
            if (tieneFoco && etUser.text.toString() == "Escriba su usuario") {
                etUser.setText("")
            } else if (!tieneFoco && etUser.text.toString().isEmpty()) {
                etUser.setText("Escriba su usuario")
            }
        }

        etUser.setOnClickListener {
            if (etUser.text.toString() == "Escriba su usuario") {
                etUser.setText("")
            }
        }

        etPass.setText("password")

        etPass.setOnFocusChangeListener { _, tieneFoco ->
            if (tieneFoco && etPass.text.toString() == "password") {
                etPass.setText("")
            } else if (!tieneFoco && etPass.text.toString().isEmpty()) {
                etPass.setText("password")
            }
        }
        etPass.setOnClickListener {
            if (etPass.text.toString() == "password") {
                etPass.setText("")
            }
        }

        btnCancel.setOnClickListener {
            // 1. Regresamos textos
            etUser.setText("Escriba su usuario")
            etPass.setText("password")
            etPass.hint = "Escriba su contraseña"

            // 2. Quitamos el foco
            etUser.clearFocus()
            etPass.clearFocus()

            // 3. Ocultamos el teclado
            val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.hideSoftInputFromWindow(currentFocus?.windowToken, 0)

            // 4. Mensaje al usuario
            android.widget.Toast.makeText(this, "Se canceló el inicio de sesión", android.widget.Toast.LENGTH_LONG).show()
        }
        val db = Room.databaseBuilder(this, AppDatabase::class.java, "fastrepair").build()

        btnLogin.setOnClickListener {
            val user = etUser.text.toString()
            val pass = etPass.text.toString()

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Escriba sus credenciales para ingresar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val db = FirebaseFirestore.getInstance()
            db.collection("usuarios")
                .whereEqualTo("alias", user)
                .whereEqualTo("password", pass)
                .get()
                .addOnSuccessListener { res ->
                    if (res.isEmpty) {
                        Toast.makeText(this, "Alias o password incorrecto", Toast.LENGTH_SHORT).show()
                    } else {
                        val doc = res.documents[0]
                        // Guardamos los datos del usuario logeado
                        getSharedPreferences("Sesion", MODE_PRIVATE).edit {
                            //v1 putString("idUsuario", doc.id)
                            //putLong("idUsuario", doc.getLong("idusuario") ?: 0)
                            putLong("idUsuario", doc.getLong("idusuario") ?: 0L)
                            putString("nombreCompleto", doc.getString("nombrecompleto"))
                            putString("alias", doc.getString("alias"))
                            putLong("idarea", doc.getLong("idarea") ?: 0)
                            putBoolean("logueado", true)
                            putLong("ultima_actividad", System.currentTimeMillis()) // ESTO, BRUJI. ESTO, NENA.
                            putString("nombrearea", doc.getString("nombrearea"))
                        }
                        val usuarioActual = doc.id

                        // Después de validar credenciales
                        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                val token = task.result

                                // Guardamos el token y tiempo en la colección usuarios
                                FirebaseFirestore.getInstance()
                                    .collection("usuarios")
                                    .document(usuarioActual)
                                    .update(
                                        mapOf(
                                            "fcmToken" to token,
                                            "tokenActualizado" to System.currentTimeMillis()
                                        )
                                    )
                                    .addOnSuccessListener {
                                        // Guardamos el token en las SharedPreferences para tenerlo local
                                        prefs.edit().putString("fcmToken", token).apply()

                                        Toast.makeText(this, "Bienvenid@ ${doc.getString("nombrecompleto")}", Toast.LENGTH_SHORT).show()
                                        val intent = Intent(this, HomeActivity::class.java)
                                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        startActivity(intent)
                                        //v1 startActivity(Intent(this, HomeActivity::class.java))
                                        finish()
                                    }
                                    .addOnFailureListener {
                                        // Si falla Firestore, igual entramos a la apliación
                                        prefs.edit().putString("fcmToken", token).apply()
                                        Toast.makeText(this, "Bienvenid@ ${doc.getString("nombrecompleto")}", Toast.LENGTH_SHORT).show()
                                        startActivity(Intent(this, HomeActivity::class.java))
                                        finish()
                                    }
                            } else {
                                // Si no se pudo sacar el token, igual entramos a la apliación
                                Toast.makeText(this, "Bienvenid@ ${doc.getString("nombrecompleto")}", Toast.LENGTH_SHORT).show()
                                //v1 startActivity(Intent(this, HomeActivity::class.java))
                                val intent = Intent(this, HomeActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                                finish()
                            }
                        }
                    }
                }
        }
    }
}