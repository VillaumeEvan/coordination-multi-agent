package agents;

import model.Coalition;
import model.ContraintesAcheteur;
import model.PreferencesAcheteur;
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
        double ratioMoyen = c.getMembres().stream()
                .mapToDouble(a -> a.getContraintes().getRatioBudgetMax())
                .average().orElse(1.0);

        int nbNegoMin = c.getMembres().stream()
                .mapToInt(a -> a.getContraintes().getnbNegociation())
                .min().orElse(5);

        return new ContraintesAcheteur(ratioMoyen, nbNegoMin);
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
        return new StrategieAcheteur(0.5, 5, 0.10);
    }
}
