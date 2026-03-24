package agents;

import communication.Message;
import model.Offre;
import model.ContraintesFournisseur;
import model.PreferencesFournisseur;
import model.Service;
import negociation.StrategieFournisseur;

public class AgentFournisseur extends Agent {

    private ContraintesFournisseur contraintes;
    private PreferencesFournisseur preferences;
    private StrategieFournisseur strategie;
    private double dernierPrixPropose;

    public AgentFournisseur(String id, ContraintesFournisseur contraintes, PreferencesFournisseur preferences, StrategieFournisseur strategie) {
        super(id);
        this.contraintes = contraintes;
        this.preferences = preferences;
        this.strategie = strategie;
        this.dernierPrixPropose = 800.0; // TODO : modifier
    }

    public void envoyerOffreInitiale(AgentAcheteur acheteur, Service service) {
        this.dernierPrixPropose = strategie.getValeurDepart();
        strategie.incrementerSoumissions();
        System.out.println("[" + id + "] : PUBLIE : (" + service.getDepart() + " -> " + service.getArrivee() + " le " + service.getDate() + " via " + service.getCompagnie());
        Offre premiereOffre = new Offre(this.dernierPrixPropose, service, this.id);
        Message messageInitial = new Message(this, premiereOffre);
        acheteur.recevoirMessage(messageInitial);
    }

    @Override
    protected void traiterMessage(Message msg) {
        double prixRecu = msg.getOffre().getPrix();
        System.out.println("[" + msg.getEmetteur().getIda() + " -> " + id + "] : PROPOSITION : " + String.format("%.2f", prixRecu));

        double prochainPrix = strategie.calculerProchaineOffre(dernierPrixPropose);

        // on ne descend pas en dessous du tarif minimal
        if (prochainPrix < contraintes.getTarifMinimal()) {
            prochainPrix = contraintes.getTarifMinimal();
        }

        // le fournisseur accepte si l'acheteur propose plus ou autant que ce qu'il s'apprêtait à proposer
        if (prixRecu >= prochainPrix) {
            System.out.println("[" + id + "] ACCEPTE offre à : " + String.format("%.2f", prixRecu));
            return;
        }

        // vérification des conditions d'arrêt
        if (!strategie.peutEncoreSoumettre() || dernierPrixPropose == contraintes.getTarifMinimal()) {
            System.out.println(id + " a REFUSÉ. Négociation rompue.");
            return;
        }

        this.dernierPrixPropose = prochainPrix;
        strategie.incrementerSoumissions();
        System.out.println(id + " fait une nouvelle offre : " + String.format("%.2f", prochainPrix) + " (Tentative " + strategie.getNombreSoumissionsActuelles() + "/" + strategie.getMaxSoumissions() + ")");

        Offre contreOffre = new Offre(prochainPrix, msg.getOffre().getService(), this.id);
        Message reponse = new Message(this, contreOffre);
        msg.getEmetteur().recevoirMessage(reponse);
    }
}