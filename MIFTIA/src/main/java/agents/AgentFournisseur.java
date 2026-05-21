package agents;

import communication.Message;
import model.Coalition;
import model.Offre;
import model.ContraintesFournisseur;
import model.Service;
import negociation.StrategieFournisseur;

import java.util.ArrayList;
import java.util.List;

public class AgentFournisseur extends Agent {

    private ContraintesFournisseur contraintes;
    private StrategieFournisseur strategie;
    private double dernierPrixPropose;

    // Liste pour mémoriser les clients réguliers/fidèles
    private List<String> clientsReguliers;

    public AgentFournisseur(String id, ContraintesFournisseur contraintes, StrategieFournisseur strategie) {
        super(id);
        this.contraintes = contraintes;
        this.strategie = strategie;
        this.dernierPrixPropose = 0.0;
        this.clientsReguliers = new ArrayList<>();
    }

    // Permet d'ajouter un client à la liste de fidélité
    public void ajouterClientRegulier(String idAcheteur) {
        this.clientsReguliers.add(idAcheteur);
    }

    public void envoyerOffreInitiale(AgentAcheteur acheteur, Service service) {
        double reductionGroupe = 0.0;

        if(acheteur instanceof AgentCoalition){
            int taille = ((AgentCoalition) acheteur).getCoalition().getMembres().size();
            reductionGroupe = 0.05 * taille;
            System.out.println("  -> [INFO] Achat groupé détecté (" + taille + " personnes) !");
        }
        this.dernierPrixPropose = service.getPrix() * (strategie.getRatioDepart() - reductionGroupe);

        boolean estRegulier = clientsReguliers.contains(acheteur.getIda());

        double bonusFideliteDepart = estRegulier ? 0.05 : 0.0;
        this.dernierPrixPropose = service.getPrix() * (strategie.getRatioDepart() - bonusFideliteDepart);

        strategie.incrementerSoumissions();

        String tagFidelite = estRegulier ? " [CLIENT FIDÈLE]" : "";
        System.out.println(String.format("[%-18s] PUBLIE      | %s : %s -> %s le %s (Prix : %.2f€)%s",
                id, service.getCompagnie(), service.getDepart(), service.getArrivee(), service.getDate(), dernierPrixPropose, tagFidelite));

        Offre premiereOffre = new Offre(this.dernierPrixPropose, service, this.id);
        Message messageInitial = new Message(this, premiereOffre);
        acheteur.recevoirMessage(messageInitial);
    }

    @Override
    protected void traiterMessage(Message msg) {
        String compagnie = msg.getOffre().getService().getCompagnie();
        double prixRecu = msg.getOffre().getPrix();

        // Si la coalition signale un accord définitif, on confirme la vente et on s'arrête
        if (msg.getType() == Message.Type.ACCORD_FINAL) {
            System.out.println(String.format(
                    "[%-18s] VENDU       | %s : Accord conclu à %.2f€ avec %s. La coalition applique sa réduction interne.",
                    id, compagnie, prixRecu, msg.getEmetteur().getIda()));
            return;
        }

        double prixBillet = msg.getOffre().getService().getPrix();

        boolean estRegulier = clientsReguliers.contains(msg.getEmetteur().getIda());

        double bonusPlancher = estRegulier ? 0.10 : 0.0;
        double prixPlancher = prixBillet * (contraintes.getRatioMinimum() - bonusPlancher);

        System.out.println(String.format("[%-18s] REÇU        | %s : %.2f€ de %s", id, compagnie, prixRecu, msg.getEmetteur().getIda()));

        // Calcul du prochain prix classique
        double prochainPrix = strategie.calculerProchaineOffre(dernierPrixPropose);

        if (estRegulier) {
            prochainPrix = prochainPrix * 0.97;
        }

        if (prochainPrix < prixPlancher) {
            prochainPrix = prixPlancher;
        }

        if (prixRecu >= prochainPrix) {
            System.out.println(String.format("[%-18s] ACCEPTE     | %s : Vendu à %.2f€ à %s ! (Effort fidélité payant)", id, compagnie, prixRecu, msg.getEmetteur().getIda()));
            return;
        }

        if (!strategie.peutEncoreSoumettre() || dernierPrixPropose <= prixPlancher) {
            System.out.println(String.format("[%-18s] REFUS       | %s : Négociation rompue avec %s (Plancher atteint ou max tentatives).", id, compagnie, msg.getEmetteur().getIda()));
            return;
        }

        this.dernierPrixPropose = prochainPrix;
        strategie.incrementerSoumissions();

        String tagFidelite = estRegulier ? " (Bonus Fidélité)" : "";
        System.out.println(String.format("[%-18s] CONTRE-OFFRE| %s : Propose %.2f€ à %s (Tentative %d/%d)%s",
                id, compagnie, prochainPrix, msg.getEmetteur().getIda(), strategie.getNombreSoumissionsActuelles(), strategie.getMaxSoumissions(), tagFidelite));

        Offre contreOffre = new Offre(prochainPrix, msg.getOffre().getService(), this.id);
        Message reponse = new Message(this, contreOffre);
        msg.getEmetteur().recevoirMessage(reponse);
    }
}