package com.gezegen.model.terrain;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

public class MetanGolu extends Zemin {

    @Override
    public char semboluAl() {
        return '~';
    }

    @Override
    public String adiniAl() {
        return "Metan gölü";
    }

    @Override
    public boolean inisiEngellerMi() {
        return true;
    }

    @Override
    public boolean girisiCozumle(Robot robot, SimulasyonBaglami baglam, int hedefX, int hedefY, int yatayYon, int dikeyYon) {
        Integer ozelMaliyet = robot.govdeyiAl().ozelZeminMaliyetiAl(semboluAl());
        if (ozelMaliyet != null) {
            return ozelMaliyet >= 0 && standartGecisDene(robot, hedefX, hedefY, ozelMaliyet);
        }
        if (robot.govdeyiAl().ucabilirMi() || robot.govdeyiAl().yuzebilirMi()) {
            return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_GOL_GECEBILEN);
        }
        return false;
    }
}
