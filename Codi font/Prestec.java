package UD02.Practica2;

import javax.swing.plaf.nimbus.State;
import java.sql.*;
import java.util.ArrayList;
import java.util.Scanner;

public class Prestec {
    public static void llistatPrestecs(Connection conn) throws SQLException {

        String sql = "SELECT p.id, l.titol, a.nom AS nomAutor, u.nom \n" +
                "FROM prestecs p\n" +
                "INNER JOIN usuaris u\n" +
                "ON p.id_usuari = u.id\n" +
                "INNER JOIN detalls_prestec dp\n" +
                "ON u.id = dp.id_prestec\n" +
                "INNER JOIN llibres l\n" +
                "ON dp.id_llibre = l.id\n" +
                "INNER JOIN autors a\n" +
                "ON l.id_autor = a.id";

        Statement stms = conn.createStatement();

        try(ResultSet rs = stms.executeQuery(sql)){
            if(!rs.next()){
                System.out.println("[BUIT] No s'ha trobat cap prestec.");
            }else{
                do{
                    // Recuperem les dades
                    String titol = rs.getString("titol");
                    String nomAutor = rs.getString("nomAutor");
                    String nomUsuari = rs.getString("nom");

                    // Imprimim les dades
                    System.out.println("- Titol: " + titol
                                + "\n- Nom autor: " + nomAutor
                                + "\n- Nom usuari: " + nomUsuari + "\n");
                }while(rs.next());
            }
            stms.close();
        }catch (SQLException se){
            System.out.println("[ERROR CONSULTAR PRESTECS]: " + se.getMessage());
        }
    }




    // Crear un prestec
    public static void crearPrestec(Connection conn, Scanner sc) throws SQLException {
        conn.setAutoCommit(false);
        ArrayList<Integer> idsLlibres = new ArrayList<>();
        int idPrestec = 0;

        try {
            // Demanem les dades necessaries
            int id = Main.validarNum("Introdueix l'id del usuari que realitza el prestec: ");
            int quantitat = Main.validarNum("Quants de llibres s'emporta? ");

            for(int i = 0; i < quantitat; i++){
                int idLlibre = Main.validarNum("Introdueix l'id del llibre: ");
                idsLlibres.add(idLlibre);
            }
            System.out.print("Introdueix la data de devolucio (AAAA-MM-DD): ");
            String data = sc.next();



            // Inserir prestec
            try(PreparedStatement pstm = conn.prepareStatement("INSERT INTO prestecs (id, id_usuari) VALUES (?, ?)")){
                idPrestec = Main.validarNum("Insereix el id nou de prestec: ");
                pstm.setInt(1, idPrestec);
                pstm.setInt(2, id);

                int res = pstm.executeUpdate();

                if(res != 0){
                    System.out.println("[EXIT] Prestec inserit.");
                }else{
                    System.out.println("[FALL] No s'ha inserit el prestec.");
                }
            }


            // Inserir detalls prestec
            try (PreparedStatement pstm = conn.prepareStatement("INSERT INTO detalls_prestec (id_prestec, id_llibre, data_devolucio_prevista, data_devolucio) VALUES (?, ?, ?, ?)")){
                // Dades dels parametres ?
                pstm.setInt(1, idPrestec);
                pstm.setDate(3, java.sql.Date.valueOf(data));
                pstm.setDate(4, java.sql.Date.valueOf(data));

                for(int i = 0; i < idsLlibres.size(); i++){
                    pstm.setInt(2, idsLlibres.get(i));

                    int res = pstm.executeUpdate();

                    if(res != 0){
                        System.out.println("[EXIT] Prestec del llibre" + idsLlibres.get(i) + " inserit." );

                        // Actualitzar estat del llibre
                        try (PreparedStatement pstm2 = conn.prepareStatement("UPDATE llibres SET estat = ? WHERE id = ?")){
                            pstm2.setString(1, "No disponible");
                            pstm2.setInt(2, idsLlibres.get(i));

                            pstm2.executeUpdate();
                        }
                    }else{
                        System.out.println("[FALL] No s'ha inserit el prestec del llibre " + idsLlibres.get(i));
                    }
                }
            }




            // Actualitzem l'historic de moviments
            try(PreparedStatement pstm = conn.prepareStatement("INSERT INTO historic_moviments(id_llibre, tipus) VALUES (?, ?)")){
                // Dades dels parametres ?
                pstm.setString(2, "PRESTEC");

                for(int i = 0; i < idsLlibres.size(); i++){
                    pstm.setInt(1, idsLlibres.get(i));

                    int res = pstm.executeUpdate();

                    if(res != 0){
                        System.out.println("[EXIT] Historic del llibre" + idsLlibres.get(i) + " actualitzar" );
                    }else{
                        System.out.println("[FALL] No s'ha actualitzat l'historic del llibre " + idsLlibres.get(i));
                    }
                }
            }

            // Confirmem els canvis
            conn.commit();
            System.out.println("[EXIT] Transaccio completada.");
        }catch (Exception e){
            // Desfeim els canvis
            conn.rollback();
            System.out.println("[ERROR] " + e.getMessage() + "\n[ROLLBACK]: S'ha fet un rollback dels canvis");
            e.printStackTrace();
        }
    }
}
