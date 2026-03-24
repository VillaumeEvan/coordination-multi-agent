package agents;

import communication.Message;
import model.Offre;
import model.ContraintesAcheteur;
import negociation.StrategieAcheteur;


public class AgentAcheteur extends Agent {

    private ContraintesAcheteur contraintes;
    private negociation.StrategieAcheteur strategie;
    private double derniereOffreEnvoyee = 0;

    public AgentAcheteur(String id, ContraintesAcheteur contraintes, StrategieAcheteur strategie) {
        super(id);
        this.contraintes = contraintes;
        this.strategie = strategie;
    }

    @Override
    protected void traiterMessage(Message msg) {
        double prixRecu = msg.getOffre().getPrix();
        System.out.println(id + " a Message reçu de " + msg.getEmetteur().getIda() + " : " + prixRecu);

        if (prixRecu <= contraintes.getBudgetMax() && (derniereOffreEnvoyee == 0 || prixRecu <= derniereOffreEnvoyee)) {
            System.out.println(id + " a ACCEPTÉ : Le prix de " + prixRecu);
            return;
        }

        if (!strategie.peutEncoreSoumettre()) {
            System.out.println(id + " ÉCHEC : Trop de tentatives. Négociation rompue.");
            return;
        }

        double nouveauPrix;
        if (derniereOffreEnvoyee == 0) {
            nouveauPrix = strategie.getValeurDepart();
        } else {
            nouveauPrix = strategie.calculerProchaineOffre(derniereOffreEnvoyee);
        }

        if (nouveauPrix > contraintes.getBudgetMax()) {
            nouveauPrix = contraintes.getBudgetMax();
        }

        this.derniereOffreEnvoyee = nouveauPrix;
        strategie.incrementerSoumissions();
        System.out.println(id + " Contre-proposition : " + nouveauPrix + " (Tentative " + strategie.getNombreSoumissionsActuelles() + "/" + strategie.getMaxSoumissions() + ")");

        Offre contreOffre = new Offre(nouveauPrix, msg.getOffre().getService(), this.id);
        Message reponse = new Message(this, contreOffre);
        msg.getEmetteur().recevoirMessage(reponse);
    }
}