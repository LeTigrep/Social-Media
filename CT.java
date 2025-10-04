/**
 * CT class represents a special user that verifies evidence upon receiving an opinion.
 * Extends User and communicates using TCP protocol.
 * It uses the TCP protocol. For receiving opinion, it's like a User, but the difference is that the CT asks for evidence and checks if it's correct, and he doesn't take the opinion of influencers into consideration. For sending, it behaves the same as the user.
 *
 * @author Ghiles YAHIATENE
 * @author Ghiles CHEKIR
 * @author Lamia BOUFALA
 * @author Lydia BAKIRI
 */
import java.util.UUID;
import java.util.Random;
import java.util.function.Predicate;
import java.util.logging.Logger;


public class CT extends User {
    private Predicate<Integer> predicate;
    private static final Logger LOGGER = Logger.getLogger(CT.class.getName());

    /**
     * Constructor for CT class.
     * @param IPAddress The IP address of the CT.
     * @param port The port number of the CT.
     * @param frequency The frequency of interaction.
     * @param predicate The predicate function to verify evidence.
     */
    public CT(String IPAddress, int port, int frequency, Predicate<Integer> predicate) {
        super(IPAddress, port, frequency);
        this.predicate = predicate;
        LOGGER.info("CT Agent initialized with IP: " + IPAddress + ", Port: " + port + ", Frequency: " + frequency);
    }

    /**
     * Method to verify evidence against the predicate.
     * @param evidence The evidence to verify.
     * @return True if the evidence satisfies the predicate, otherwise false.
     */
    public boolean checkEvidence(int evidence) {
        System.out.println("checking evidence...");
        boolean isValid = predicate.test(evidence);
        LOGGER.fine("Checking evidence: " + evidence + " - Valid: " + isValid);
        return isValid;
    }

    /**
     * Main method to create and start a CT instance.
     * @param args Command-line arguments: <IP> <Port> <Frequency> <Threshold>.
     */
    public static void main(String[] args) {
        // Validate the number of arguments
        if (args.length != 4) {
            LOGGER.severe("Incorrect usage. Expected 4 arguments but got: " + args.length);
            System.out.println("Usage: java CT <IP> <Port> <Frequency> <Predicate>");
            return;
        }

        // Parse the arguments
        String ip = args[0];
        int port = 0;
        int frequency = 0;
        int threshold = 0;
        int endOp = 1;
	if (args[3].charAt(1) == '=') endOp++; // if the operator is <= or >=
        try {
            port = Integer.parseInt(args[1]);
            frequency = Integer.parseInt(args[2]);
            threshold = Integer.parseInt(args[3].substring(endOp,args[3].length()));
        } catch (NumberFormatException e) {
            System.out.println("Port, Frequency, and Threshold must be integers.");
            return;
        }
        String operator =  args[3].substring(0,endOp);

        // Create the predicate lambda function with a random comparison operator
        Predicate<Integer> predicate = createPredicate(operator, threshold);

        // Generate a UUID from the provided ID string
        UUID id = UUID.randomUUID();

        // Create the user with the provided or generated UUID
        LOGGER.info("CT user created and initialized.");
        CT critical = new CT(ip, port, frequency, predicate);
        //LOGGER.info("CT user created and initialized.");

        System.out.println("User created");
        // Start interaction in the background
        critical.startAgentJob();
    }

    /**
     * Method to create a random predicate based on the threshold.
     * @param operator the operator of the predicate
     * @param threshold The threshold value for the predicate.
     * @return A predicate function with a random comparison operator.
     */
    private static Predicate<Integer> createPredicate(String operator, int threshold) {

        switch (operator) {
            case ">":
                return value -> value > threshold;
            case "<":
                return value -> value < threshold;
            case ">=":
                return value -> value >= threshold;
            case "<=":
                return value -> value <= threshold;
            case "=":
                return value -> value == threshold;
            case "%":
            	return value -> (value % threshold == 0);
            default:
                throw new IllegalStateException("Unexpected operator value: " + operator);
        }
    }
}
