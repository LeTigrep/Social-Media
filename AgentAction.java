public class AgentAction extends Thread {
    private Agent agent;

    public AgentAction(Agent a) {
        agent = a;
    }

    public void run() {
        // agent.agentAction(); erreur ici
    }

}
