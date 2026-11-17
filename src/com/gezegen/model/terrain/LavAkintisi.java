package com.gezegen.model.terrain;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

/**
 * Özel zemin: Lav akıntısı. Havalı robotlar 1 enerjiyle üzerinden uçabilir; diğer gövdeler 3 enerji öder.
 */
public class LavAkintisi extends Zemin {

    @Override
    public char semboluAl() {
        return 'L';
    }

    @Override
    public String adiniAl() {
        return "Lav akıntısı";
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
        if (robot.govdeyiAl().ucabilirMi()) {
            return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_LAV_UCABILEN);
        }
        return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_LAV_VARSAYILAN);
    }
}
