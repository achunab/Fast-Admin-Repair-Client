const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

exports.sendPushNotification = onDocumentCreated("notificaciones/{notifId}", async (event) => {
  const data = event.data.data();
  
  const token = data.token;
  const titulo = data.titulo || "FastRepairClient";
  const mensaje = data.mensaje || "Tienes una nueva notificación";

  if (!token) {
    console.log("No hay token FCM");
    return null;
  }

  const payload = {
    notification: {
      title: titulo,
      body: mensaje,
    },
    token: token,
  };

  try {
    const response = await getMessaging().send(payload);
    console.log("Notificación enviada:", response);
    return response;
  } catch (error) {
    console.error("Error enviando notificación:", error);
    return null;
  }
});