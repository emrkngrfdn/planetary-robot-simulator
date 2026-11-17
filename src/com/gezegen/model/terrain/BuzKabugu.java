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
            int maliyet = SimulasyonSabitleri.MALIYET_BUZ_KAYABILEN;
            if (!robot.enerjiYeterliMi(maliyet)) {
                robot.enerjisizOlarakIsaretle();
                return false;
            }
            robot.enerjiHarca(maliyet);

            int gecerliX = hedefX;
            int gecerliY = hedefY;
            while (true) {
                int sonrakiX = gecerliX + yatayYon;
                int sonrakiY = gecerliY + dikeyYon;
                if (!baglam.sinirlarIcindeMi(sonrakiX, sonrakiY)
                        || baglam.hucreDoluMu(sonrakiX, sonrakiY)
                        || !baglam.zeminiAl(sonrakiX, sonrakiY).kayganZeminMi()) {
                    break;
                }
                gecerliX = sonrakiX;
                gecerliY = sonrakiY;
            }
            robot.konumaGit(gecerliX, gecerliY);
            return true;
        }
        return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_BUZ_VARSAYILAN);
    }
}
