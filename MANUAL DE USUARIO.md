# Manual de Usuario: Gestor de Videoclub (CineGest)

## 1. Introducción

Bienvenido a **CineGest**, el sistema de gestión para videoclubs. Este software le permite llevar un control completo de su inventario de películas, su base de datos de clientes y el historial de préstamos y devoluciones.

## 2. Interfaz Principal

Al iniciar la aplicación, se presentará una ventana principal con tres pestañas en la parte superior. Cada pestaña maneja un módulo diferente de la aplicación:

- **Gestión de Clientes:** Para agregar, editar, buscar y eliminar clientes.
- **Gestión de Películas:** Para buscar películas en línea (vía OMDb), agregarlas a su inventario y consultar su colección.
- **Gestión de Préstamos:** Para registrar nuevos préstamos, gestionar devoluciones y ver el historial.

La aplicación refrescará automáticamente los datos de la tabla (inventario, clientes, etc.) cada vez que usted seleccione una pestaña, asegurando que la información esté siempre actualizada.

## 3. Gestión de Clientes

Esta pestaña le permite administrar su base de datos de clientes.

### 3.1. Formulario "Datos del Cliente"

En la parte superior se encuentra el formulario para ingresar o modificar la información de un cliente.

- **ID Cliente:** Identificador único del cliente.
- **Nombre Completo:** Nombre y apellido.
- **Dirección:** Dirección de residencia.
- **Teléfono:** Número de contacto.
- **Email:** Correo electrónico.
- **Estado:** "Activo" o "Inactivo". Un cliente inactivo no puede realizar nuevos préstamos.

### 3.2. Botones de Acción del Formulario

- **GUARDAR:** Guarda un cliente nuevo (si el ID está vacío o es nuevo) o actualiza un cliente existente (si el ID fue cargado desde la tabla).
- **ELIMINAR:** Elimina al cliente que esté seleccionado en la tabla (se requiere confirmación).
- **LIMPIAR:** Borra todos los campos del formulario para prepararlo para un nuevo ingreso.

### 3.3. Sección "Clientes Registrados"

En la parte inferior se muestra su base de datos de clientes.

- **Buscar por ID o Nombre:** Escriba un ID o parte de un nombre y presione **"Buscar"** para filtrar la tabla.
- **Listar Todos:** Limpia el filtro de búsqueda y muestra a todos los clientes registrados.
- **Tabla de Clientes:** Muestra la lista de clientes.
  - **Para Editar un Cliente:** Simplemente haga clic sobre una fila en la tabla. Sus datos se cargarán automáticamente en el formulario de arriba. Modifique los datos que necesite y presione **"GUARDAR"**.

## 4. Gestión de Películas

Esta pestaña le permite administrar su inventario de películas.

### 4.1. Búsqueda en OMDb

- **Buscar Título en OBM (OMDb):** Escriba el título de una película (ej. "Fight Club") y presione **"Buscar"**. El sistema se conectará a la base de datos de OMDb y autocompletará el formulario de "Información de la Película" con los datos encontrados (Título, Año, Director, etc.).

### 4.2. Formulario "Información de la Película"

Este formulario se puede llenar automáticamente con la búsqueda de OMDb o manualmente si la película no se encuentra en línea.

- **Código:** ID único para su inventario.
- **Ejemplares:** (¡Muy importante!) El número de copias físicas que posee y que puede prestar.
- **Botones (Guardar, Eliminar, Limpiar):** Funcionan igual que en la pestaña de Clientes. Use **"GUARDAR"** para añadir la película a su inventario.

### 4.3. Sección "Buscar en Colección"

En la parte inferior, puede consultar las películas que *ya ha guardado* en su base de datos.

- **Buscar en Colección:** Le permite buscar en su propio inventario.
- **Tabla de Inventario:** Muestra las películas que posee, con su código, título, director y, lo más importante, los **Ejemplares** (stock) disponibles.

## 5. Gestión de Préstamos

Esta pestaña es el corazón de la operación. Le permite prestar y recibir películas.

### 5.1. Registrar Préstamos y Devoluciones

La parte superior se divide en dos acciones principales:

**Para Prestar una Película:**

1. **Selección Cliente:** Use el menú desplegable para elegir al cliente (activo) que realizará el préstamo.
2. **Selección Película:** Use el menú desplegable para elegir la película de su inventario.
3. Presione el botón **"PRESTAR"**.
   - *Nota:* El sistema validará automáticamente si hay ejemplares disponibles. Si el N° de Préstamos Activos es igual al N° de Ejemplares, el sistema mostrará un error indicando que no hay stock.

**Para Registrar una Devolución:**

1. **ID Préstamo:** Ingrese el número de ID del préstamo que le están devolviendo (puede consultarlo en la tabla inferior).
2. Presione el botón **"DEVOLVER"**.
   - El sistema buscará el préstamo, registrará la fecha de devolución y cambiará su estado a "Inactivo".

### 5.2. Tabla "Préstamos y devoluciones"

En la parte inferior, puede ver un historial completo de todos los movimientos.

- **Buscar Préstamo:** Le permite buscar un préstamo específico por su ID.
- **Tabla de Historial:**
  - **Estado "Activo" :** Indica que la película está actualmente prestada y no ha sido devuelta.
  - **Estado "Inactivo" :** Indica que esta película ya fue devuelta.