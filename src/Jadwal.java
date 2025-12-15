import models.Assignment;
import models.Pemusik;
import models.Status;

import java.util.*;

public class Jadwal {
    List<Pemusik> listPemusik;
    List<String> listAlatMusik;
    int jumlahMinggu;
    boolean solusiFound;

    Map<Integer, List<Assignment>> jadwalPerMinggu;
    // buat week brp sama list pemusik di week itu
    // ntr dipake buat nyimpen hasil akhir stlh DFS selesai

    Map<String, List<Integer>> historyMainPerAlat;
    // buat quality check biar liat dia udh main di week brp aja
    // String nya buat alat musik
    // List<Integer> nya buat list index pemusik yg udh main (berurutan per week) --> gapake List<Pemusik> biar gampang compare, soalnya ngecompare index looping history sama index pemusik

    Set<Integer> pemusikMingguIni;
    // ngumpulin pemusik yg udh dipake week ini (index pemusiknya ya)
    // buat cek biar 1 pemusik gabisa main 2 alat musik di week yg sama

    public Jadwal(List<Pemusik> listPemusik, List<String> listAlatMusik, int jumlahMinggu) {
        this.listPemusik = listPemusik;
        this.listAlatMusik = listAlatMusik;
        this.jumlahMinggu = jumlahMinggu;
        this.solusiFound = false;
        this.jadwalPerMinggu = new HashMap<>();
        this.historyMainPerAlat = new HashMap<>();

        for (String alatMusik : listAlatMusik) {
            historyMainPerAlat.put(alatMusik, new ArrayList<>());
        }
    }

    // yey dfs
    void buildSchedule(int mingguIni) {
        // terminate kl udh ada solusi
        if (solusiFound) {
            return;
        }

        // terminate kl semua minggu udh selesai
        if (mingguIni == jumlahMinggu) {
            solusiFound = true;
            return;
        }

        // reset per miggu
        pemusikMingguIni = new HashSet<>();
        List<Assignment> jadwalMingguIni = new ArrayList<>();

        // assign tiap alat musik
        if(assignAlatMusik(mingguIni, 0, jadwalMingguIni)) {
            jadwalPerMinggu.put(mingguIni, new ArrayList<>(jadwalMingguIni));
            buildSchedule(mingguIni + 1);

            // backtrack
            if (!solusiFound) {
                jadwalPerMinggu.remove(mingguIni);
            }
        }
    }

    // rekursif buat assign semua alat musik dlm 1 minggu
    boolean assignAlatMusik(int mingguIni, int noAlatMusik, List<Assignment> jadwalMingguIni) {
        if (solusiFound) {
            return true;
        }

        // kl udah assign semua alat musik, return
        if (noAlatMusik == listAlatMusik.size()) {
            return true;
        }

        String currentMusik = listAlatMusik.get(noAlatMusik);
        System.out.println("Week : " + mingguIni + ", Assign alat musik : " + currentMusik);

        // loop pemusik buat alat musik
        for (int noPemusik = 0; noPemusik < listPemusik.size(); noPemusik++) {
            if (solusiFound) {
                return true;
            }

            Pemusik pemusikSkrg = listPemusik.get(noPemusik);
            System.out.println("Coba assign : " + pemusikSkrg.getNama());

            // cek validasi
            if (!isValid(mingguIni, noPemusik, pemusikSkrg, currentMusik)) {
                System.out.println("Ga valid");
                continue;
            }

            // add pemusik ke alatmusk
            pemusikMingguIni.add(noPemusik);
            jadwalMingguIni.add(new Assignment(pemusikSkrg, currentMusik));
            System.out.println("Beneran assign " + pemusikSkrg.getNama() + " ke " + currentMusik);

            // update history
            List<Integer> historyAlatMusik = historyMainPerAlat.get(currentMusik);
            historyAlatMusik.add(noPemusik);

            // rekursif alat musik selanjutnya
            if (assignAlatMusik(mingguIni, noAlatMusik + 1, jadwalMingguIni)) {
                return true;
            }

            // backtrack
            pemusikMingguIni.remove(noPemusik);
            jadwalMingguIni.remove(jadwalMingguIni.size() - 1);
            historyAlatMusik.remove(historyAlatMusik.size() - 1);
        }

        return false;
    }

