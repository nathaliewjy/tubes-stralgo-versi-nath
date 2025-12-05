package models;

public class Assignment {
    Pemusik pemusik;
    String alatMusik;

    public Assignment(Pemusik pemusik, String alatMusik) {
        this.pemusik = pemusik;
        this.alatMusik = alatMusik;
    }

    @Override
    public String toString() {
        return pemusik.nama + " " + alatMusik;
    }
}
