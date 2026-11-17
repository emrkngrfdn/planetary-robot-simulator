package com.gezegen.model.terrain;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

public class Engel extends Zemin {

    @Override
    public char semboluAl() {
        return 'X';
    }

    @Override
    public String adiniAl() {
        return "Engel";
    }

    @Override
    public boolean gecisiEngellerMi() {
        return true;
    }

    @Override
    public boolean girisiCozumle(Robot robot, SimulasyonBaglami baglam, int hedefX, int hedefY, int yatayYon, int dikeyYon) {
        return false;
    }
}
