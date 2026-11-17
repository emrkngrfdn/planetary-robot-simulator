package com.gezegen.exception;

/**
 * Harita veya komut dosyası okunurken karşılaşılan biçim veya kural hatalarını bildirir.
 */
public class GecersizGirdiIstisnasi extends Exception {

    private final String dosyaAdi;
    private final int satirNumarasi;

    public GecersizGirdiIstisnasi(String dosyaAdi, int satirNumarasi, String neden) {
        super(String.format("Hata [%s, satır %d]: %s", dosyaAdi, satirNumarasi, neden));
        this.dosyaAdi = dosyaAdi;
        this.satirNumarasi = satirNumarasi;
    }

    public String dosyaAdiniAl() {
        return dosyaAdi;
    }

    public int satirNumarasiniAl() {
        return satirNumarasi;
    }
}
