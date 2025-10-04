/**
 * CF, meaning ConsensusFinder, inherits the class Agent, and therefore is a class that belongs to the network.
 * The action made by a CF uses a TCP protocol. 
 * It contacts two other Agents connected to the Server in order to find a consensus between them.
 * The reception actions are the same as the other Agents. 
 * 
 * @author Ghiles YAHIATENE
 * @author Ghiles CHEKIR
 * @author Lamia BOUFALA
 * @author Lydia BAKIRI
 */
import java.util.UUID;
import java.util.*;
import java.net.*;
import java.io.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CF extends Agent {

    public CF(String IPAddress, int port, int frequency) {
        super(IPAddress, port, frequency);
    }
    
    /**
     * Opens 2 sockets in TCP to find a consensus between two Agents of the network.
     * @param agentId1 - identifier of the first agent
     * @param agentIPAddress1 - IP address of the first agent 
     * @param agentPort1 - port of the first agent
     * @param agentId2 - identifier of the second agent
     * @param agentIPAddress2 - IP address of the second agent 
     * @param agentPort2 - port of the second agent
     * @param topic - topic for which the consensus is computed
     */
    protected void findConsensus(UUID agentId1, String agentIPAddress1, int agentPort1, UUID agentId2, String agentIPAddress2, int agentPort2, String topic) {
        try {
            LOGGER.info("Attempting to establish connections for consensus on topic: " + topic);
            // Établir une connexion avec l'utilisateur 1
            Socket socket1 = new Socket(agentIPAddress1, agentPort1);
            socket1.setSoTimeout(10000);
            ObjectOutputStream outputStream1 = new ObjectOutputStream(socket1.getOutputStream());
            ObjectInputStream inputStream1 = new ObjectInputStream(socket1.getInputStream());

            // Établir une connexion avec l'utilisateur 2
            Socket socket2 = new Socket(agentIPAddress2, agentPort2);
            socket2.setSoTimeout(10000);
            ObjectOutputStream outputStream2 = new ObjectOutputStream(socket2.getOutputStream());
            ObjectInputStream inputStream2 = new ObjectInputStream(socket2.getInputStream());
            
            LOGGER.info("Connections established. Requesting opinions from agents.");

            // Demande des opinions pour un certain topic
            outputStream1.writeObject(3);
            outputStream1.writeObject(topic);
            outputStream2.writeObject(3);
            outputStream2.writeObject(topic);

            boolean test1, test2;

            // Reception of the opinions (l'envoie se fait quasi-parallèlement donc ça va)
            Float opinion1 = (Float) inputStream1.readObject();
            Float opinion2 = (Float) inputStream2.readObject();

            Float consensus1, consensus2;
            if (opinion1 == null) outputStream1.writeObject(Float.valueOf(-1));
            if (opinion2 == null) outputStream2.writeObject(Float.valueOf(-1));
            // If one of the receptions have not been made, the messages to send back are
            // -1 meaning they must not change their opinion 
            if (opinion1 != null && opinion2 != null) {
            	Float consensus = Float.valueOf((opinion1 + opinion2) / 2);
            	System.out.println("Consensus found for topic "+topic+" = " + consensus); 
                outputStream1.writeObject(consensus);
                outputStream2.writeObject(consensus);
            }
            // Close the connexion
            Thread.sleep(100);
            socket1.close();
            socket2.close();
        } catch (IOException | ClassNotFoundException | InterruptedException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Performs the consensus computing between two agents of the network
     */
    @Override
    public void Agentaction() {
        Map<UUID, Pair<String, Integer>> agentList = requestAgentList();

        if (agentList != null && agentList.size() > 2) {
            List<UUID> agentIdList = new ArrayList<>(agentList.keySet());
            UUID randomAgentId1, randomAgentId2;

            do {
                int size = agentIdList.size();
                System.out.println("size = " + size);
                randomAgentId1 = agentIdList.get(new Random().nextInt(size));
            } while (randomAgentId1.equals(this.getId())); //The first chosen agent can't be the Cf itself 
	    
            do {
                randomAgentId2 = agentIdList.get(new Random().nextInt(agentIdList.size()));
                System.out.println(randomAgentId2.equals(this.getId()));
                System.out.println(randomAgentId2.equals(randomAgentId1));
            } while (randomAgentId2.equals(this.getId()) || randomAgentId2.equals(randomAgentId1)); // The second agent can't be either itself or the first one
            
            System.out.println("MY UUID : " + getId());
	        System.out.println("First uuid : " + randomAgentId1);
	        System.out.println("Second uuid : "+ randomAgentId2);
	    
            Pair<String, Integer> randomAgent1 = agentList.get(randomAgentId1);
            Pair<String, Integer> randomAgent2 = agentList.get(randomAgentId2);

            String agentIPAddress1 = randomAgent1.getFirst();
            String agentIPAddress2 = randomAgent2.getFirst();

            int agentPort1 = randomAgent1.getSecond();
            int agentPort2 = randomAgent2.getSecond();

            List<String> topicList = new ArrayList<>(getOpinions().keySet());
            int topicListSize = topicList.size();
            if(topicListSize == 0) {
            	LOGGER.warning("No topics available to form consensus.");
            	return;
            }
            String randomTopic = topicList.get(new Random().nextInt(topicListSize));

            findConsensus(randomAgentId1, agentIPAddress1, agentPort1, randomAgentId2, agentIPAddress2, agentPort2, randomTopic);
        }
    }

    public static void main(String[] args) {
        // Validate the number of arguments
        if (args.length != 3) {
            System.out.println("Usage: java CF <IP> <Port> <Frequency>");
            LOGGER.severe("Incorrect usage. Expected 3 arguments but got: " + args.length);
            return;
        }

        // Parse the arguments
	    String ip = args[0];
	    int port = Integer.parseInt(args[1]);
	    int frequency = Integer.parseInt(args[2]);

        // Create the agent with the provided or generated UUID
        CF consensus = new CF(ip, port, frequency);

        // Start interaction in the background
        consensus.startAgentJob();
    }
}
