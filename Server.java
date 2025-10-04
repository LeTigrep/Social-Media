/** 
 * Server : This class is used for creating the server for our social network. It uses an ExecutorService to manage the TCP requests concurrently.
 * The server contains a map of the useful data of all the agents connected in the network (identifier, ip adress and port). 
 * The methods getAgentList and addAgent need to be synchronized for they can be used concurrently and modify the map.
 * Server uses the protocol TCP via an ExecutorService and the class ServerTask.
 * It also uses protocol UDP to receive new topics via the method receiveTopic, and a MultiCast to broadcast the new topic to every agent connected. 
 *
 * @author Ghiles YAHIATENE
 * @author Ghiles CHEKIR
 * @author Lamia BOUFALA
 * @author Lydia BAKIRI
 */

import java.util.*;
import java.util.concurrent.*;
import java.net.*;
import java.io.*;

public class Server {
    private ExecutorService pool;
    private String ip;
    private int port;
    private ServerSocket server;
    private DatagramSocket dsocket;
    private MulticastSocket topicSocket;
    private static Map<UUID, Pair<String, Integer>> userList = new HashMap<>();
    private static int portCount = 999;

    /** Constructor of Server
     * @param ip adress of the Server
     * @param port of the Server
     * @param size of the ExecutorService
     */
    public Server(String ip, int port, int poolSize) throws IOException {
        this.server = new ServerSocket(port, 1000000, InetAddress.getByName(ip));
        this.pool = Executors.newFixedThreadPool(poolSize);
        dsocket = new DatagramSocket(port);
        try { 
            topicSocket = new MulticastSocket();
        }catch (IOException e) {
            //LOGGER.severe("Erreur : " + e.getMessage());
        }
    }


    /** 
     * Getter for the pool of the Server used for managing the requests
     * @return Server's ExecutorService
     */
    public ExecutorService getPool() {
        return pool;
    }

    /** 
     * Setter for the pool of the Server used for managing the requests
     * @param pool ExecutorService
     */
    public void setPool(ExecutorService pool) {
        this.pool = pool;
    }

    /** 
     * Getter for the ip adress of the Server
     * @return Server's ip adress
     */
    public String getIp() {
        return ip;
    }

    /** 
     * Setter for the ip adress of the Server
     * @param ip new Server's ip adress
     */
    public void setIp(String ip) {
        this.ip = ip;
    }

    /** 
     * Getter for the port of the Server
     * @return Server's port
     */
    public int getPort() {
        return port;
    }

    /** 
     * Setter for the port of the Server
     * @param port new Server's port
     */
    public void setPort(int port) {
        this.port = port;
    }

    /** 
     * Getter for the Server Socket
     * @return the Server Socket
     */
    public ServerSocket getServer() {
        return server;
    }

    /** 
     * Setter for Server Socket
     * @param server new ServerSocket
     */
    public void setServer(ServerSocket server) {
        this.server = server;
    }

    /** Getter for the list of agents
     * @return the map of agents' information
     */
    public static synchronized Map<UUID, Pair<String, Integer>> getAgentList() {
        return userList;
    }

    /** Add a new agent in the agentListfor the list of agents
     * @return the map of agents' information
     */
    public static synchronized void addAgent(UUID id, String ip, int port) {
        userList.put(id, new Pair<>(ip, port));
    }

    /** Waits for the reception of a new topic,
     * When a new topic is received, sends the latest to all the agents connected to the Server.
     * @throws IOException if an input or output exception occurred
     */
    public void receiveTopic(){
        while(true){
            System.out.println("Waiting for a new topic");
            try{
                //Reception of a new topic (waiting until it receives one)
                byte [] buffer = new byte[256];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                dsocket.receive(packet);
                String topic = new String(packet.getData(), packet.getOffset(), packet.getLength());
                System.out.println("Sujet reçu = " + topic);
                
                //Sending the new topic to every agent connected
                InetAddress group = InetAddress.getByName("239.0.0.0");
                byte[] topicBuffer = topic.getBytes();
                packet = new DatagramPacket(topicBuffer, topicBuffer.length, group, 8000);
                topicSocket.send(packet);

            }catch (IOException E) {E.printStackTrace();}
        }
    }

    /** Manage every request to the Server by creating a new ServerTask at every iteration 
         * @throws IOException if an input or output exception occurred
        */
    public void manageRequest() {
        //New thread that will receive the topic with a UDP protocol
        (new Thread(() -> receiveTopic())).start();

        //Executor service managing the request with TCP protocol
        try {
            System.out.println("Waiting for connections...");
            while (true) {
                pool.execute(new ServerTask(server.accept()));
                System.out.println("Connection [OK] ");
            }
        }catch (IOException E) {
            E.printStackTrace();
        }
    }


    public static void main(String arg[]) {
        try {
            Server s = new Server("127.0.0.1", 12345, 8);
            s.manageRequest();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
