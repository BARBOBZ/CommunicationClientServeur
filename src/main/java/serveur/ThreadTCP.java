package serveur;

import as.ListeAuth;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.ServerSocket;
import java.net.Socket;

public class ThreadTCP implements Runnable {

    private ListeAuth listeAuth;   // la liste partagée avec le thread TCP

    public ThreadTCP(ListeAuth listeAuth) {
        this.listeAuth = listeAuth;
    }

    @Override
    public void run() {
        try {

            // Création d'un socket serveur générique sur le port 28414
            ServerSocket ssg = new ServerSocket(28414);

            while(true) {
                // On attend une connexion puis on l'accepte
                Socket sss = ssg.accept();

                // Construction d'un BufferedReader pour lire du texte envoyé à travers la connexion socket
                BufferedReader entreeSocket = new BufferedReader(new InputStreamReader(sss.getInputStream()));
                // Construction d'un PrintStream pour envoyer du texte à travers la connexion socket
                PrintStream sortieSocket = new PrintStream(sss.getOutputStream());

                String chaine = "";
                while(chaine != null) {
                    // lecture d'une chaine envoyée à travers la connexion socket
                    chaine = entreeSocket.readLine();
                    if (chaine != null) {
                        String reponse = ServeurAS.traiterRequete(chaine, listeAuth,28414);
                        sortieSocket.println(reponse);
                    }
                }
                // on ferme nous aussi la connexion
                sss.close();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}