package com.gezegen.model.terrain;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

public class TozFirtinasi extends Zemin {

    @Override
    public char semboluAl() {
        return 'T';
    }

    @Override
    public String adiniAl() {
        return "Toz fırtınası";
    }

    @Override
    public boolean girisiCozumle(Robot robot, SimulasyonBaglami baglam, int hedefX, int hedefY, int yatayYon, int dikeyYon) {
        Integer ozelMaliyet = robot.govdeyiAl().ozelZeminMaliyetiAl(semboluAl());
        if (ozelMaliyet != null) {
            return ozelMaliyet >= 0 && standartGecisDene(robot, hedefX, hedefY, ozelMaliyet);
        }
        if (robot.govdeyiAl().ucabilirMi()) {
            int maliyet = SimulasyonSabitleri.MALIYET_TOZ_UCABILEN;
            if (!robot.enerjiYeterliMi(maliyet)) {
                robot.enerjisizOlarakIsaretle();
                return false;
            }
            robot.enerjiHarca(maliyet);
            // Havalı robot savrulur, yerinde kalır ve komutun kalan adımları iptal olur.
            return false;
        }
        return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_TOZ_VARSAYILAN);
    }
}
