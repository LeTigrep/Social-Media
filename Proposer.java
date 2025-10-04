/** Proposer is a Class that is used to add topics in the network.
 * An object that is a Proposer does not need to log in. He only sends to the Server a topic and finishes its job.
 * The class Proposer uses a UDP protocol to sed to the Server a new topic
 *
 * @author Ghiles YAHIATENE
 * @author Ghiles CHEKIR
 * @author Lamia BOUFALA
 * @author Lydia BAKIRI
 */

import java.io.*;
import java.net.*;
import java.util.logging.Logger;

public class Proposer {
    private static final Logger LOGGER = Logger.getLogger(Proposer.class.getName());
    public static void main(String[] args) {
        String topic = null;
        if (args.length != 1) {
            LOGGER.severe("Incorrect usage. Expected 1 arguments but got: " + args.length);
            System.out.println("Usage: java Proposer --topic=<topic>");
            return;
        }
        if (!args[0].startsWith("--topic=")){
        	System.out.println("Usage: java Proposer --topic=<topic>");
        	return;
        }
        topic = args[0].substring(8,args[0].length());
        
        // Vérifier si le sujet a été spécifié
        if (topic == null) {
            LOGGER.warning("No topic specified for transmission.");
            System.out.println("Sujet non spécifié.");
            return;
        }
        // Envoie au serveur
        try {
            DatagramSocket socket = new DatagramSocket();
            
	    // Preparing the request to the server
	    byte[] topicBytes = topic.getBytes();
	    InetAddress address = InetAddress.getByName("127.0.0.1");
	    
	    // Datagram for sending packets
	    DatagramPacket packet = new DatagramPacket(topicBytes, topicBytes.length, address, 12345);
	    socket.send(packet);
	    System.out.println("Sujet envoyé au serveur.");
	    LOGGER.info("Topic successfully sent to the server: " + topic);


        } catch (IOException e) {
            System.err.println("Failed to send the topic: " + e.getMessage());
            LOGGER.severe("Error sending topic to server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
