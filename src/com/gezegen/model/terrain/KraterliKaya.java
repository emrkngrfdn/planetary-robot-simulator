package com.gezegen.model.terrain;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

public class KraterliKaya extends Zemin {

    @Override
    public char semboluAl() {
        return 'K';
    }

    @Override
    public String adiniAl() {
        return "Kraterli kaya";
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
            return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_KAYA_UCABILEN);
        }
        if (robot.govdeyiAl().atlayabilirMi()) {
            int inisX = hedefX + yatayYon;
            int inisY = hedefY + dikeyYon;
            if (!baglam.sinirlarIcindeMi(inisX, inisY)
                    || baglam.hucreDoluMu(inisX, inisY)
                    || baglam.zeminiAl(inisX, inisY).inisiEngellerMi()) {
                return false;
            }
            int maliyet = SimulasyonSabitleri.MALIYET_KAYA_ATLAYABILEN;
            if (!robot.enerjiYeterliMi(maliyet)) {
                robot.enerjisizOlarakIsaretle();
                return false;
            }
            robot.enerjiHarca(maliyet);
            robot.konumaGit(inisX, inisY);
            if (baglam.zeminiAl(inisX, inisY).teslimNoktasiMi()) {
                robot.teslimEdildiOlarakIsaretle();
                return false;
            }
            return true;
        }
        return standartGecisDene(robot, hedefX, hedefY, SimulasyonSabitleri.MALIYET_KAYA_VARSAYILAN);
    }
}
