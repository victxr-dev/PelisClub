# Manual Técnico: **Gestor de Videoclub (CineGest)**

## 1. Introducción

### 1.1. Propósito del Documento

Este documento proporciona una descripción técnica detallada de la solución de software para la gestión de películas, clientes y préstamos. Está dirigido a desarrolladores, arquitectos de software y personal de mantenimiento que necesiten comprender la arquitectura, los componentes clave y el flujo de datos de la aplicación.

### 1.2. Resumen de la Solución

La aplicación es un sistema de escritorio (inferido por el uso de `SwingUtilities` y `JOptionPane`) desarrollado en Java. Su funcionalidad principal es gestionar el inventario de películas, un registro de clientes y la lógica de negocio para realizar y devolver préstamos de películas.

La arquitectura se basa en un acceso directo a la base de datos mediante **JDBC** y sigue un patrón **DAO (Data Access Object)** para separar la lógica de negocio del acceso a datos. Incluye un robusto sistema de manejo de excepciones personalizadas y un manejador global de errores para garantizar una experiencia de usuario estable.

### 1.3. Pila Tecnológica

- **Lenguaje:** Java
- **Interfaz de Usuario (UI):** Java Swing 
- **Acceso a Datos:** JDBC (Java Database Connectivity)
- **Base de Datos:** Una base de datos relacional MySQL, accedida mediante un driver JDBC y una clase de utilidad `ConexionDB`.
- **Integración Externa:** API de OMDb (para obtener detalles de películas).

## 2. Arquitectura de la Solución

La aplicación sigue un patrón de diseño **MVC (Modelo-Vista-Controlador)**, separando claramente las responsabilidades:

1. **Vista (View):**
   - Compuesta por formularios y ventanas de Java Swing.
   - Es responsable de capturar la entrada del usuario y mostrar la información.
   - **Delega todas las acciones del usuario (ej. clics en botones) a la capa de Controladores.**
   - **Componente clave:** `GlobalExceptionHandler` se integra aquí para mostrar errores al usuario.
2. **Controlador (Controller):**
   - Compuesto por las clases `ClienteControlador`, `PeliculaControlador` y `PrestamoControlador`.
   - Actúa como el intermediario entre la Vista y el Modelo.
   - Recibe notificaciones de la Vista, procesa la lógica de negocio y da órdenes al Modelo (a los DAOs) para consultar o actualizar los datos.
3. **Modelo (Model):**
   - El Modelo contiene toda la lógica de negocio y de datos. En esta arquitectura, está compuesto por varias partes:
   - **Capa de Acceso a Datos (DAO):**
     - Implementa el patrón DAO para abstraer la lógica de la base de datos.
     - Cada entidad principal (`Cliente`, `Pelicula`, `Prestamo`) tiene una interfaz (ej. `IClienteDAO`) y una implementación concreta (ej. `ClienteDaoImpl`).
     - Utiliza JDBC puro, `PreparedStatement` para seguridad (evitar SQL Injection) y sentencias SQL explícitas.
     - **Componentes clave:** `ClienteDaoImpl.java`, `PeliculaDaoImpl.java`, `PrestamoDaoImpl.java`.
   - **Modelo de Dominio y DTOs:**
     - **Modelo:** Clases POJO (Plain Old Java Object) que representan las entidades de la base de datos (ej. `Cliente`, `Pelicula`, `Prestamo`).
     - **DTO (Data Transfer Object):** Clases específicas para transferir datos entre capas o con sistemas externos.
     - **Componente clave:** `OmdbPeliculaDTO.java` se usa para mapear la respuesta JSON de la API externa de OMDb, separando el formato de la API de la entidad de dominio `Pelicula`.
   - **Manejo de Excepciones:**
     - Un componente transversal fundamental de la aplicación.
     - Utiliza un sistema de excepciones personalizadas para gestionar errores de negocio y de sistema de forma diferenciada.

## 3. Componentes Clave

### 3.1. Capa de Acceso a Datos (DAO)

#### `ClienteDaoImpl.java`

- **Responsabilidad:** Gestiona las operaciones CRUD (Crear, Leer, Actualizar, Eliminar) para la entidad `Cliente`.
- **Funciones notables:**
  - Uso de `PreparedStatement` para todas las operaciones con parámetros.
  - `buscarSugerenciaPorNombre(String busqueda)`: Implementa una lógica de búsqueda flexible que permite buscar por ID (si la entrada es numérica) o por nombre (usando `LIKE %...%`).
  - Manejo de `DataAccessException` para errores de SQL.

#### `PeliculaDaoImpl.java`

- **Responsabilidad:** Gestiona las operaciones CRUD para la entidad `Pelicula`.
- **Funciones notables:**
  - `buscarSugerenciaPorTitulo(String busqueda)`: Similar al DAO de Cliente, permite búsqueda por código o por título.
  - `checkPeliculaExistsByTituloAndDirector(...)`: Lógica de negocio para prevenir duplicados antes de una inserción.
  - Lanza `EntidadDuplicadaException` si se viola esta regla.

#### `PrestamoDaoImpl.java`

