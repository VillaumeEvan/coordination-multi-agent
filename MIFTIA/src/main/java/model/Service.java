package model;

public class Service {
    private String depart;
    private String arrivee;
    private String date;
    private String compagnie;
    private double prix;

    public Service(String depart, String arrivee, String date, String compagnie, double prix) {
        this.depart = depart;
        this.arrivee = arrivee;
        this.date = date;
        this.compagnie = compagnie;
        this.prix = prix;
    }

    public String getDepart() { return depart; }
    public String getArrivee() { return arrivee; }
    public String getDate() { return date; }
    public String getCompagnie() { return compagnie; }
    public double getPrix() { return prix; }
}
