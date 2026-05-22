# Biblioteca Escolar — Manga

Aplicación de escritorio desarrollada en Java con JavaFX y JDBC como 
práctica final del módulo de Programación de 1º DAM.

## Descripción

Gestión de una biblioteca escolar de manga compuesta por 228 tomos 
de tres series — Naruto (72), One Piece (114) y Dragon Ball (42) —
con sistema de préstamos, usuarios y generación de informes.

## Tecnologías

- Java 17
- JavaFX 21
- JDBC con Oracle XE
- Arquitectura MVC
- Maven

## Requisitos previos

- JDK 17 o superior instalado
- Oracle XE en ejecución en localhost:1521
- Maven instalado o usar el wrapper de IntelliJ

## Configuración de la base de datos

1. Ejecutar el script `SCRIPT_TABLAS.sql` en Oracle para crear 
   las tablas e insertar los datos
2. Editar `src/main/resources/db.properties` con tus credenciales:

```properties
db.url=jdbc:oracle:thin:@localhost:1521:xe
db.user=TU_USUARIO
db.password=TU_CONTRASEÑA
```

## Ejecución

Desde IntelliJ: ejecutar la clase `Launcher.java` con el botón verde.

Desde Maven:
```bash
mvn javafx:run
```

## Funcionalidades

- CRUD completo de libros y usuarios
- Búsqueda en tiempo real por título o autor
- Sistema de préstamos — prestar y devolver libros
- Informes: libros más prestados, préstamos por autor 
  y usuarios más activos
- Validación de formularios

## Estructura del proyecto

```
src/main/java/org/example/
├── model/          → Libro, Usuario, Prestamo
├── controller/     → LibroController, UsuarioController, PrestamoController
├── util/           → Conexion
└── view/           → MainApp
```
