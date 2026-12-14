# CapucareApp

Proyecto correspondiente a la Evaluación Final Transversal (EFT) de Desarrollo de Aplicaciones Móviles (**DSY1105**). **CapucareApp** es una aplicación móvil nativa en Android que permite gestionar de forma ágil y centralizada el inventario, control de stock crítico, adjunto de evidencia fotográfica, escaneo de códigos y trazabilidad de movimientos de insumos operativos y clínicos.

---

## 1. Integrantes del Equipo
- **Constanza Carrasco:** Backend, Base de Datos (MySQL), Microservicios REST (Spring Boot) e integración de interfaz (Galería y Tema Material 3).
- **Thian Pereira:** Interfaz de Usuario (Jetpack Compose), Consumo de API Externa (`mindicador.cl`) y Localización (Multi-idioma).
- **Jesús Serrano:** Arquitectura (MVVM), Persistencia Local (Room/Corrutinas), Cliente de Red (Retrofit), Pruebas Unitarias (QA), Seguridad y Release (APK firmado).

---

## 2. Funcionalidades Principales
- **Interfaz Nativa y Adaptable:** Desarrollada íntegramente con **Jetpack Compose** y **Material Design 3**, incluyendo animaciones funcionales de estado y soporte multi-idioma (`values` / `values-en`).
- **Arquitectura MVVM Desacoplada:** Separación estricta de responsabilidades entre vistas (`ui/screens`), gestión de estado reactivo (`ViewModel` con `StateFlow`, `viewModelScope` y `Dispatchers.IO`), repositorios (`data/repository`) y fuentes de datos.
- **Persistencia Local y Caché Offline:** Implementación de base de datos local con **Room** (`cappucare_database`) para garantizar disponibilidad inmediata de insumos e historial de movimientos sin bloqueo del hilo principal.
- **Recursos Nativos del Dispositivo:**
   1. **Escáner de Códigos:** Integración con Google Play Services Code Scanner para lectura rápida de códigos de insumos.
   2. **Selector de Galería:** Acceso seguro mediante `ActivityResultContracts.GetContent()` para adjuntar fotografías locales a los insumos registrados.
   3. **Notificaciones Locales:** Alertas nativas del sistema (`NotificationHelper` con permiso `POST_NOTIFICATIONS`) cuando un insumo desciende a nivel de stock crítico.
- **Integración Full-Stack y API Externa:** Sincronización CRUD con microservicios propios en **Spring Boot + MySQL** y consulta en tiempo real de indicadores económicos diarios (`mindicador.cl`) sin interferir con el flujo local.
- **Pruebas Unitarias:** Suite automatizada con JUnit y corrutinas (`InsumoViewModelTest`) que valida reglas de negocio, control de duplicados, alertas de stock crítico y formularios.

---

## 3. Endpoints Utilizados

### API Externa (Indicadores Económicos — `mindicador.cl`)
- `GET` `https://mindicador.cl/api` — Obtiene los indicadores económicos diarios (UF, UTM, Dólar Observado, Euro) para su visualización en tiempo real dentro de la pestaña de Indicadores.

### Microservicios Propios (Spring Boot — Puerto `8080`)

**Gestión de Insumos (`/api/insumos`):**
- `GET` `/api/insumos` — Lista todos los insumos registrados en la base de datos.
- `GET` `/api/insumos/{id}` — Obtiene el detalle de un insumo específico por su ID.
- `POST` `/api/insumos` — Registra un nuevo insumo en el inventario.
- `PUT` `/api/insumos/{id}` — Actualiza los datos o stock de un insumo existente.
- `DELETE` `/api/insumos/{id}` — Elimina un insumo del sistema.

**Historial de Movimientos (`/api/movimientos`):**
- `GET` `/api/movimientos` — Lista el historial completo de entradas y salidas de stock.
- `GET` `/api/movimientos/{id}` — Consulta un movimiento específico por su ID.
- `POST` `/api/movimientos` — Registra un nuevo movimiento de inventario.
- `PUT` `/api/movimientos/{id}` — Actualiza un registro de movimiento.
- `DELETE` `/api/movimientos/{id}` — Elimina un movimiento del historial.

---

## 4. Estructura del Código Fuente (App Móvil y Microservicios)

El repositorio integra tanto el código fuente de la aplicación Android como el proyecto backend en Spring Boot:

```text
CapucareApp/
├── app/                                      # Aplicación Móvil Android (Kotlin + Jetpack Compose)
│   ├── keystore/                             # Almacenamiento de certificado de firma (.jks)
│   ├── release/                              # APK release firmado listo para distribución
│   └── src/
│       ├── main/java/com/example/capucareapp/
│       │   ├── data/
│       │   │   ├── local/                    # Room (AppDatabase, InsumoDao, Entidades)
│       │   │   ├── network/                  # Retrofit (ApiService, MindicadorApiService, DTOs)
│       │   │   └── repository/               # Repositorios (InsumoRepository, IndicadoresRepository)
│       │   ├── ui/
│       │   │   ├── screens/                  # Pantallas Compose (Inventario, Registro, Historial, Indicadores)
│       │   │   ├── theme/                    # Tema Material 3, tipografía y paleta de colores
│       │   │   └── viewmodel/                # ViewModels y gestión de estados (StateFlow)
│       │   └── util/                         # Utilidades nativas (NotificationHelper, validaciones)
│       └── test/java/com/example/capucareapp/
│           └── InsumoViewModelTest.kt        # Pruebas unitarias de lógica de negocio
├── src/                                      # Microservicios Backend (Spring Boot)
│   └── main/
│       ├── java/com/example/Cappucare_Backend/
│       │   ├── controller/                   # Controladores REST (/api/insumos, /api/movimientos)
│       │   ├── model/                        # Entidades JPA (MySQL)
│       │   ├── repository/                   # Interfaces Spring Data JPA
│       │   └── service/                      # Lógica de negocio del backend
│       └── resources/
│           └── application.properties        # Configuración de puerto 8080 y conexión MySQL
├── build.gradle.kts                          # Configuración global de plugins Gradle
└── settings.gradle.kts                       # Definición de módulos del proyecto