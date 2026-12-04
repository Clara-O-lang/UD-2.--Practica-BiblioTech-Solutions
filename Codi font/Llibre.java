package UD02.Practica2;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Llibre {
    // Atributs
    private int id;
    private String titol;
    private int isbn;
    private int anyPublicacio;

    // Constructor
    public Llibre(int id, String titol, int isbn, int anyPublicacio){
        this.setId(id);
        this.setTitol(titol);
        this.setIsbn(isbn);
        this.setAnyPublicacio(anyPublicacio);
    }


    // Metode toString
    @Override
    public String toString() {
        return "- Id: " + this.getId()
                + "\n- Titol: " + this.getTitol()
                + "\n- ISBN: " + this.getIsbn()
                + "\n- Any publicacio: " + this.getAnyPublicacio() + "\n";
    }




    // ----- METODES -----
    // Mostrar els llibres a partir d'x any de publicacio
    public static void mostrarLlibres(Connection conn, Scanner sc) throws SQLException {
        PreparedStatement ptms = conn.prepareStatement("SELECT * FROM llibres WHERE any_publicacio > ?");

        // Demanar dades
        System.out.print("A partir de quin any? ");
        int data = sc.nextInt();

        ptms.setInt(1, data);

        try (ResultSet rs = ptms.executeQuery()){
            if(!rs.next()){
                System.out.println("[BUIT] No s'ha trobat cap llibre.");
            }else{
                do{
                    // Recuperem les dades
                    int id = rs.getInt("id");
                    String titol = rs.getString("titol");
                    int isbn = rs.getInt("ISBN");
                    int dataP = rs.getInt("any_publicacio");
                    int idA = rs.getInt("id_autor");

                    // Imprimim les dades
                    System.out.println("- ID: " + id
                            + "\n- Titol: " + titol
                            + "\n- ISBN: " + isbn
                            + "\n- Any publicacio: " + dataP
                            + "\n- id Autor: " + idA + "\n");
                }while(rs.next());
            }
        }catch (SQLException se){
            System.out.println("[ERROR CONSULTA] S'ha produit un error: " + se.getMessage());
        }
    }




    // Inserir un nou llibre
    public static void inserirLlibre(Connection conn, Scanner sc){
        String sql = "INSERT INTO llibres (id, titol, ISBN, any_publicacio, id_autor) VALUES(?, ?, ?, ?, ?)";

        try(PreparedStatement ptms = conn.prepareStatement(sql)){
            // Demanar dades validades
            int id = Main.validarNum("Introdueix el id: ");
            System.out.print("Introdueix el titol: ");
            String titol = sc.next();
            int isbn = Main.validarNum("Introdueix el ISBN: ");
            int any = Main.validarNum("Introdueix l'any de publicacio: ");;
            int idAutor = Main.validarNum("Introdueix el id del autor: ");;

            // Dades dels parametres ?
            ptms.setInt(1, id);
            ptms.setString(2, titol);
            ptms.setInt(3, isbn);
            ptms.setInt(4, any);
            ptms.setInt(5, idAutor);

            int res = ptms.executeUpdate();

            if(res != 0){
                System.out.println("[EXIT] Llibre inserit." );
            }else{
                System.out.println("[FALL] No s'ha inserit el llibre.");
            }
        }catch (SQLException sqlE){
            System.out.println("[ERROR INSERIR LLIBRE]: " + sqlE.getMessage());
        }
    }




    // Eliminar un llibre a partir del seu id
    public static void eliminarLlibre(Connection conn, Scanner sc){
        // Demanar dades validades
        int id = Main.validarNum("Introdueix el seu id: ");

        try(PreparedStatement ptms = conn.prepareStatement("DELETE FROM llibres WHERE id = ?")){
            // Dades dels parametres ?
            ptms.setInt(1, id);

            int res = ptms.executeUpdate();

            if(res != 0){
                System.out.println("[EXIT] Llibre eliminat." );
            }else{
                System.out.println("[FALL] No s'ha eliminat el llibre.");
            }

        }catch (SQLException se){
            System.out.println("[ERROR ELIMINAR LLIBRE]: " + se.getMessage());
        }
    }




    // Obtenir una llista de tots els llibres d'x autors
    public static List<Llibre> buscarPerAutor(String autor, Connection conn) throws SQLException {
        List<Llibre> llibres = new ArrayList<>();

        String sql = "SELECT l.id, l.titol, l.isbn, l.any_publicacio\n" +
                "FROM autors a\n" +
                "INNER JOIN llibres l\n" +
                "ON a.id = l.id_autor\n" +
                "WHERE a.nom = ?";

        PreparedStatement ptms = conn.prepareStatement(sql);

        // Dades dels parametres ?
        ptms.setString(1, autor);

        try(ResultSet rs = ptms.executeQuery()){
            if(!rs.next()){
                System.out.println("[BUIT] No s'ha trobat cap llibre.");
                return null;
            }else{
                do{
                    // Recuperem les dades
                    int id = rs.getInt("id");
                    String titol = rs.getString("titol");
                    int isbn = rs.getInt("ISBN");
                    int anyPublicacio = rs.getInt("any_publicacio");

                    llibres.add(new Llibre(id, titol, isbn, anyPublicacio));
                }while(rs.next());
            }
            ptms.close();
        }catch (SQLException se){
            System.out.println("[ERROR OBTENIR LLIBRE]: " + se.getMessage());
        }

        return llibres;
    }




    // Obtenir una llista de tots els llibres d'x autors amb un procediment
    public static void consultarLlibresAutor(Connection conn, Scanner sc) throws SQLException {
        System.out.print("Introdueix el nom de l'autor: ");
        String nomAutor = sc.next();

        CallableStatement cstmt = conn.prepareCall("{call consultar_autor_llibre(?)}");
        cstmt.setString(1, nomAutor);

        try (ResultSet rs = cstmt.executeQuery();){
            if(!rs.next()){
                System.out.println("[BUIT] No s'ha trobat cap llibre.");
            }else{
                do{
                    // Recuperem les dades
                    int id = rs.getInt("id");
                    String titol = rs.getString("titol");
                    int isbn = rs.getInt("ISBN");
                    int anyPublicacio = rs.getInt("any_publicacio");

                    // Imprimim les dades
                    System.out.println("- ID: " + id
                            + "\n- Titol: " + titol
                            + "\n- ISBN: " + isbn
                            + "\n- Any publicacio: " + anyPublicacio + "\n");
                }while(rs.next());
            }
            cstmt.close();
        }catch (SQLException se){
            System.out.println("[ERROR PROCEDIMENT]: " + se.getMessage());
        }
    }



    // GETTERS I SETTERS
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getTitol() {
        return titol;
    }
    public void setTitol(String titol) {
        this.titol = titol;
    }
    public int getIsbn() {
        return isbn;
    }
    public void setIsbn(int isbn) {
        this.isbn = isbn;
    }
    public int getAnyPublicacio() {
        return anyPublicacio;
    }
    public void setAnyPublicacio(int anyPublicacio) {
        this.anyPublicacio = anyPublicacio;
    }
}
