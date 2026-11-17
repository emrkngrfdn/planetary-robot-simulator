package com.gezegen.model.terrain;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

/**
 * Haritadaki her hücrenin zemin türünü ve giriş kurallarını tanımlayan soyut üst sınıf.
 */
public abstract class Zemin {

    public abstract char semboluAl();

    public abstract String adiniAl();

    public boolean gecisiEngellerMi() {
        return false;
    }

    public boolean inisiEngellerMi() {
        return gecisiEngellerMi();
    }

    public boolean kayganZeminMi() {
        return false;
    }

    public boolean teslimNoktasiMi() {
        return false;
    }

    /**
     * Robotun (hedefX, hedefY) hücresine (yatayYon, dikeyYon) yönünde girme girişimini çözümler.
     *
     * @return Komutun kalan adımlarına devam edilip edilmeyeceği
     */
    public abstract boolean girisiCozumle(Robot robot, SimulasyonBaglami baglam, int hedefX, int hedefY, int yatayYon, int dikeyYon);

    protected boolean standartGecisDene(Robot robot, int hedefX, int hedefY, int maliyet) {
        if (!robot.enerjiYeterliMi(maliyet)) {
            robot.enerjisizOlarakIsaretle();
            return false;
        }
        robot.enerjiHarca(maliyet);
        robot.konumaGit(hedefX, hedefY);
        return true;
    }
}
