package agents;

import communication.Message;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Classe parent des agents
 */
public abstract class Agent extends Thread {

    protected String id;
    protected BlockingQueue<Message> mailbox = new LinkedBlockingQueue<>();

    public Agent(String id){
        this.id = id;
    }

    public String getIda() {
        return id;
    }

    public void recevoirMessage(Message msg) {
        mailbox.add(msg);
    }

    @Override
    public void run() {
        while (true) {
            try {
                Message msg = mailbox.take();
                traiterMessage(msg);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    @Override
    public String toString() {
        return this.id;
    }

    protected abstract void traiterMessage(Message msg);
}
