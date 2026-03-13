# EventosYA - Sistema Profesional de Control de Eventos

Este proyecto es una aplicación Android moderna desarrollada con **Jetpack Compose** y **Firebase**, diseñada para la gestión integral de eventos, venta de entradas y validación de accesos mediante códigos QR.

## 🚀 Funcionalidades Principales

### 1. Sistema de Autenticación y Roles
*   **Login y Registro**: Integración con Firebase Auth.
*   **Gestión de Sesiones**: Control de estado global que permite cerrar sesión y redirigir al Login de forma instantánea.
*   **Roles de Usuario**:
    *   **Admin**: Control total del sistema, creación de eventos y gestión de permisos del staff.
    *   **Staff**: Personal autorizado exclusivamente para la validación de tickets mediante cámara.
    *   **Cliente**: Usuario final que puede ver eventos y gestionar sus entradas compradas (Wallet).

### 2. Panel de Administración (Dashboard)
*   **Visualización Adaptativa**: Interfaz optimizada para móviles y tablets mediante `BoxWithConstraints`.
*   **Eventos en Tiempo Real**: Sincronización constante con Firestore para mostrar la lista de eventos actualizada.
*   **Historial de Ingresos**: Panel que muestra los últimos 5 escaneos realizados, indicando qué miembro del Staff validó el ticket y a qué hora exacta.

### 3. Escáner de QR Profesional
*   **Motor de Cámara**: Implementado con **CameraX** para un rendimiento fluido.
*   **Inteligencia Artificial**: Uso de **ML Kit Barcode Scanning** para una lectura rápida y precisa de códigos QR.
*   **Validación Atómica**: Uso de `WriteBatch` en Firestore para asegurar que, al escanear, el ticket se marque como "Usado" y se cree el registro de auditoría simultáneamente (operación todo-o-nada).

### 4. Billetera Digital (Wallet)
*   **Generación de QR**: Generación dinámica de códigos QR utilizando un proveedor estable y seguro con codificación de URLs.
*   **Estado de Tickets**: Indicadores visuales claros para tickets válidos (verdes) y usados (grises).

---

## 🛠️ Tecnologías Utilizadas

*   **Lenguaje**: Kotlin 2.0.21
*   **UI**: Jetpack Compose con Material Design 3
*   **Base de Datos**: Firebase Firestore (NoSQL)
*   **Autenticación**: Firebase Auth & Google Identity
*   **Imágenes**: Coil para carga asíncrona de QRs.
*   **Arquitectura**: MVVM (Model-View-ViewModel) con estados reactivos.
*   **SDK Mínimo**: API 26 (Android 8.0)
*   **SDK de Compilación**: API 36

---

## 🔐 Seguridad y Reglas de Firestore

Se implementaron reglas de seguridad avanzadas en Firebase para proteger los datos:
*   Los clientes solo pueden leer sus propios tickets.
*   Solo el **Admin** puede crear eventos y cambiar roles de usuarios.
*   El **Staff** tiene permisos específicos para actualizar el estado de los tickets y crear logs de escaneo, pero no puede ver la gestión de usuarios.

---

## 🔧 Configuración del Entorno

1.  Sincronizar el proyecto con los archivos Gradle.
2.  Asegurarse de tener el archivo `google-services.json` configurado en la carpeta `app/`.
3.  Permisos: La app solicitará acceso a la **Cámara** para la funcionalidad de escaneo.

---
*Desarrollado con ❤️ para la gestión profesional de eventos.*
