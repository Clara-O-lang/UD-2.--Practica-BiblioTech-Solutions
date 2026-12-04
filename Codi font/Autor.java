package UD02.Practica2;

import com.mysql.cj.protocol.Resultset;

import java.sql.*;
import java.util.Scanner;

public class Autor {

    // Modificar un autor a partir del seu id
    public static void modificarAutor(Connection conn, Scanner sc){
        // Demanar dades validades
        int id = Main.validarNum("Introdueix el id del autor: ");
        System.out.print("Introdueix el camp a modificar (nom/nacionalitat): ");
        String camp = sc.next();
        System.out.print("Introdueix el nou valor: ");
        String valor = sc.next();


        // Depenent del camp a modificar s'emprara un o s'altre
        String modificarNom = "UPDATE autors SET nom = ? WHERE id = ?";
        String modificarNacionalitat = "UPDATE autors SET nacionalitat = ? WHERE id = ?";


        try(PreparedStatement ptms = conn.prepareStatement((camp.equals("nom") ? modificarNom : ((camp.equals("nom") ? modificarNacionalitat : ""))))){
            // Dades dels parametres ?
            ptms.setString(1, valor);
            ptms.setInt(2, id);

            int res = ptms.executeUpdate();

            if(res != 0){
                System.out.println("[EXIT] Autor modificat." );
            }else{
                System.out.println("[FALL] No s'ha modificat l'autor.");
            }
        }catch (SQLException se){
            System.out.println("[ERROR MODIFICAR] " + se.getMessage());
        }
    }




    // d
    public static void llibresAutor(Connection conn) throws SQLException {
        String sql = "SELECT a.nom, COUNT(l.titol) AS total\n" +
                "FROM autors a\n" +
                "INNER JOIN llibres l\n" +
                "ON a.id = l.id_autor\n" +
                "GROUP BY a.nom";

        Statement stms = conn.createStatement();

        try (ResultSet rs = stms.executeQuery(sql)){
            if(!rs.next()){
                System.out.println("[BUIT] No s'ha trobat cap autor amb llibre/s.");
            }else{
                do{
                    // Recuperem les dades
                    String nomAutor = rs.getString("nom");
                    int total = rs.getInt("total");

                    // Imprimim les dades
                    System.out.println("- Autor: " + nomAutor
                                        + "\n- Total llibres: " + total + "\n");
                }while(rs.next());
            }
            stms.close();
        }catch (SQLException se){
            System.out.println("[ERROR TOTAL LLIBRES]: " + se.getMessage());
        }
    }
}
