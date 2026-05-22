package org.example.controller;

import org.example.model.Prestamo;
import org.example.util.Conexion;

import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.*;

// Controlador de préstamos — coordina las tablas PRESTAMO y LIBRO
public class PrestamoController {

    // READ — devuelve todos los préstamos activos (sin fecha de devolución)
    public List<Prestamo> obtenerPrestamosActivos() {
        List<Prestamo> prestamos = new ArrayList<>();
        String sql = "SELECT * FROM prestamo WHERE fecha_devolucion IS NULL ORDER BY fecha_prestamo";

        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                prestamos.add(new Prestamo(
                        rs.getInt("id"),
                        rs.getInt("id_libro"),
                        rs.getInt("id_usuario"),
                        rs.getDate("fecha_prestamo").toLocalDate(),
                        null // activo — sin fecha de devolución
                ));
            }
        } catch (Exception e) {
            System.out.println("Error al obtener préstamos: " + e.getMessage());
        }
        return prestamos;
    }

    // READ — devuelve todos los préstamos incluyendo los ya devueltos
    public List<Prestamo> obtenerTodosPrestamos() {
        List<Prestamo> prestamos = new ArrayList<>();
        String sql = "SELECT * FROM prestamo ORDER BY fecha_prestamo DESC";

        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                // fecha_devolucion puede ser null si el libro no se ha devuelto
                Date fechaDev = rs.getDate("fecha_devolucion");
                prestamos.add(new Prestamo(
                        rs.getInt("id"),
                        rs.getInt("id_libro"),
                        rs.getInt("id_usuario"),
                        rs.getDate("fecha_prestamo").toLocalDate(),
                        fechaDev != null ? fechaDev.toLocalDate() : null
                ));
            }
        } catch (Exception e) {
            System.out.println("Error al obtener préstamos: " + e.getMessage());
        }
        return prestamos;
    }

    // INSERT — registra un préstamo nuevo y marca el libro como no disponible
    public void prestar(int idLibro, int idUsuario) {
        String sqlPrestamo = "INSERT INTO prestamo (id, id_libro, id_usuario, fecha_prestamo, fecha_devolucion) VALUES (?, ?, ?, ?, NULL)";
        String sqlLibro    = "UPDATE libro SET disponible=0 WHERE id=?";

        try (Connection con = Conexion.getConnection()) {
            // desactivamos autocommit para que las dos operaciones sean atómicas
            // si una falla, la otra tampoco se guarda
            con.setAutoCommit(false);

            try (PreparedStatement psP = con.prepareStatement(sqlPrestamo);
                 PreparedStatement psL = con.prepareStatement(sqlLibro)) {

                psP.setInt(1, obtenerSiguienteId());
                psP.setInt(2, idLibro);
                psP.setInt(3, idUsuario);
                psP.setDate(4, Date.valueOf(LocalDate.now()));
                psP.executeUpdate();

                psL.setInt(1, idLibro);
                psL.executeUpdate();

                con.commit(); // confirmamos las dos operaciones juntas

            } catch (Exception e) {
                con.rollback(); // si algo falla, deshacemos todo
                System.out.println("Error al prestar libro: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }

    // UPDATE — registra la devolución y marca el libro como disponible
    public void devolver(int idPrestamo, int idLibro) {
        String sqlPrestamo = "UPDATE prestamo SET fecha_devolucion=? WHERE id=?";
        String sqlLibro    = "UPDATE libro SET disponible=1 WHERE id=?";

        try (Connection con = Conexion.getConnection()) {
            con.setAutoCommit(false);

            try (PreparedStatement psP = con.prepareStatement(sqlPrestamo);
                 PreparedStatement psL = con.prepareStatement(sqlLibro)) {

                psP.setDate(1, Date.valueOf(LocalDate.now()));
                psP.setInt(2, idPrestamo);
                psP.executeUpdate();

                psL.setInt(1, idLibro);
                psL.executeUpdate();

                con.commit();

            } catch (Exception e) {
                con.rollback();
                System.out.println("Error al devolver libro: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("Error de conexión: " + e.getMessage());
        }
    }

    // calcula el siguiente ID disponible
    private int obtenerSiguienteId() throws Exception {
        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT NVL(MAX(id),0)+1 FROM prestamo")) {
            rs.next();
            return rs.getInt(1);
        }
    }
    // READ con JOIN — devuelve los préstamos activos con nombre de libro y usuario
    public List<String[]> obtenerPrestamosDetalle() {
        List<String[]> lista = new ArrayList<>();
        String sql = """
            SELECT p.id, l.titulo, u.nombre, p.fecha_prestamo
            FROM prestamo p
            JOIN libro l   ON p.id_libro   = l.id
            JOIN usuario u ON p.id_usuario = u.id
            WHERE p.fecha_devolucion IS NULL
            ORDER BY p.fecha_prestamo
            """;

        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("titulo"),
                        rs.getString("nombre"),
                        rs.getDate("fecha_prestamo").toLocalDate().toString()
                });
            }
        } catch (Exception e) {
            System.out.println("Error al obtener detalle préstamos: " + e.getMessage());
        }
        return lista;
    }
    // INFORME 1 — libros más prestados (TOP 5)
    public List<String[]> librosMasPrestados() {
        List<String[]> lista = new ArrayList<>();
        String sql = """
            SELECT l.titulo, l.autor, COUNT(p.id) AS veces
            FROM prestamo p
            JOIN libro l ON p.id_libro = l.id
            GROUP BY l.titulo, l.autor
            ORDER BY veces DESC
            FETCH FIRST 5 ROWS ONLY
            """;

        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new String[]{
                        rs.getString("titulo"),
                        rs.getString("autor"),
                        String.valueOf(rs.getInt("veces"))
                });
            }
        } catch (Exception e) {
            System.out.println("Error en informe libros más prestados: " + e.getMessage());
        }
        return lista;
    }

    // INFORME 2 — préstamos por autor
    public List<String[]> prestamosPorAutor() {
        List<String[]> lista = new ArrayList<>();
        String sql = """
            SELECT l.autor, COUNT(p.id) AS total
            FROM prestamo p
            JOIN libro l ON p.id_libro = l.id
            GROUP BY l.autor
            ORDER BY total DESC
            """;

        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new String[]{
                        rs.getString("autor"),
                        String.valueOf(rs.getInt("total"))
                });
            }
        } catch (Exception e) {
            System.out.println("Error en informe préstamos por autor: " + e.getMessage());
        }
        return lista;
    }

    // INFORME 3 — usuarios más activos (TOP 5)
    public List<String[]> usuariosMasActivos() {
        List<String[]> lista = new ArrayList<>();
        String sql = """
            SELECT u.nombre, COUNT(p.id) AS total
            FROM prestamo p
            JOIN usuario u ON p.id_usuario = u.id
            GROUP BY u.nombre
            ORDER BY total DESC
            FETCH FIRST 5 ROWS ONLY
            """;

        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new String[]{
                        rs.getString("nombre"),
                        String.valueOf(rs.getInt("total"))
                });
            }
        } catch (Exception e) {
            System.out.println("Error en informe usuarios más activos: " + e.getMessage());
        }
        return lista;
    }
}