- **Responsabilidad:** Gestiona la entidad `Prestamo`, que relaciona `Cliente` y `Pelicula`.
- **Funciones notables:**
  - **Complejidad SQL:** Es el DAO más complejo, conteniendo sentencias SQL con `JOIN` para combinar datos de `Prestamos`, `Clientes` y `Peliculas` (ej. `SQL_SELECT_CLIENT_MOVIE_LOANS_JOIN`).
  - `mapResultSetToPcp(...)`: Mapea un `ResultSet` complejo (con datos de 3 tablas) a un objeto `PrestamoClientePelicula`.
  - **Reglas de Negocio:** Contiene lógica SQL para verificar el stock (`SQL_CHECK_STOCK_BY_EJEMPLARES`) y lanza `StockInsuficienteException` si no hay ejemplares.

### 3.2. Integración de API Externa

#### `OmdbPeliculaDTO.java`

- **Propósito:** Actúa como un DTO para deserializar la respuesta JSON de la API de OMDb (Open Movie Database).
- **Diseño:** Sus atributos (`titulo`, `anio`, `director`, `urlPoster`, etc.) coinciden con los campos esperados de la API.
- **Flujo:** La capa de controlador llama a esta API, recibe un JSON, lo convierte a `OmdbPeliculaDTO` y luego utiliza esos datos para crear o enriquecer una entidad `Pelicula` en la base de datos local.

### 3.3. Sistema de Manejo de Excepciones

Este es uno de los puntos más fuertes del diseño de la aplicación.

#### `GlobalExceptionHandler.java`

- **Implementación:** `Thread.UncaughtExceptionHandler`.
- **Propósito:** Es un manejador "catch-all" que se instala al inicio de la aplicación (`GlobalExceptionHandler.install()`).
- **Función:** Captura cualquier excepción no manejada (especialmente errores en el hilo de eventos de Swing), registra el *stack trace* completo para el desarrollador (usando `java.util.logging.Logger`) y muestra un mensaje amigable al usuario usando `JOptionPane`.
- **Lógica Clave:** Diferencia entre `NegocioException` (aviso al usuario), `DataAccessException` (error de BD) y otros `Throwable` (error inesperado), mostrando el diálogo (`WARNING_MESSAGE` vs `ERROR_MESSAGE`) apropiado.

#### Excepciones Personalizadas

1. **Excepciones de Negocio (`NegocioException):**
   - Son excepciones *checked*  que representan errores de reglas de negocio que el usuario puede entender y corregir.
   - `ValidacionDatosException.java`: Usada cuando la entrada del usuario falla (ej. campos vacíos, email inválido).
   - `EntidadDuplicadaException.java`: Lanzada por los DAOs al intentar insertar un cliente o película que ya existe.
   - `EntidadNoEncontradaException.java`: Lanzada al buscar, actualizar o eliminar una entidad por un ID que no existe.
   - `StockInsuficienteException.java`: Lanzada por `PrestamoDaoImpl` si se intenta prestar una película sin ejemplares disponibles.
2. **Excepciones de Sistema (Runtime):**
   - `DataAccessException.java`: Una `RuntimeException` que envuelve errores críticos de JDBC (`SQLException`). Indica un problema de infraestructura (ej. conexión a la BD caída, SQL mal formado) del cual el usuario no puede recuperarse. Esta excepción es capturada por el `GlobalExceptionHandler` para un cierre controlado o un mensaje de error fatal.

## 4. Flujo de Datos (Ejemplo: Registrar un Préstamo)

1. **UI:** El usuario selecciona un `Cliente` y una `Pelicula` en un formulario de Swing y presiona "Prestar".
2. **Validación:** La lógica de la UI (o un servicio) valida las entradas. Si faltan datos, lanza `ValidacionDatosException`.
3. **Verificación de Stock:** Se llama a `PrestamoDaoImpl.insertar(...)`.
4. **DAO (`PrestamoDaoImpl`):**
   - Dentro de una transacción, primero ejecuta `SQL_CHECK_STOCK_BY_EJEMPLARES` para la película seleccionada.
   - **Flujo A (Error):** Si el conteo de préstamos es mayor o igual al número de ejemplares, lanza `StockInsuficienteException`.
   - **Flujo B (Éxito):** Si hay stock, ejecuta `SQL_INSERT` en la tabla `Prestamos`.
5. **Manejo de Errores:**
   - Si se lanza `StockInsuficienteException`, es capturada por el `GlobalExceptionHandler`.
   - El manejador muestra un `JOptionPane.WARNING_MESSAGE` al usuario (ej. "No hay ejemplares disponibles para esta película").
   - Si ocurre un `SQLException` (ej. la BD se desconecta), el DAO lo envuelve en un `DataAccessException`.
   - El `GlobalExceptionHandler` lo captura y muestra un `JOptionPane.ERROR_MESSAGE` (ej. "Error de Base de Datos. Contacte al administrador").
6. **Confirmación:** Si la inserción es exitosa, la transacción se completa (`commit`) y la UI muestra un mensaje de éxito.

