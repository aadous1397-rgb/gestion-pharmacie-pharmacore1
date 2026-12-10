package dao;

import database.ConnexionDB;
import model.Fournisseur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAO {
    public void ajouter(Fournisseur f) throws SQLException {
        String sql = "INSERT INTO fournisseur (nom_fournisseur, tel_fournisseur, adresse_fourn) VALUES (?, ?, ?)";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNomFournisseur());
            ps.setString(2, f.getTelFournisseur());
            ps.setString(3, f.getAdresseFourn());
            ps.executeUpdate();
        }
    }

    public void modifier(Fournisseur f) throws SQLException {
        String sql = "UPDATE fournisseur SET nom_fournisseur=?, tel_fournisseur=?, adresse_fourn=? WHERE id_fournisseur=?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, f.getNomFournisseur());
            ps.setString(2, f.getTelFournisseur());
            ps.setString(3, f.getAdresseFourn());
            ps.setInt(4, f.getIdFournisseur());
            ps.executeUpdate();
        }
    }

    public void supprimer(int idFourn) throws SQLException {
        String sql = "DELETE FROM fournisseur WHERE id_fournisseur=?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFourn);
            ps.executeUpdate();
        }
    }

    public List<Fournisseur> rechercher(String motCle) throws SQLException {
        List<Fournisseur> liste = new ArrayList<>();
        String sql = "SELECT * FROM fournisseur WHERE nom_fournisseur LIKE ? OR tel_fournisseur LIKE ?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + motCle + "%");
            ps.setString(2, "%" + motCle + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Fournisseur(
                            rs.getInt("id_fournisseur"),
                            rs.getString("nom_fournisseur"),
                            rs.getString("tel_fournisseur"),
                            rs.getString("adresse_fourn")
                    ));
                }
            }
        }
        return liste;
    }

    public List<Fournisseur> listerTout() throws SQLException {
        return rechercher("");
    }
}