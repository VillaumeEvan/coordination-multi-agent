package agents;

import communication.Message;
import model.Offre;
import model.ContraintesFournisseur;

public class AgentFournisseur extends Agent {

    private ContraintesFournisseur contraintes;
    private double dernierPrixPropose;

    public AgentFournisseur(String id, ContraintesFournisseur contraintes) {
        super(id);
        this.contraintes = contraintes;
        this.dernierPrixPropose = 800.0;
    }

    @Override
    protected void traiterMessage(Message msg) {
        double prixRecu = msg.getOffre().getPrix();
        System.out.println(id + " a reçu proposition de " + msg.getEmetteur().getIda() + " : " + prixRecu);

        if (prixRecu >= dernierPrixPropose) {
            System.out.println(id + " a ACCEPTE : Le prix de " + prixRecu );
            return;
        }

        double nouveauPrix = dernierPrixPropose * 0.95;

        if (nouveauPrix < contraintes.getTarifMinimal()) {
            if (dernierPrixPropose == contraintes.getTarifMinimal()) {
                System.out.println(id + " a REFUS : " + contraintes.getTarifMinimal());
                return;
            }
            nouveauPrix = contraintes.getTarifMinimal();
        }

        this.dernierPrixPropose = nouveauPrix;
        System.out.println(id + " Nouvelle offre envoyée : " + nouveauPrix);

        Offre contreOffre = new Offre(nouveauPrix, msg.getOffre().getService(), this.id);
        Message reponse = new Message(this, contreOffre);
        msg.getEmetteur().recevoirMessage(reponse);
    }
}