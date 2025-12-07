package com.budget;

import java.sql.*;

public class DATABASE {
    private static Connection connection;

    public static void connecter() {
        try {
            String url = "jdbc:sqlite:database.db";
            connection = DriverManager.getConnection(url);
            System.out.println(" Base de données connectée !");
        } catch (SQLException e) {
            System.out.println(" Erreur connexion : " + e.getMessage());
        }
    }

    public static void creerTables() {
        String sql = """
            CREATE TABLE IF NOT EXISTS utilisateurs (
                id TEXT PRIMARY KEY,
                nom TEXT NOT NULL,
                email TEXT
            );
            
            CREATE TABLE IF NOT EXISTS objectifs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                montant REAL NOT NULL,
                type TEXT NOT NULL,
                date_cible TEXT,
                details TEXT,
                taux_epargne REAL DEFAULT 0,
                creancier TEXT,
                taux_interet REAL DEFAULT 0,
                type_investissement TEXT,
                rendement REAL DEFAULT 0,
                date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(sql);
            System.out.println(" Tables créées !");
        } catch (SQLException e) {
            System.out.println(" Erreur création tables : " + e.getMessage());
        }
    }

    // Méthode pour ajouter un objectif
    public static void ajouterObjectif(String nom, double montant, String type,
                                       String dateCible, String details) {
        String sql = "INSERT INTO objectifs(nom, montant, type, date_cible, details) VALUES(?,?,?,?,?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, nom);
            pstmt.setDouble(2, montant);
            pstmt.setString(3, type);
            pstmt.setString(4, dateCible);
            pstmt.setString(5, details);
            pstmt.executeUpdate();
            System.out.println(" Objectif ajouté : " + nom);
        } catch (SQLException e) {
            System.out.println(" Erreur ajout objectif : " + e.getMessage());
        }
    }

    // Méthode pour ajouter un objectif avec tous les détails
    public static void ajouterObjectifComplet(String nom, double montant, String type,
                                              String dateCible, String details,
                                              Double tauxEpargne, String creancier,
                                              Double tauxInteret, String typeInvestissement,
                                              Double rendement) {
        String sql = """
            INSERT INTO objectifs(nom, montant, type, date_cible, details, 
                                 taux_epargne, creancier, taux_interet, 
                                 type_investissement, rendement) 
            VALUES(?,?,?,?,?,?,?,?,?,?)
            """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, nom);
            pstmt.setDouble(2, montant);
            pstmt.setString(3, type);
            pstmt.setString(4, dateCible);
            pstmt.setString(5, details);


            if (tauxEpargne != null) {
                pstmt.setDouble(6, tauxEpargne);
            } else {
                pstmt.setNull(6, Types.REAL);
            }

            pstmt.setString(7, creancier);

            if (tauxInteret != null) {
                pstmt.setDouble(8, tauxInteret);
            } else {
                pstmt.setNull(8, Types.REAL);
            }

            pstmt.setString(9, typeInvestissement);

            if (rendement != null) {
                pstmt.setDouble(10, rendement);
            } else {
                pstmt.setNull(10, Types.REAL);
            }

            pstmt.executeUpdate();
            System.out.println(" Objectif ajouté avec détails : " + nom);
        } catch (SQLException e) {
            System.out.println(" Erreur ajout objectif complet : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Voir tous les objectifs
    public static void voirObjectifs() {
        String sql = "SELECT * FROM objectifs ORDER BY date_creation DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n=== LISTE DES OBJECTIFS ===");
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id") +
                        " | Nom: " + rs.getString("nom") +
                        " | Montant: " + rs.getDouble("montant") + " €" +
                        " | Type: " + rs.getString("type") +
                        " | Date: " + rs.getString("date_cible"));
            }
        } catch (SQLException e) {
            System.out.println(" Erreur lecture objectifs : " + e.getMessage());
        }
    }
    public static ResultSet getObjectifsParType(String type) {
        String sql = "SELECT * FROM objectifs WHERE type = ? ORDER BY date_creation DESC";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, type);
            return pstmt.executeQuery();
        } catch (SQLException e) {
            System.out.println("❌ Erreur récupération objectifs : " + e.getMessage());
            return null;
        }
    }


    public static void supprimerObjectif(int id) {
        String sql = "DELETE FROM objectifs WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Objectif supprimé (ID: " + id + ")");
            } else {
                System.out.println(" Aucun objectif trouvé avec ID: " + id);
            }
        } catch (SQLException e) {
            System.out.println(" Erreur suppression objectif : " + e.getMessage());
        }
    }


    public static void modifierObjectif(int id, String nom, double montant, String type,
                                        String dateCible, String details) {
        String sql = """
            UPDATE objectifs 
            SET nom = ?, montant = ?, type = ?, date_cible = ?, details = ?
            WHERE id = ?
            """;

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, nom);
            pstmt.setDouble(2, montant);
            pstmt.setString(3, type);
            pstmt.setString(4, dateCible);
            pstmt.setString(5, details);
            pstmt.setInt(6, id);
            pstmt.executeUpdate();
            System.out.println(" Objectif modifié (ID: " + id + ")");
        } catch (SQLException e) {
            System.out.println(" Erreur modification objectif : " + e.getMessage());
        }
    }


    public static void ajouterUtilisateur(String id, String nom, String email) {
        String sql = "INSERT INTO utilisateurs(id, nom, email) VALUES(?,?,?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.setString(2, nom);
            pstmt.setString(3, email);
            pstmt.executeUpdate();
            System.out.println("Utilisateur ajouté : " + nom);
        } catch (SQLException e) {
            System.out.println(" Erreur ajout utilisateur : " + e.getMessage());
        }
    }


    public static void voirUtilisateurs() {
        String sql = "SELECT * FROM utilisateurs";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("\n=== LISTE DES UTILISATEURS ===");
            while (rs.next()) {
                System.out.println(rs.getString("id") + " - " +
                        rs.getString("nom") + " - " +
                        rs.getString("email"));
            }
        } catch (SQLException e) {
            System.out.println(" Erreur lecture utilisateurs : " + e.getMessage());
        }
    }


    public static Connection getConnection() {
        return connection;
    }
}


