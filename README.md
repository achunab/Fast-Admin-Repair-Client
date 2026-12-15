# 🛠️ Fast Admin Repair - Client
App Android para que el cliente reporte fallas de sus equipos y siga el estado de su reparación.

El cliente crea su incidencia, el técnico la ve en su panel de admin y la actualiza a En Curso / Finalizada.

## 📱 Screenshots
| Login | Panel | Nueva Incidencia | En Revisión |
| :---: | :---: | :---: | :---: |
| ![Splash](screenshots/splash.jpeg) | ![Login](screenshots/login.jpeg) | ![Panel](screenshots/dashboard.jpeg) | ![Nueva](screenshots/nueva.jpeg) | ![Lista](screenshots/incidencia.jpeg) |

## ✨ Funciones

- Login con usuario y contraseña
- Panel de Incidencias personalizado: por el nombre del cliente
- Crear Nueva Incidencia con descripción y fecha
- Ver incidencias En Curso
- Ver incidencias Finalizadas
- Seguimiento de estado: `pendiente` / `en curso` / `finalizada`
- Cerrar sesión
-
- ## 🛠️ Tecnologías

- Kotlin + Android Studio
- Firebase Firestore
- Material Design
- ROOM

- ## 📂 Estructura

- app/
├── LoginActivity
├── DashboardActivity
├── NuevaIncidenciaActivity

## 🚀 Cómo usar

1. Clona el repo
2. Ábrelo en Android Studio
3. Conecta tu `google-services.json` de Firebase
4. Corre la app

---
Hecho con 💙 para simplificar el soporte técnico inhouse.
