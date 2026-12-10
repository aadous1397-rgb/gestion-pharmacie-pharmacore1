package dao;

import database.ConnexionDB;
import model.Client;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientDAO {
    public void ajouter(Client c) throws SQLException {
        String sql = "INSERT INTO client (nom_client, tel_client) VALUES (?, ?)";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNomClient());
            ps.setString(2, c.getTelClient());
            ps.executeUpdate();
        }
    }

    public void modifier(Client c) throws SQLException {
        String sql = "UPDATE client SET nom_client=?, tel_client=? WHERE id_client=?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNomClient());
            ps.setString(2, c.getTelClient());
            ps.setInt(3, c.getIdClient());
            ps.executeUpdate();
        }
    }

    public void supprimer(int idClient) throws SQLException {
        String sql = "DELETE FROM client WHERE id_client=?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            ps.executeUpdate();
        }
    }

    public List<Client> rechercher(String motCle) throws SQLException {
        List<Client> liste = new ArrayList<>();
        String sql = "SELECT * FROM client WHERE nom_client LIKE ? OR tel_client LIKE ?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + motCle + "%");
            ps.setString(2, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Client(rs.getInt("id_client"), rs.getString("nom_client"), rs.getString("tel_client")));
                }
            }
        }
        return liste;
    }

    public List<Client> listerTout() throws SQLException {
        return rechercher("");
    }
}