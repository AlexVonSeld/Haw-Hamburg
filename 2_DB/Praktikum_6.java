package com.db_pak5;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {

    static String RESET = "\u001B[0m";
    static String GREEN = "\u001B[32m";
    static String CYAN = "\u001B[36m";
    static String RED = "\u001B[91m";
    static String ORANGE = "\u001B[38;5;208m";

    static String INFO_MAIN = "\n" + GREEN + "Bitte wählen sie aus folgenden Funktionen:" + RESET + CYAN + " | con | add | remove | all | search | discon | quit\n" + RESET;
    static String INFO_AKTIV = GREEN + "Verbindung zur Datenbank ist aktiv!\n" + RESET;
    static String INFO_N_AKTIV = RED + "Verbindung zur Datenbank ist nicht aktiv!\n" + RESET;
    static String INFO_GETRENNT = RED + "Verbindung zur Datenbank getrennt\n" + RESET;
    static String INFO_ENDE = ORANGE + "Programm wurde beendet!" + RESET;
    static String INFO_FALSCHE_EINGABE = RED + "KEINE GÜLTIGE EINGABE!" + RESET;
    static String INFO_BITTE_VERBINDEN = RED + "bitte verbinden Sie erst die Datenbank mit " + CYAN + "| con |\n"+ RESET;


    static String url = "jdbc:oracle:thin:@//oracle.informatik.haw-hamburg.de:1521/inf.informatik.haw-hamburg.de";
    static Scanner scan = new Scanner(System.in);
    static Connection con = null;
    static Boolean run = true;

    public static void main(String[] args) throws ClassNotFoundException, SQLException {

        

        while (run) {
            
            System.out.println(INFO_MAIN);

            String curr = scan.next();

            switch (curr) {

                case "con":
                    con = con();
                    if (con == null) break; 
                    if (con.isValid(5)) {
                        System.out.println(INFO_AKTIV);
                    } else {
                        System.out.println(INFO_N_AKTIV);
                    }
                    break;

                case "add":
                    addUser();
                    break;

                case "remove":
                    removeUser();
                    ;
                    break;

                case "all":
                    showAll();
                    break;

                case "search":
                    search();
                    break;

                case "discon":
                    if (!checkCon()) break;
                    con.close();
                    System.out.println(INFO_GETRENNT);
                    break;

                case "quit":
                    System.out.println(INFO_ENDE);
                    run = false;
                    break;

                default:
                    System.out.println(INFO_FALSCHE_EINGABE);
                    break;
            }

        }
    }


    public static void addUser() throws SQLException {
        if (!checkCon())
            return;

        System.out.println("Bitte geben Sie den Vorname ein:");
        String vorname = scan.next();
        System.out.println("Bitte geben Sie den Nachnamen ein:");
        String nachname = scan.next();
        System.out.println("Bitte geben Sie das Geburtsdatum ein (" + RED + "jjjj-mm-tt " + RESET + "):");
        String datum = scan.next();

        String anfrage = "INSERT INTO Benutzer (geburtsdatum, vorname, nachname, kennzeichen) VALUES (DATE '" + datum
                + "', '" + vorname + "', '" + nachname + "', NULL)";
        try {
            Statement statement = con.createStatement();
            int erg = statement.executeUpdate(anfrage);
        } catch (SQLException e) {

            System.out.println(RED + "Hinzufügen ist leider fehlgeschlagen!\n" + RESET);
        }
    }


    public static void removeUser() throws SQLException {
        if (!checkCon())
            return;
        System.out.println("Bitte geben Sie die Benutzer ID ein!\n");
        String id = scan.next();

        String anfrage = "DELETE FROM Benutzer WHERE benutzer_id = '" + id + "'";

        try {
            Statement statement = con.createStatement();
            int erg = statement.executeUpdate(anfrage);
        } catch (SQLException e) {

            System.out.println(RED + "Entfernen ist leider fehlgeschlagen!\n" + RESET);
        }
    }


    public static void showAll() throws SQLException {
        if (!checkCon())
            return;

        System.out.println(ORANGE + "Bitte geben sie an welche Tabelle angezeigt werden soll:" + RESET + CYAN +" Fahrzeuganbieter | Kategorie | Mietobjekt | Benutzer | Mietet \n" + RESET);
        String table = scan.next();

        // SQL-Abfrage zusammenbauen
        String anfrage = "SELECT * FROM " + table;

        try (Statement statement = con.createStatement();
                ResultSet rs = statement.executeQuery(anfrage)) {

            int columnCount = rs.getMetaData().getColumnCount();

            System.out.println(ORANGE + "\n---------------------- Tabelle: " + table + " ----------------------" + RESET);

            for (int i = 1; i <= columnCount; i++) {
                    System.out.printf("%s%-20s%s|  ",CYAN, rs.getMetaData().getColumnLabel(i) , RESET);
                }
                System.out.println();
            
            

            while (rs.next()) {

                for (int i = 1; i <= columnCount; i++) {
                    System.out.printf("%-20s|  ",rs.getString(i));
                }
                System.out.println();
            }
            System.out.println(ORANGE + "-----------------------------------------------------------\n" + RESET);

        } catch (SQLException e) {
            System.out.println(RED + "Fehler beim ausgeben der Tabelle!\n" + RESET);
        }
    }


    public static void search() throws SQLException {
        if (!checkCon())
            return;

        System.out.println("Bitte geben sie ein Modell ein:");
        String modell = scan.next();

        String anfrage = """
        SELECT DISTINCT b.BENUTZER_ID, b.VORNAME, b.NACHNAME, mo.MODELL          FROM BENUTZER b
        JOIN MIETET m                                                           ON b.BENUTZER_ID =  m.BENUTZER_ID
        JOIN MIETOBJEKT mo                                                      ON m.KENNZEICHEN = mo.KENNZEICHEN
        WHERE REGEXP_LIKE(mo.MODELL, '%s', 'i')""".formatted(modell);
        
        
        try (Statement statement = con.createStatement();
                ResultSet rs = statement.executeQuery(anfrage)) {

            int columnCount = rs.getMetaData().getColumnCount();

            System.out.println(ORANGE + "\n---------------------- Benutzer die " + modell + " gemietet haben ------------------------" + RESET);
            for (int i = 1; i <= columnCount; i++) {
                    System.out.printf("%s%-20s%s|  ", CYAN, rs.getMetaData().getColumnLabel(i), RESET);
                }
                System.out.println();

            while (rs.next()) {

                for (int i = 1; i <= columnCount; i++) {
                    System.out.printf("%-20s|  ", rs.getString(i));
                }
                System.out.println();
            }
            System.out.println(ORANGE + "-----------------------------------------------------------\n" + RESET);

        } catch (SQLException e) {
            System.out.println(RED + "Fehler beim ausgeben der Tabelle!\n" + RESET);
        }
    }



    public static boolean checkCon() throws SQLException {
        if (con == null) {
            System.out.println(INFO_BITTE_VERBINDEN);
            return false;
        }
        if (!con.isValid(5)) {
            System.out.println(INFO_BITTE_VERBINDEN);
            return false;
        }
        return true;
    }



    public static Connection con() {
        try {
            return DriverManager.getConnection(url, "DB_WKH828", "OCYVM4AKA0HWII");
        } catch (SQLException e) {
            System.err.println(RED + "Fehler beim Verbinden zur Datenbank!" + RESET);
        }
        return null;
    }
}
