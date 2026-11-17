package com.gezegen.model.terrain;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Harita karakterine göre ilgili Zemin örneğini döndüren kayıt tabanlı fabrika.
 */
public final class ZeminFabrikasi {

    private static final Map<Character, Zemin> ZEMIN_KAYITLARI;

    static {
        Map<Character, Zemin> harita = new HashMap<>();
        kaydet(harita, new DuzZemin());
        kaydet(harita, new TozFirtinasi());
        kaydet(harita, new KraterliKaya());
        kaydet(harita, new MetanGolu());
        kaydet(harita, new BuzKabugu());
        kaydet(harita, new Engel());
        kaydet(harita, new TeslimRampasi());
        kaydet(harita, new LavAkintisi());
        ZEMIN_KAYITLARI = Collections.unmodifiableMap(harita);
    }

    private ZeminFabrikasi() {
    }

    private static void kaydet(Map<Character, Zemin> harita, Zemin zemin) {
        harita.put(zemin.semboluAl(), zemin);
    }

    public static Zemin semboldenAl(char sembol) {
        return ZEMIN_KAYITLARI.get(sembol);
    }
}
