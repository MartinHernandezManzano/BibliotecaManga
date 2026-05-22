package org.example.model;

// Clase modelo — representa una fila de la tabla LIBRO
// Solo datos y getters, sin JavaFX ni SQL
public class Libro {

    private int id;
    private String titulo;
    private String autor;
    private String genero;
    private int anioPublicacion;
    private boolean disponible;

    public Libro(int id, String titulo, String autor, String genero, int anioPublicacion, boolean disponible) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.genero = genero;
        this.anioPublicacion = anioPublicacion;
        this.disponible = disponible;
    }

    public int getId()               { return id; }
    public String getTitulo()        { return titulo; }
    public String getAutor()         { return autor; }
    public String getGenero()        { return genero; }
    public int getAnioPublicacion()  { return anioPublicacion; }
    public boolean isDisponible()    { return disponible; }
}