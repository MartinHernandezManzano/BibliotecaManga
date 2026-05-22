package org.example.model;

import java.time.LocalDate;

// Clase modelo — representa una fila de la tabla PRESTAMO
// Guarda qué usuario tiene qué libro y desde cuándo
public class Prestamo {

    private int id;
    private int idLibro;
    private int idUsuario;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion; // null si el libro aún no se ha devuelto

    public Prestamo(int id, int idLibro, int idUsuario, LocalDate fechaPrestamo, LocalDate fechaDevolucion) {
        this.id = id;
        this.idLibro = idLibro;
        this.idUsuario = idUsuario;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
    }

    public int getId()                      { return id; }
    public int getIdLibro()                 { return idLibro; }
    public int getIdUsuario()               { return idUsuario; }
    public LocalDate getFechaPrestamo()     { return fechaPrestamo; }
    public LocalDate getFechaDevolucion()   { return fechaDevolucion; }
}