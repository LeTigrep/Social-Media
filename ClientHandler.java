/** ClientHandler is a class, implementing Runnable, that will allow the Agent linked to it to make every reception concurrent.
  * Like the ServerTask, a ClientHandler is initializes everytime an Agent has a new request. Therefore, one ClientHandler takes care of one request.

  * @author Ghiles YAHIATENE
  * @author Ghiles CHEKIR
  * @author Lamia BOUFALA
  * @author Lydia BAKIRI

  */
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.UUID;
import java.util.logging.Logger;


public class ClientHandler implements Runnable {
    private static final Logger LOGGER = Logger.getLogger(ClientHandler.class.getName());
    private Socket clientSocket;
    private Agent agentA;

    /**
     * Constructs a {@code ClientHandler} with the specified client socket and agent.
     *
     * @param clientSocket the socket through which the client is connected
     * @param agentA the agent with which this handler interacts
     */
    public ClientHandler(Socket clientSocket, Agent agentA) {
        this.clientSocket = clientSocket;
        this.agentA = agentA;
        try {
            clientSocket.setSoTimeout(10000);
        } catch (SocketException e) {
            LOGGER.severe("Error setting socket timeout: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handles the client request. The specific action taken depends on the request type:
     * <ul>
     *   <li>Case 2: Updates the agent's opinion on a given topic with potential evidence verification.</li>
     *   <li>Case 3: Facilitates consensus finding for a topic, updating the agent's opinion if necessary.</li>
     *   <li>Case 4: Sends the agent's opinion on a given topic to a polarimeter.</li>
     * </ul>
     */
    @Override
    public void run() {
        LOGGER.info("New client connection handled.");
        System.out.println("New reception");
        try {
            ObjectInputStream inputClient = new ObjectInputStream(clientSocket.getInputStream());
            ObjectOutputStream outputClient = new ObjectOutputStream(clientSocket.getOutputStream());
            int choice = (int) inputClient.readObject();
            String topic;

            switch (choice) {

                case 2:
                    // Update opinion with potential evidence verification
                    LOGGER.fine("Processing interaction...");
                    System.out.println("Interaction");
                    UUID id = UUID.fromString((String) inputClient.readObject());
                    topic = (String) inputClient.readObject();
                    Float opinion = (Float) inputClient.readObject();
                    if (agentA instanceof CT) {
                        outputClient.writeObject(true);
                        System.out.println("Waiting for evidence");
                        LOGGER.fine("CT Agent - waiting for evidence.");
                        int evidence = (int) inputClient.readObject();
                        if (((CT) agentA).checkEvidence(evidence)) {
                            LOGGER.info("Evidence accepted.");
                            System.out.println("Evidence accepted");
                            agentA.updateOpinion(id, topic, opinion);
                        } else {
                            LOGGER.warning("Evidence not accepted.");
                            System.out.println("Evidence not accepted...");
                        }
                    } else {
                        outputClient.writeObject(false);
                        agentA.updateOpinion(id, topic, opinion);
                    }
                    break;

                case 3:
                    // Request from CF
                    topic = (String) inputClient.readObject();
                    System.out.println("Find consensus for topic " + topic);
                    if (topic == null){
                    	LOGGER.warning("No topic received from CF.");
                    	break;
                    }
                    LOGGER.fine("Finding consensus for topic " + topic);
                    LOGGER.info("Sending opinion for topic: " + topic);
                    System.out.println("Sending opinion: " + agentA.getOpinion(topic));
                    outputClient.writeObject(agentA.getOpinion(topic));
                    Float newOpinion = (Float) inputClient.readObject();
                    LOGGER.info("Received new opinion: " + newOpinion);
                    System.out.println("Getting new opinion: " + newOpinion);
                    if (newOpinion != null && newOpinion != -1) break;
                    agentA.setOpinion(topic, newOpinion);
                    break;

                case 4:
                    // Request from polarimeter
                    LOGGER.fine("Handling request from polarimeter...");
                    topic = (String) inputClient.readObject();
                    if (topic == null) {
                        LOGGER.warning("No topic received from polarimeter.");
                        System.out.println("No topic");
                        break;
                    }
                    if (!agentA.hasOpinion(topic)){
                    	System.out.println("No opinion to send, unknown topic");
                    	outputClient.writeObject(Float.valueOf(-1));
                    	break;
                    }
                    LOGGER.info("Sending opinion to polarimeter for topic: " + topic);
                    System.out.println("Sending opinion to Pola: " + agentA.getOpinion(topic));
                    outputClient.writeObject(agentA.getOpinion(topic));
                    break;
            }
            Thread.sleep(100);
            clientSocket.close();
        } catch (IOException | ClassNotFoundException | InterruptedException e) {
            LOGGER.severe("Exception during client handling: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

