package com.gezegen.io;

import com.gezegen.exception.GecersizGirdiIstisnasi;
import com.gezegen.model.command.Komut;
import com.gezegen.model.command.KomutFabrikasi;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * komutlar.txt dosyasını standart dosya sınıflarıyla okur ve Komut listesi üretir.
 */
public class KomutOkuyucu {

    public List<Komut> ayristir(String dosyaYolu) throws IOException, GecersizGirdiIstisnasi {
        List<Komut> komutListesi = new ArrayList<>();
        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosyaYolu), StandardCharsets.UTF_8))) {
            String hamSatir;
            int satirNumarasi = 0;
            while ((hamSatir = okuyucu.readLine()) != null) {
                satirNumarasi++;
                int yorumIndeksi = hamSatir.indexOf('#');
                String temizSatir = (yorumIndeksi >= 0 ? hamSatir.substring(0, yorumIndeksi) : hamSatir).trim();
                if (temizSatir.isEmpty()) {
                    continue;
                }
                komutListesi.add(KomutFabrikasi.ayristir(temizSatir, dosyaYolu, satirNumarasi));
            }
        }
        return komutListesi;
    }
}
