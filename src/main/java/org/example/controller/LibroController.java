package org.example.controller;

import org.example.model.Libro;
import org.example.util.Conexion;

import java.sql.*;
import java.util.*;

// Controlador de libros — toda la lógica SQL de la tabla LIBRO está aquí
// La vista nunca toca SQL, solo llama a estos métodos
public class LibroController {

    // READ — devuelve todos los libros de la base de datos
    public List<Libro> obtenerLibros() {
        List<Libro> libros = new ArrayList<>();

        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM libro ORDER BY id")) {

            while (rs.next()) {
                libros.add(new Libro(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("genero"),
                        rs.getInt("anio_publicacion"),
                        rs.getInt("disponible") == 1
                ));
            }
        } catch (Exception e) {
            System.out.println("Error al obtener libros: " + e.getMessage());
        }
        return libros;
    }

    // INSERT — inserta un libro nuevo
    public void insertar(String titulo, String autor, String genero, int anio) {
        String sql = "INSERT INTO libro (id, titulo, autor, genero, anio_publicacion, disponible) VALUES (?, ?, ?, ?, ?, 1)";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, obtenerSiguienteId());
            ps.setString(2, titulo);
            ps.setString(3, autor);
            ps.setString(4, genero);
            ps.setInt(5, anio);
            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error al insertar libro: " + e.getMessage());
        }
    }

    // UPDATE — actualiza los datos de un libro existente
    public void actualizar(int id, String titulo, String autor, String genero, int anio) {
        String sql = "UPDATE libro SET titulo=?, autor=?, genero=?, anio_publicacion=? WHERE id=?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, titulo);
            ps.setString(2, autor);
            ps.setString(3, genero);
            ps.setInt(4, anio);
            ps.setInt(5, id);
            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error al actualizar libro: " + e.getMessage());
        }
    }

    // DELETE — elimina un libro por su id
    public void eliminar(int id) {
        String sql = "DELETE FROM libro WHERE id=?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error al eliminar libro: " + e.getMessage());
        }
    }

    // SEARCH — busca libros cuyo título o autor contengan el texto buscado
    public List<Libro> buscar(String texto) {
        List<Libro> libros = new ArrayList<>();
        String sql = "SELECT * FROM libro WHERE UPPER(titulo) LIKE ? OR UPPER(autor) LIKE ? ORDER BY id";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            // UPPER() para que no distinga mayúsculas — % % para buscar en cualquier posición
            String patron = "%" + texto.toUpperCase() + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                libros.add(new Libro(
                        rs.getInt("id"),
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        rs.getString("genero"),
                        rs.getInt("anio_publicacion"),
                        rs.getInt("disponible") == 1
                ));
            }
        } catch (Exception e) {
            System.out.println("Error al buscar libros: " + e.getMessage());
        }
        return libros;
    }

    // calcula el siguiente ID disponible
    private int obtenerSiguienteId() throws Exception {
        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT NVL(MAX(id),0)+1 FROM libro")) {
            rs.next();
            return rs.getInt(1);
        }
    }
    // busca un libro por su título exacto y devuelve su id
    public int obtenerIdPorTitulo(String titulo) {
        String sql = "SELECT id FROM libro WHERE titulo = ?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, titulo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");

        } catch (Exception e) {
            System.out.println("Error al buscar libro por título: " + e.getMessage());
        }
        return -1;
    }
}