package com.gezegen.model.terrain;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

public class DuzZemin extends Zemin {

    @Override
    public char semboluAl() {
        return '.';
    }

    @Override
    public String adiniAl() {
        return "Düz zemin";
    }

    @Override
    public boolean girisiCozumle(Robot robot, SimulasyonBaglami baglam, int hedefX, int hedefY, int yatayYon, int dikeyYon) {
        return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_DUZ_ZEMIN);
    }
}
