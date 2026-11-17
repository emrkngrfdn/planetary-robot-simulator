package com.gezegen.simulation;

import com.gezegen.model.Robot;
import com.gezegen.model.RobotDurumu;
import com.gezegen.model.command.Komut;

import java.util.Collections;
import java.util.List;

/**
 * Komutları robotlara numara sırasıyla uygulayan ana simülatör sınıfı.
 */
public class SimulasyonYoneticisi {

    private final IzgaraHarita harita;
    private final List<Robot> robotlar;
    private final List<Komut> komutlar;
    private final SimulasyonBaglami baglam;

    public SimulasyonYoneticisi(IzgaraHarita harita, List<Robot> robotlar, List<Komut> komutlar) {
        this.harita = harita;
        this.robotlar = robotlar;
        this.komutlar = komutlar;
        this.baglam = new SimulasyonBaglami(harita, robotlar);
    }

    public void calistir() {
        for (int indeks = 0; indeks < komutlar.size(); indeks++) {
            Komut komut = komutlar.get(indeks);
            baglam.gecerliKomutIndeksiniAyarla(indeks + 1);
            for (Robot robot : robotlar) {
                if (robot.aktifMi()) {
                    komut.uygula(robot, baglam);
                }
            }
        }
    }

    public IzgaraHarita haritayiAl() {
        return harita;
    }

    public List<Robot> robotlariAl() {
        return Collections.unmodifiableList(robotlar);
    }

    public List<Komut> komutlariAl() {
        return Collections.unmodifiableList(komutlar);
    }

    public List<SimulasyonAdimKaydi> adimKayitlariniAl() {
        return baglam.adimKayitlariniAl();
    }

    public int teslimEdilenSayisiniAl() {
        int sayac = 0;
        for (Robot robot : robotlar) {
            if (robot.durumuAl() == RobotDurumu.TESLIM) {
                sayac++;
            }
        }
        return sayac;
    }

    public int toplamKalanEnerjiyiAl() {
        int toplam = 0;
        for (Robot robot : robotlar) {
            toplam += robot.enerjiyiAl();
        }
        return toplam;
    }

    public String ciktiyiBicimlendir() {
        StringBuilder ciktiOlusturucu = new StringBuilder();
        for (Robot robot : robotlar) {
            ciktiOlusturucu.append(robot.ciktiSatiriOlustur()).append(System.lineSeparator());
        }
        ciktiOlusturucu.append("TESLIM ").append(teslimEdilenSayisiniAl()).append(System.lineSeparator());
        ciktiOlusturucu.append("KALAN_ENERJI ").append(toplamKalanEnerjiyiAl());
        return ciktiOlusturucu.toString();
    }
}
