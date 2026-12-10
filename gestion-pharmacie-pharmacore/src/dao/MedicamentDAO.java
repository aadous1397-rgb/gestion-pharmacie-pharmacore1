package dao;

import database.ConnexionDB;
import model.Medicament;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicamentDAO {

    private Medicament mapRow(ResultSet rs) throws SQLException {
        Date d = rs.getDate("date_expiration");
        return new Medicament(
                rs.getInt("id_med"),
                rs.getString("code_barre"),
                rs.getString("nom_med"),
                rs.getString("description"),
                rs.getDouble("prix_unitaire"),
                rs.getInt("qte_stock"),
                rs.getInt("seuil_min"),
                d != null ? d.toString() : ""
        );
    }

    public List<Medicament> listerTout() throws SQLException {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM medicament ORDER BY nom_med";
        try (Connection conn = ConnexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapRow(rs));
        }
        return liste;
    }

    public Medicament trouverParCodeBarre(String code) throws SQLException {
        String sql = "SELECT * FROM medicament WHERE code_barre = ?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public List<Medicament> rechercher(String motCle) throws SQLException {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM medicament WHERE nom_med LIKE ? OR description LIKE ? OR code_barre LIKE ? ORDER BY nom_med";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String p = "%" + motCle + "%";
            ps.setString(1, p);
            ps.setString(2, p);
            ps.setString(3, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapRow(rs));
            }
        }
        return liste;
    }

    public List<Medicament> getStockFaible() throws SQLException {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM medicament WHERE qte_stock <= seuil_min ORDER BY qte_stock ASC";
        try (Connection conn = ConnexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapRow(rs));
        }
        return liste;
    }

    public List<Medicament> getProchesPeremption() throws SQLException {
        List<Medicament> liste = new ArrayList<>();
        String sql = "SELECT * FROM medicament WHERE date_expiration IS NOT NULL AND date_expiration <= DATE_ADD(CURDATE(), INTERVAL 30 DAY) ORDER BY date_expiration ASC";
        try (Connection conn = ConnexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) liste.add(mapRow(rs));
        }
        return liste;
    }

    public void ajouter(Medicament m) throws SQLException {
        String sql = "INSERT INTO medicament (code_barre, nom_med, description, prix_unitaire, qte_stock, seuil_min, date_expiration) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getCodeBarre().isEmpty() ? null : m.getCodeBarre());
            ps.setString(2, m.getNomMed());
            ps.setString(3, m.getDescription());
            ps.setDouble(4, m.getPrixUnitaire());
            ps.setInt(5, m.getQteStock());
            ps.setInt(6, m.getSeuilMin());
            if (m.getDateExpiration() == null || m.getDateExpiration().isEmpty()) {
                ps.setNull(7, Types.DATE);
            } else {
                ps.setDate(7, Date.valueOf(m.getDateExpiration()));
            }
            ps.executeUpdate();
        }
    }

    public void modifier(Medicament m) throws SQLException {
        String sql = "UPDATE medicament SET code_barre=?, nom_med=?, description=?, prix_unitaire=?, qte_stock=?, seuil_min=?, date_expiration=? WHERE id_med=?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getCodeBarre().isEmpty() ? null : m.getCodeBarre());
            ps.setString(2, m.getNomMed());
            ps.setString(3, m.getDescription());
            ps.setDouble(4, m.getPrixUnitaire());
            ps.setInt(5, m.getQteStock());
            ps.setInt(6, m.getSeuilMin());
            if (m.getDateExpiration() == null || m.getDateExpiration().isEmpty()) {
                ps.setNull(7, Types.DATE);
            } else {
                ps.setDate(7, Date.valueOf(m.getDateExpiration()));
            }
            ps.setInt(8, m.getIdMed());
            ps.executeUpdate();
        }
    }

    public void supprimer(int idMed) throws SQLException {
        String sql = "DELETE FROM medicament WHERE id_med=?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMed);
            ps.executeUpdate();
        }
    }
}