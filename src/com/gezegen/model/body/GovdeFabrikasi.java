package com.gezegen.model.body;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Gövde türü adına göre ilgili Govde alt sınıfını üreten kayıt tabanlı fabrika.
 */
public final class GovdeFabrikasi {

    private static final Map<String, Supplier<Govde>> GOVDE_KAYITLARI = new LinkedHashMap<>();

    static {
        GOVDE_KAYITLARI.put("PALETLI", PaletliGovde::new);
        GOVDE_KAYITLARI.put("SICRAYAN", SicrayanGovde::new);
        GOVDE_KAYITLARI.put("HAVALI", HavaliGovde::new);
        GOVDE_KAYITLARI.put("KIZAKLI", KizakliGovde::new);
        GOVDE_KAYITLARI.put("YUZEN", YuzenGovde::new);
    }

    private GovdeFabrikasi() {
    }

    public static void kaydet(String turAdi, Supplier<Govde> uretici) {
        GOVDE_KAYITLARI.put(turAdi, uretici);
    }

    public static Govde olustur(String turAdi) {
        Supplier<Govde> uretici = GOVDE_KAYITLARI.get(turAdi);
        return uretici == null ? null : uretici.get();
    }

    public static Set<String> kayitliTurleriAl() {
        return Collections.unmodifiableSet(GOVDE_KAYITLARI.keySet());
    }
}
