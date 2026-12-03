package serveur;

import as.ListeAuth;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ServeurTCP {
    public static void main(String args[]) throws Exception {

        // Création d'un socket serveur générique sur le port 40000
        ServerSocket ssg = new ServerSocket(40000);
        ListeAuth listeAuth = new ListeAuth();

        while(true) {
            // On attend une connexion puis on l'accepte
            Socket sss = ssg.accept();

            // ConstructionFIN d'un BufferedReader pour lire du texte envoyé à travers la connexion socket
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
                        reponseServeur = "Commande '"+chaine+"' invalide.";
                    } else {
                        switch (commande[0]) {  // Où commande[0] est le premier 'mot'
                            case "ADD":
                                reponseServeur = listeAuth.creer(commande[1], commande[2]) ? "DONE" : "ERROR" ;
                                break;
                            case "DEL":
                                reponseServeur = listeAuth.supprimer(commande[1], commande[2]) ? "DONE" : "ERROR";
                                break;
                            case "CHK":
                                reponseServeur = listeAuth.tester(commande[1], commande[2]) ? "GOOD" : "BAD";
                                break;
                            case "MOD":
                                reponseServeur = listeAuth.mettreAJour(commande[1], commande[2]) ? "DONE" : "ERROR" ;
                                break;
                            default:
                                reponseServeur = "Commande '"+chaine+"' invalide.";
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