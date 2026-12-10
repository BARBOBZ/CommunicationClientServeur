package client;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class ClientChecker_UDP {
    public static void main(String args[]) throws Exception {

        DatagramSocket socket = new DatagramSocket();
        InetAddress destination = InetAddress.getByName("localhost");
        final byte[] tampon = new byte[1024];
        // objet Java permettant de recevoir un datagramme UDP
        DatagramPacket dgram = new DatagramPacket(tampon, tampon.length);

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

            String requete = "CHK " + login + " " + password;
            byte[] octetsRequete = requete.getBytes();
            DatagramPacket dgramRequete = new DatagramPacket(octetsRequete, octetsRequete.length,
                    destination, 28414);
            socket.send(dgramRequete);

            // reception de la réponse
            socket.receive(dgram);
            String resultat = new String(dgram.getData(), 0, dgram.getLength());
            dgram.setLength(tampon.length);   // on remet la taille max pour la prochaine réception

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

        // fermeture du socket
        socket.close();
    }
}