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

        System.out.println(String.format("[%-18s] PUBLIE      | %s : %s -> %s le %s (Prix : %.2f€)",
                id, service.getCompagnie(), service.getDepart(), service.getArrivee(), service.getDate(), dernierPrixPropose));

        Offre premiereOffre = new Offre(this.dernierPrixPropose, service, this.id);
        Message messageInitial = new Message(this, premiereOffre);
        acheteur.recevoirMessage(messageInitial);
    }

    @Override
    protected void traiterMessage(Message msg) {
        String compagnie = msg.getOffre().getService().getCompagnie();
        double prixRecu = msg.getOffre().getPrix();

        System.out.println(String.format("[%-18s] REÇU        | %s : %.2f€ de %s", id, compagnie, prixRecu, msg.getEmetteur().getIda()));

        double prochainPrix = strategie.calculerProchaineOffre(dernierPrixPropose);

        // on ne descend pas en dessous du tarif minimal
        if (prochainPrix < contraintes.getTarifMinimal()) {
            prochainPrix = contraintes.getTarifMinimal();
        }

        // le fournisseur accepte si l'acheteur propose plus ou autant que ce qu'il s'apprêtait à proposer
        if (prixRecu >= prochainPrix) {
            System.out.println(String.format("[%-18s] ACCEPTE     | %s : Vendu à %.2f€ à %s !", id, compagnie, prixRecu, msg.getEmetteur().getIda()));
            return;
        }

        // vérification des conditions d'arrêt
        if (!strategie.peutEncoreSoumettre() || dernierPrixPropose == contraintes.getTarifMinimal()) {
            System.out.println(String.format("[%-18s] REFUS       | %s : Négociation rompue avec %s (Plancher atteint ou max tentatives).", id, compagnie, msg.getEmetteur().getIda()));
            return;
        }

        this.dernierPrixPropose = prochainPrix;
        strategie.incrementerSoumissions();

        System.out.println(String.format("[%-18s] CONTRE-OFFRE| %s : Propose %.2f€ à %s (Tentative %d/%d)",
                id, compagnie, prochainPrix, msg.getEmetteur().getIda(), strategie.getNombreSoumissionsActuelles(), strategie.getMaxSoumissions()));

        Offre contreOffre = new Offre(prochainPrix, msg.getOffre().getService(), this.id);
        Message reponse = new Message(this, contreOffre);
        msg.getEmetteur().recevoirMessage(reponse);
    }
}