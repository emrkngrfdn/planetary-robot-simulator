package com.gezegen.model.terrain;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Harita karakterine göre ilgili Terrain örneğini döndüren kayıt tabanlı fabrika.
 */
public final class TerrainFactory {

    private static final Map<Character, Terrain> REGISTRY;

    static {
        Map<Character, Terrain> map = new HashMap<>();
        register(map, new DuzZemin());
        register(map, new TozFirtinasi());
        register(map, new KraterliKaya());
        register(map, new MetanGolu());
        register(map, new BuzKabugu());
        register(map, new Engel());
        register(map, new TeslimRampasi());
        register(map, new LavAkintisi());
        REGISTRY = Collections.unmodifiableMap(map);
    }

    private TerrainFactory() {
    }

    private static void register(Map<Character, Terrain> map, Terrain terrain) {
        map.put(terrain.getSymbol(), terrain);
    }

    public static Terrain fromSymbol(char symbol) {
        return REGISTRY.get(symbol);
    }
}
