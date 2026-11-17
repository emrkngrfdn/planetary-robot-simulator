package com.gezegen.model.command;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

public class IleriGitKomutu implements Komut {

    private final int adimSayisi;

    public IleriGitKomutu(int adimSayisi) {
        this.adimSayisi = adimSayisi;
    }

    public int adimSayisiniAl() {
        return adimSayisi;
    }

    @Override
    public void uygula(Robot robot, SimulasyonBaglami baglam) {
        for (int adim = 0; adim < adimSayisi; adim++) {
            if (!robot.aktifMi()) {
                break;
            }
            boolean devamEt = baglam.birAdimIlerle(robot);
            baglam.adimiKaydet(robot, this);
            if (!devamEt) {
                break;
            }
        }
    }

    @Override
    public String gorunumMetniniAl() {
        return "ILERI " + adimSayisi;
    }
}
