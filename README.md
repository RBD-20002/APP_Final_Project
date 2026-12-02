<h1 align="center">StockBox 📦✨</h1>
<p align="center">
  Aplicación Nativa de Gestión de Inventarios y Almacenes Personales con UI Glassmorphism
</p>

<p align="center">
  <b>Kotlin · Jetpack Compose · Material 3 · MVVM + UDF · Hilt · Retrofit · DataStore · iText7</b>
</p>

---

## 📱 Descripción General

**StockBox** (`com.example.finalproject`) es una aplicación móvil nativa para Android desarrollada en **Kotlin** y **Jetpack Compose** orientada a la organización de inventarios por categorías, control de stock en tiempo real, gestión de atributos dinámicos por producto e importación/exportación de datos en CSV y PDF[cite: 23, 24, 27, 30].

La interfaz está construida sobre un sistema de diseño personalizado estilo **Glassmorphism** (`GlassStyles`), con tarjetas translúcidas, degradados cian/esmeralda sobre fondo técnico isométrico y componentes modulares reutilizables, conectada a una API REST propia mediante autenticación JWT sin estado (*stateless*)[cite: 25, 28, 35, 39].

---

## 🎯 Objetivos Técnicos del Proyecto

- Aplicar arquitectura **MVVM con Flujo Unidireccional de Datos (UDF)** mediante contratos explícitos de `UiState` y `UiEvent` en cada pantalla[cite: 23].
- Implementar navegación tipada y segura en tiempo de compilación con **Navigation Compose + Kotlin Serialization** (`NavRoute`)[cite: 26].
- Gestionar autenticación con **JWT + DataStore Preferences** (`SessionDataStore`), inyección automática de tokens (`AuthInterceptor`) y redirección reactiva según el estado de sesión (`SessionNavEffect`)[cite: 26, 28].
- Soportar **atributos dinámicos** por producto (`Map<String, JsonElement>`) adaptados a cada necesidad (texto libre, fechas con `DatePickerDialog` y estados predefinidos)[cite: 23, 28, 29].
- Integrar **importación masiva desde CSV** y **exportación de reportes tabulares a PDF** mediante el Storage Access Framework (`ActivityResultContracts`)[cite: 23, 27].

---

## 📸 Capturas de la Aplicación

### 🔐 Autenticación

| Inicio de Sesión (`1.jpg`) | Registro de Usuario (`2.jpg`) |
| :---: | :---: |
| <img src="docs/images/1.jpg" width="280" alt="Iniciar Sesión" /> | <img src="docs/images/2.jpg" width="280" alt="Crear Cuenta" /> |

---

### 🗂️ Categorías

| Pantalla de Categorías (`3.jpg`) | Nueva Categoría - Modal (`4.jpg`) |
| :---: | :---: |
| <img src="docs/images/3.jpg" width="280" alt="Pantalla de Categorías" /> | <img src="docs/images/4.jpg" width="280" alt="Crear Nueva Categoría" /> |

---

### 📦 Listado y Creación de Productos

| Categoría Vacía (`5.jpg`) | Nuevo Producto (`6.jpg`) | Listado con Stock Rápido (`7.jpg`) |
| :---: | :---: | :---: |
| <img src="docs/images/5.jpg" width="250" alt="Listado Vacío de Productos" /> | <img src="docs/images/6.jpg" width="250" alt="Formulario Crear Producto" /> | <img src="docs/images/7.jpg" width="250" alt="Listado de Productos con Contador" /> |

---

### 🧩 Atributos Dinámicos y Detalle / Eliminación

| Agregar Atributo Dinámico (`8.jpg`) | Detalle y Confirmación de Borrado (`9.jpg`) |
| :---: | :---: |
| <img src="docs/images/8.jpg" width="280" alt="Modal Agregar Atributo Dinámico" /> | <img src="docs/images/9.jpg" width="280" alt="Detalle de Producto y Confirmación de Eliminación" /> |

---

## 🏗️ Arquitectura y Flujo de Datos

La aplicación sigue una arquitectura limpia en capas basada en **MVVM + UDF (Unidirectional Data Flow)** con inyección de dependencias mediante **Dagger Hilt**:

```text
Compose UI (Screens + Reusable Glass Components)
       │  emite UiEvent
       ▼
ViewModel (@HiltViewModel + StateFlow<UiState>)
       │
       ├──► Domain UseCases (CsvImportUseCase, PdfExportUseCase)
       │
       └──► Repository (Result<T> + safeApiCall)
                 ├──► Local: SessionDataStore (Preferences DataStore + caché en memoria)
                 └──► Remote: Retrofit + OkHttp (AuthInterceptor + Kotlinx Serialization)
```

### Principios Clave

