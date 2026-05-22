package org.example.controller;

import org.example.model.Usuario;
import org.example.util.Conexion;

import java.sql.*;
import java.util.*;

// Controlador de usuarios — toda la lógica SQL de la tabla USUARIO está aquí
public class UsuarioController {

    // READ — devuelve todos los usuarios
    public List<Usuario> obtenerUsuarios() {
        List<Usuario> usuarios = new ArrayList<>();

        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM usuario ORDER BY id")) {

            while (rs.next()) {
                usuarios.add(new Usuario(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("email")
                ));
            }
        } catch (Exception e) {
            System.out.println("Error al obtener usuarios: " + e.getMessage());
        }
        return usuarios;
    }

    // INSERT — inserta un usuario nuevo
    public void insertar(String nombre, String email) {
        String sql = "INSERT INTO usuario (id, nombre, email) VALUES (?, ?, ?)";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, obtenerSiguienteId());
            ps.setString(2, nombre);
            ps.setString(3, email);
            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error al insertar usuario: " + e.getMessage());
        }
    }

    // UPDATE — actualiza los datos de un usuario existente
    public void actualizar(int id, String nombre, String email) {
        String sql = "UPDATE usuario SET nombre=?, email=? WHERE id=?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, email);
            ps.setInt(3, id);
            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error al actualizar usuario: " + e.getMessage());
        }
    }

    // DELETE — elimina un usuario por su id
    public void eliminar(int id) {
        String sql = "DELETE FROM usuario WHERE id=?";

        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error al eliminar usuario: " + e.getMessage());
        }
    }

    // calcula el siguiente ID disponible
    private int obtenerSiguienteId() throws Exception {
        try (Connection con = Conexion.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT NVL(MAX(id),0)+1 FROM usuario")) {
            rs.next();
            return rs.getInt(1);
        }
    }
}