package com.gezegen.model.command;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

public class SolaDonKomutu implements Komut {

    @Override
    public void uygula(Robot robot, SimulasyonBaglami baglam) {
        if (!robot.aktifMi()) {
            return;
        }
        robot.solaDon();
        baglam.adimiKaydet(robot, this);
    }

    @Override
    public String gorunumMetniniAl() {
        return "SOL";
    }
}
