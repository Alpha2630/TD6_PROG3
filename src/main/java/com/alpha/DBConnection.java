package com.alpha;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public Connection getConnection() {
        try {

            String jdbcUrl = "jdbc:postgresql://localhost:5432/push_down";
            String user = "push_down_user";
            String password = "12345678";

            // String jdbcUrl = "jdbc:postgresql://localhost:5432/push_down";
            // String user = "postgres";
            // String password = "Alpha 263035";

            return DriverManager.getConnection(jdbcUrl, user, password);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur de connexion à la base de données: " + e.getMessage(), e);
        }
    }

    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Connexion fermée avec succès");
            } catch (SQLException e) {
                throw new RuntimeException("Erreur lors de la fermeture de la connexion: " + e.getMessage(), e);
            }
        }
    }

n
    public static void main(String[] args) {
        DBConnection dbConnection = new DBConnection();
        Connection conn = null;

        try {
            conn = dbConnection.getConnection();
            System.out.println("✅ Connexion réussie à la base de données 'push_down' !");
            System.out.println("Utilisateur: push_down_user");
            System.out.println("Base de données: push_down");

        } catch (Exception e) {
            System.err.println("❌ Erreur de connexion: " + e.getMessage());
        } finally {
            dbConnection.closeConnection(conn);
        }
    }
}
