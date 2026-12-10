package serveur;

import as.ListeAuth;
import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class ThreadUDP implements Runnable {

    private ListeAuth listeAuth;   // la liste partagée avec le thread TCP

    public ThreadUDP(ListeAuth listeAuth) {
        this.listeAuth = listeAuth;
    }

    @Override
    public void run() {
        try {
            // Création d'un socket UDP sur le port 28414
            DatagramSocket socket = new DatagramSocket(28414);

            // tampon pour recevoir les données des datagrammes UDP
            final byte[] tampon = new byte[1024];

            // objet Java permettant de recevoir un datagramme UDP
            DatagramPacket dgram = new DatagramPacket(tampon, tampon.length);

            while(true) {
                // attente et réception d'un datagramme UDP
                socket.receive(dgram);

                // extraction des données
                String chaine = new String(dgram.getData(), 0, dgram.getLength());

                String reponse = ServeurAS.traiterRequete(chaine,listeAuth,28414);

                System.out.println("Chaine reçue : " + chaine);

                byte[] octetsReponse = reponse.getBytes();
                DatagramPacket dgramReponse = new DatagramPacket(octetsReponse, octetsReponse.length,
                        dgram.getAddress(), dgram.getPort());

                // on renvoie la réponse au client
                socket.send(dgramReponse);

                // on replace la taille du tampon au max
                // elle a été modifiée lors de la réception
                dgram.setLength(tampon.length);
            }
            // en remplaçant le bloc if/else par l'appel à ServeurAS.traiterRequete
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}