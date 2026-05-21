package communication;

import agents.Agent;
import model.Offre;

public class Message {

    public enum Type { OFFRE, INFO, ACCORD_FINAL }

    private Agent emetteur;
    private Offre offre;
    private Type type;

    public Message(Agent emetteur, Offre offre) {
        this.emetteur = emetteur;
        this.offre = offre;
        this.type = Type.OFFRE;
    }

    public Message(Agent emetteur, Offre offre, Type type) {
        this.emetteur = emetteur;
        this.offre = offre;
        this.type = type;
    }

    public Agent getEmetteur() { return emetteur; }
    public Offre getOffre() { return offre; }
    public Type getType() { return type;}
}