import models.Assignment;
import models.Pemusik;
import models.Status;

import java.util.*;

public class Jadwal {
    List<Pemusik> pemusiks;
    List<String> alatMusikMingguan;
    int numOfWeek;
    boolean found;

    Map<Integer, List<Assignment>> jadwal;
    // buat week brp sama list pemusik di week itu
    // ntr dipake buat nyimpen hasil akhir stlh DFS selesai

    Map<String, List<Integer>> historyMainMusik;
    // buat quality check biar liat dia udh main di week brp aja
    // String nya buat alat musik
    // List<Integer> nya buat list index pemusik yg udh main (berurutan per week) --> gapake List<Pemusik> biar gampang compare, soalnya ngecompare index looping history sama index pemusik

    Set<Integer> assignedThisWeek;
    // ngumpulin pemusik yg udh dipake week ini (index pemusiknya ya)
    // buat cek biar 1 pemusik gabisa main 2 alat musik di week yg sama

    public Jadwal(List<Pemusik> pemusiks, List<String> alatMusikMingguan, int numOfWeek) {
        this.pemusiks = pemusiks;
        this.alatMusikMingguan = alatMusikMingguan;
        this.numOfWeek = numOfWeek;
        this.found = false;
        this.jadwal = new HashMap<>();
        this.historyMainMusik = new HashMap<>();

        for (String alatMusik : alatMusikMingguan) {
            historyMainMusik.put(alatMusik, new ArrayList<>());
        }
    }

    // yey dfs
    void buildSchedule(int week) {
        // terminate kl udh ada solusi
        if (found) {
            return;
        }

        // terminate kl semua minggu udh selesai
        if (week == numOfWeek) {
            found = true;
            return;
        }

        // reset per miggu
        assignedThisWeek = new HashSet<>();
        List<Assignment> jadwalMingguan = new ArrayList<>();

        // assign tiap alat musik
        if(assignAlatMusik(week, 0, jadwalMingguan)) {
            jadwal.put(week, new ArrayList<>(jadwalMingguan));
            buildSchedule(week + 1);

            // backtrack
            if (!found) {
                jadwal.remove(week);
            }
        }
    }

    // rekursif buat assign semua alat musik dlm 1 minggu
    boolean assignAlatMusik(int week, int noMusik, List<Assignment> jadwalMingguan) {
        if (found) {
            return true;
        }

        // kl udah assign semua alat musik, return
        if (noMusik == alatMusikMingguan.size()) {
            return true;
        }

        String currentMusik = alatMusikMingguan.get(noMusik);
        System.out.println("Week : " + week + ", Assign alat musik : " + currentMusik);

        // loop pemusik buat alat musik
        for (int noPemusik = 0; noPemusik < pemusiks.size(); noPemusik++) {
            if (found) {
                return true;
            }

            Pemusik pemusik = pemusiks.get(noPemusik);
            System.out.println("Coba assign : " + pemusik.getNama());

            // cek validasi
            if (!isValid(week, noPemusik, pemusik, currentMusik)) {
                System.out.println("Ga valid");
                continue;
            }

            // add pemusik ke alatmusk
            assignedThisWeek.add(noPemusik);
            jadwalMingguan.add(new Assignment(pemusik, currentMusik));
            System.out.println("Beneran assign " + pemusik.getNama() + " ke " + currentMusik);

            // update history
            List<Integer> history = historyMainMusik.get(currentMusik);
            history.add(noPemusik);

            // rekursif alat musik selanjutnya
            if (assignAlatMusik(week, noMusik + 1, jadwalMingguan)) {
                return true;
            }

            // backtrack
            assignedThisWeek.remove(noPemusik);
            jadwalMingguan.remove(jadwalMingguan.size() - 1);
            history.remove(history.size() - 1);
        }

        return false;
    }

