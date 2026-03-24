package model;

public class ContraintesFournisseur {
    private double tarifMinimal;

    public ContraintesFournisseur(double tarifMinimal) {
        this.tarifMinimal = tarifMinimal;
    }

    public double getTarifMinimal() { return tarifMinimal; }

    public void setTarifMinimal(double tarifMinimal) { this.tarifMinimal = tarifMinimal; }
}