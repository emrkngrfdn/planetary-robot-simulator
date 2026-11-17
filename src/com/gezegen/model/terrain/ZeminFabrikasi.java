package com.gezegen.model.terrain;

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
        kaydet(new LavAkintisi());
    }

    private ZeminFabrikasi() {
    }

    public static void kaydet(Zemin zemin) {
        ZEMIN_KAYITLARI.put(zemin.semboluAl(), zemin);
    }

    public static Zemin semboldenAl(char sembol) {
        return ZEMIN_KAYITLARI.get(sembol);
    }

    public static Collection<Zemin> tumZeminleriAl() {
        return Collections.unmodifiableCollection(ZEMIN_KAYITLARI.values());
    }
}
