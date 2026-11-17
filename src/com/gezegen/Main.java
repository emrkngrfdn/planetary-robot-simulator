package com.gezegen;

import com.gezegen.exception.GecersizGirdiIstisnasi;
import com.gezegen.io.HaritaOkuyucu;
import com.gezegen.io.KomutOkuyucu;
import com.gezegen.model.command.Komut;
import com.gezegen.simulation.SimulasyonYoneticisi;
import com.gezegen.ui.SimulasyonPenceresi;

import javax.swing.SwingUtilities;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Program giriş noktası.
 * Komut satırından <harita.txt> <komutlar.txt> verildiğinde sonucu standart çıktıya yazar.
 * "--gui" bayrağı ile veya argümansız çalıştırıldığında görsel arayüzü açar.
 */
public class Main {

    public static void main(String[] argumanlar) {
        boolean arayuzModu = false;
        String haritaDosyaYolu;
        String komutDosyaYolu;

        if (argumanlar.length == 2) {
            haritaDosyaYolu = argumanlar[0];
            komutDosyaYolu = argumanlar[1];
        } else if (argumanlar.length == 3 && "--gui".equals(argumanlar[0])) {
            arayuzModu = true;
            haritaDosyaYolu = argumanlar[1];
            komutDosyaYolu = argumanlar[2];
        } else if (argumanlar.length == 0) {
            arayuzModu = true;
            haritaDosyaYolu = "harita.txt";
            komutDosyaYolu = "komutlar.txt";
            if (!new File(haritaDosyaYolu).exists() || !new File(komutDosyaYolu).exists()) {
                System.err.println("Kullanım: java com.gezegen.Main <harita.txt> <komutlar.txt>");
                System.err.println("Arayüz için: java com.gezegen.Main --gui <harita.txt> <komutlar.txt>");
                System.exit(1);
                return;
            }
        } else {
            System.err.println("Kullanım: java com.gezegen.Main <harita.txt> <komutlar.txt>");
            System.err.println("Arayüz için: java com.gezegen.Main --gui <harita.txt> <komutlar.txt>");
            System.exit(1);
            return;
        }

        try {
            HaritaOkuyucu.AyristirilmisHarita ayristirilmisHarita = new HaritaOkuyucu().ayristir(haritaDosyaYolu);
            List<Komut> komutlar = new KomutOkuyucu().ayristir(komutDosyaYolu);

            SimulasyonYoneticisi simulasyon = new SimulasyonYoneticisi(
                    ayristirilmisHarita.haritayiAl(), ayristirilmisHarita.robotlariAl(), komutlar);
            simulasyon.calistir();

            System.out.println(simulasyon.ciktiyiBicimlendir());

            if (arayuzModu) {
                SwingUtilities.invokeLater(() -> {
                    SimulasyonPenceresi pencere = new SimulasyonPenceresi(simulasyon);
                    pencere.setVisible(true);
                });
            }
        } catch (GecersizGirdiIstisnasi hata) {
            System.err.println(hata.getMessage());
            System.exit(1);
        } catch (IOException hata) {
            System.err.println("Dosya okuma hatası: " + hata.getMessage());
            System.exit(1);
        }
    }
}
