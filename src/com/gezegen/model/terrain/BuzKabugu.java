package com.gezegen.model.terrain;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

public class BuzKabugu extends Zemin {

    @Override
    public char semboluAl() {
        return 'I';
    }

    @Override
    public String adiniAl() {
        return "Buz kabuğu";
    }

    @Override
    public boolean kayganZeminMi() {
        return true;
    }

    @Override
    public boolean girisiCozumle(Robot robot, SimulasyonBaglami baglam, int hedefX, int hedefY, int yatayYon, int dikeyYon) {
        Integer ozelMaliyet = robot.govdeyiAl().ozelZeminMaliyetiAl(semboluAl());
        if (ozelMaliyet != null) {
            return ozelMaliyet >= 0 && standartGecisDene(robot, hedefX, hedefY, ozelMaliyet);
        }
        if (robot.govdeyiAl().ucabilirMi()) {
            return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_BUZ_UCABILEN);
        }
        if (robot.govdeyiAl().kayabilirMi()) {
            return kayganGecisDene(robot, baglam, hedefX, hedefY, yatayYon, dikeyYon,
                    SimulasyonSabitleri.MALIYET_BUZ_KAYABILEN);
        }
        return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_BUZ_VARSAYILAN);
    }
}
