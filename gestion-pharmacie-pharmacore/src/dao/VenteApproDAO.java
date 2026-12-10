package dao;

import database.ConnexionDB;
import model.LigneVente;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VenteApproDAO {

    public void logAction(String utilisateur, String actionType, String details) {
        String sql = "INSERT INTO journal_activite (utilisateur, action_type, details) VALUES (?, ?, ?)";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, utilisateur);
            ps.setString(2, actionType);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (SQLException ignored) {}
    }

    public List<Object[]> listerLogs() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT id_log, date_action, utilisateur, action_type, details FROM journal_activite ORDER BY id_log DESC LIMIT 200";
        try (Connection conn = ConnexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                        rs.getInt("id_log"),
                        rs.getTimestamp("date_action").toString(),
                        rs.getString("utilisateur"),
                        rs.getString("action_type"),
                        rs.getString("details")
                });
            }
        }
        return list;
    }

    public void enregistrerVente(int idClient, int idUser, double total, List<LigneVente> lignes) throws SQLException {
        String sqlVente = "INSERT INTO vente (montant_total, id_client, id_user) VALUES (?, ?, ?)";
        String sqlLigne = "INSERT INTO ligne_vente (id_vente, id_med, qte_vendue, prix_unitaire_vente) VALUES (?, ?, ?, ?)";
        String sqlStock = "UPDATE medicament SET qte_stock = qte_stock - ? WHERE id_med = ? AND qte_stock >= ?";

        Connection conn = null;
        try {
            conn = ConnexionDB.getConnection();
            conn.setAutoCommit(false);

            int idVenteGenere = -1;
            try (PreparedStatement psV = conn.prepareStatement(sqlVente, Statement.RETURN_GENERATED_KEYS)) {
                psV.setDouble(1, total);
                psV.setInt(2, idClient);
                psV.setInt(3, idUser);
                psV.executeUpdate();
                try (ResultSet rs = psV.getGeneratedKeys()) {
                    if (rs.next()) idVenteGenere = rs.getInt(1);
                }
            }

            try (PreparedStatement psL = conn.prepareStatement(sqlLigne);
                 PreparedStatement psS = conn.prepareStatement(sqlStock)) {
                for (LigneVente lv : lignes) {
                    psS.setInt(1, lv.getQteVendue());
                    psS.setInt(2, lv.getIdMed());
                    psS.setInt(3, lv.getQteVendue());
                    if (psS.executeUpdate() == 0) {
                        throw new SQLException("Stock insuffisant pour : " + lv.getNomMed());
                    }

                    psL.setInt(1, idVenteGenere);
                    psL.setInt(2, lv.getIdMed());
                    psL.setInt(3, lv.getQteVendue());
                    psL.setDouble(4, lv.getPrixUnitaire());
                    psL.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public void annulerVente(int idVente) throws SQLException {
        String sqlSelectLignes = "SELECT id_med, qte_vendue FROM ligne_vente WHERE id_vente = ?";
        String sqlRestoreStock = "UPDATE medicament SET qte_stock = qte_stock + ? WHERE id_med = ?";
        String sqlDeleteLignes = "DELETE FROM ligne_vente WHERE id_vente = ?";
        String sqlDeleteVente = "DELETE FROM vente WHERE id_vente = ?";

        Connection conn = null;
        try {
            conn = ConnexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psSel = conn.prepareStatement(sqlSelectLignes);
                 PreparedStatement psRest = conn.prepareStatement(sqlRestoreStock)) {
                psSel.setInt(1, idVente);
                try (ResultSet rs = psSel.executeQuery()) {
                    while (rs.next()) {
                        psRest.setInt(1, rs.getInt("qte_vendue"));
                        psRest.setInt(2, rs.getInt("id_med"));
                        psRest.executeUpdate();
                    }
                }
            }

            try (PreparedStatement psDelL = conn.prepareStatement(sqlDeleteLignes);
                 PreparedStatement psDelV = conn.prepareStatement(sqlDeleteVente)) {
                psDelL.setInt(1, idVente);
                psDelL.executeUpdate();

                psDelV.setInt(1, idVente);
                psDelV.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public void enregistrerAppro(int idFournisseur, int idMed, int qteAppro) throws SQLException {
        String sqlAppro = "INSERT INTO approvisionnement (qte_appro, id_fournisseur, id_med) VALUES (?, ?, ?)";
        String sqlStock = "UPDATE medicament SET qte_stock = qte_stock + ? WHERE id_med = ?";

        Connection conn = null;
        try {
            conn = ConnexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psA = conn.prepareStatement(sqlAppro);
                 PreparedStatement psS = conn.prepareStatement(sqlStock)) {
                psA.setInt(1, qteAppro);
                psA.setInt(2, idFournisseur);
                psA.setInt(3, idMed);
                psA.executeUpdate();

                psS.setInt(1, qteAppro);
                psS.setInt(2, idMed);
                psS.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public List<Object[]> listerVentes() throws SQLException {
        List<Object[]> liste = new ArrayList<>();
        String sql = "SELECT v.id_vente, v.date_vente, c.nom_client, u.login, v.montant_total " +
                "FROM vente v JOIN client c ON v.id_client = c.id_client " +
                "JOIN utilisateur u ON v.id_user = u.id_user ORDER BY v.id_vente DESC";
        try (Connection conn = ConnexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Object[]{
                        rs.getInt("id_vente"),
                        rs.getTimestamp("date_vente").toString(),
                        rs.getString("nom_client"),
                        rs.getString("login"),
                        String.format("%.2f DH", rs.getDouble("montant_total"))
                });
            }
        }
        return liste;
    }

    public List<LigneVente> getLignesVenteObjet(int idVente) throws SQLException {
        List<LigneVente> liste = new ArrayList<>();
        String sql = "SELECT lv.id_med, m.nom_med, lv.qte_vendue, lv.prix_unitaire_vente " +
                "FROM ligne_vente lv JOIN medicament m ON lv.id_med = m.id_med WHERE lv.id_vente = ?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idVente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new LigneVente(
                            rs.getInt("id_med"),
                            rs.getString("nom_med"),
                            rs.getInt("qte_vendue"),
                            rs.getDouble("prix_unitaire_vente")
                    ));
                }
            }
        }
        return liste;
    }

    // [0]=nbMeds, [1]=nbClients, [2]=nbFourn, [3]=nbVentes, [4]=CA Total, [5]=Recette Aujourd'hui
    public double[] getStatsDashboard() throws SQLException {
        double[] stats = new double[6];
        try (Connection conn = ConnexionDB.getConnection(); Statement st = conn.createStatement()) {
            ResultSet r1 = st.executeQuery("SELECT COUNT(*) FROM medicament");
            if (r1.next()) stats[0] = r1.getInt(1);

            ResultSet r2 = st.executeQuery("SELECT COUNT(*) FROM client");
            if (r2.next()) stats[1] = r2.getInt(1);

            ResultSet r3 = st.executeQuery("SELECT COUNT(*) FROM fournisseur");
            if (r3.next()) stats[2] = r3.getInt(1);

            ResultSet r4 = st.executeQuery("SELECT COUNT(*), COALESCE(SUM(montant_total), 0) FROM vente");
            if (r4.next()) {
                stats[3] = r4.getInt(1);
                stats[4] = r4.getDouble(2);
            }

            ResultSet r5 = st.executeQuery("SELECT COALESCE(SUM(montant_total), 0) FROM vente WHERE DATE(date_vente) = CURDATE()");
            if (r5.next()) stats[5] = r5.getDouble(1);
        }
        return stats;
    }

    public Map<String, Integer> getTop5Vendus() throws SQLException {
        Map<String, Integer> top = new LinkedHashMap<>();
        String sql = "SELECT m.nom_med, SUM(lv.qte_vendue) AS total_qte " +
                "FROM ligne_vente lv JOIN medicament m ON lv.id_med = m.id_med " +
                "GROUP BY m.id_med, m.nom_med ORDER BY total_qte DESC LIMIT 5";
        try (Connection conn = ConnexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                top.put(rs.getString("nom_med"), rs.getInt("total_qte"));
            }
        }
        return top;
    }

    public void exporterBackupSQL(File file) throws Exception {
        try (Connection conn = ConnexionDB.getConnection();
             Statement st = conn.createStatement();
             PrintWriter pw = new PrintWriter(new FileWriter(file))) {

            pw.println("-- BACKUP BASE DE DONNEES PHARMACIE");
            pw.println("USE gestion_pharmacie;\n");

            String[] tables = {"utilisateur", "client", "fournisseur", "medicament", "vente", "ligne_vente", "approvisionnement", "journal_activite"};
            for (String table : tables) {
                pw.println("-- Table: " + table);
                ResultSet rs = st.executeQuery("SELECT * FROM " + table);
                ResultSetMetaData meta = rs.getMetaData();
                int cols = meta.getColumnCount();
                while (rs.next()) {
                    StringBuilder sb = new StringBuilder("INSERT INTO " + table + " VALUES (");
                    for (int i = 1; i <= cols; i++) {
                        Object val = rs.getObject(i);
                        if (val == null) sb.append("NULL");
                        else sb.append("'").append(val.toString().replace("'", "''")).append("'");
                        if (i < cols) sb.append(", ");
                    }
                    sb.append(");");
                    pw.println(sb);
                }
                pw.println();
            }
        }
    }
}