/** Agent is the abstract class for all clients that is connected to the Network (via the Server). Every action of its class (actions and receptions) is concurrent. 
 * It contains all the information of an agent, including its opinion on each topic and the degree of influence they have with the other agents.
 * The methods that have to do with the opinions need to be synchronized because they are called concurrently.
 * The class Agent has an abstract method agentAction, for which the definition will be implemented by the subclasses depending on their role.
 * The class uses a UDP protocole to receive opinions from an Influencer and the new topics sent by the Server.
 * The class also uses the class ClientHandler that will manage all TCP receptions.
 * The attribute Opinions is modified and used several times by different threads, thus it is protected for every method linked to it is synchronized.
 *
 * @author Ghiles YAHIATENE
 * @author Ghiles CHEKIR
 * @author Lamia BOUFALA
 * @author Lydia BAKIRI
 */

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class Agent {

    protected static final Logger LOGGER = LoggingSetup.getLogger();
    private UUID id;
    private ExecutorService pool;
    private String IPAddress;
    private int port;
    private Map<String, Float> Opinions = new HashMap<>();
    private Map<UUID, Float> DegOfInfluence = new HashMap<>();
    private int frequency; //in milliseconds

    /** 
     * Constructor for the class Agent
     * @param IPAddress the string denoting the ip address of the Agent 
     * @param port the port of the Agent
     * @param frequency an integer representing the delay of time between two actions of the Agent 
     */
    public Agent(String IPAddress, int port, int frequency) {
        id = UUID.randomUUID();
        this.IPAddress = IPAddress;
        this.port = port;
        this.frequency = frequency;
        this.pool = Executors.newFixedThreadPool(10);
        LOGGER.info("Agent initialized with ID: " + id.toString() + ", IP: " + IPAddress + ", Port: " + port + ", Frequency: " + frequency);

    }

    /** 
     * Getter for the identifier of the Agent
     * @return Agent's id
     */
    public UUID getId() {
        return id;
    }

    public void setPseudo(UUID id) {
        this.id = id;
        LOGGER.fine("Pseudo ID set to: " + id);
    }

    /** 
     * Getter for the IP Address (as a String) of the Agent
     * @return String representing the Agent's IP Address
     */
    public String getIPAddress() {
        return IPAddress;
    }

    /**
     * Setter for the IP adress of the Agent
     * @param IPAddress the new IP address (as a String) of the Agent
     */
    public void setIPAddress(String IPAddress) {
        this.IPAddress = IPAddress;
        LOGGER.fine("IP Address updated to: " + IPAddress);
    }

    /** 
     * Getter for the port of the Agent
     * @return Agent's port
     */
    public int getPort() {
        return port;
    }
    
    /**
     * Setter for the port of the Agent
     * @param port the new port of the Agent
     */
    public void setPort(int port) {
        this.port = port;
        LOGGER.fine("Port updated to: " + port);
    }

    /** 
     * Getter for the actions' frequency of the Agent
     * @return Agent's frequency of actions
     */
    public int getFrequency() {
        return frequency;
    }

    /**
     * Setter for the actions'frequency of the Agent
     * @param port the new frequency of the Agent's actions
     */
    public void setFrequency(int frequency) {
        this.frequency = frequency;
        LOGGER.fine("Frequency updated to: " + frequency);
    }

    /** 
     * Getter for the Map of opinions of the Agent
     * @return Agent's opinions for each topic
     */
    public synchronized Map<String, Float> getOpinions() {
        return Opinions;
    }

    /**
     * Setter for the opinion of the Agent for a specified topic
     * @param topic a string representing the topic for which the opinion is set
     * @param op the new opinion of the Agent for topic
     */
    public synchronized void setOpinion(String topic, Float op) {
        this.Opinions.put(topic, op);
        LOGGER.fine("Opinion set for topic " + topic + " to " + op);
    }

    /** 
     * Getter for the Map containing every degree of influence with other Agents
     * @return Agent's degree of influence's Map
     */
    public Map<UUID, Float> getDegOfInfluence() {
        return DegOfInfluence;
    }

    /** 
     * Getter for the degree of influence for a specified Agent
     * @param id the id of another Agent
     * @return Agent's degree of influence for the Agent having the identifier id 
     */
    public Float getDegreeOfInfluence(UUID id) {
        return this.DegOfInfluence.get(id);
    }
    
    /**
     * Setter for the degree of influence (random Float between 0 and 1) of the Agent for a specified Agent
     * @param id the identifier of the Agent for which we set the degree of influence
     */
    public void addDegreeOfInfluence(UUID id) {
        Float influenceValue = new Random().nextFloat();
        if(this instanceof Influencer) influenceValue /= 3; 
        DegOfInfluence.put(id, influenceValue);
    }

    /** 
     * Method used to know if the Agent already has a degree of influence for a specified Agent
     * @param id the id of the specified Agent
     */
    public boolean hasDegreeOfInfluence(UUID id) {
        return DegOfInfluence.containsKey(id);
    }

    /**
     * Method to add an opinion for a specified topic with a random value between [0, 1]
     * @param topic the new topic for which we set an opinion
     */
    public synchronized void AddOpinion(String topic) {
        Float opinionValue = new Random().nextFloat();
        Opinions.put(topic, opinionValue);
        LOGGER.fine("Random opinion added for topic: " + topic + " with value: " + opinionValue);
    }

    /** 
     * Getter for the opinion of the Agent for a specified topic
     * @param topic a topic
     * @return Agent's opinion for topic 
     */
    public synchronized Float getOpinion(String topic) {
        Float res = this.Opinions.get(topic);
        if(res == null){
            res = new Random().nextFloat();
            Opinions.put(topic, res);
        }
        return res;
    }

    /** 
     * Method to check if an opinion exists for a given topic
     * @param topic the topic for which we check if there already is an opinion
     */
    public synchronized boolean hasOpinion(String topic) {
        return Opinions.containsKey(topic);
    }

    /**
     * Method to update an opinion if a User sends us their opinion for a specified topic
     * @param userA the identifier of the User
     * @param topic the specified topic
     * @param opinion the opinion of UserA for topic 
     */
    public synchronized void updateOpinion(UUID userA, String topic, Float opinion) {
        if (!this.hasOpinion(topic))
            AddOpinion(topic);

        if (!(hasDegreeOfInfluence(userA)))
            this.addDegreeOfInfluence(userA);

        Float OpinionOfA = opinion;
        Float OpinionOfB = this.getOpinion(topic);
    
        Float influence = this.getDegreeOfInfluence(userA);
        System.out.println("degree of influence : " + influence); 
        System.out.println("Opinion taken into account : " + opinion); 

        // on calcule l'opinion updated
        Float updatedOpinionOfB = OpinionOfB + (OpinionOfA - OpinionOfB) * influence;

        this.Opinions.put(topic, updatedOpinionOfB);
        System.out.println("changing opinion " + topic + " : " + updatedOpinionOfB);
    }

    /**
     * Abstract method denoting the action that will be made depending on the subclass of the agent
     */
    public abstract void Agentaction();


    /**
     * Method to request to the Server the list of the agents that are currently connected
     */
    public Map<UUID, Pair<String, Integer>> requestAgentList() {

        try {
            // Establish a connection with the server
            Socket socket = new Socket("127.0.0.1", 12345);
            socket.setSoTimeout(10000);
            ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());

            // Send request for agent list
            outputStream.writeObject(1); // Assuming 1 is the choice for requesting user list
            outputStream.flush();

            // Receive user list from server
            @SuppressWarnings("unchecked")
            Map<UUID, Pair<String, Integer>> agentList = (Map<UUID, Pair<String, Integer>>) inputStream.readObject();

            // Close the connection
            outputStream.close();
            inputStream.close();
            socket.close();

            return agentList;
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return null;

    }

    /**
     * Method to log in the Server
     */
    public void login() {
        try {
            // Establish a connection with the server
            Socket socket = new Socket("127.0.0.1", 12345);
            socket.setSoTimeout(10000);
            ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());

            // Send login code (2) to the server
            outputStream.writeObject(2);

            outputStream.writeObject(this.id);
            outputStream.writeObject(this.IPAddress);
            outputStream.writeObject(this.port);
            // Receive response from the server (if any)
            // In this example, we're not expecting any response from the server during
            // login

            // Close the connection
            outputStream.close();
            inputStream.close();
            socket.close();
            LOGGER.info("Successfully logged in to server at " + IPAddress + ":" + port);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    /**
     * Method (called in a thread) to receive any action using a TCP protocol
     * It uses the class ClientHandler to manage every request concurrently
     */
    public void receivingAction() {
        try {
            // Create a ServerSocket bound to the specified port and IP address
            ServerSocket serverSocket = new ServerSocket(this.getPort(), 1000000,
                    InetAddress.getByName(this.getIPAddress()));
            LOGGER.info("Agent is running and waiting for incoming connections at " + this.getIPAddress() + ":" + this.getPort());

            System.out.println("Agent is running and waiting for incoming connections...");

            // Accept incoming connections in a loop
            while (true) {
                // Accept the connection
                pool.execute(new ClientHandler(serverSocket.accept(), this));
            }

        } catch (IOException e) {
            e.printStackTrace();
            LOGGER.log(Level.SEVERE, "Failed to accept incoming connection: " + e.getMessage(), e);
        }
    }
    
    /**
     * Method (called in a thread) to receive any influence broadcast using a UDP protocol
     * If the Agent is a CT, it must not change its opinion
     */
    public void receiveInfluence() {
        try{
            MulticastSocket socket = new MulticastSocket(5000);
            socket.joinGroup(InetAddress.getByName("224.0.0.0"));
            LOGGER.info("Agent listening for influences on multicast address: 224.0.0.0");
            while(true){
                System.out.println("Waiting for influence");
                byte[] buffer = new byte[256];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                System.out.println("New influence !");
                
                String opinionData = new String(packet.getData(), 0, packet.getLength());
                
                if (this instanceof CT) continue; //a CT never update its opinion from an influencer 
                
                //Parsing the data received
                int i=0;
                while(opinionData.charAt(i) >= '0' && opinionData.charAt(i) <= '9') i++;
                int topicLength = Integer.parseInt(opinionData.substring(0,i));
                int uuidLength = id.toString().length();
                UUID idInfluencer = UUID.fromString(opinionData.substring(1, uuidLength+i));
                if (idInfluencer.equals(getId())) {
                    System.out.println("opinion to himself, continue");
                    LOGGER.fine("Received own influence, ignoring.");
                    continue;
                }
                String topic = opinionData.substring(uuidLength+i,topicLength+uuidLength+i);
                Float opinion = Float.parseFloat(opinionData.substring(topicLength+uuidLength+i,opinionData.length()));
                
                updateOpinion(id, topic, opinion);
                LOGGER.info("Processed influence from " + idInfluencer + " on topic: " + topic);
            
            }
        } catch(IOException e) {
            LOGGER.log(Level.SEVERE, "Error receiving influence: " + e.getMessage(), e);
            e.printStackTrace();
        }
    }
    
    /**
     * Method to receive a topic from the Server. It uses a UDP protocol
     */
    public void receiveTopic() {
        try{
            MulticastSocket socket = new MulticastSocket(8000);
            socket.joinGroup(InetAddress.getByName("239.0.0.0"));
            LOGGER.info("Agent listening for new topics on multicast address: 239.0.0.0");
            while(true){
                System.out.println("Waiting for new topic");
                byte[] buffer = new byte[256];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);
                System.out.println("New topic received !");
                
                String topic = new String(packet.getData(), packet.getOffset(), packet.getLength());
                AddOpinion(topic);
                System.out.println("new opinion added for " + topic +" : " + getOpinion(topic));
            
            }
        }catch(IOException e){
            LOGGER.log(Level.SEVERE, "Error receiving new topics: " + e.getMessage(), e);
            e.printStackTrace();
        }
    }

    /**
     * Method that start the job of the agent (receptions and actions) 
     * 
     * */ 
    public void startAgentJob() {
        LOGGER.info("Starting agent job.");
        
        // Connexion to the server
        this.login();
        
        //multicast to receive any opinion when sent by an Influencer
        Thread handlerInfluence = new Thread(() -> receiveInfluence());
        handlerInfluence.start();
        
        //multicast to receive any new topic when sent by the Server 
        Thread handlerNewTopics = new Thread(() -> receiveTopic());
        handlerNewTopics.start();
        
        // Start receiving actions from other agents in a separate thread
        Thread receivingThread = new Thread(() -> receivingAction());
        receivingThread.start();

        // Perform actions of this agent every 'frequency' seconds
        // The actions are done concurrently, meaning there won't be a problem if an
        // action takes too much time or is just blocked for any reason
        while (true) {
            System.out.println("new action !");
            (new Thread(() -> Agentaction())).start();
            try {
                Thread.sleep(frequency);
            } catch (InterruptedException e) {
                LOGGER.log(Level.WARNING, "Agent job interrupted: " + e.getMessage(), e);
                e.printStackTrace();
            }
        }

    }
}
