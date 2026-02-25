package model;

public class Service {
    private String depart;
    private String arrivee;
    private String date;

    public Service(String depart, String arrivee, String date) {
        this.depart = depart;
        this.arrivee = arrivee;
        this.date = date;
    }

    public String getDepart() { return depart; }
    public String getArrivee() { return arrivee; }
    public String getDate() { return date; }
}