- **Estado Reactivo e Inmutable:** Cada pantalla expone un único `StateFlow<*UiState>` recolectado con `collectAsStateWithLifecycle()` y recibe eventos sellados (`sealed interface *UiEvent`)[cite: 23, 26].
- **Gestión Centralizada de Sesión:** `SessionViewModel` observa `authRepository.currentSession` y `SessionNavEffect` redirige automáticamente entre el grafo público (`Login` / `Register`) y el grafo autenticado (`Category` / `ProductList` / `ProductDetail` / `ProductForm`)[cite: 26].
- **Seguridad en Red:** `AuthInterceptor` adjunta automáticamente la cabecera `Authorization: Bearer <token>` a todas las peticiones salientes, y `safeApiCall` / `safeUnitApiCall` encapsulan respuestas y errores HTTP/IO en `Result<T>`[cite: 28].

---

## 🗂️ Estructura del Proyecto

```text
com.example.finalproject
│
├── component/                      # Componentes UI reutilizables estilo Glassmorphism
│   ├── ActionButtons.kt            # Botones dobles Cancelar / Guardar-Crear
│   ├── AddCard.kt                  # Tarjeta de acción rápida "+"
│   ├── AttributeTitleDialog.kt     # Diálogo para nombrar atributos de texto
│   ├── AttributeTypeDialog.kt      # Selector de tipo de atributo (Texto, Fecha, Estado)
│   ├── BottomBar.kt                # Barra de navegación inferior contextual
│   ├── ButtomDelete.kt             # Botón de eliminación con acento coral
│   ├── CamImageSelector.kt         # Selector de imagen desde galería o cámara (FileProvider)
│   ├── CategoryCard.kt             # Tarjeta cuadrada de categoría con icono
│   ├── CategoryGrid.kt             # Cuadrícula LazyVerticalGrid de categorías
│   ├── CounterButtons.kt           # Controles "-" y "+" para stock rápido
│   ├── CreateCategoryDialog.kt     # Diálogo de creación de categoría con selector de icono
│   ├── CustomCheckBox.kt           # Checkbox personalizado ("Recordar sesión")
│   ├── CustomInputField.kt         # Campo de texto estilizado con soporte readOnly
│   ├── DeleteConfirmDialog.kt      # Confirmación modal antes de eliminar
│   ├── DynamicAttributeGrid.kt     # Renderizado dinámico según tipo (Texto, Fecha, Estado)
│   ├── FileActionButtons.kt        # Botones Importar CSV / Exportar PDF
│   ├── GlassDialog.kt              # Contenedor base de diálogos translúcidos
│   ├── LocationField.kt            # Campo de tienda con botón para abrir ubicación en Maps
│   ├── MainScaffold.kt             # Scaffold base transparente con fondo personalizado
│   ├── PasswordInputField.kt       # Input de contraseña con toggle de visibilidad
│   ├── ProductCardItem.kt          # Tarjeta resumen de producto en listado
│   ├── ProductFieldSection.kt      # Sección de campos base del producto
│   ├── ProductList.kt              # Lista LazyColumn de productos
│   ├── Search.kt                   # Barra de búsqueda con popup de sugerencias en vivo
│   └── StatusDropdownSelector.kt   # Selector desplegable de estado (Ninguno, Guardado, Prestado)
│
├── data/
│   ├── di/                         # Módulos Hilt (DataStoreModule, NetworkModule, RepositoryModule)
│   ├── local/datastore/            # Persistencia de sesión y token (SessionDataStore, SessionPreferences)
│   ├── remote/
│   │   ├── api/                    # Interfaces Retrofit (AuthApiService, CategoryApiService, ProductApiService)
│   │   ├── dto/                    # DTOs serializables organizados por dominio (auth, category, product)
│   │   └── interceptor/            # AuthInterceptor (JWT Bearer) y NetworkLoggingInterceptor
│   └── repository/                 # Repositorios e implementación de safeApiCall / safeUnitApiCall
│
├── domain/usecase/                 # Casos de uso de negocio (CsvImportUseCase, PdfExportUseCase)
├── model/                          # Modelos de dominio de UI (Category, Product, UserSession, etc.)
├── navigation/                     # Grafo tipado (AppNavHost, NavRoute, NavAction, SessionViewModel)
├── page/                           # Pantallas y ViewModels organizados por funcionalidad
│   ├── auth/
│   │   ├── login/                  # LoginScreen, LoginViewModel, LoginUiState, LoginUiEvent
│   │   └── register/               # RegisterScreen, RegisterViewModel, RegisterUiState, RegisterUiEvent
│   ├── category/                   # CategoryScreen, CategoryViewModel, CategoryUiState, CategoryUiEvent
│   └── product/
│       ├── detail/                 # ProductDetailScreen, ProductDetailViewModel, State & Event
│       ├── form/                   # ProductFormScreen, ProductFormViewModel, State & Event
│       └── list/                   # ProductListScreen, ProductListViewModel, State & Event
├── ui/theme/                       # Tema de la app y sistema de estilos GlassStyles
├── FinalProjectApp.kt              # Clase Application anotada con @HiltAndroidApp
└── MainActivity.kt                 # Punto de entrada Single-Activity con Edge-to-Edge
```

---

## 🚀 Funcionalidades Principales

