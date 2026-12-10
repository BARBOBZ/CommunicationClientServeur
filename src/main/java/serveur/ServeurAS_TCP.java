package serveur;

import as.ListeAuth;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ServeurAS_TCP {
    public static void main(String args[]) throws Exception {

        // Création d'un socket serveur générique sur le port 28414
        ServerSocket ssg = new ServerSocket(28414);
        ListeAuth listeAuth = new ListeAuth();

        while(true) {
            // On attend une connexion puis on l'accepte
            Socket sss = ssg.accept();

            // Construction d'un BufferedReader pour lire du texte envoyé à travers la connexion socket
            BufferedReader entreeSocket = new BufferedReader(new InputStreamReader(sss.getInputStream()));
            // Construction d'un PrintStream pour envoyer du texte à travers la connexion socket
            PrintStream sortieSocket = new PrintStream(sss.getOutputStream());

            String chaine = "";
            String reponseServeur = "";
            while(chaine != null) {
                // lecture d'une chaine envoyée à travers la connexion socket
                chaine = entreeSocket.readLine();

                // si elle est nulle c'est que le client a fermé la connexion
                if (chaine != null) {
                    // Permet de séparer les 'mots' de la chaine entrée dans la console
                    String[] commande = chaine.trim().split("\\s+");

                    if(commande.length != 3){
                        // La commande doit avoir exactement 3 'mots'
                        reponseServeur = "ERROR nombre d'arguments invalide";
                    } else {
                        // Où commande[0] est le premier 'mot'
                        if (commande[0].equals("CHK")) {
                            reponseServeur = listeAuth.tester(commande[1], commande[2]) ? "GOOD" : "BAD";
                        } else {
                            reponseServeur = "ERROR commande inconnue";
                        }
                    }
                    sortieSocket.println(reponseServeur); // on envoie la chaine au client
                }
            }
            // on ferme nous aussi la connexion
            sss.close();
        }
    }
}