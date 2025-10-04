import java.io.*;
import java.net.*;
import java.util.*;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * The {@code Influencer} class extends the {@code Agent} class and represents an influencer
 * in the opinion simulation system. An influencer broadcasts his opinions on subjects
 * to all members of the multicast group.
 * This class uses the UDP protocol to broadcast its opinion
 *
 * @author Ghiles YAHIATENE
 * @author Ghiles CHEKIR
 * @author Lamia BOUFALA
 * @author Lydia BAKIRI
 */
public class Influencer extends Agent {
    private static final Logger LOGGER = LoggingSetup.getLogger();
    private static final String MULTICAST_ADDRESS = "224.0.0.0";  // Adresse multicast exemple
    private static final int MULTICAST_PORT = 5000;  // Port multicast exemple
    private MulticastSocket msocket;


    /**
     * Constructs a {@code Influencer} object with the server IP address, server port, and action frequency.
     *
     * @param serverIP the IP address of the server
     * @param serverPort server port
     * @param frequency the frequency of action of the influencer
     */
    public Influencer(String serverIP, int serverPort, int frequency) {
        super(serverIP, serverPort, frequency);
        try { msocket = new MulticastSocket();} catch (IOException e) {
            LOGGER.severe("Erreur lors de la diffusion de l'opinion : " + e.getMessage());
        }
    }

    /**
     * Broadcasts opinion on a topic to all members of the multicast group.
     * 
     * @param topic The topic of discussion.
     * @param opinion The influencer's opinion, represented by a real number.
     */
    private void broadcastOpinion(String topic, Float opinion) {
        try {

            InetAddress group = InetAddress.getByName(MULTICAST_ADDRESS);
            //socket.joinGroup(group);  // Rejoindre le groupe multicast

            // Préparation du message sous forme de chaîne de caractères
            int topicSize = topic.length();
            String message = topicSize + this.getId().toString() + topic + opinion.toString();
            byte[] buffer = message.getBytes();  // Conversion du message en tableau de bytes
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, group, MULTICAST_PORT);
            msocket.send(packet);  // Envoi du paquet au groupe multicast
            LOGGER.info("Opinion diffusée sur le sujet : " + topic);

            //socket.close();  // Quitter le groupe multicast
        } catch (IOException e) {
            LOGGER.severe("Erreur lors de la diffusion de l'opinion : " + e.getMessage());
        }
    }

    /**
     * Main action of the agent. Spreads a random opinion among known topics.
     * 
     */
    @Override
    public void Agentaction() {
        // Exemple de boucle de diffusion avec un intervalle de temps
	    List<String> topicList = new ArrayList<>(getOpinions().keySet());
	    if (topicList.size() == 0) return;
	    String randomTopic = topicList.get(new Random().nextInt(topicList.size()));
            broadcastOpinion(randomTopic, getOpinion(randomTopic));
            System.out.println("Influencing for topic " + randomTopic);
    }

    /**
     * Primary entry point for launching an influencer.
     * 
     * @param args The program arguments, including ID, server address, port and frequency of action.
     */
    public static void main(String[] args) {
        if (args.length != 3) {
            LOGGER.severe("Usage: java Influencer <IP> <Port> <Frequency>");
            return;
        }
        String ip = args[0];
	int port = Integer.parseInt(args[1]);
	int frequency = Integer.parseInt(args[2]);

        Influencer influencer = new Influencer(ip, port, frequency);
        LOGGER.info("Influencer started with IP: " + ip + ", Port: " + port + ", Frequency: " + frequency);
        
        influencer.startAgentJob();
    }
}
