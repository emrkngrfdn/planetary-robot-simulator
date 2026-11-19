import com.gezegen.exception.GecersizGirdiIstisnasi;
import com.gezegen.io.HaritaOkuyucu;
import com.gezegen.io.KomutOkuyucu;
import com.gezegen.model.command.Komut;
import com.gezegen.simulation.SimulasyonYoneticisi;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class SimulasyonTesti {

    private static int basariliSayisi = 0;
    private static int basarisizSayisi = 0;

    public static void main(String[] argumanlar) throws Exception {
        Path geciciDizin = Files.createTempDirectory("gezegen-test");

        String ornekHaritaMetni = String.join("\n",
                "BOYUT 12 8",
                "ENERJI 20",
                "ROBOT 1 KIZAKLI",
                "ROBOT 2 PALETLI",
                "ROBOT 3 HAVALI",
                "ROBOT 4 SICRAYAN",
                "HARITA",
                "1.I.TTTT.IIH",
                "..IK.......H",
                "2.IK.IIX...H",
                "..I.K......H",
                "3...K..III.H",
                ".........T.H",
                "4.~~~~IIII.H",
                "..KKKK...T.H"
        );
        Path ornekHaritaYolu = geciciDizin.resolve("ornek_harita.txt");
        Files.writeString(ornekHaritaYolu, ornekHaritaMetni, StandardCharsets.UTF_8);

        // Test 1: ILERI 11 -> PDF'teki birebir çıktı
        String beklenenCikti1 = String.join(System.lineSeparator(),
                "ROBOT 1 KIZAKLI KONUM 11 0 YON E ENERJI 6 DURUM TESLIM",
                "ROBOT 2 PALETLI KONUM 6 2 YON E ENERJI 9 DURUM AKTIF",
                "ROBOT 3 HAVALI KONUM 11 4 YON E ENERJI 9 DURUM TESLIM",
                "ROBOT 4 SICRAYAN KONUM 1 6 YON E ENERJI 19 DURUM AKTIF",
                "TESLIM 2",
                "KALAN_ENERJI 43"
        );
        ciktiyiDogrula("PDF Test 1 (ILERI 11)", ornekHaritaYolu,
                komutDosyasiYaz(geciciDizin, "komut1.txt", "ILERI 11\n"), beklenenCikti1);

        // Test 2: ILERI 6, SAG, ILERI 2, SOL, ILERI 11 -> Teslim 3, Kalan enerji 33
        SimulasyonYoneticisi test2Simulasyonu = simulasyonuCalistir(ornekHaritaYolu,
                komutDosyasiYaz(geciciDizin, "komut2.txt", "ILERI 6\nSAG\nILERI 2\nSOL\nILERI 11\n"));
        esitligiDogrula("PDF Test 2 Teslim", 3, test2Simulasyonu.teslimEdilenSayisiniAl());
        esitligiDogrula("PDF Test 2 Kalan Enerji", 33, test2Simulasyonu.toplamKalanEnerjiyiAl());

        // Test 3: SOL, ILERI 1, SAG, ILERI 11 -> Teslim 4, Kalan enerji 26
        SimulasyonYoneticisi test3Simulasyonu = simulasyonuCalistir(ornekHaritaYolu,
                komutDosyasiYaz(geciciDizin, "komut3.txt", "SOL\nILERI 1\nSAG\nILERI 11\n"));
        esitligiDogrula("PDF Test 3 Teslim", 4, test3Simulasyonu.teslimEdilenSayisiniAl());
        esitligiDogrula("PDF Test 3 Kalan Enerji", 26, test3Simulasyonu.toplamKalanEnerjiyiAl());

        // Test 4: Özel gövde AMFIBI & özel zemin Çamur Deryası (C) + yorumlar ve boş satırlar
        String ozelHaritaMetni = String.join("\n",
                "# Yorum satiri",
                "",
                "BOYUT 6 3",
                "ENERJI 10",
                "ROBOT 1 AMFIBI",
                "ROBOT 2 HAVALI",
                "ROBOT 3 PALETLI",
                "HARITA",
                "1~~~.H",
                "2C...H",
                "3C...H"
        );
        Path ozelHaritaYolu = geciciDizin.resolve("ozel_harita.txt");
        Files.writeString(ozelHaritaYolu, ozelHaritaMetni, StandardCharsets.UTF_8);
        SimulasyonYoneticisi ozelSimulasyon = simulasyonuCalistir(ozelHaritaYolu,
                komutDosyasiYaz(geciciDizin, "komut4.txt", "# basla\nILERI 5 # tam yol\n"));
        esitligiDogrula("Özel Teslim", 3, ozelSimulasyon.teslimEdilenSayisiniAl());
        // R1 AMFIBI: 3x~ (3) + 1x. (1) + 1xH (1) = 5 harcandı -> 5 kaldı
        // R2 HAVALI: 1xC (1) + 3x. (3) + 1xH (1) = 5 harcandı -> 5 kaldı
        // R3 PALETLI: 1xC (3) + 3x. (3) + 1xH (1) = 7 harcandı -> 3 kaldı
        esitligiDogrula("Özel Kalan Enerji", 13, ozelSimulasyon.toplamKalanEnerjiyiAl());

        // Test 5: Toz fırtınası (HAVALI savrulur), Sıçrayan atlar, Enerjisiz kalma
        String sinirDurumHaritaMetni = String.join("\n",
                "BOYUT 6 3",
                "ENERJI 5",
                "ROBOT 1 HAVALI",
                "ROBOT 2 SICRAYAN",
                "ROBOT 3 PALETLI",
                "HARITA",
                "1T...H",
                "2K..KK",
                "3....H"
        );
        Path sinirDurumHaritaYolu = geciciDizin.resolve("sinir_durum_harita.txt");
        Files.writeString(sinirDurumHaritaYolu, sinirDurumHaritaMetni, StandardCharsets.UTF_8);
        Path sinirDurumKomutYolu = komutDosyasiYaz(geciciDizin, "komut5.txt", "ILERI 5\n");
        String beklenenSinirDurumCiktisi = String.join(System.lineSeparator(),
                "ROBOT 1 HAVALI KONUM 0 0 YON E ENERJI 4 DURUM AKTIF",
                "ROBOT 2 SICRAYAN KONUM 3 1 YON E ENERJI 2 DURUM AKTIF",
                "ROBOT 3 PALETLI KONUM 5 2 YON E ENERJI 0 DURUM TESLIM",
                "TESLIM 1",
                "KALAN_ENERJI 6"
        );
        ciktiyiDogrula("Sınır durumları (Toz savrulma + Sıçrama engel + Tam enerji teslim)",
                sinirDurumHaritaYolu, sinirDurumKomutYolu, beklenenSinirDurumCiktisi);

        // Test 6: Doğrulama hataları satır bilgisiyle GecersizGirdiIstisnasi fırlatmalı
        gecersizKomutHatasiniDogrula(geciciDizin, "hatali_komut1.txt", "ILERI 0\n");
        gecersizKomutHatasiniDogrula(geciciDizin, "hatali_komut2.txt", "BILINMEYEN\n");
        gecersizKomutHatasiniDogrula(geciciDizin, "hatali_komut3.txt", "SAG 1\n");
        gecersizKomutHatasiniDogrula(geciciDizin, "hatali_komut4.txt", "ILERI 100\n");
        gecersizHaritaHatasiniDogrula(geciciDizin, "hatali_harita1.txt", "BOYUT 3 1\nENERJI 5\nROBOT 1 PALETLI\nHARITA\n1?.\n");
        gecersizHaritaHatasiniDogrula(geciciDizin, "hatali_harita2.txt", "BOYUT 3 1\nENERJI 5\nROBOT 1 PALETLI\nHARITA\n11.\n");
        gecersizHaritaHatasiniDogrula(geciciDizin, "hatali_harita3.txt", "BOYUT 3 1\nENERJI -5\nROBOT 1 PALETLI\nHARITA\n1..\n");

        // Test 7: ENERJISIZ robot haritada kalıp arkadaki robotu engellemeli + Sıçrayan kayadan H'ye atlamalı
        String ekSinirHarita = String.join("\n",
                "BOYUT 5 2",
                "ENERJI 3",
                "ROBOT 1 PALETLI",
                "ROBOT 2 PALETLI",
                "ROBOT 3 SICRAYAN",
                "HARITA",
                "21..H",
                "3.KH."
        );
        Path ekSinirHaritaYolu = geciciDizin.resolve("ek_sinir_harita.txt");
        Files.writeString(ekSinirHaritaYolu, ekSinirHarita, StandardCharsets.UTF_8);
        String beklenenEkSinir = String.join(System.lineSeparator(),
                "ROBOT 1 PALETLI KONUM 3 0 YON E ENERJI 1 DURUM AKTIF",
                "ROBOT 2 PALETLI KONUM 2 0 YON E ENERJI 1 DURUM AKTIF",
                "ROBOT 3 SICRAYAN KONUM 3 1 YON E ENERJI 0 DURUM TESLIM",
                "TESLIM 1",
                "KALAN_ENERJI 2"
        );
        ciktiyiDogrula("Ek sınırlar (Çarpışma durdurma + Sıçrayan kayadan H'ye iniş)",
                ekSinirHaritaYolu, komutDosyasiYaz(geciciDizin, "komut6.txt", "ILERI 2\n"), beklenenEkSinir);

        // Test 8: ENERJISIZ kalan robot haritadan kalkmaz, sonraki komutları yürütmez
        String enerjisizHarita = String.join("\n",
                "BOYUT 5 1",
                "ENERJI 1",
                "ROBOT 1 PALETLI",
                "ROBOT 2 PALETLI",
                "HARITA",
                "21..H"
        );
        Path enerjisizHaritaYolu = geciciDizin.resolve("enerjisiz_harita.txt");
        Files.writeString(enerjisizHaritaYolu, enerjisizHarita, StandardCharsets.UTF_8);
        String beklenenEnerjisiz = String.join(System.lineSeparator(),
                "ROBOT 1 PALETLI KONUM 2 0 YON E ENERJI 0 DURUM ENERJISIZ",
                "ROBOT 2 PALETLI KONUM 1 0 YON S ENERJI 0 DURUM AKTIF",
                "TESLIM 0",
                "KALAN_ENERJI 0"
        );
        ciktiyiDogrula("Enerjisiz kalma + Haritada kalarak engelleme",
                enerjisizHaritaYolu, komutDosyasiYaz(geciciDizin, "komut7.txt", "ILERI 3\nSAG\nILERI 1\n"), beklenenEnerjisiz);

        System.out.println(String.format("Sonuç: %d başarılı, %d başarısız.", basariliSayisi, basarisizSayisi));
        if (basarisizSayisi > 0) {
            System.exit(1);
        }
    }

    private static Path komutDosyasiYaz(Path dizin, String dosyaAdi, String icerik) throws Exception {
        Path dosyaYolu = dizin.resolve(dosyaAdi);
        Files.writeString(dosyaYolu, icerik, StandardCharsets.UTF_8);
        return dosyaYolu;
    }

    private static SimulasyonYoneticisi simulasyonuCalistir(Path haritaYolu, Path komutYolu) throws Exception {
        HaritaOkuyucu.AyristirilmisHarita ayristirilmisHarita = new HaritaOkuyucu().ayristir(haritaYolu.toString());
        List<Komut> komutlar = new KomutOkuyucu().ayristir(komutYolu.toString());
        SimulasyonYoneticisi simulasyon = new SimulasyonYoneticisi(
                ayristirilmisHarita.haritayiAl(), ayristirilmisHarita.robotlariAl(), komutlar);
        simulasyon.calistir();
        return simulasyon;
    }

    private static void ciktiyiDogrula(String testAdi, Path haritaYolu, Path komutYolu, String beklenenCikti) throws Exception {
        SimulasyonYoneticisi simulasyon = simulasyonuCalistir(haritaYolu, komutYolu);
        String gercekCikti = simulasyon.ciktiyiBicimlendir();
        if (beklenenCikti.equals(gercekCikti)) {
            basariliSayisi++;
        } else {
            basarisizSayisi++;
            System.err.println("FAIL [" + testAdi + "]\nBeklenen:\n" + beklenenCikti + "\nGelen:\n" + gercekCikti);
        }
    }

    private static void esitligiDogrula(String testAdi, int beklenenDeger, int gercekDeger) {
        if (beklenenDeger == gercekDeger) {
            basariliSayisi++;
        } else {
            basarisizSayisi++;
            System.err.println("FAIL [" + testAdi + "] Beklenen=" + beklenenDeger + ", Gelen=" + gercekDeger);
        }
    }

    private static void gecersizKomutHatasiniDogrula(Path dizin, String dosyaAdi, String icerik) throws Exception {
        Path dosyaYolu = komutDosyasiYaz(dizin, dosyaAdi, icerik);
        try {
            new KomutOkuyucu().ayristir(dosyaYolu.toString());
            basarisizSayisi++;
            System.err.println("FAIL [GecersizKomut " + dosyaAdi + "] İstisna fırlatılmadı.");
        } catch (GecersizGirdiIstisnasi hata) {
            basariliSayisi++;
        }
    }

    private static void gecersizHaritaHatasiniDogrula(Path dizin, String dosyaAdi, String icerik) throws Exception {
        Path dosyaYolu = komutDosyasiYaz(dizin, dosyaAdi, icerik);
        try {
            new HaritaOkuyucu().ayristir(dosyaYolu.toString());
            basarisizSayisi++;
            System.err.println("FAIL [GecersizHarita " + dosyaAdi + "] İstisna fırlatılmadı.");
        } catch (GecersizGirdiIstisnasi hata) {
            basariliSayisi++;
        }
    }
}
