package model;

public class ContraintesAcheteur {
    private double ratioBudgetMax;
    private int nbNegociation;
    public ContraintesAcheteur(double ratioBudgetMax, int nbNegociation) {
        this.ratioBudgetMax = ratioBudgetMax;
        this.nbNegociation = nbNegociation;
    }
    public double getRatioBudgetMax() { return ratioBudgetMax; }
    public int getnbNegociation() { return nbNegociation; }
}