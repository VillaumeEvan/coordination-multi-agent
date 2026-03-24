package agents;

import communication.Message;
import model.Offre;
import model.ContraintesAcheteur;
import model.PreferencesAcheteur;
import negociation.StrategieAcheteur;


public class AgentAcheteur extends Agent {

    private ContraintesAcheteur contraintes;
    private PreferencesAcheteur preferences;
    private negociation.StrategieAcheteur strategie;
    private double derniereOffreEnvoyee = 0;

    public AgentAcheteur(String id, ContraintesAcheteur contraintes, PreferencesAcheteur preferences, StrategieAcheteur strategie) {
        super(id);
        this.contraintes = contraintes;
        this.preferences = preferences;
        this.strategie = strategie;
    }

    @Override
    protected void traiterMessage(Message msg) {
        Offre offre = msg.getOffre();
        double prixRecu = offre.getPrix();
        String compagnieProposee = offre.getService().getCompagnie();

        System.out.println("[" + msg.getEmetteur().getIda() + " -> " + id + "] : pour la compagnie " + compagnieProposee+ " : " + String.format("%.2f", prixRecu));

        // --- RAISONNEMENT SUR LES PRÉFÉRENCES ---
        if (compagnieProposee.equalsIgnoreCase(preferences.getCompagnieEvitee())) {
            System.out.println("[" + id + " -> " + msg.getEmetteur().getIda() + "] REFUS : " + compagnieProposee + " est dans la liste des compagnies évitées.");
            return; // Fin de la négociation
        }

        // --- RAISONNEMENT SUR LE PRIX ---
        double prochainPrix;
        if (derniereOffreEnvoyee == 0) {
            prochainPrix = strategie.getValeurDepart();
        } else {
            prochainPrix = strategie.calculerProchaineOffre(derniereOffreEnvoyee);
        }

        if (prixRecu <= contraintes.getBudgetMax() && (derniereOffreEnvoyee == 0 || prixRecu <= derniereOffreEnvoyee)) {
            System.out.println("[" + id + " -> " + msg.getEmetteur().getIda() + "] ACCEPTE : Le prix final " + String.format("%.2f", prixRecu));
            return;
        }

        if (!strategie.peutEncoreSoumettre()) {
            System.out.println("[" + id + " -> " + msg.getEmetteur().getIda() + "] ECHEC : Trop de tentatives. Négociation rompue.");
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
        System.out.println("[" + id + " -> " + msg.getEmetteur().getIda() + "] CONTRE-PROPOSITION : " + String.format("%.2f", nouveauPrix) + " (Tentative " + strategie.getNombreSoumissionsActuelles() + "/" + strategie.getMaxSoumissions() + ")");

        Offre contreOffre = new Offre(nouveauPrix, msg.getOffre().getService(), this.id);
        Message reponse = new Message(this, contreOffre);
        msg.getEmetteur().recevoirMessage(reponse);
    }
}