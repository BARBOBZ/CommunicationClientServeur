package client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.Socket;
import java.util.Scanner;

public class ClientChecker_TCP {
    public static void main(String args[]) throws Exception {
        // Création d'un socket client et connexion avec un serveur fonctionnant sur la même machine et sur le port 28414
        Socket sc = new Socket("localhost", 28414);

        // Construction d'un BufferedReader pour lire du texte envoyé à travers la connexion socket
        BufferedReader entreeSocket = new BufferedReader(new InputStreamReader(sc.getInputStream()));
        // Construction d'un PrintStream pour envoyer du texte à travers la connexion socket
        PrintStream sortieSocket = new PrintStream(sc.getOutputStream());

        String login;
        String password;

        // Scanner sur System.in
        Scanner scanner = new Scanner(System.in);
        System.out.println("-- CLIENT CHECKER --");

        while(true) {
            System.out.println("Login ou FIN pour arrêter :");

            // lecture clavier
            login = scanner.nextLine();
            if(login.equalsIgnoreCase("FIN")) {
                break;
            }
            System.out.println("Mot de passe :");
            password = scanner.nextLine();

            sortieSocket.println("CHK "+login+" "+password); // on envoie la chaine au serveur

            // lecture d'une chaine envoyée à travers la connexion socket
            String resultat = entreeSocket.readLine();

            // [0] = code (GOOD/BAD/ERROR), [1] = raison si ERROR
            String[] parties = resultat.split(" ", 2);
            switch (parties[0]) {
                case "GOOD":
                    System.out.println("Authentification réussie.");
                    break;
                case "BAD":
                    System.out.println("Login ou mot de passe incorrect.");
                    break;
                case "ERROR":
                    System.out.println("Erreur : " + parties[1]);
                    break;
                default:
                    System.out.println("Erreur inattendue");
            }
        }

        // on ferme nous aussi la connexion
        sc.close();
    }
}