    // validasi
    boolean isValid(int mingguIni, int noPemusik, Pemusik pemusikSkrg, String alatMusik) {
        // cek apakah pemusik bisa maen alat musik
        if (!pemusikSkrg.canPlay(alatMusik)) {
            return false;
        }

        // cek status
        Status status = pemusikSkrg.getStatus(mingguIni);
        if (status == Status.UNAVAILABLE || status == Status.OCCUPIED) {
            return false;
        }

        // cek pemusik udh di assign di minggu ini blm
        if (pemusikMingguIni.contains(noPemusik)) {
            return false;
        }

        // quality check gblh main berturut2
        List<Integer> history = historyMainPerAlat.get(alatMusik); // historyMainMUsik yg nyimpen siapa aja udh main alat musik apa aja, diurutin per minggu


        if (history.size() > 0) {
            int noPemusikKmrn = history.get(history.size() - 1); // ngambil pemusk yg maen di mingguIni terakhir

            // pemusik ini maen minggu lalu && ada org lain yg bs maen alat musik ini --> ga diambil --> jd biar giliran org lain yg maen
            if (noPemusikKmrn == noPemusik && canPlayPemusikLain(mingguIni, noPemusik, alatMusik)) {
                return false;
            }
        }

        // quality check 4 minggu harus giliran
        int rotasi = 4;
        if (history.size() >= rotasi) {
            int mulaiCheck = history.size() - rotasi;

            int jumlahMain = 0; // buat ngecek pemusiknya udh maen brp  kali dlm 4 minggu terakhir
            for (int i = mulaiCheck; i < history.size(); i++) {
                if (history.get(i) == noPemusik) {
                    jumlahMain++;
                }
            }

            // udh maen >= 2x dlm 4 minggu, gjdi diambil (kecuali terpaksa)
            if (jumlahMain >= 2 && canPlayPemusikLain(mingguIni, noPemusik, alatMusik)) {
                return false;
            }
        }

        // penjelasan yg quality check kedua
        // contoh : history = [0, 1, 2, 0, 1, 2, 0] --> brrti mulaiChecknya 7 - 4 = 3 --> index ke 3 brrti dia ngecek dari 4 minggu terakhir (0, 1, 2, 0)

        return true;
    }

    // ini buat alternatif
    boolean canPlayPemusikLain(int mingguIni, int currentNoPemusik, String alatMusik) {
        for (int i = 0; i < listPemusik.size(); i++) {
            if (i == currentNoPemusik) {
                continue;
            }

            if (pemusikMingguIni.contains(i)) {
                continue;
            }

            Pemusik pemusikSkrg = listPemusik.get(i);
            Status status = pemusikSkrg.getStatus(mingguIni);

            if (pemusikSkrg.canPlay(alatMusik) && status != Status.UNAVAILABLE && status != Status.OCCUPIED) {
                return true;
            }
        }

        return false;
    }

    // print
//    public void printSchedule() {
//        buildSchedule(0);
//
//        if(!solusiFound) {
//            System.out.println("G ada solusi");
//            return;
//        }
//
//        for (int mingguIni = 0; mingguIni < jumlahMinggu; mingguIni++) {
//            System.out.println("Minggu ke : " + (mingguIni + 1));
//            List<Assignment> assignments = jadwalPerMinggu.get(mingguIni);
//
//            for (Assignment assignment : assignments) {
//                System.out.println(" " + assignment);
//            }
//
//            System.out.println();
//        }
//    }

    public void printScheduleOnDemand() {
        Scanner sc = new Scanner(System.in);
        int mingguSkrg = 0;
        int ukuranBatch = 4;

        while (true) {
            int mingguAkhirBatch = mingguSkrg + ukuranBatch;

            System.out.println("Generate Jadwal Minggu " + (mingguSkrg + 1) + " s/d " + mingguAkhirBatch);

            this.solusiFound = false;
            this.jadwalPerMinggu.clear(); // ngeclear jadwal sblmnya

            this.jumlahMinggu = ukuranBatch;

            buildSchedule(0);

            if (!solusiFound) {
                System.out.println("G ada solusi utk batch minggu ini");
                break;
            }

            System.out.println("Hasil : ");
            for (int mingguDalamBatch = 0; mingguDalamBatch < jumlahMinggu; mingguDalamBatch++) {
                int noMinggu = mingguSkrg + mingguDalamBatch + 1;
                System.out.println("Minggu ke-" + noMinggu + " : ");

                List<Assignment> assignmentList = jadwalPerMinggu.get(mingguDalamBatch);

                for (Assignment assignment : assignmentList) {
                    System.out.println(" - " + assignment);
                }
            }

            System.out.println("Mau generate solusi baru? (y/n) ");
            String generateLagi = sc.nextLine();

            if (!generateLagi.equals("y")) {
                int totalMingguGenerated = mingguSkrg + ukuranBatch;
                System.out.println("Yey beres. Total migngu : " + totalMingguGenerated);
                break;
            }

            mingguSkrg += ukuranBatch;
            System.out.println("Generate solusi baru...");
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
        jadwal.printScheduleOnDemand();
    }
}
