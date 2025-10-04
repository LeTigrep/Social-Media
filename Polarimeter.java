/**
 * The {@code Polarimeter} class extends the {@code Agent} class and is responsible for 
 * measuring the polarization of opinions on a specified topic among a group of agents.
 * It communicates with other agents over a network to gather their opinions, builds 
 * a histogram of these opinions, and computes a polarization measure.
 * 
 * <p>
 * This class includes methods for adding opinions to a list, sending opinions to other agents,
 * and calculating the polarization of opinions based on a specified interval size.
 * </p>
 * 
 * <p>
 * The polarization measure is computed using a specified constant {@code K} and an 
 * exponent {@code ALPHA}.
 * 
 * the actions used were carried out with the TCP protocol
 * 
 * </p>
 * @author Ghiles YAHIATENE
 * @author Ghiles CHEKIR
 * @author Lamia BOUFALA
 * @author Lydia BAKIRI
 * 
 */
import java.util.*;
import java.io.*;
import java.net.Socket;
import java.util.logging.Logger;

public class Polarimeter extends Agent {

    // Double -> key for opinion interval, Integer -> count of agents in the
    // interval
    private static final Logger LOGGER = Logger.getLogger(Polarimeter.class.getName());
    private Map<Double, Integer> histogram = new HashMap<>();
    private double intervalSize = 0.1; // Example interval size for opinions
    private String topic;
    private double polarizationMeasure;
    private static final double K = 1.0; // Positive constant K
    private static final double ALPHA = 1.6; // Constant alpha

    /**
     * Constructs a {@code Polarimeter} object with the specified parameters.
     *
     * @param IPAddress the IP address of the agent
     * @param port the port number of the agent
     * @param frequency the frequency of the agent's operations
     * @param topic the topic for which the polarization is being measured
     */
    public Polarimeter(String IPAddress, int port, int frequency, String topic) {
        super(IPAddress, port, frequency);
        this.topic = topic;
        LOGGER.info("Polarimeter initialized for topic: " + topic);
    }
    
    /**
     * Synchronized method to add an opinion to the list of opinions.
     *
     * @param opinions the list of opinions
     * @param opinion the opinion to be added
     */
    public synchronized void addList(List<Float> opinions, Float opinion) {
        opinions.add(opinion);
        LOGGER.fine("Opinion added: " + opinion);
    }
    
    /**
     * Collects opinions of a list of other agents.
     * It then calculates the polarization based on the collected opinions.
     *
     * @param agentList a map of agent IDs to their IP addresses and port numbers
     * @return true if the polarization have been calculated, false otherwise.
     */
    protected boolean collectOpinion(Map<UUID, Pair<String, Integer>> agentList) {
        List<Thread> threads = new ArrayList<>();
        List<Float> otherOpinions = Collections.synchronizedList(new ArrayList<>());
        LOGGER.info("Beginning to send opinions to agents.");
	
        for (Map.Entry<UUID, Pair<String, Integer>> entry : agentList.entrySet()) {
            String ip = entry.getValue().getFirst();
            int port = entry.getValue().getSecond();

            Thread thread = new Thread(() -> {
                try {
                    Socket agentSocket = new Socket(ip, port);
                    agentSocket.setSoTimeout(10000);
                    LOGGER.info("Established new connection with agent at port: " + port);
                    System.out.println("new connexion with agent with the port : "+port);

                    ObjectOutputStream agentOutput = new ObjectOutputStream(agentSocket.getOutputStream());
                    ObjectInputStream agentInput = new ObjectInputStream(agentSocket.getInputStream());

                    agentOutput.writeObject(4);
                    agentOutput.writeObject(topic);
                    Float opinion = (Float) agentInput.readObject();
                    if (!opinion.equals(Float.valueOf(-1))) addList(otherOpinions, opinion);
                    agentSocket.close();
                    LOGGER.info("Closed connection with agent at " + ip + ":" + port);
                } catch (IOException | ClassNotFoundException e) {
                    LOGGER.severe("Failed to communicate with agent: " + e.getMessage());
                    e.printStackTrace();
                }
            });

            threads.add(thread);
            thread.start();
        }

        // Wait for all threads to finish
        for (Thread eachthread : threads) {
            try {
                eachthread.join();
            } catch (InterruptedException e) {
                LOGGER.warning("Thread interrupted: " + e.getMessage());
                e.printStackTrace();
            }
        }

        // Calculate polarization
        List<Double> opinionsInDouble = new ArrayList<>();
        
        for (Float opinion : otherOpinions) {
            //System.out.println(opinion);
            opinionsInDouble.add(opinion.doubleValue());
        }
        
        if (opinionsInDouble.isEmpty()) {
            LOGGER.info("The topic is probably not in the list.");
            System.out.println("The topic is probably not in the list.");
            return false;
        } else if (opinionsInDouble.size() < (agentList.size() / 4)) {
            LOGGER.info("Too few opinions collected.");
            System.out.println("Too few opinions collected.");
            return false;
        } else calculatePolarization(opinionsInDouble);
        return true;
        

    }
	
