package com.tecnobyte.fastrepairclient.data

import android.content.Context

class PrefsManager(context: Context){
    private val prefs = context.getSharedPreferences("fastrepair", Context.MODE_PRIVATE)
    fun saveLogin(nombre: String, idArea: Int, password: String){
        prefs.edit().putString("nombre",nombre).putInt("idArea",idArea).putString("pass", password).apply()
    }
    fun getNombre(): String = prefs.getString("nombre","")!!
    fun getIdArea(): Int = prefs.getInt("idArea",0)
}
