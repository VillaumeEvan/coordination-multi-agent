package agents;

import communication.Message;
import model.*;
import negociation.StrategieAcheteur;

import java.util.stream.Collectors;

public class AgentCoalition extends AgentAcheteur {

    private Coalition coalition;

    public AgentCoalition(String id, Coalition coalition) {
        super(id,
                fusionnerContraintes(coalition),
                fusionnerPreferences(coalition),
                fusionnerStrategie(coalition));
        this.coalition = coalition;

    }

    public Coalition getCoalition() {
        return coalition;
    }

    private static ContraintesAcheteur fusionnerContraintes(Coalition c) {

        double ratioMax = c.getMembres().stream()
                .mapToDouble(a -> a.getContraintes().getRatioBudgetMax())
                .max()
                .orElse(1.0);

        int nbNegoMin = c.getMembres().stream()
                .mapToInt(a -> a.getContraintes().getnbNegociation())
                .min()
                .orElse(5);

        return new ContraintesAcheteur(ratioMax, nbNegoMin);
    }


    private static PreferencesAcheteur fusionnerPreferences(Coalition c) {
        PreferencesAcheteur prefCommune = new PreferencesAcheteur();
        prefCommune.setCompagniePreferee(c.getMembres().get(0).getPreferences().getCompagniePreferee());

        String listeNoire = c.getMembres().stream()
                .map(a -> a.getPreferences().getCompagnieEvitee())
                .distinct()
                .collect(Collectors.joining(","));
        prefCommune.setCompagnieEvitee(listeNoire);

        return prefCommune;
    }

    private static StrategieAcheteur fusionnerStrategie(Coalition c) {
        double ratioDepartMax = c.getMembres().stream()
                .mapToDouble(a -> a.getStrategie().getRatioDepart())
                .max()
                .orElse(0.5);

        int maxSoumissions = c.getMembres().stream()
                .mapToInt(a -> a.getStrategie().getMaxSoumissions())
                .max()
                .orElse(5);

        double tauxCroissanceMin = c.getMembres().stream()
                .mapToDouble(a -> a.getStrategie().getTauxCroissanceMax())
                .min()
                .orElse(0.10);

        return new StrategieAcheteur(ratioDepartMax, maxSoumissions, tauxCroissanceMin);
    }




    @Override
    protected void traiterMessage(Message msg) {

        double prixRecu = msg.getOffre().getPrix();
        double valeur = coalition.calculerValeur() / 100.0;
        double prixReduit = prixRecu * (1.0 - valeur);

        double prixBillet = msg.getOffre().getService().getPrix();
        double budgetMax = prixBillet * getContraintes().getRatioBudgetMax();

        boolean accepte = prixRecu <= budgetMax;

        if (accepte) {
            System.out.println(String.format(
                    "[%-18s] ACCORD      | %s : Prix négocié %.2f€ — Réduction coalition %d%% — Prix final par membre : %.2f€",
                    id,
                    msg.getOffre().getService().getCompagnie(),
                    prixRecu,
                    (int)(valeur * 100),
                    prixReduit
            ));

            Offre offreFinale = new Offre(prixRecu, msg.getOffre().getService(), this.id);
            Message reponse = new Message(this, offreFinale, communication.Message.Type.ACCORD_FINAL);
            msg.getEmetteur().recevoirMessage(reponse);
            return;
        }

        super.traiterMessage(msg);
    }


}