    /**
     * The action performed by the agent, which involves sending its opinion to other agents,
     * collecting their opinions, and then calculating the polarization.
     */
    @Override
    public void Agentaction() {
        LOGGER.info("Initiating agent action.");
        if (!this.getOpinions().isEmpty()) {
            Map<UUID, Pair<String, Integer>> agentList = requestAgentList();

            // Nothing to do if only 1 agent or if we didn't get the list
            if (agentList == null || agentList.size() == 1){
                LOGGER.warning("Insufficient agents for meaningful action.");
                return;
            }

            // Send the opinion of the current Agent for the topic to the chosen Agent
            if (!collectOpinion(agentList)) return;
            LOGGER.info("Displayed histogram of opinions:");
            System.out.println("Histogram of Opinions:");
            for (Map.Entry<Double, Integer> entry : histogram.entrySet()) {
                System.out.println("Interval [" + entry.getKey() + " to " + (entry.getKey() + intervalSize) + "): " + entry.getValue());
            }
        }else {
            LOGGER.warning("No opinions available to process.");
        }
    }

    /**
     * Builds a histogram from a list of opinions by grouping them into intervals.
     *
     * @param opinions the list of opinions
     */
    private void buildHistogram(List<Double> opinions) {
        histogram.clear();
        for (double opinion : opinions) {
            double interval = Math.floor(opinion / intervalSize) * intervalSize;
            histogram.put(interval, histogram.getOrDefault(interval, 0) + 1);
        }
        LOGGER.fine("Histogram built successfully.");
    }

    /**
     * Computes the polarization measure based on the histogram of opinions.
     */
    private void computePolarization() {
        double polarization = 0;
        List<Double> midpoints = new ArrayList<>(histogram.keySet());
        Collections.sort(midpoints);

        for (int i = 0; i < midpoints.size(); i++) {
            for (int j = 0; j < midpoints.size(); j++) {
                double mi = midpoints.get(i) + intervalSize / 2;
                double mj = midpoints.get(j) + intervalSize / 2;
                int pi = histogram.get(midpoints.get(i));
                int pj = histogram.get(midpoints.get(j));
                polarization += pi * Math.pow(pj, 1 + ALPHA) * Math.abs(mi - mj);
            }
        }

        this.polarizationMeasure = K * polarization;
        LOGGER.info("Polarization measure calculated: " + this.polarizationMeasure);
        System.out.println("The polarization measure is: " + this.polarizationMeasure);
    }

    /**
     * Calculates the polarization based on a list of opinions.
     *
     * @param opinions the list of opinions
     */
    public void calculatePolarization(List<Double> opinions) {
        LOGGER.info("Calculating polarization based on collected opinions.");
        buildHistogram(opinions);
        computePolarization();
    }

    /**
     * The main method to run the {@code Polarimeter} agent. It expects four arguments: 
     * IP address, port number, topic, and delay frequency.
     *
     */
    public static void main(String[] args) {
        if (args.length != 4) {
            LOGGER.severe("Incorrect usage. Expected format: java Polarimeter <IP> <Port> <Frequency> <Topic>");
            System.out.println("Usage: java Polarimeter <IP> <Port> --topic=<topic> --delay=<frequency>");
            return;
        }

        String ip = args[0];
        int port = Integer.parseInt(args[1]);

        String topic = null;
        int frequency = 0;

        for (String arg : args) {
            if (arg.startsWith("--topic=")) {
                topic = arg.substring(8);
            } else if (arg.startsWith("--delay=")) {
                frequency = Integer.parseInt(arg.substring(8));
            }
        }
        

        if (topic == null) {
            System.out.println("Topic is required.");
            return;
        }
	System.out.println(topic);
        Polarimeter polarimeter = new Polarimeter(ip, port, frequency, topic);
        System.out.println("Polarimeter created");
        LOGGER.info("Polarimeter instance created and operational.");

        polarimeter.startAgentJob();
    }
}
