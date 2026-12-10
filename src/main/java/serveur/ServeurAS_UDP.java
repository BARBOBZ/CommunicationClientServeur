package serveur;

import as.ListeAuth;

import java.net.DatagramPacket;
import java.net.DatagramSocket;

public class ServeurAS_UDP {

    public static void main(String[] args) throws Exception {
        // Création d'un socket UDP sur le port 28414
        DatagramSocket socket = new DatagramSocket(28414);
        ListeAuth listeAuth = new ListeAuth();

        // tampon pour recevoir les données des datagrammes UDP
        final byte[] tampon = new byte[1024];

        // objet Java permettant de recevoir un datagramme UDP
        DatagramPacket dgram = new DatagramPacket(tampon, tampon.length);
        String reponseServeur = "";

        while(true) {
            // attente et réception d'un datagramme UDP
            socket.receive(dgram);

            // extraction des données
            String chaine = new String(dgram.getData(), 0, dgram.getLength());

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

            System.out.println("Chaine reçue : " + chaine);

            byte[] octetsReponse = reponseServeur.getBytes();
            DatagramPacket dgramReponse = new DatagramPacket(octetsReponse, octetsReponse.length,
                    dgram.getAddress(), dgram.getPort());

            // on renvoie la réponse au client
            socket.send(dgramReponse);

            // on replace la taille du tampon au max
            // elle a été modifiée lors de la réception
            dgram.setLength(tampon.length);
        }

    }

}