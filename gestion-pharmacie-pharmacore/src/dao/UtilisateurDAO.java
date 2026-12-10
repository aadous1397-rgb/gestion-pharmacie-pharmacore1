package dao;

import database.ConnexionDB;
import model.Utilisateur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UtilisateurDAO {

    public Utilisateur authentifier(String login, String password) throws SQLException {
        String sql = "SELECT id_user, login, password, role FROM utilisateur WHERE login = ? AND password = ?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Utilisateur(
                            rs.getInt("id_user"),
                            rs.getString("login"),
                            rs.getString("password"),
                            rs.getString("role")
                    );
                }
            }
        }
        return null;
    }

    public List<Utilisateur> listerTout() throws SQLException {
        List<Utilisateur> list = new ArrayList<>();
        String sql = "SELECT id_user, login, password, role FROM utilisateur ORDER BY id_user";
        try (Connection conn = ConnexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Utilisateur(
                        rs.getInt("id_user"),
                        rs.getString("login"),
                        rs.getString("password"),
                        rs.getString("role")
                ));
            }
        }
        return list;
    }

    public void ajouter(String login, String password, String role) throws SQLException {
        String sql = "INSERT INTO utilisateur (login, password, role) VALUES (?, ?, ?)";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, password);
            ps.setString(3, role);
            ps.executeUpdate();
        }
    }

    public void modifier(int idUser, String login, String password, String role) throws SQLException {
        if (password == null || password.isEmpty()) {
            String sql = "UPDATE utilisateur SET login = ?, role = ? WHERE id_user = ?";
            try (Connection conn = ConnexionDB.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, login);
                ps.setString(2, role);
                ps.setInt(3, idUser);
                ps.executeUpdate();
            }
        } else {
            String sql = "UPDATE utilisateur SET login = ?, password = ?, role = ? WHERE id_user = ?";
            try (Connection conn = ConnexionDB.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, login);
                ps.setString(2, password);
                ps.setString(3, role);
                ps.setInt(4, idUser);
                ps.executeUpdate();
            }
        }
    }

    public void supprimer(int idUser) throws SQLException {
        String sql = "DELETE FROM utilisateur WHERE id_user = ?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.executeUpdate();
        }
    }
}