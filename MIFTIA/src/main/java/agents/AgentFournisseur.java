package agents;

import communication.Message;
import model.Offre;
import model.ContraintesFournisseur;
import model.Service;
import negociation.StrategieFournisseur;

public class AgentFournisseur extends Agent {

    private ContraintesFournisseur contraintes;
    private StrategieFournisseur strategie;
    private double dernierPrixPropose;

    public AgentFournisseur(String id, ContraintesFournisseur contraintes, StrategieFournisseur strategie) {
        super(id);
        this.contraintes = contraintes;
        this.strategie = strategie;
        this.dernierPrixPropose = 000.0;
    }

    public void envoyerOffreInitiale(AgentAcheteur acheteur, Service service) {
        this.dernierPrixPropose = service.getPrix() * strategie.getRatioDepart();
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
        double prixBillet = msg.getOffre().getService().getPrix();
        double prixPlancher = prixBillet * contraintes.getRatioMinimum();

        System.out.println(String.format("[%-18s] REÇU        | %s : %.2f€ de %s", id, compagnie, prixRecu, msg.getEmetteur().getIda()));

        double prochainPrix = strategie.calculerProchaineOffre(dernierPrixPropose);
        if (prochainPrix < prixPlancher) {
            prochainPrix = prixPlancher; // Ne descend pas sous le plancher dynamique
        }

        if (prixRecu >= prochainPrix) {
            System.out.println(String.format("[%-18s] ACCEPTE     | %s : Vendu à %.2f€ à %s !", id, compagnie, prixRecu, msg.getEmetteur().getIda()));
            return;
        }

        if (!strategie.peutEncoreSoumettre() || dernierPrixPropose <= prixPlancher) {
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