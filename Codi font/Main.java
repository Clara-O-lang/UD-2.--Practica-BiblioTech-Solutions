package UD02.Practica2;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int op = 0;

        System.out.println("Iniciant connexio:");
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/biblioteca", "root", "KeepCalm21.")) {
            System.out.println("[EXIT] Connexio establerta correctament!");

                do{
                    op = menu(sc);
//                    sc.nextLine();
                    switch (op){
                        case 1:
                            Llibre.mostrarLlibres(conn, sc);
                            break;
                        case 2:
                            Llibre.inserirLlibre(conn, sc);
                            break;
                        case 3:
                            Autor.modificarAutor(conn, sc);
                            break;
                        case 4:
                            Llibre.eliminarLlibre(conn, sc);
                            break;
                        case 5:
                            Prestec.llistatPrestecs(conn);
                            break;
                        case 6:
                            Autor.llibresAutor(conn);
                            break;
                        case 7:
                            System.out.print("Introdueix el nom de l'autor: ");
                            String nomAutor = sc.next();
                            List<Llibre> llibres = Llibre.buscarPerAutor(nomAutor, conn);
                            llibres.stream().forEach(e -> System.out.println(e));
                            break;
                        case 8:
                            Llibre.consultarLlibresAutor(conn,sc);
                            break;
                        case 9:
                            Prestec.crearPrestec(conn, sc);
                            break;
                        case 0:
                            break;
                        default:
                            System.out.println("[INVALID] Opcio invalida.");
                    }
                }while(op != 0);






        } catch (SQLException e) {
            System.out.println("[ERROR] No s'ha pogut connectar a la base de dades.");
            System.out.println("Error: " + e.getMessage());
            System.out.println("Codi d'estat SQL: " + e.getSQLState());
        } finally {
            // Aquest codi s'executarà SEMPRE
            System.out.println("[FI] Intent de connexio acabat.");
        }
    }



    private static int menu(Scanner sc){
        String text = "";
        text += "\n1. Mostrar tots els llibres publicats despres de certa data.";
        text += "\n2. Inserir llibres nous.";
        text += "\n3. Modificar l'autor d'un llibre a partir del seu id.";
        text += "\n4. Eliminar un llibre determinat pel seu indentificador.";
        text += "\n5. Llistat de prestecs.";
        text += "\n6. Llistat d'autors amb el seu nombre de llibres.";
        text += "\n7. Buscar autor per el seu nom.";
        text += "\n8. Consultar els llibres d'un autor (Procediment).";
        text += "\n9. Crear prestec.";
        text += "\n0. Sortir.";
        text += "\n\nIntrodueix una opcio:";


        return Main.validarNum(text);
    }


    // Metode per validar numeros
    public static int validarNum(String pregunta){
        Scanner sc = new Scanner(System.in);

        System.out.print(pregunta);

        // Validar que es un numero
        while(!sc.hasNextInt()){
            System.out.println("[ERROR] Ha de ser un numero.");
            System.out.print(pregunta);
            sc.nextLine();
        }
        return sc.nextInt();
    }
}
