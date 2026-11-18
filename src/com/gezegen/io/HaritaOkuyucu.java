package com.gezegen.io;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.exception.GecersizGirdiIstisnasi;
import com.gezegen.model.Robot;
import com.gezegen.model.body.Govde;
import com.gezegen.model.body.GovdeFabrikasi;
import com.gezegen.model.terrain.Zemin;
import com.gezegen.model.terrain.ZeminFabrikasi;
import com.gezegen.simulation.IzgaraHarita;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * harita.txt dosyasını standart dosya sınıflarıyla okur ve tüm biçim/kural kontrollerini yapar.
 */
public class HaritaOkuyucu {

    public static class AyristirilmisHarita {
        private final IzgaraHarita harita;
        private final List<Robot> robotlar;

        public AyristirilmisHarita(IzgaraHarita harita, List<Robot> robotlar) {
            this.harita = harita;
            this.robotlar = robotlar;
        }

        public IzgaraHarita haritayiAl() {
            return harita;
        }

        public List<Robot> robotlariAl() {
            return robotlar;
        }
    }

    public AyristirilmisHarita ayristir(String dosyaYolu) throws IOException, GecersizGirdiIstisnasi {
        Integer genislik = null;
        Integer yukseklik = null;
        Integer baslangicEnerjisi = null;
        Map<Integer, Govde> tanimliGovdeler = new HashMap<>();
        Map<Integer, int[]> baslangicKonumlari = new HashMap<>();
        Zemin[][] zeminIzgarasi = null;
        boolean haritaOkunuyor = false;
        int haritaSatirIndeksi = 0;

        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosyaYolu), StandardCharsets.UTF_8))) {
            String hamSatir;
            int satirNumarasi = 0;
            while ((hamSatir = okuyucu.readLine()) != null) {
                satirNumarasi++;
                String temizSatir = hamSatir.trim();
                if (temizSatir.isEmpty() || temizSatir.startsWith("#")) {
                    continue;
                }

                if (!haritaOkunuyor) {
                    // HARITA satırına kadar olan başlık bilgilerini (BOYUT, ENERJI, ROBOT) ayrıştır
                    String[] parcalar = temizSatir.split("\\s+");
                    switch (parcalar[0]) {
                        case "BOYUT":
                            // Harita genişlik ve yüksekliğini (g y) ayrıştırır
                            if (genislik != null) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, "BOYUT satırı birden fazla kez tanımlanamaz.");
                            }
                            if (parcalar.length != 3) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, "BOYUT satırı 'BOYUT g y' biçiminde olmalıdır.");
                            }
                            genislik = pozitifTamSayiAyristir(parcalar[1], dosyaYolu, satirNumarasi, "Genişlik");
                            yukseklik = pozitifTamSayiAyristir(parcalar[2], dosyaYolu, satirNumarasi, "Yükseklik");
                            break;

                        case "ENERJI":
                            // Tüm robotların başlangıç enerjisini ayrıştırır
                            if (baslangicEnerjisi != null) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, "ENERJI satırı birden fazla kez tanımlanamaz.");
                            }
                            if (parcalar.length != 2) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, "ENERJI satırı 'ENERJI e' biçiminde olmalıdır.");
                            }
                            baslangicEnerjisi = negatifOlmayanTamSayiAyristir(parcalar[1], dosyaYolu, satirNumarasi, "Başlangıç enerjisi");
                            break;

                        case "ROBOT":
                            // Robot numarasını (1-9) ve gövde türünü (PALETLI, HAVALI vb.) ayrıştırır
                            if (parcalar.length != 3) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, "ROBOT satırı 'ROBOT n GOVDE' biçiminde olmalıdır.");
                            }
                            int robotNumarasi = tamSayiAyristir(parcalar[1], dosyaYolu, satirNumarasi, "Robot numarası");
                            if (robotNumarasi < SimulasyonSabitleri.EN_AZ_ROBOT_NO || robotNumarasi > SimulasyonSabitleri.EN_FAZLA_ROBOT_NO) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                                        String.format("Robot numarası %d ile %d arasında olmalıdır.",
                                                SimulasyonSabitleri.EN_AZ_ROBOT_NO, SimulasyonSabitleri.EN_FAZLA_ROBOT_NO));
                            }
                            if (tanimliGovdeler.containsKey(robotNumarasi)) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                                        "Tekrarlanan robot numarası: " + robotNumarasi);
                            }
                            Govde govde = GovdeFabrikasi.olustur(parcalar[2]);
                            if (govde == null) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                                        "Bilinmeyen robot gövde türü: " + parcalar[2]);
                            }
                            tanimliGovdeler.put(robotNumarasi, govde);
                            break;

                        case "HARITA":
                            // HARITA bölümüne geçmeden önce BOYUT, ENERJI ve ROBOT tanımlarının tamamlandığını doğrular
                            if (parcalar.length != 1) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, "HARITA satırı parametre almamalıdır.");
                            }
                            if (genislik == null || yukseklik == null) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, "HARITA öncesinde BOYUT tanımlanmalıdır.");
                            }
                            if (baslangicEnerjisi == null) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, "HARITA öncesinde ENERJI tanımlanmalıdır.");
                            }
                            if (tanimliGovdeler.isEmpty()) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, "HARITA öncesinde en az bir ROBOT tanımlanmalıdır.");
                            }
                            zeminIzgarasi = new Zemin[yukseklik][genislik];
                            haritaOkunuyor = true;
                            break;

                        default:
                            throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                                    "Geçersiz başlık satırı: " + parcalar[0]);
                    }
                } else {
                    // HARITA altındaki zemin ızgarası satırlarını ve robot başlangıç hücrelerini ayrıştır
                    if (haritaSatirIndeksi >= yukseklik) {
                        throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                                "Harita satır sayısı belirtilen yükseklikten (" + yukseklik + ") fazla.");
                    }
                    if (temizSatir.length() != genislik) {
                        throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                                String.format("Harita satır uzunluğu %d olmalı, ancak %d karakter bulundu.",
                                        genislik, temizSatir.length()));
                    }
                    for (int sutun = 0; sutun < genislik; sutun++) {
                        char karakter = temizSatir.charAt(sutun);
                        if (karakter >= '1' && karakter <= '9') {
                            // 1-9 rakamları ilgili robotun başlangıç hücresini gösterir; zemini düz (.) kabul edilir
                            int robotNumarasi = karakter - '0';
                            if (!tanimliGovdeler.containsKey(robotNumarasi)) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                                        "Haritada tanımlanmamış robot başlangıç hücresi: " + robotNumarasi);
                            }
                            if (baslangicKonumlari.containsKey(robotNumarasi)) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                                        "Haritada aynı robot numarası birden fazla kez yer alıyor: " + robotNumarasi);
                            }
                            baslangicKonumlari.put(robotNumarasi, new int[]{sutun, haritaSatirIndeksi});
                            zeminIzgarasi[haritaSatirIndeksi][sutun] = ZeminFabrikasi.semboldenAl('.');
                        } else {
                            // Zemin karakterini fabrikadan karşılık gelen Zemin nesnesine dönüştür
                            Zemin zemin = ZeminFabrikasi.semboldenAl(karakter);
                            if (zemin == null) {
                                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                                        "Harita dışı geçersiz karakter: '" + karakter + "'");
                            }
                            zeminIzgarasi[haritaSatirIndeksi][sutun] = zemin;
                        }
                    }
                    haritaSatirIndeksi++;
                }
            }

            // Dosya sonu bütünlük kontrolleri (HARITA var mı, satır sayısı tam mı, tüm robotlar haritada mı)
            if (!haritaOkunuyor) {
                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, "HARITA bölümü bulunamadı.");
            }
            if (haritaSatirIndeksi != yukseklik) {
                throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                        String.format("Harita satır sayısı %d olmalı, ancak %d satır okundu.", yukseklik, haritaSatirIndeksi));
            }
            for (Integer robotNumarasi : tanimliGovdeler.keySet()) {
                if (!baslangicKonumlari.containsKey(robotNumarasi)) {
                    throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi,
                            "Tanımlanan robotun haritada başlangıç hücresi bulunamadı: " + robotNumarasi);
                }
            }
        }

        List<Robot> robotListesi = new ArrayList<>();
        for (Map.Entry<Integer, Govde> kayit : tanimliGovdeler.entrySet()) {
            int robotNumarasi = kayit.getKey();
            int[] baslangicKonumu = baslangicKonumlari.get(robotNumarasi);
            robotListesi.add(new Robot(robotNumarasi, kayit.getValue(), baslangicKonumu[0], baslangicKonumu[1], baslangicEnerjisi));
        }
        robotListesi.sort(Comparator.comparingInt(Robot::numarayiAl));

        return new AyristirilmisHarita(new IzgaraHarita(genislik, yukseklik, zeminIzgarasi), robotListesi);
    }

    /**
     * Metin değerini tam sayıya çevirir; geçersizse satır numarasıyla istisna fırlatır.
     */
    private int tamSayiAyristir(String deger, String dosyaYolu, int satirNumarasi, String alanAdi) throws GecersizGirdiIstisnasi {
        try {
            return Integer.parseInt(deger);
        } catch (NumberFormatException hata) {
            throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, alanAdi + " geçerli bir tam sayı değil: " + deger);
        }
    }

    /**
     * Harita genişlik ve yüksekliği gibi 0'dan büyük olması gereken tam sayıları ayrıştırır.
     */
    private int pozitifTamSayiAyristir(String deger, String dosyaYolu, int satirNumarasi, String alanAdi) throws GecersizGirdiIstisnasi {
        int ayristirilan = tamSayiAyristir(deger, dosyaYolu, satirNumarasi, alanAdi);
        if (ayristirilan <= 0) {
            throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, alanAdi + " pozitif bir tam sayı olmalıdır: " + deger);
        }
        return ayristirilan;
    }

    /**
     * Başlangıç enerjisi gibi negatif olamayacak tam sayıları ayrıştırır.
     */
    private int negatifOlmayanTamSayiAyristir(String deger, String dosyaYolu, int satirNumarasi, String alanAdi) throws GecersizGirdiIstisnasi {
        int ayristirilan = tamSayiAyristir(deger, dosyaYolu, satirNumarasi, alanAdi);
        if (ayristirilan < 0) {
            throw new GecersizGirdiIstisnasi(dosyaYolu, satirNumarasi, alanAdi + " negatif olamaz: " + deger);
        }
        return ayristirilan;
    }
}