### 🔐 Autenticación y Sesión Persistente
- Inicio de sesión (`LoginScreen`) y registro de cuentas (`RegisterScreen`) con validación local de campos y coincidencia de contraseñas[cite: 23].
- Opción **"Recordar inicio de sesión"**: guarda el token y los datos del usuario en disco con `DataStore Preferences` o los mantiene únicamente en memoria durante la sesión activa (`SessionDataStore`)[cite: 23, 28].

### 🗂️ Gestión de Categorías
- Visualización en cuadrícula (`CategoryGrid`) con iconos personalizados por tipo (`Clothing`, `Food`, `Tools`, `Electronics`, `Health`, `General`)[cite: 23, 29].
- Creación de categorías mediante diálogo modal (`CreateCategoryDialog`) y filtrado instantáneo con barra de búsqueda y sugerencias[cite: 23].

### 📦 Inventario de Productos y Atributos Dinámicos
- **CRUD Completo:** Listado por categoría, vista de detalle en modo lectura, creación y edición de productos[cite: 23, 26].
- **Control Rápido de Stock:** Botones `+` y `-` directamente en cada tarjeta (`ProductCardItem`) para actualizar cantidades contra la API con un toque[cite: 23, 29].
- **Atributos Dinámicos (`DynamicAttributeGrid`):** Permite añadir campos personalizados a cada producto en tres modalidades[cite: 23, 29]:
  - `TEXT`: Campos personalizados definidos por el usuario (ej. *Talla*, *Marca*, *Material*)[cite: 29, 30, 33].
  - `DATE`: Selector de fecha nativo (`DatePickerDialog`) formateado en `dd/MM/yyyy`[cite: 29].
  - `STATUS`: Selector desplegable (`NINGUNO`, `GUARDADO`, `PRESTADO`)[cite: 29, 30].
- **Cámara, Galería y Geolocalización:** Captura de fotos con cámara mediante `FileProvider` o selección desde galería (`CamImageSelector`) con carga asíncrona vía **Coil**, además de apertura directa de la tienda en Google Maps (`geo:0,0?q=...`) desde `LocationField`[cite: 29].

### 📄 Importación CSV y Exportación PDF
- **Importación Masiva (`CsvImportUseCase`):** Lee archivos `.csv` (delimitados por `,` o `;`), valida columnas obligatorias (`nombre`, `cantidad`, `precio`, `tienda`), soporta estado opcional y parsea atributos dinámicos con formato `clave:valor|clave2:valor2`[cite: 27].
- **Exportación a PDF (`PdfExportUseCase`):** Genera reportes tabulares listos para compartir o imprimir con **iText7**, incluyendo resumen de cantidades, precios, tienda, estado y atributos dinámicos de los productos filtrados[cite: 23, 27].

---

## 🛠️ Stack Tecnológico

| Categoría | Tecnología |
| :--- | :--- |
| **Lenguaje** | Kotlin |
| **Interfaz de Usuario** | Jetpack Compose + Material 3 (Diseño Glassmorphism) |
| **Arquitectura** | MVVM + Unidirectional Data Flow (UDF) |
| **Inyección de Dependencias** | Dagger Hilt |
| **Navegación** | Navigation Compose (Type-Safe Routes) |
| **Red y Serialización** | Retrofit + OkHttp + Kotlinx Serialization |
| **Almacenamiento Local** | Jetpack DataStore (Preferences) |
| **Carga de Imágenes** | Coil (`AsyncImage`) + `FileProvider` |
| **Generación de Documentos** | iText7 PDF + `ContentResolver` (CSV) |

---

## ⚙️ Configuración y Ejecución

1. **Clonar el repositorio:**
   ```bash
   git clone [https://github.com/TU_USUARIO/TU_REPOSITORIO.git](https://github.com/TU_USUARIO/TU_REPOSITORIO.git)
   ```
2. **Configurar la URL del Backend (`NetworkModule.kt`):**
   Ajusta la constante `BASE_URL` en `data/di/NetworkModule.kt` según tu entorno de pruebas:
   ```kotlin
   // Dispositivo físico conectado por USB (usando adb reverse tcp:8080 tcp:8080)
   private const val BASE_URL = "[http://127.0.0.1:8080/](http://127.0.0.1:8080/)"

   // Emulador de Android Studio
   // private const val BASE_URL = "[http://10.0.2.2:8080/](http://10.0.2.2:8080/)"
   ```
3. **Levantar el Backend:** Asegúrate de tener ejecutándose la API REST (`Storage API Management`) en el puerto `8080` junto con MongoDB.
4. **Compilar y ejecutar:** Abre el proyecto en **Android Studio**, sincroniza Gradle y ejecuta en un emulador o dispositivo físico.

---

## 📜 Licencia

Proyecto desarrollado con fines académicos y de portafolio. Todos los derechos reservados © 2026.

## 👤 Autor

Desarrollado por **TU NOMBRE** — *Android Developer (Kotlin · Jetpack Compose · Clean Architecture)*
