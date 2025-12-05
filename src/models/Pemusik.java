package models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Pemusik {
    String nama;
    List<String> alatMusiks;
    Map<Integer, Status> weeklyStatus;

    public Pemusik(String nama) {
        this.nama = nama;
        this.alatMusiks = new ArrayList<>();
        this.weeklyStatus = new HashMap<>();
    }

    public String getNama() {
        return this.nama;
    }

    public void addAlatMusik(String alatMusik) {
        this.alatMusiks.add(alatMusik);
    }

    public Status getStatus(int week) {
        return this.weeklyStatus.getOrDefault(week, Status.AVAILABLE); // getOrDefault tu buat ngambil value dari hashmapnya. kl gaada value, berarti return defaultnya yaitu available
    }

    public void setStatus(int week, Status status) {
        this.weeklyStatus.put(week, status); // buat masukin ke hashmap, si pemusik di week brp bisa ato ga
    }

    public boolean canPlay(String alatMusik) {
        return this.alatMusiks.contains(alatMusik);
    }


}
