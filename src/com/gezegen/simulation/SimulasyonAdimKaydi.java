package com.gezegen.simulation;

import com.gezegen.model.Robot;
import com.gezegen.model.RobotDurumu;
import com.gezegen.model.Yon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Arayüzde kare kare ileri/geri oynatma yapabilmek için simülasyonun anlık durumunu saklar.
 */
public class SimulasyonAdimKaydi {

    public static class RobotAnlikDurumu {
        private final int numara;
        private final String govdeTuru;
        private final String yetenekAciklamasi;
        private final int konumX;
        private final int konumY;
        private final Yon yon;
        private final int enerji;
        private final RobotDurumu durum;

        public RobotAnlikDurumu(Robot robot) {
            this.numara = robot.numarayiAl();
            this.govdeTuru = robot.govdeyiAl().turAdiniAl();
            this.yetenekAciklamasi = robot.govdeyiAl().yetenekAciklamasiniAl();
            this.konumX = robot.konumXAl();
            this.konumY = robot.konumYAl();
            this.yon = robot.yonuAl();
            this.enerji = robot.enerjiyiAl();
            this.durum = robot.durumuAl();
        }

        public int numarayiAl() {
            return numara;
        }

        public String govdeTurunuAl() {
            return govdeTuru;
        }

        public String yetenekAciklamasiniAl() {
            return yetenekAciklamasi;
        }

        public int konumXAl() {
            return konumX;
        }

        public int konumYAl() {
            return konumY;
        }

        public Yon yonuAl() {
            return yon;
        }

        public int enerjiyiAl() {
            return enerji;
        }

        public RobotDurumu durumuAl() {
            return durum;
        }
    }

    private final int kareIndeksi;
    private final int komutIndeksi;
    private final String olayAciklamasi;
    private final List<RobotAnlikDurumu> robotDurumlari;

    public SimulasyonAdimKaydi(int kareIndeksi, int komutIndeksi, String olayAciklamasi, List<Robot> robotlar) {
        this.kareIndeksi = kareIndeksi;
        this.komutIndeksi = komutIndeksi;
        this.olayAciklamasi = olayAciklamasi;
        List<RobotAnlikDurumu> durumListesi = new ArrayList<>(robotlar.size());
        for (Robot robot : robotlar) {
            durumListesi.add(new RobotAnlikDurumu(robot));
        }
        this.robotDurumlari = Collections.unmodifiableList(durumListesi);
    }

    public int kareIndeksiniAl() {
        return kareIndeksi;
    }

    public int komutIndeksiniAl() {
        return komutIndeksi;
    }

    public String olayAciklamasiniAl() {
        return olayAciklamasi;
    }

    public List<RobotAnlikDurumu> robotDurumlariniAl() {
        return robotDurumlari;
    }

    public int teslimEdilenSayisiniAl() {
        int sayac = 0;
        for (RobotAnlikDurumu robotDurumu : robotDurumlari) {
            if (robotDurumu.durumuAl() == RobotDurumu.TESLIM) {
                sayac++;
            }
        }
        return sayac;
    }

    public int toplamKalanEnerjiyiAl() {
        int toplam = 0;
        for (RobotAnlikDurumu robotDurumu : robotDurumlari) {
            toplam += robotDurumu.enerjiyiAl();
        }
        return toplam;
    }
}
