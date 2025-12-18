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
    // Key: minggu ke berapa (0, 1, 2, 3)
    // Value: List assignment untuk minggu itu
    // contoh :
    // 0: [A-Gitar, C-Drum, D-Keyboard, E-Bass, G-Singer],
    // 1: [B-Gitar, A-Drum, E-Keyboard, F-Bass, G-Singer],
    // dst.

    Map<String, List<Integer>> historyMainPerAlat;
    // buat quality check biar liat dia udh main di week brp aja
    // String nya buat alat musik
    // List<Integer> nya buat list index pemusik yg udh main (berurutan per week)
    // --> gapake List<Pemusik> biar gampang compare, soalnya ngecompare index
    // looping history sama index pemusik
    // Key: nama alat musik ("Gitar", "Drum", dll)
    // Value: list index pemusik yang udah main alat ini, urut per minggu
    // conth :
    // "Gitar": [0, 1, 0, 7],  // Minggu 1: A(0), Minggu 2: B(1), Minggu 3: A(0), Minggu 4: H(7)
    //  "Drum": [2, 0, 2, 3],
    //  ...

    Set<Integer> pemusikMingguIni;
    // ngumpulin pemusik yg udh dipake week ini (index pemusiknya ya)
    // buat cek biar 1 pemusik gabisa main 2 alat musik di week yg sama
    // contoh: {0, 2, 3, 4, 6} artinya A, C, D, E, G udah dipake di minggu ini

    List<Map<Integer, List<Assignment>>> allSolutions = new ArrayList<>();
    // list of jadwal, tiap element adlh 1 solusi lengkap (4 minggu)
    // contoh :
    // allSolutions = [
    //  // solusi 1
    //  {
    //    0: [A-Gitar, C-Drum, ...],
    //    1: [B-Gitar, A-Drum, ...],
    //    2: [...],
    //    3: [...]
    //  },
    //  // Solusi 2
    //  {
    //    0: [H-Gitar, C-Drum, ...],
    //    1: [A-Gitar, D-Drum, ...],
    //    2: [...],
    //    3: [...]
    //  },
    //  dst
    //]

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
        // ini loop buat bikin list history kosongan
    }

    // yey dfs
    void buildSchedule(int mingguIni) {

        // case : udah selesai semua minggu
        if (mingguIni == jumlahMinggu) {
            Map<Integer, List<Assignment>> jadwalTemp = new HashMap<>();
            // bikin variable jadwalTemp buat ngecopy jadwalPerMinggu
            // kenapa dicopy? krn jadwalPerMinggu bakal berubah waktu backtrack
            // kalo ga dicopy? semua solusi bakal reference ke object yg sama --> semua solusi isinya sama
            for (Integer key : jadwalPerMinggu.keySet()) {
                jadwalTemp.put(key, new ArrayList<>(jadwalPerMinggu.get(key)));
            }
            allSolutions.add(jadwalTemp);
            return;
            // return biar stop & ga terminate, terus cari solusi lain
        }

        // reset per minggu
        pemusikMingguIni = new HashSet<>();
        List<Assignment> jadwalMingguIni = new ArrayList<>();
        // assign tiap alat musik
        assignAlatMusik(mingguIni, 0, jadwalMingguIni);

        // backtrack
        jadwalPerMinggu.remove(mingguIni);
    }

    // rekursif buat assign semua alat musik dlm 1 minggu
    boolean assignAlatMusik(int mingguIni, int noAlatMusik, List<Assignment> jadwalMingguIni) {
        // kl udah assign semua alat musik, return
        if (noAlatMusik == listAlatMusik.size()) {
            jadwalPerMinggu.put(mingguIni, new ArrayList<>(jadwalMingguIni)); // nyimpen jadwal minggu ini (copy list nya)
            buildSchedule(mingguIni + 1); // REKURSIFFFF LANJUT MINGGU BERIKUTNYA
            return true;
        }

        String currentMusik = listAlatMusik.get(noAlatMusik);
        // loop pemusik buat alat musik
        for (int noPemusik = 0; noPemusik < listPemusik.size(); noPemusik++) {
            Pemusik pemusikSkrg = listPemusik.get(noPemusik);

            // cek validasi
            if (isValid(mingguIni, noPemusik, pemusikSkrg, currentMusik)) {
                // add pemusik ke alat musik
                pemusikMingguIni.add(noPemusik);
                jadwalMingguIni.add(new Assignment(pemusikSkrg, currentMusik));
                historyMainPerAlat.get(currentMusik).add(noPemusik);

                // rekursif alat musik selanjutnya
                assignAlatMusik(mingguIni, noAlatMusik + 1, jadwalMingguIni);

                // backtrack
                historyMainPerAlat.get(currentMusik).remove(historyMainPerAlat.get(currentMusik).size() - 1); // hapus dari history
                jadwalMingguIni.remove(jadwalMingguIni.size() - 1); // hapus dari jadwal
                pemusikMingguIni.remove(noPemusik); // hapus dari tracking
            }
        }
        return false;
    }

    // validasi
    boolean isValid(int mingguIni, int noPemusik, Pemusik pemusikSkrg, String alatMusik) {
        // loop pemusik buat alat musik
        if (!pemusikSkrg.canPlay(alatMusik))
            return false;

        // cek status
        Status status = pemusikSkrg.getStatus(mingguIni);
        if (status == Status.UNAVAILABLE || status == Status.OCCUPIED)
            return false;

        // cek pemusik udah di assign di minggu ini blm
        // kalo udah di assign & ada alternatif --> return false --> pake si alter
        // kalo udah di assign & gaada alternatif --> lanjuttt --> terpaksa si ini dipake lagi
        if (pemusikMingguIni.contains(noPemusik)) {
            if (canPlayPemusikLain(mingguIni, noPemusik, alatMusik))
                return false;
        }

        // quality check gblh main berturut2
        List<Integer> history = historyMainPerAlat.get(alatMusik);
        // historyMainMUsik yg nyimpen siapa aja udh main
        // alat musik apa aja, diurutin per minggu
        if (history.size() > 0) {
            int noPemusikKmrn = history.get(history.size() - 1);
            // ngambil pemusik yg maen di mingguIni terakhir
            // pemusik ini maen minggu lalu && ada org lain yg bs maen alat musik ini --> ga diambil --> jd biar giliran org lain yg maen

            if (noPemusikKmrn == noPemusik && canPlayPemusikLain(mingguIni, noPemusik, alatMusik)) {
                return false;
            }
        }
        return true;
    }

    //buat pemain alternatif
    boolean canPlayPemusikLain(int mingguIni, int currentNoPemusik, String alatMusik) {
        for (int i = 0; i < listPemusik.size(); i++) {
            if (i == currentNoPemusik || pemusikMingguIni.contains(i)) {
                continue;
            }

            Pemusik p = listPemusik.get(i);
            Status s = p.getStatus(mingguIni);

            if (p.canPlay(alatMusik) && s != Status.UNAVAILABLE && s != Status.OCCUPIED) {
                return true;
            }
        }
        return false;
    }

    public void printScheduleOnDemand() {
        Scanner sc = new Scanner(System.in);
        int mingguSkrg = 0;
        int ukuranBatch = 4;

        while (true) {
            this.allSolutions.clear();
            this.jadwalPerMinggu.clear(); //ngeclear jadwal sblmnya
            this.solusiFound = false;
            this.jumlahMinggu = ukuranBatch;

            buildSchedule(0); // generate solusi batch ini pake DFS

            if (allSolutions.isEmpty()) {
                System.out.println("Gada solusi valid");
                return;
            }

            System.out.println("Berhasil generate sebanyak " + allSolutions.size() + " solusi");

            int indexSolusi = 0;

            while (indexSolusi < allSolutions.size()) {
                System.out.println("\n Solusi ke-" + (indexSolusi + 1));

                Map<Integer, List<Assignment>> solusi = allSolutions.get(indexSolusi); // ambil solusi ke ... dari list

                // ini print jadwal 4 minggu utk solusi ini
                for (int j = 0; j < ukuranBatch; j++) {
                    System.out.println("Minggu ke-" + (mingguSkrg + j + 1) + " : ");
                    for (Assignment a : solusi.get(j)) {
                        System.out.println("  - " + a);
                    }
                }

                System.out.println("Mau generate solusi baru? (y/n) ");
                if (sc.nextLine().equalsIgnoreCase("y")) {
                    indexSolusi++;
                    if (indexSolusi >= allSolutions.size()) {
                        System.out.println("Gada solusi lain lagi buat bulan ini");
                        break;
                    }
                } else {
                    break;
                }
            }
            System.out.println("\nJadwal 4 minggu (1 bulan) telah selesai dibuat.");
            break;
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
        Pemusik h = new Pemusik("H");
        h.addAlatMusik("Gitar");

        b.setStatus(0, Status.UNAVAILABLE);
        c.setStatus(1, Status.UNAVAILABLE);

        List<Pemusik> pemusikList = Arrays.asList(a, b, c, d, e, f, g, h);
        List<String> alatMusikList = Arrays.asList("Gitar", "Drum", "Keyboard", "Bass", "Singer");

        Jadwal jadwal = new Jadwal(pemusikList, alatMusikList, 4);
        jadwal.printScheduleOnDemand();
    }
}