# PROYECTO FINAL - PROGRAMACIÓN II

**Fecha de entrega:** 3 de Noviembre 2025.

## Ponderación

- **Presentación:** 10 Pts.
- **Facilidad de uso para el usuario:** 10 Pts.
- **Graficas y Menús:** 20 Pts.
- **Funcionalidad (Opciones requeridas, manejo de excepciones, implementación de conexión a base de datos y consumo de Servicio Web):** 60 Pts.
- **Total de Proyecto:** 100 Pts.

## Requerimientos del proyecto

- Este proyecto debe ser desarrollado en el lenguaje de programación JAVA y framework SWING, deberá ser completamente implementado en el entorno grafico.
- Deberá utilizar los conceptos aprendidos de manejo de errores y excepciones.
- Para la entrega del proyecto se pueden formar grupos de 5 o 6 personas como máximo.

## Descripción General y requerimientos del proyecto

Para este proyecto consistirá en desarrollar un sistema para llevar el control de una colección de películas, clientes y los prestamos de esas películas.

El Sistema debe tener la siguiente funcionalidad.

### 1. Gestión de Películas

Ingreso de información de la Película, para esta funcionalidad se debe consumir el siguiente servicio web: `https://www.omdbapi.com/?t=i+robot&apikey=pornersullave`

Las películas que no se encuentren en el servicio web se deberá permitir ingresar información de manera manual, para las películas ya ingresadas se permitir también la modificación de la información.

Los datos que deben ser ingresados de la película son los siguientes:

- Código de la película.
- Título de la película.
- Año
- Duración en minutos
- Clasificación
- Actores
- Director

*(Nota: La definición del requerimiento 2 - Gestión de Clientes - parece estar omitida en la extracción de texto del PDF, aunque se infiere por el resto del documento).*

### 3. Gestión de Préstamos

Se debe poder registrar los préstamos de las películas a los clientes. Los datos requeridos son:

- Código de cliente.
- Fecha de Préstamo.
- Fecha de devolución.
- Estado.

Cuando se grabe un préstamo y no se ha efectuado la devolución del mismo el estado será "A" activo.

Cuando se realice un préstamo el sistema debe verificar si los ejemplares activos de una película no son superiores al numero de ejemplares, de lo contrario debe disparar una excepción que de esa película ya no quedan ejemplares para prestar.

### 4. Gestión de Devoluciones

Se tendrá la opción de devoluciones para la cual únicamente de sebe consultar el código de préstamo y efectuar la actualización del registro colocando la fecha de devolución y el estado a "I" inactivo.

## Manejo de Excepciones Requerido

El manejo de excepciones o de errores es importante para todo Sistema Informático por lo que se solicita manejar como mínimo las siguientes:

1. Validar todas las excepciones por tipos de datos.
2. Validar que un cliente sea ingresado solo una vez.
3. Validar que una película sea ingresada una sola vez.

## Esquema de Base de Datos (SQL)

A continuación, encontrara el SQL de la base de datos.

### Clientes

```
-- Creación de la tabla Clientes
-- Esta tabla almacena la información de los usuarios que pueden alquilar películas.
CREATE TABLE Clientes (
    idCliente INT PRIMARY KEY,
    nombre VARCHAR(250) NOT NULL,
    direccion VARCHAR(250),
    telefono VARCHAR(45),
    email VARCHAR(100),
    estado VARCHAR(1) NOT NULL DEFAULT 'A' -- 'A' = Activo, 'I' = Inactivo
) ENGINE=InnoDB;
```

### Peliculas

```
-- Creación de la tabla Peliculas
-- Almacena la colección de películas del videoclub.
CREATE TABLE Peliculas (
    codigoPelicula INT PRIMARY KEY,
    titulo VARCHAR(300) NOT NULL,
    anio INT,
    duracion INT,
    clasificacion VARCHAR(100),
    actores VARCHAR(500),
    director VARCHAR(250),
    ejemplares INT NOT NULL DEFAULT 1 -- Columna clave requerida por la lógica de préstamos
) ENGINE=InnoDB;

```

### Prestamos

```
-- Creación de la tabla Prestamos
-- Registra los préstamos de películas a clientes.
CREATE TABLE Prestamos (
    idPrestamo INT PRIMARY KEY AUTO_INCREMENT, -- Usar AUTO_INCREMENT es común para IDs de transacción
    idCliente INT NOT NULL,
    codigoPelicula INT NOT NULL,
    fechaPrestamo DATETIME NOT NULL,
    fechaDevolucion DATETIME NULL, -- Nulo hasta que se devuelva
    estadoPrestamo VARCHAR(1) NOT NULL DEFAULT 'A', -- 'A' = Activo, 'I' = Inactivo/Devuelto

    -- Definición de las claves foráneas para mantener la integridad referencial
    CONSTRAINT fk_prestamo_cliente
        FOREIGN KEY (idCliente) 
        REFERENCES Clientes(idCliente),
    
    CONSTRAINT fk_prestamo_pelicula
        FOREIGN KEY (codigoPelicula) 
        REFERENCES Peliculas(codigoPelicula)
) ENGINE=InnoDB;

```