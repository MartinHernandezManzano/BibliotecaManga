package org.example.model;

// Clase modelo — representa una fila de la tabla USUARIO
// Solo datos y getters, sin JavaFX ni SQL
public class Usuario {

    private int id;
    private String nombre;
    private String email;

    public Usuario(int id, String nombre, String email) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
    }

    public int getId()        { return id; }
    public String getNombre() { return nombre; }
    public String getEmail()  { return email; }
}