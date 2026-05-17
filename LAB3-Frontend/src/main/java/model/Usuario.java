package model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Usuario {

    public static int registrar(
            String nombre,
            String apellidos,
            String email,
            String username,
            String password) {

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return -1; // Connection error

            String check = "SELECT * FROM usuarios WHERE username=?";
            try (PreparedStatement psCheck = conn.prepareStatement(check)) {
                psCheck.setString(1, username);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        return 0; // User already exists
                    }
                }
            }

            String sql = "INSERT INTO usuarios (nombre, apellidos, email, username, password) VALUES (?,?,?,?,?)";
            try (PreparedStatement psInsert = conn.prepareStatement(sql)) {
                psInsert.setString(1, nombre);
                psInsert.setString(2, apellidos);
                psInsert.setString(3, email);
                psInsert.setString(4, username);
                psInsert.setString(5, password);
                psInsert.executeUpdate();
            }

            return 1; // Success

        } catch (Exception e) {
            e.printStackTrace();
            return -1; // General error
        }
    }

    public static int loginStatus(String username, String password) {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return -1; // Connection error

            String sql = "SELECT * FROM usuarios WHERE username=? AND password=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? 1 : 0; // 1 if found, 0 if not
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return -1; // General error
        }
    }
}