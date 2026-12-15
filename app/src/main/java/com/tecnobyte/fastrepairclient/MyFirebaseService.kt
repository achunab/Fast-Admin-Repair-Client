package com.tecnobyte.fastrepairclient

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("FCM", "Nuevo token: $token")

        val prefs = getSharedPreferences("Sesion", MODE_PRIVATE)
        prefs.edit().putString("fcmToken", token).apply()

        val idUsuario = prefs.getString("idUsuario", null)
        val logueado = prefs.getBoolean("logueado", false)

        if (logueado && !idUsuario.isNullOrEmpty()) {
            FirebaseFirestore.getInstance()
                .collection("usuarios")
                .document(idUsuario)
                .update(
                    mapOf(
                        "fcmToken" to token,
                        "tokenActualizado" to System.currentTimeMillis()
                    )
                )
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        Log.d("FCM", "Notificación recibida: ${message.notification?.title}")
    }
}