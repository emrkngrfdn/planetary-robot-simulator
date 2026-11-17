package com.gezegen.model.terrain;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

public class TeslimRampasi extends Zemin {

    @Override
    public char semboluAl() {
        return 'H';
    }

    @Override
    public String adiniAl() {
        return "Teslim rampası";
    }

    @Override
    public boolean teslimNoktasiMi() {
        return true;
    }

    @Override
    public boolean girisiCozumle(Robot robot, SimulasyonBaglami baglam, int hedefX, int hedefY, int yatayYon, int dikeyYon) {
        if (!standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_TESLIM_RAMPASI)) {
            return false;
        }
        robot.teslimEdildiOlarakIsaretle();
        return false;
    }
}
