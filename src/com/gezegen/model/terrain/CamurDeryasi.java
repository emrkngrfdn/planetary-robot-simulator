package com.gezegen.model.terrain;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

/**
 * Özel zemin: Çamur deryası. Uçabilen veya yüzebilen robotlar 1 enerjiyle geçer; diğer gövdeler 3 enerji öder.
 */
public class CamurDeryasi extends Zemin {

    @Override
    public char semboluAl() {
        return 'C';
    }

    @Override
    public String adiniAl() {
        return "Çamur deryası";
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
            return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_CAMUR_AVANTAJLI);
        }
        return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_CAMUR_VARSAYILAN);
    }
}
