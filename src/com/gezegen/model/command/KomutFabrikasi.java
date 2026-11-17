package com.gezegen.model.command;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.exception.GecersizGirdiIstisnasi;

/**
 * Metin satırından Komut nesnesi üretir ve biçim doğrulaması yapar.
 */
public final class KomutFabrikasi {

    private KomutFabrikasi() {
    }

    public static Komut ayristir(String hamSatir, String dosyaAdi, int satirNumarasi) throws GecersizGirdiIstisnasi {
        String[] parcalar = hamSatir.trim().split("\\s+");
        if (parcalar.length == 0 || parcalar[0].isEmpty()) {
            throw new GecersizGirdiIstisnasi(dosyaAdi, satirNumarasi, "Boş komut satırı.");
        }

        String komutAdi = parcalar[0];
        switch (komutAdi) {
            case "ILERI":
                if (parcalar.length != 2) {
                    throw new GecersizGirdiIstisnasi(dosyaAdi, satirNumarasi,
                            "ILERI komutu tam olarak bir adım sayısı almalıdır.");
                }
                int adimSayisi;
                try {
                    adimSayisi = Integer.parseInt(parcalar[1]);
                } catch (NumberFormatException hata) {
                    throw new GecersizGirdiIstisnasi(dosyaAdi, satirNumarasi,
                            "ILERI adım sayısı geçerli bir tam sayı değil: " + parcalar[1]);
                }
                if (adimSayisi < SimulasyonSabitleri.EN_AZ_ILERI_ADIM
                        || adimSayisi > SimulasyonSabitleri.EN_FAZLA_ILERI_ADIM) {
                    throw new GecersizGirdiIstisnasi(dosyaAdi, satirNumarasi,
                            String.format("ILERI adım sayısı %d ile %d arasında olmalıdır (verilen: %d).",
                                    SimulasyonSabitleri.EN_AZ_ILERI_ADIM,
                                    SimulasyonSabitleri.EN_FAZLA_ILERI_ADIM,
                                    adimSayisi));
                }
                return new IleriGitKomutu(adimSayisi);

            case "SAG":
                if (parcalar.length != 1) {
                    throw new GecersizGirdiIstisnasi(dosyaAdi, satirNumarasi,
                            "SAG komutu parametre almamalıdır.");
                }
                return new SagaDonKomutu();

            case "SOL":
                if (parcalar.length != 1) {
                    throw new GecersizGirdiIstisnasi(dosyaAdi, satirNumarasi,
                            "SOL komutu parametre almamalıdır.");
                }
                return new SolaDonKomutu();

            default:
                throw new GecersizGirdiIstisnasi(dosyaAdi, satirNumarasi,
                        "Bilinmeyen komut: " + komutAdi);
        }
    }
}
