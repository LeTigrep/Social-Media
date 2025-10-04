/**
 * User inherits the class Agent, and therefore is a class that belongs to the network.
 * The action made by a User uses a TCP protocol. 
 * It contacts another Agent after requesting the agent list to the Server and send it its opinion.
 * If the opinion is send to a CT, it will generate an "evidence" and send it.
 * The reception actions are the same as the other Agents. 
 * 
 * @author Ghiles YAHIATENE
 * @author Ghiles CHEKIR
 * @author Lamia BOUFALA
 * @author Lydia BAKIRI
 */

import java.util.*;
import java.net.Socket;
import java.io.*;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.logging.Logger;

public class User extends Agent {
    private static final Logger LOGGER = Logger.getLogger(User.class.getName());
    /**
     * Constructor of the class User
     * @param IPAddress the IP Adresse of the new User
     * @param port the port of the new User
     * @param frequency an integer representing the delay of time between two actions of the User 
     */
	public User(String IPAddress, int port, int Frequency) {
		super(IPAddress, port, Frequency);
	}

    /**
     * Send the User opinion for a specified topic to another Agent
     * @param agentId - identifier of the Agent
     * @param agentIPAddress - IP address of the Agent 
     * @param agentPort - port of the Agent
     * @param topic - topic specified
     * @param opinion the opinion (for the topic) to send to the Agent 
     */
	protected void sendOpinion(UUID agentId, String agentIPAddress, int agentPort, String topic, Float opinion) {
		try {
			LOGGER.info("Establishing connection to send opinion to agent at " + agentIPAddress + ":" + agentPort);
			// Establishing a connexion with an agent
			Socket socket = new Socket(agentIPAddress, agentPort);
			socket.setSoTimeout(10000);
			ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
			ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());
			
			LOGGER.info("Sending data (ID, topic, opinion): " + getId() + ", " + topic + ", " + opinion);

			// Envoyer les données (ID, topic, opinion)
			outputStream.writeObject(2);
			outputStream.writeObject(getId().toString()); // ID de l'Agent
			outputStream.writeObject(topic); // Sujet de l'opinion
			outputStream.writeObject(opinion); // Opinion

			boolean b = (boolean) inputStream.readObject();

			if (b) { // Vérifier si l'information disponible est égale à true    
			    LOGGER.info("CT agent detected, need to send evidence.");
			    System.out.println("CT ! need to send an evidence !");
			    int randomNumber = new Random().nextInt() % 100;
			    outputStream.writeObject(randomNumber);
			}

			// Fermer la connexion
			outputStream.close();
			inputStream.close();
			socket.close();
			LOGGER.info("Connection closed after sending opinion.");
		} catch (IOException | ClassNotFoundException E) {
		    LOGGER.severe("Failed to send opinion due to " + E.getMessage());
		    E.printStackTrace();
		}

	}

    /** 
     * Request to the Server the list of Agents, choose one of them and send its opinion. 
    */
	@Override
	public void Agentaction() {
	    LOGGER.fine("Performing agent action.");

		if (!this.getOpinions().isEmpty()) {
			Map<UUID, Pair<String, Integer>> userList = requestAgentList();

			// Nothing to di if only 1 agent or if we didn't get the list
			if (userList == null || userList.size() == 1){
			    LOGGER.warning("Insufficient number of agents to proceed.");
				return;
			}

			// choose randomly one agent of the list
			List<UUID> userIdList = new ArrayList<>(userList.keySet());
			UUID randomUserId = userIdList.get(new Random().nextInt(userIdList.size()));
			int agentIndex = userIdList.indexOf(this.getId());

			// If the random choosing is us, do it again
			if (randomUserId.equals(this.getId())) {
				int newIndex = (agentIndex + 1) % userIdList.size();
				randomUserId = userIdList.get(newIndex);
			}

			// Take all the informations of the chosen agent
			Pair<String, Integer> randomUser = userList.get(randomUserId);
			String userIPAddress = randomUser.getFirst();
			int userPort = randomUser.getSecond();

			// Choose a random topic
			List<String> topicList = new ArrayList<>(getOpinions().keySet());
			String randomTopic = topicList.get(new Random().nextInt(topicList.size()));

			// Find the opinion of the current Agent for the chosen topic
			Float opinion = getOpinion(randomTopic);

			// Send the opinion of the current Agent for the topic to the chosen Agent
			LOGGER.info("Sending opinion on topic " + randomTopic + " to " + randomUserId);
			sendOpinion(randomUserId, userIPAddress, userPort, randomTopic, opinion);
		}else {
            LOGGER.warning("No opinions available to send.");
        }
	}

	public static void main(String[] args) {
		// Validate the number of arguments
		if (args.length != 3) {
			System.out.println("Usage: java User <IP> <Port> <Frequency>");
			LOGGER.severe("Incorrect usage. Expected 3 parameters: IP, Port, Frequency");
			return;
		}

		// Parse the arguments
		String ip = args[0];
		int port = Integer.parseInt(args[1]);
		int frequency = Integer.parseInt(args[2]);

		// Create the user with the provided or generated UUID
		User user = new User(ip, port, frequency);
		System.out.println("User created");
		LOGGER.info("User created and initialized.");
		// Start interaction in the background
		user.startAgentJob();
		
	}

}
