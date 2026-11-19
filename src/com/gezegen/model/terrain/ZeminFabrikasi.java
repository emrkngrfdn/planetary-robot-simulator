package com.gezegen.model.terrain;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Harita karakterine göre ilgili Zemin örneğini döndüren kayıt tabanlı fabrika.
 */
public final class ZeminFabrikasi {

    private static final Map<Character, Zemin> ZEMIN_KAYITLARI = new LinkedHashMap<>();

    static {
        kaydet(new DuzZemin());
        kaydet(new TozFirtinasi());
        kaydet(new KraterliKaya());
        kaydet(new MetanGolu());
        kaydet(new BuzKabugu());
        kaydet(new Engel());
        kaydet(new TeslimRampasi());
        kaydet(new CamurDeryasi());
    }

    private ZeminFabrikasi() {
    }

    public static void kaydet(Zemin zemin) {
        ZEMIN_KAYITLARI.put(zemin.semboluAl(), zemin);
    }

    /**
     * Yeni bir .java sınıfı açmadan tek satırda kolayca zemin türü ekler.
     * Örnek: kolayEkle('B', "Bataklık", 3, 1, true);
     */
    public static void kolayEkle(
            char sembol,
            String ad,
            int normalMaliyet,
            int ucabilenMaliyet,
            boolean inisiEngeller) {
        kaydet(new Zemin() {
            @Override public char semboluAl() { return sembol; }
            @Override public String adiniAl() { return ad; }
            @Override public boolean inisiEngellerMi() { return inisiEngeller; }

            @Override
            public boolean girisiCozumle(Robot robot, SimulasyonBaglami baglam, int hedefX, int hedefY, int yatayYon, int dikeyYon) {
                Integer ozelMaliyet = robot.govdeyiAl().ozelZeminMaliyetiAl(sembol);
                if (ozelMaliyet != null) {
                    return ozelMaliyet >= 0 && standartGecisDene(robot, hedefX, hedefY, ozelMaliyet);
                }
                int maliyet = robot.govdeyiAl().ucabilirMi() ? ucabilenMaliyet : normalMaliyet;
                return standartGecisDene(robot, hedefX, hedefY, maliyet);
            }
        });
    }

    public static Zemin semboldenAl(char sembol) {
        return ZEMIN_KAYITLARI.get(sembol);
    }

    public static Collection<Zemin> tumZeminleriAl() {
        return Collections.unmodifiableCollection(ZEMIN_KAYITLARI.values());
    }
}
