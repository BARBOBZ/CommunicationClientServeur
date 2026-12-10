package serveur;

import as.ListeAuth;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;

public class ServeurAS {

    static final int PORT_CHECKER = 28414;
    static final int PORT_MANAGER = 28415;

    public static void main(String args[]) throws Exception {
        // une seule liste, partagée par les deux threads
        ListeAuth listeAuth = new ListeAuth();

        // un thread par protocole, chacun avec la même liste
        new Thread(new ThreadTCP(listeAuth)).start();
        new Thread(new ThreadUDP(listeAuth)).start();
    }

    /**
     * Traite une requête quel que soit le transport => TCP / UDP
     * @param requete la requête reçue, ex : "CHK Toto Toto"
     * @param listeAuth la liste des comptes
     * @return la réponse à envoyer, ex : "GOOD"
     */
    static String traiterRequete(String requete, ListeAuth listeAuth, int port) {

        String[] commande = requete.trim().split("\\s+");
        String reponse;

        if (port == PORT_CHECKER){
            if(commande.length != 3){
                // La commande doit avoir exactement 3 'mots'
                reponse = "ERROR nombre d'arguments invalide";
            } else {
                // Où commande[0] est le premier 'mot'
                if (commande[0].equals("CHK")) {
                    reponse = listeAuth.tester(commande[1], commande[2]) ? "GOOD" : "BAD";
                } else {
                    reponse = "ERROR commande inconnue";
                }
            }
        } else if  (port == PORT_MANAGER) {
            if(commande.length != 3){
                // La commande doit avoir exactement 3 'mots'
                reponse = "ERROR nombre d'arguments invalide";
            } else {
                // Où commande[0] est le premier 'mot'
                reponse = switch (commande[0]) {
                    case "ADD" -> listeAuth.creer(commande[1], commande[2]) ? "DONE" : "ERROR "+ commande[1] + " existe deja.";
                    case "DEL" -> listeAuth.supprimer(commande[1], commande[2]) ? "DONE" : "ERROR "+ commande[1] + " n'existe pas.";
                    case "MOD" -> listeAuth.mettreAJour(commande[1], commande[2]) ? "DONE" : "ERROR "+ commande[1] + " n'existe pas.";
                    case "CHK" -> listeAuth.tester(commande[1], commande[2]) ? "GOOD" : "BAD";
                    default -> "ERROR commande inconnue";
                };
            }

        } else {
            reponse = "ERROR port inconnue";
        }


        return reponse;
    }
}