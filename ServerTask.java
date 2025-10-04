/** The class ServerTask implements Runnable and is used for managing TCP requests made to the server. 
 * The latest create a new ServerTask that processes one request.
 * Servertask needs a socket that is linked to a client who wants to do a request to the Server.
 *
 * @author Ghiles YAHIATENE
 * @author Ghiles CHEKIR
 * @author Lamia BOUFALA
 * @author Lydia BAKIRI
 */  

import java.util.*;
import java.net.*;
import java.io.*;

class ServerTask implements Runnable {

    private Socket client;

    /** Constructor of ServerTask
     * @param socket from which the request comes from
     * initialize the Timeout of the socket at 10 seconds
     * @throws SocketException if the socket changing can't be made
     */
    public ServerTask(Socket socket){
        this.client = socket;
        try {client.setSoTimeout(10000);}
        catch(SocketException e) {
            e.printStackTrace();
        }
    }


    /** methods run of the Thread
     * manage the request from the client in the socket attribute with a TCP protocol.
     * @throws IOException if an input or output exception occurred
     * @throws ClassNotFoundException if the class of an object is not found
     */
    public void run(){
        System.out.println("[START] new client.");
        try{
            ObjectInputStream inputClient = new ObjectInputStream(client.getInputStream());
            ObjectOutputStream outputClient = new ObjectOutputStream(client.getOutputStream());
            
            int choice = (int) inputClient.readObject();
            switch(choice){
                case 1: // send list of all agents connected in the server
                    outputClient.writeObject(Server.getAgentList());
                    break;
                    
                case 2: //Connexion to the server
                    UUID userID = (UUID) inputClient.readObject();
                    String userIPAdress = (String) inputClient.readObject();
                    int userPort = (int) inputClient.readObject();
                    Server.addAgent(userID,userIPAdress,userPort); //portcount must be in server, synchronized in a method in which this value is return AND incremented
                    System.out.println("New User connected");
                    System.out.println("Nb of agent : " + Server.getAgentList().size());
                    break;
            }
            this.client.close();
        } catch(IOException | ClassNotFoundException E) {
            E.printStackTrace();
        }
    }
}


