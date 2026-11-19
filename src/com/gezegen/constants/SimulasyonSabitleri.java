package com.gezegen.constants;

/**
 * Simülasyon boyunca kullanılan tüm enerji maliyetlerini ve sınır sabitlerini
 * tek merkezde tutar.
 */
public final class SimulasyonSabitleri {

    private SimulasyonSabitleri() {
    }

    // Düz zemin ve teslim rampası maliyetleri
    public static final int MALIYET_DUZ_ZEMIN = 1;
    public static final int MALIYET_TESLIM_RAMPASI = 1;

    // Toz fırtınası maliyetleri
    public static final int MALIYET_TOZ_VARSAYILAN = 2;
    public static final int MALIYET_TOZ_UCABILEN = 1;

    // Kraterli kaya maliyetleri
    public static final int MALIYET_KAYA_VARSAYILAN = 3;
    public static final int MALIYET_KAYA_ATLAYABILEN = 2;
    public static final int MALIYET_KAYA_UCABILEN = 1;

    // Metan gölü maliyetleri
    public static final int MALIYET_GOL_GECEBILEN = 1;

    // Buz kabuğu maliyetleri
    public static final int MALIYET_BUZ_VARSAYILAN = 2;
    public static final int MALIYET_BUZ_UCABILEN = 1;
    public static final int MALIYET_BUZ_KAYABILEN = 1;

    // Özel zemin: Çamur deryası maliyetleri
    public static final int MALIYET_CAMUR_VARSAYILAN = 3;
    public static final int MALIYET_CAMUR_AVANTAJLI = 1;

    // Girdi doğrulama sınırları
    public static final int EN_AZ_ROBOT_NO = 1;
    public static final int EN_FAZLA_ROBOT_NO = 9;
    public static final int EN_AZ_ILERI_ADIM = 1;
    public static final int EN_FAZLA_ILERI_ADIM = 99;
}
