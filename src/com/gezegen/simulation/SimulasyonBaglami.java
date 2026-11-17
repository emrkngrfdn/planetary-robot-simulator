package com.gezegen.simulation;

import com.gezegen.model.Robot;
import com.gezegen.model.RobotDurumu;
import com.gezegen.model.command.Komut;
import com.gezegen.model.terrain.Zemin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simülasyonun çalışma zamanı bağlamını (harita, robotlar ve adım kaydı) yönetir.
 */
public class SimulasyonBaglami {

    private final IzgaraHarita harita;
    private final List<Robot> robotlar;
    private final List<SimulasyonAdimKaydi> adimKayitlari;
    private int gecerliKomutIndeksi = 0;

    public SimulasyonBaglami(IzgaraHarita harita, List<Robot> robotlar) {
        this.harita = harita;
        this.robotlar = robotlar;
        this.adimKayitlari = new ArrayList<>();
        baslangicKaydiniOlustur();
    }

    private void baslangicKaydiniOlustur() {
        adimKayitlari.add(new SimulasyonAdimKaydi(0, 0, "Başlangıç durumu", robotlar));
    }

    public void gecerliKomutIndeksiniAyarla(int gecerliKomutIndeksi) {
        this.gecerliKomutIndeksi = gecerliKomutIndeksi;
    }

    public void adimiKaydet(Robot islemYapanRobot, Komut komut) {
        String durumNotu;
        if (islemYapanRobot.durumuAl() == RobotDurumu.TESLIM) {
            durumNotu = "paketi teslim etti";
        } else if (islemYapanRobot.durumuAl() == RobotDurumu.ENERJISIZ) {
            durumNotu = "enerjisi bitti";
        } else {
            durumNotu = String.format("Konum (%d, %d), enerji %d",
                    islemYapanRobot.konumXAl(), islemYapanRobot.konumYAl(), islemYapanRobot.enerjiyiAl());
        }
        String aciklama = String.format("Komut %d (%s), R%d %s: %s",
                gecerliKomutIndeksi,
                komut.gorunumMetniniAl(),
                islemYapanRobot.numarayiAl(),
                islemYapanRobot.govdeyiAl().turAdiniAl(),
                durumNotu);
        adimKayitlari.add(new SimulasyonAdimKaydi(adimKayitlari.size(), gecerliKomutIndeksi, aciklama, robotlar));
    }

    public boolean sinirlarIcindeMi(int konumX, int konumY) {
        return harita.sinirlarIcindeMi(konumX, konumY);
    }

    public Zemin zeminiAl(int konumX, int konumY) {
        return harita.zeminiAl(konumX, konumY);
    }

    public boolean hucreDoluMu(int konumX, int konumY) {
        for (Robot robot : robotlar) {
            if (robot.haritadaMi() && robot.konumXAl() == konumX && robot.konumYAl() == konumY) {
                return true;
            }
        }
        return false;
    }

    /**
     * Robotun baktığı yönde bir adım ilerlemesini dener.
     *
     * @return Komutun kalan adımlarına devam edilip edilmeyeceği
     */
    public boolean birAdimIlerle(Robot robot) {
        int yatayYon = robot.yonuAl().yatayDegisimiAl();
        int dikeyYon = robot.yonuAl().dikeyDegisimiAl();
        int hedefX = robot.konumXAl() + yatayYon;
        int hedefY = robot.konumYAl() + dikeyYon;

        if (!sinirlarIcindeMi(hedefX, hedefY)) {
            return false;
        }
        if (hucreDoluMu(hedefX, hedefY)) {
            return false;
        }
        Zemin hedefZemin = zeminiAl(hedefX, hedefY);
        return hedefZemin.girisiCozumle(robot, this, hedefX, hedefY, yatayYon, dikeyYon);
    }

    public List<SimulasyonAdimKaydi> adimKayitlariniAl() {
        return Collections.unmodifiableList(adimKayitlari);
    }
}
