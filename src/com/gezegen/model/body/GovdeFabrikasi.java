package com.gezegen.model.body;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Gövde türü adına göre ilgili Govde alt sınıfını üreten kayıt tabanlı fabrika.
 */
public final class GovdeFabrikasi {

    private static final Map<String, Supplier<Govde>> GOVDE_KAYITLARI;

    static {
        Map<String, Supplier<Govde>> harita = new HashMap<>();
        harita.put("PALETLI", PaletliGovde::new);
        harita.put("SICRAYAN", SicrayanGovde::new);
        harita.put("HAVALI", HavaliGovde::new);
        harita.put("KIZAKLI", KizakliGovde::new);
        harita.put("YUZEN", YuzenGovde::new);
        GOVDE_KAYITLARI = Collections.unmodifiableMap(harita);
    }

    private GovdeFabrikasi() {
    }

    public static Govde olustur(String turAdi) {
        Supplier<Govde> uretici = GOVDE_KAYITLARI.get(turAdi);
        return uretici == null ? null : uretici.get();
    }
}