    // validasi
    boolean isValid(int week, int noPemusik, Pemusik pemusik, String alatMusik) {
        // cek apakah pemusik bisa maen alat musik
        if (!pemusik.canPlay(alatMusik)) {
            return false;
        }

        // cek status
        Status status = pemusik.getStatus(week);
        if (status == Status.UNAVAILABLE || status == Status.OCCUPIED) {
            return false;
        }

        // cek pemusik udh di assign di minggu ini blm
        if (assignedThisWeek.contains(noPemusik)) {
            return false;
        }

        // quality check gblh main berturut2
        List<Integer> history = historyMainMusik.get(alatMusik); // historyMainMUsik yg nyimpen siapa aja udh main alat musik apa aja, diurutin per minggu


        if (history.size() > 0) {
            int lastPemusik = history.get(history.size() - 1); // ngambil pemusk yg maen di week terakhir

            // pemusik ini maen minggu lalu && ada org lain yg bs maen alat musik ini --> ga diambil --> jd biar giliran org lain yg maen
            if (lastPemusik == noPemusik && canPlayPemusikLain(week, noPemusik, alatMusik)) {
                return false;
            }
        }

        // quality check 4 minggu harus giliran
        int sebulan = 4;
        if (history.size() >= sebulan) {
            int startCheck = history.size() - sebulan;

            int mainBrpKali = 0; // buat ngecek pemusiknya udh maen brp  kali dlm 4 minggu terakhir
            for (int i = startCheck; i < history.size(); i++) {
                if (history.get(i) == noPemusik) {
                    mainBrpKali++;
                }
            }

            // udh maen >= 2x dlm 4 minggu, gjdi diambil (kecuali terpaksa)
            if (mainBrpKali >= 2 && canPlayPemusikLain(week, noPemusik, alatMusik)) {
                return false;
            }
        }

        // penjelasan yg quality check kedua
        // contoh : history = [0, 1, 2, 0, 1, 2, 0] --> brrti startChecknya 7 - 4 = 3 --> index ke 3 brrti dia ngecek dari 4 minggu terakhir (0, 1, 2, 0)

        return true;
    }

    // ini buat alternatif
    boolean canPlayPemusikLain(int week, int currentNoPemusik, String alatMusik) {
        for (int i = 0; i < pemusiks.size(); i++) {
            if (i == currentNoPemusik) {
                continue;
            }

            if (assignedThisWeek.contains(i)) {
                continue;
            }

            Pemusik pemusik = pemusiks.get(i);
            Status status = pemusik.getStatus(week);

            if (pemusik.canPlay(alatMusik) && status != Status.UNAVAILABLE && status != Status.OCCUPIED) {
                return true;
            }
        }

        return false;
    }

    // print
    public void printSchedule() {
        buildSchedule(0);

        if(!found) {
            System.out.println("G ada solusi");
            return;
        }

        for (int week = 0; week < numOfWeek; week++) {
            System.out.println("Minggu ke : " + (week + 1));
            List<Assignment> assignments = jadwal.get(week);

            for (Assignment assignment : assignments) {
                System.out.println(" " + assignment);
            }

            System.out.println();
        }
    }

    public static void main(String[] args) {
        Pemusik a = new Pemusik("A");
        a.addAlatMusik("Gitar");
        a.addAlatMusik("Drum");

        Pemusik b = new Pemusik("B");
        b.addAlatMusik("Gitar");
        b.addAlatMusik("Keyboard");

        Pemusik c = new Pemusik("C");
        c.addAlatMusik("Drum");
        c.addAlatMusik("Bass");

        Pemusik d = new Pemusik("D");
        d.addAlatMusik("Drum");
        d.addAlatMusik("Keyboard");

        Pemusik e = new Pemusik("E");
        e.addAlatMusik("Keyboard");
        e.addAlatMusik("Bass");

        Pemusik f = new Pemusik("F");
        f.addAlatMusik("Bass");
        f.addAlatMusik("Gitar");

        Pemusik g = new Pemusik("G");
        g.addAlatMusik("Singer");

        b.setStatus(0, Status.UNAVAILABLE);
        c.setStatus(1, Status.UNAVAILABLE);

        List<Pemusik> pemusikList = Arrays.asList(a, b, c, d, e, f, g);
        List<String> alatMusikList = Arrays.asList("Gitar", "Drum", "Keyboard", "Bass", "Singer");

        Jadwal jadwal = new Jadwal(pemusikList, alatMusikList, 4);
        jadwal.printSchedule();
    }
}
