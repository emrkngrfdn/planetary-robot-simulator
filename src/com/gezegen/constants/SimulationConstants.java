package com.gezegen.constants;

/**
 * Simülasyon boyunca kullanılan tüm enerji maliyetlerini ve sınır sabitlerini tek merkezde tutar.
 */
public final class SimulationConstants {

    private SimulationConstants() {
    }

    // Düz zemin ve teslim rampası maliyetleri
    public static final int COST_FLAT = 1;
    public static final int COST_DELIVERY = 1;

    // Toz fırtınası maliyetleri
    public static final int COST_DUST_DEFAULT = 2;
    public static final int COST_DUST_FLYING = 1;

    // Kraterli kaya maliyetleri
    public static final int COST_ROCK_DEFAULT = 3;
    public static final int COST_ROCK_JUMPING = 2;
    public static final int COST_ROCK_FLYING = 1;

    // Metan gölü maliyetleri
    public static final int COST_LAKE_PASSABLE = 1;

    // Buz kabuğu maliyetleri
    public static final int COST_ICE_DEFAULT = 2;
    public static final int COST_ICE_FLYING = 1;
    public static final int COST_ICE_SLIDING = 1;

    // Özel zemin: Lav akıntısı maliyetleri
    public static final int COST_LAVA_DEFAULT = 3;
    public static final int COST_LAVA_FLYING = 1;

    // Girdi doğrulama sınırları
    public static final int MIN_ROBOT_ID = 1;
    public static final int MAX_ROBOT_ID = 9;
    public static final int MIN_FORWARD_STEPS = 1;
    public static final int MAX_FORWARD_STEPS = 99;
}
