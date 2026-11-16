package com.gezegen.model.body;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Gövde türü adına göre ilgili Body alt sınıfını üreten kayıt tabanlı fabrika.
 */
public final class BodyFactory {

    private static final Map<String, Supplier<Body>> REGISTRY;

    static {
        Map<String, Supplier<Body>> map = new HashMap<>();
        map.put("PALETLI", PaletliBody::new);
        map.put("SICRAYAN", SicrayanBody::new);
        map.put("HAVALI", HavaliBody::new);
        map.put("KIZAKLI", KizakliBody::new);
        map.put("YUZEN", YuzenBody::new);
        REGISTRY = Collections.unmodifiableMap(map);
    }

    private BodyFactory() {
    }

    public static Body create(String typeName) {
        Supplier<Body> supplier = REGISTRY.get(typeName);
        return supplier == null ? null : supplier.get();
    }
}
