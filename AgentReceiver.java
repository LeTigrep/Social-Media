import java.net.*;
import java.io.*;
import java.util.concurrent.ExecutorService;

public class AgentReceiver extends Thread {
    private Agent agent;
    private ExecutorService pool;

    public AgentReceiver(Agent a) {
        agent = a;
        // this.pool = Executors.newFixedThreadPool(10);
    }

    public void receivingAction() {
        try {
            // Create a ServerSocket bound to the specified port and IP address
            ServerSocket serverSocket = new ServerSocket(agent.getPort(), 1000000,
                    InetAddress.getByName(agent.getIPAddress()));

            System.out.println("Agent is running and waiting for incoming connections...");

            // Accept incoming connections in a loop
            while (true) {
                // Accept the connection
                pool.execute(new ClientHandler(serverSocket.accept(), agent));
                
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void run() {
        receivingAction();
    }

}
