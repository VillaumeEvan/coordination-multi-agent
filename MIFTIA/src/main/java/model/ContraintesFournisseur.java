package model;

public class ContraintesFournisseur {
    private double ratioMinimum; // ex: 0.8 (ne vend pas en dessous de 80% du prix du billet)
    public ContraintesFournisseur(double ratioMinimum) { this.ratioMinimum = ratioMinimum; }
    public double getRatioMinimum() { return ratioMinimum; }
}