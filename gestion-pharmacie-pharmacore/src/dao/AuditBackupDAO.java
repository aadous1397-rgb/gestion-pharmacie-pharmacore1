package dao;

import database.ConnexionDB;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class AuditBackupDAO {

    public static void log(String user, String type, String details) {
        String sql = "INSERT INTO audit_log (utilisateur, action_type, details) VALUES (?, ?, ?)";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user);
            ps.setString(2, type);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (Exception ignored) {}
    }

    public List<Object[]> listerLogs() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT id_log, date_action, utilisateur, action_type, details FROM audit_log ORDER BY id_log DESC LIMIT 200";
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

    public void exporterBackupSQL(File file) throws Exception {
        String[] tables = {"utilisateur", "client", "fournisseur", "medicament", "vente", "ligne_vente", "approvisionnement", "audit_log"};
        try (Connection conn = ConnexionDB.getConnection();
             PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("-- BACKUP BASE DE DONNEES PHARMACIE");
            pw.println("-- Date : " + LocalDateTime.now());
            pw.println("USE gestion_pharmacie;\n");

            for (String table : tables) {
                pw.println("-- Table : " + table);
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT * FROM " + table)) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int cols = meta.getColumnCount();
                    while (rs.next()) {
                        StringBuilder sb = new StringBuilder("INSERT INTO " + table + " VALUES (");
                        for (int i = 1; i <= cols; i++) {
                            Object val = rs.getObject(i);
                            if (val == null) {
                                sb.append("NULL");
                            } else if (val instanceof Number) {
                                sb.append(val);
                            } else {
                                sb.append("'").append(val.toString().replace("'", "''")).append("'");
                            }
                            if (i < cols) sb.append(", ");
                        }
                        sb.append(");");
                        pw.println(sb.toString());
                    }
                } catch (Exception ignored) {}
                pw.println();
            }
        }
    }
}