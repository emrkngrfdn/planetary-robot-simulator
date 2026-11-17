package com.gezegen.ui;

import com.gezegen.exception.GecersizGirdiIstisnasi;
import com.gezegen.io.HaritaOkuyucu;
import com.gezegen.io.KomutOkuyucu;
import com.gezegen.model.RobotDurumu;
import com.gezegen.model.Yon;
import com.gezegen.model.command.Komut;
import com.gezegen.model.terrain.Zemin;
import com.gezegen.simulation.IzgaraHarita;
import com.gezegen.simulation.SimulasyonAdimKaydi;
import com.gezegen.simulation.SimulasyonYoneticisi;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.GeneralPath;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Gezegen Postacıları simülasyonu için açık temalı, üç sütunlu görev kontrol arayüzü.
 */
public class SimulasyonPenceresi extends JFrame {

    // Açık görev kontrol renk paleti
    private static final Color ARKA_PLAN_ACIK = new Color(241, 245, 249);
    private static final Color KART_ARKA_PLAN = Color.WHITE;
    private static final Color IKINCIL_YUZEY = new Color(248, 250, 252);
    private static final Color KENARLIK_RENGI = new Color(203, 213, 225);
    private static final Color ANA_METIN_RENGI = new Color(15, 23, 42);
    private static final Color IKINCIL_METIN_RENGI = new Color(100, 116, 139);
    private static final Color VURGU_MAVI = new Color(37, 99, 235);
    private static final Color VURGU_MAVI_ACIK = new Color(219, 234, 254);
    private static final Color VURGU_YESIL = new Color(5, 150, 105);
    private static final Color VURGU_YESIL_ACIK = new Color(209, 250, 229);
    private static final Color VURGU_KIRMIZI = new Color(220, 38, 38);
    private static final Color VURGU_KIRMIZI_ACIK = new Color(254, 226, 226);

    private static final Color[] ROBOT_RENKLERI = {
            new Color(219, 39, 119),  // R1 Fuşya
            new Color(37, 99, 235),   // R2 Kobalt Mavi
            new Color(13, 148, 136),  // R3 Zümrüt Turkuaz
            new Color(217, 119, 6),   // R4 Kehribar
            new Color(124, 58, 237),  // R5 Mor
            new Color(220, 38, 38),   // R6 Kırmızı
            new Color(101, 163, 13),  // R7 Fıstık Yeşili
            new Color(2, 132, 199),   // R8 Gök Mavisi
            new Color(180, 83, 9)     // R9 Bakır
    };

    private SimulasyonYoneticisi simulasyon;
    private List<SimulasyonAdimKaydi> adimKayitlari;
    private int gecerliKareIndeksi = 0;
    private int baslangicEnerjisi = 1;

    private HaritaPaneli haritaPaneli;
    private JLabel kareSayacEtiketi;
    private JLabel teslimSayisiEtiketi;
    private JLabel toplamEnerjiEtiketi;
    private JLabel olayAciklamaEtiketi;
    private JPanel komutListesiPaneli;
    private JPanel robotlarListesiPaneli;
    private JButton oynatDuraklatButonu;
    private JSlider hizKaydiricisi;
    private Timer oynatmaZamanlayicisi;

    public SimulasyonPenceresi(SimulasyonYoneticisi simulasyon) {
        this.simulasyon = simulasyon;
        this.adimKayitlari = simulasyon.adimKayitlariniAl();
        this.baslangicEnerjisi = baslangicEnerjisiniHesapla();
        arayuzuHazirla();
        gorunumuYenile();
    }

    private int baslangicEnerjisiniHesapla() {
        if (adimKayitlari.isEmpty() || adimKayitlari.get(0).robotDurumlariniAl().isEmpty()) {
            return 1;
        }
        return Math.max(1, adimKayitlari.get(0).robotDurumlariniAl().get(0).enerjiyiAl());
    }

    private void arayuzuHazirla() {
        setTitle("Gezegen Postacıları — Görev Kontrol Merkezi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(ARKA_PLAN_ACIK);
        setLayout(new BorderLayout(12, 12));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(14, 16, 14, 16));

        add(ustKontrolCubugunuOlustur(), BorderLayout.NORTH);
        add(solTelemetriPaneliniOlustur(), BorderLayout.WEST);
        add(merkezHaritaPaneliniOlustur(), BorderLayout.CENTER);
        add(altOynatmaVeRehberPaneliniOlustur(), BorderLayout.SOUTH);

        oynatmaZamanlayicisi = new Timer(350, olay -> birAdimIlerleVeyaDur());

        setMinimumSize(new Dimension(1180, 760));
        setLocationRelativeTo(null);
    }

    private JPanel ustKontrolCubugunuOlustur() {
        JPanel ustKart = new JPanel(new BorderLayout(16, 0));
        ustKart.setBackground(KART_ARKA_PLAN);
        ustKart.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK_RENGI, 1, true),
                new EmptyBorder(12, 16, 12, 16)));

        JPanel baslikBolumu = new JPanel();
        baslikBolumu.setLayout(new BoxLayout(baslikBolumu, BoxLayout.Y_AXIS));
        baslikBolumu.setBackground(KART_ARKA_PLAN);

        JLabel baslik = new JLabel("Gezegen Postacıları • Görev Kontrol");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 20));
        baslik.setForeground(ANA_METIN_RENGI);

        JLabel altBaslik = new JLabel("Çok biçimli robot gövdeleri ve zemin simülasyonu");
        altBaslik.setFont(new Font("SansSerif", Font.PLAIN, 12));
        altBaslik.setForeground(IKINCIL_METIN_RENGI);

        baslikBolumu.add(baslik);
        baslikBolumu.add(Box.createVerticalStrut(2));
        baslikBolumu.add(altBaslik);

        JPanel sagBilgiVeButon = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sagBilgiVeButon.setBackground(KART_ARKA_PLAN);

        teslimSayisiEtiketi = new JLabel();
        toplamEnerjiEtiketi = new JLabel();
        kareSayacEtiketi = new JLabel();

        sagBilgiVeButon.add(ozetRozetiOlustur("TESLİM", teslimSayisiEtiketi, VURGU_YESIL_ACIK, VURGU_YESIL));
        sagBilgiVeButon.add(ozetRozetiOlustur("KALAN ENERJİ", toplamEnerjiEtiketi, VURGU_MAVI_ACIK, VURGU_MAVI));
        sagBilgiVeButon.add(ozetRozetiOlustur("ADIM", kareSayacEtiketi, IKINCIL_YUZEY, ANA_METIN_RENGI));

        JButton dosyaSecButonu = bicimliButonOlustur("Dosya Aç", VURGU_MAVI, Color.WHITE, VURGU_MAVI);
        dosyaSecButonu.addActionListener(olay -> dosyalariSecVeYenidenYukle());
        sagBilgiVeButon.add(dosyaSecButonu);

        ustKart.add(baslikBolumu, BorderLayout.WEST);
        ustKart.add(sagBilgiVeButon, BorderLayout.EAST);
        return ustKart;
    }

    private JPanel ozetRozetiOlustur(String etiketBasligi, JLabel degerEtiketi, Color arkaPlan, Color vurguRengi) {
        JPanel rozet = new JPanel();
        rozet.setLayout(new BoxLayout(rozet, BoxLayout.Y_AXIS));
        rozet.setBackground(arkaPlan);
        rozet.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK_RENGI, 1, true),
                new EmptyBorder(5, 12, 5, 12)));

        JLabel baslik = new JLabel(etiketBasligi);
        baslik.setFont(new Font("SansSerif", Font.BOLD, 9));
        baslik.setForeground(IKINCIL_METIN_RENGI);

        degerEtiketi.setFont(new Font("SansSerif", Font.BOLD, 14));
        degerEtiketi.setForeground(vurguRengi);

        rozet.add(baslik);
        rozet.add(degerEtiketi);
        return rozet;
    }

    private JPanel solTelemetriPaneliniOlustur() {
        JPanel solPanel = new JPanel(new BorderLayout(0, 12));
        solPanel.setBackground(ARKA_PLAN_ACIK);
        solPanel.setPreferredSize(new Dimension(310, 0));

        // Üst kart: Robotlar
        JPanel robotlarKarti = new JPanel(new BorderLayout(0, 8));
        robotlarKarti.setBackground(KART_ARKA_PLAN);
        robotlarKarti.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK_RENGI, 1, true),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel robotlarBasligi = new JLabel("Robot Telemetrisi");
        robotlarBasligi.setFont(new Font("SansSerif", Font.BOLD, 14));
        robotlarBasligi.setForeground(ANA_METIN_RENGI);
        robotlarKarti.add(robotlarBasligi, BorderLayout.NORTH);

        robotlarListesiPaneli = new JPanel();
        robotlarListesiPaneli.setLayout(new BoxLayout(robotlarListesiPaneli, BoxLayout.Y_AXIS));
        robotlarListesiPaneli.setBackground(KART_ARKA_PLAN);

        JScrollPane robotKaydirma = new JScrollPane(robotlarListesiPaneli);
        robotKaydirma.setBorder(null);
        robotKaydirma.getViewport().setBackground(KART_ARKA_PLAN);
        robotlarKarti.add(robotKaydirma, BorderLayout.CENTER);

        // Alt kart: Komut Akışı
        JPanel komutlarKarti = new JPanel(new BorderLayout(0, 8));
        komutlarKarti.setBackground(KART_ARKA_PLAN);
        komutlarKarti.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK_RENGI, 1, true),
                new EmptyBorder(12, 12, 12, 12)));
        komutlarKarti.setPreferredSize(new Dimension(310, 220));

        JLabel komutBasligi = new JLabel("Komut Sırası");
        komutBasligi.setFont(new Font("SansSerif", Font.BOLD, 14));
        komutBasligi.setForeground(ANA_METIN_RENGI);
        komutlarKarti.add(komutBasligi, BorderLayout.NORTH);

        komutListesiPaneli = new JPanel();
        komutListesiPaneli.setLayout(new BoxLayout(komutListesiPaneli, BoxLayout.Y_AXIS));
        komutListesiPaneli.setBackground(KART_ARKA_PLAN);

        JScrollPane komutKaydirma = new JScrollPane(komutListesiPaneli);
        komutKaydirma.setBorder(null);
        komutKaydirma.getViewport().setBackground(KART_ARKA_PLAN);
        komutlarKarti.add(komutKaydirma, BorderLayout.CENTER);

        solPanel.add(robotlarKarti, BorderLayout.CENTER);
        solPanel.add(komutlarKarti, BorderLayout.SOUTH);
        return solPanel;
    }

    private JPanel merkezHaritaPaneliniOlustur() {
        JPanel merkezKart = new JPanel(new BorderLayout(0, 8));
        merkezKart.setBackground(KART_ARKA_PLAN);
        merkezKart.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK_RENGI, 1, true),
                new EmptyBorder(12, 14, 12, 14)));

        JPanel haritaUstSatir = new JPanel(new BorderLayout());
        haritaUstSatir.setBackground(KART_ARKA_PLAN);

        JLabel haritaBasligi = new JLabel("Yüzey Haritası");
        haritaBasligi.setFont(new Font("SansSerif", Font.BOLD, 14));
        haritaBasligi.setForeground(ANA_METIN_RENGI);

        olayAciklamaEtiketi = new JLabel(" ");
        olayAciklamaEtiketi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        olayAciklamaEtiketi.setForeground(VURGU_MAVI);

        haritaUstSatir.add(haritaBasligi, BorderLayout.WEST);
        haritaUstSatir.add(olayAciklamaEtiketi, BorderLayout.EAST);

        haritaPaneli = new HaritaPaneli();

        merkezKart.add(haritaUstSatir, BorderLayout.NORTH);
        merkezKart.add(haritaPaneli, BorderLayout.CENTER);
        return merkezKart;
    }

    private JPanel altOynatmaVeRehberPaneliniOlustur() {
        JPanel altKapsayici = new JPanel();
        altKapsayici.setLayout(new BoxLayout(altKapsayici, BoxLayout.Y_AXIS));
        altKapsayici.setBackground(ARKA_PLAN_ACIK);

        // Oynatma kontrol kartı
        JPanel kontrolKarti = new JPanel(new BorderLayout());
        kontrolKarti.setBackground(KART_ARKA_PLAN);
        kontrolKarti.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK_RENGI, 1, true),
                new EmptyBorder(8, 14, 8, 14)));

        JPanel butonGrubu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        butonGrubu.setBackground(KART_ARKA_PLAN);

        JButton basaButonu = bicimliButonOlustur("|< Başa", IKINCIL_YUZEY, ANA_METIN_RENGI, KENARLIK_RENGI);
        JButton geriButonu = bicimliButonOlustur("< Geri", IKINCIL_YUZEY, ANA_METIN_RENGI, KENARLIK_RENGI);
        oynatDuraklatButonu = bicimliButonOlustur("▶ Oynat", VURGU_MAVI, Color.WHITE, VURGU_MAVI);
        JButton ileriButonu = bicimliButonOlustur("İleri >", IKINCIL_YUZEY, ANA_METIN_RENGI, KENARLIK_RENGI);
        JButton sonrakiKomutButonu = bicimliButonOlustur("Sonraki Komut >>", IKINCIL_YUZEY, ANA_METIN_RENGI, KENARLIK_RENGI);
        JButton sonaButonu = bicimliButonOlustur("Sona >|", IKINCIL_YUZEY, ANA_METIN_RENGI, KENARLIK_RENGI);

        basaButonu.addActionListener(olay -> {
            oynatmayiDurdur();
            gecerliKareIndeksi = 0;
            gorunumuYenile();
        });
        geriButonu.addActionListener(olay -> {
            oynatmayiDurdur();
            if (gecerliKareIndeksi > 0) {
                gecerliKareIndeksi--;
                gorunumuYenile();
            }
        });
        oynatDuraklatButonu.addActionListener(olay -> oynatmayiAcKapa());
        ileriButonu.addActionListener(olay -> {
            oynatmayiDurdur();
            if (gecerliKareIndeksi < adimKayitlari.size() - 1) {
                gecerliKareIndeksi++;
                gorunumuYenile();
            }
        });
        sonrakiKomutButonu.addActionListener(olay -> {
            oynatmayiDurdur();
            sonrakiKomutaAtla();
        });
        sonaButonu.addActionListener(olay -> {
            oynatmayiDurdur();
            gecerliKareIndeksi = adimKayitlari.size() - 1;
            gorunumuYenile();
        });

        butonGrubu.add(basaButonu);
        butonGrubu.add(geriButonu);
        butonGrubu.add(oynatDuraklatButonu);
        butonGrubu.add(ileriButonu);
        butonGrubu.add(sonrakiKomutButonu);
        butonGrubu.add(sonaButonu);

        JPanel hizGrubu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        hizGrubu.setBackground(KART_ARKA_PLAN);
        JLabel hizEtiketi = new JLabel("Oynatma Hızı:");
        hizEtiketi.setFont(new Font("SansSerif", Font.BOLD, 11));
        hizEtiketi.setForeground(IKINCIL_METIN_RENGI);

        hizKaydiricisi = new JSlider(80, 900, 350);
        hizKaydiricisi.setInverted(true);
        hizKaydiricisi.setBackground(KART_ARKA_PLAN);
        hizKaydiricisi.setPreferredSize(new Dimension(130, 24));
        hizKaydiricisi.addChangeListener(olay -> oynatmaZamanlayicisi.setDelay(hizKaydiricisi.getValue()));

        hizGrubu.add(hizEtiketi);
        hizGrubu.add(hizKaydiricisi);

        kontrolKarti.add(butonGrubu, BorderLayout.WEST);
        kontrolKarti.add(hizGrubu, BorderLayout.EAST);

        // Yatay zemin rehberi şeridi
        JPanel rehberKarti = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        rehberKarti.setBackground(IKINCIL_YUZEY);
        rehberKarti.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK_RENGI, 1, true),
                new EmptyBorder(4, 10, 4, 10)));

        rehberOgesiEkle(rehberKarti, '.', "Düz (1)");
        rehberOgesiEkle(rehberKarti, 'T', "Toz (2 / Havalı savrulur)");
        rehberOgesiEkle(rehberKarti, 'K', "Kaya (3 / Sıçrayan atlar)");
        rehberOgesiEkle(rehberKarti, '~', "Metan Gölü (Havalı/Yüzen 1)");
        rehberOgesiEkle(rehberKarti, 'I', "Buz (2 / Kızaklı kayar)");
        rehberOgesiEkle(rehberKarti, 'L', "Lav (3 / Havalı 1)");
        rehberOgesiEkle(rehberKarti, 'X', "Engel");
        rehberOgesiEkle(rehberKarti, 'H', "Teslim Rampası (1)");

        altKapsayici.add(kontrolKarti);
        altKapsayici.add(Box.createVerticalStrut(8));
        altKapsayici.add(rehberKarti);
        return altKapsayici;
    }

    private void rehberOgesiEkle(JPanel ustPanel, char sembol, String aciklama) {
        JPanel oge = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        oge.setBackground(IKINCIL_YUZEY);

        JPanel simgePaneli = new JPanel() {
            @Override
            protected void paintComponent(Graphics grafik) {
                super.paintComponent(grafik);
                Graphics2D grafik2D = (Graphics2D) grafik.create();
                grafik2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                zeminHucresiCiz(grafik2D, sembol, 0, 0, getWidth(), getHeight());
                grafik2D.dispose();
            }
        };
        simgePaneli.setPreferredSize(new Dimension(18, 18));

        JLabel metin = new JLabel(aciklama);
        metin.setFont(new Font("SansSerif", Font.PLAIN, 11));
        metin.setForeground(ANA_METIN_RENGI);

        oge.add(simgePaneli);
        oge.add(metin);
        ustPanel.add(oge);
    }

    private void gorunumuYenile() {
        SimulasyonAdimKaydi kayit = adimKayitlari.get(gecerliKareIndeksi);
        int toplamKomutSayisi = simulasyon.komutlariAl().size();

        kareSayacEtiketi.setText(String.format("%d / %d  (K%d/%d)",
                gecerliKareIndeksi, adimKayitlari.size() - 1, kayit.komutIndeksiniAl(), toplamKomutSayisi));
        teslimSayisiEtiketi.setText(kayit.teslimEdilenSayisiniAl() + " / " + kayit.robotDurumlariniAl().size());
        toplamEnerjiEtiketi.setText(String.valueOf(kayit.toplamKalanEnerjiyiAl()));
        olayAciklamaEtiketi.setText(kayit.olayAciklamasiniAl());

        // Komut listesi (dikey)
        komutListesiPaneli.removeAll();
        List<Komut> komutlar = simulasyon.komutlariAl();
        for (int indeks = 0; indeks < komutlar.size(); indeks++) {
            boolean aktif = (indeks + 1) == kayit.komutIndeksiniAl();
            JPanel satir = new JPanel(new BorderLayout());
            satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
            satir.setBackground(aktif ? VURGU_MAVI_ACIK : IKINCIL_YUZEY);
            satir.setBorder(new CompoundBorder(
                    new LineBorder(aktif ? VURGU_MAVI : KENARLIK_RENGI, 1, true),
                    new EmptyBorder(4, 8, 4, 8)));

            JLabel siraEtiketi = new JLabel((indeks + 1) + ". " + komutlar.get(indeks).gorunumMetniniAl());
            siraEtiketi.setFont(new Font("SansSerif", aktif ? Font.BOLD : Font.PLAIN, 12));
            siraEtiketi.setForeground(aktif ? VURGU_MAVI : ANA_METIN_RENGI);

            JLabel durumIsareti = new JLabel(aktif ? "● ÇALIŞIYOR" : "");
            durumIsareti.setFont(new Font("SansSerif", Font.BOLD, 10));
            durumIsareti.setForeground(VURGU_MAVI);

            satir.add(siraEtiketi, BorderLayout.WEST);
            satir.add(durumIsareti, BorderLayout.EAST);

            komutListesiPaneli.add(satir);
            komutListesiPaneli.add(Box.createVerticalStrut(4));
        }
        komutListesiPaneli.revalidate();
        komutListesiPaneli.repaint();

        // Robot telemetri kartları
        robotlarListesiPaneli.removeAll();
        for (SimulasyonAdimKaydi.RobotAnlikDurumu robotDurumu : kayit.robotDurumlariniAl()) {
            JPanel kart = new JPanel(new BorderLayout(8, 4));
            kart.setBackground(IKINCIL_YUZEY);
            kart.setBorder(new CompoundBorder(
                    new LineBorder(KENARLIK_RENGI, 1, true),
                    new EmptyBorder(8, 10, 8, 10)));
            kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

            Color robotRengi = ROBOT_RENKLERI[(robotDurumu.numarayiAl() - 1) % ROBOT_RENKLERI.length];
            JLabel rozet = new JLabel("R" + robotDurumu.numarayiAl(), SwingConstants.CENTER);
            rozet.setOpaque(true);
            rozet.setBackground(robotRengi);
            rozet.setForeground(Color.WHITE);
            rozet.setFont(new Font("SansSerif", Font.BOLD, 12));
            rozet.setPreferredSize(new Dimension(32, 32));

            JPanel ortaBilgi = new JPanel();
            ortaBilgi.setLayout(new BoxLayout(ortaBilgi, BoxLayout.Y_AXIS));
            ortaBilgi.setBackground(IKINCIL_YUZEY);

            JLabel adEtiketi = new JLabel("R" + robotDurumu.numarayiAl() + " • " + robotDurumu.govdeTurunuAl());
            adEtiketi.setFont(new Font("SansSerif", Font.BOLD, 12));
            adEtiketi.setForeground(ANA_METIN_RENGI);

            JLabel konumVeYetenek = new JLabel(String.format("(%d, %d) • %s • %s",
                    robotDurumu.konumXAl(), robotDurumu.konumYAl(),
                    robotDurumu.yonuAl().name(), robotDurumu.yetenekAciklamasiniAl()));
            konumVeYetenek.setFont(new Font("SansSerif", Font.PLAIN, 10));
            konumVeYetenek.setForeground(IKINCIL_METIN_RENGI);

            JProgressBar enerjiCubugu = new JProgressBar(0, baslangicEnerjisi);
            enerjiCubugu.setValue(Math.min(baslangicEnerjisi, robotDurumu.enerjiyiAl()));
            enerjiCubugu.setStringPainted(true);
            enerjiCubugu.setString("Enerji: " + robotDurumu.enerjiyiAl());
            enerjiCubugu.setFont(new Font("SansSerif", Font.BOLD, 10));
            enerjiCubugu.setForeground(robotRengi);
            enerjiCubugu.setBackground(Color.WHITE);
            enerjiCubugu.setPreferredSize(new Dimension(120, 15));

            ortaBilgi.add(adEtiketi);
            ortaBilgi.add(konumVeYetenek);
            ortaBilgi.add(Box.createVerticalStrut(3));
            ortaBilgi.add(enerjiCubugu);

            String durumMetni;
            Color durumArkaPlan;
            Color durumYaziRengi;
            if (robotDurumu.durumuAl() == RobotDurumu.TESLIM) {
                durumMetni = "TESLİM";
                durumArkaPlan = VURGU_YESIL_ACIK;
                durumYaziRengi = VURGU_YESIL;
            } else if (robotDurumu.durumuAl() == RobotDurumu.ENERJISIZ) {
                durumMetni = "ENERJİSİZ";
                durumArkaPlan = VURGU_KIRMIZI_ACIK;
                durumYaziRengi = VURGU_KIRMIZI;
            } else {
                durumMetni = "AKTİF";
                durumArkaPlan = VURGU_MAVI_ACIK;
                durumYaziRengi = VURGU_MAVI;
            }

            JLabel durumRozeti = new JLabel(durumMetni, SwingConstants.CENTER);
            durumRozeti.setOpaque(true);
            durumRozeti.setBackground(durumArkaPlan);
            durumRozeti.setForeground(durumYaziRengi);
            durumRozeti.setFont(new Font("SansSerif", Font.BOLD, 10));
            durumRozeti.setBorder(new EmptyBorder(3, 6, 3, 6));

            kart.add(rozet, BorderLayout.WEST);
            kart.add(ortaBilgi, BorderLayout.CENTER);
            kart.add(durumRozeti, BorderLayout.EAST);

            robotlarListesiPaneli.add(kart);
            robotlarListesiPaneli.add(Box.createVerticalStrut(6));
        }
        robotlarListesiPaneli.revalidate();
        robotlarListesiPaneli.repaint();

        haritaPaneli.repaint();
    }

    private void oynatmayiAcKapa() {
        if (oynatmaZamanlayicisi.isRunning()) {
            oynatmayiDurdur();
        } else {
            if (gecerliKareIndeksi >= adimKayitlari.size() - 1) {
                gecerliKareIndeksi = 0;
            }
            oynatDuraklatButonu.setText("❚❚ Duraklat");
            oynatmaZamanlayicisi.start();
        }
    }

    private void oynatmayiDurdur() {
        if (oynatmaZamanlayicisi.isRunning()) {
            oynatmaZamanlayicisi.stop();
        }
        oynatDuraklatButonu.setText("▶ Oynat");
    }

    private void birAdimIlerleVeyaDur() {
        if (gecerliKareIndeksi < adimKayitlari.size() - 1) {
            gecerliKareIndeksi++;
            gorunumuYenile();
        } else {
            oynatmayiDurdur();
        }
    }

    private void sonrakiKomutaAtla() {
        int gecerliKomut = adimKayitlari.get(gecerliKareIndeksi).komutIndeksiniAl();
        for (int indeks = gecerliKareIndeksi + 1; indeks < adimKayitlari.size(); indeks++) {
            if (adimKayitlari.get(indeks).komutIndeksiniAl() > gecerliKomut) {
                gecerliKareIndeksi = indeks;
                gorunumuYenile();
                return;
            }
        }
        gecerliKareIndeksi = adimKayitlari.size() - 1;
        gorunumuYenile();
    }

    private void dosyalariSecVeYenidenYukle() {
        oynatmayiDurdur();
        JFileChooser dosyaSecici = new JFileChooser(new File("."));
        dosyaSecici.setDialogTitle("harita.txt dosyasını seçin");
        if (dosyaSecici.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File haritaDosyasi = dosyaSecici.getSelectedFile();

        dosyaSecici.setDialogTitle("komutlar.txt dosyasını seçin");
        if (dosyaSecici.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File komutDosyasi = dosyaSecici.getSelectedFile();

        try {
            HaritaOkuyucu.AyristirilmisHarita ayristirilmisHarita = new HaritaOkuyucu().ayristir(haritaDosyasi.getAbsolutePath());
            List<Komut> komutlar = new KomutOkuyucu().ayristir(komutDosyasi.getAbsolutePath());
            SimulasyonYoneticisi yeniSimulasyon = new SimulasyonYoneticisi(
                    ayristirilmisHarita.haritayiAl(), ayristirilmisHarita.robotlariAl(), komutlar);
            yeniSimulasyon.calistir();
            this.simulasyon = yeniSimulasyon;
            this.adimKayitlari = yeniSimulasyon.adimKayitlariniAl();
            this.baslangicEnerjisi = baslangicEnerjisiniHesapla();
            this.gecerliKareIndeksi = 0;
            gorunumuYenile();
        } catch (GecersizGirdiIstisnasi | IOException hata) {
            JOptionPane.showMessageDialog(this, hata.getMessage(), "Girdi Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton bicimliButonOlustur(String metin, Color arkaPlan, Color yaziRengi, Color kenarlikRengi) {
        JButton buton = new JButton(metin);
        buton.setBackground(arkaPlan);
        buton.setForeground(yaziRengi);
        buton.setFocusPainted(false);
        buton.setFont(new Font("SansSerif", Font.BOLD, 11));
        buton.setBorder(new CompoundBorder(
                new LineBorder(kenarlikRengi, 1, true),
                new EmptyBorder(6, 11, 6, 11)));
        buton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return buton;
    }

    private static void zeminHucresiCiz(Graphics2D grafik2D, char sembol, int x, int y, int genislik, int yukseklik) {
        switch (sembol) {
            case 'T':
                grafik2D.setColor(new Color(254, 243, 199));
                grafik2D.fillRect(x, y, genislik, yukseklik);
                grafik2D.setColor(new Color(217, 119, 6, 170));
                grafik2D.fillOval(x + genislik / 4, y + hOran(yukseklik, 0.3), 4, 4);
                grafik2D.fillOval(x + genislik / 2, y + hOran(yukseklik, 0.55), 3, 3);
                grafik2D.fillOval(x + (2 * genislik) / 3, y + hOran(yukseklik, 0.28), 4, 4);
                break;
            case 'K':
                grafik2D.setColor(new Color(203, 213, 225));
                grafik2D.fillRect(x, y, genislik, yukseklik);
                grafik2D.setColor(new Color(148, 163, 184));
                grafik2D.fillOval(x + genislik / 5, y + yukseklik / 5, (3 * genislik) / 5, (3 * yukseklik) / 5);
                grafik2D.setColor(new Color(100, 116, 139));
                grafik2D.fillOval(x + genislik / 3, y + yukseklik / 3, genislik / 3, yukseklik / 3);
                break;
            case '~':
                grafik2D.setColor(new Color(186, 230, 253));
                grafik2D.fillRect(x, y, genislik, yukseklik);
                grafik2D.setColor(new Color(2, 132, 199, 190));
                grafik2D.setStroke(new BasicStroke(1.6f));
                grafik2D.drawArc(x + 3, y + yukseklik / 3, genislik / 2 - 3, yukseklik / 4, 0, 180);
                grafik2D.drawArc(x + genislik / 2, y + yukseklik / 3, genislik / 2 - 3, yukseklik / 4, 180, 180);
                break;
            case 'I':
                grafik2D.setColor(new Color(224, 242, 254));
                grafik2D.fillRect(x, y, genislik, yukseklik);
                grafik2D.setColor(new Color(56, 189, 248));
                grafik2D.setStroke(new BasicStroke(1.5f));
                grafik2D.drawLine(x + 4, y + yukseklik - 4, x + genislik / 2, y + 4);
                grafik2D.drawLine(x + genislik / 2, y + yukseklik - 4, x + genislik - 4, y + 5);
                break;
            case 'L':
                grafik2D.setColor(new Color(254, 215, 170));
                grafik2D.fillRect(x, y, genislik, yukseklik);
                grafik2D.setColor(new Color(234, 88, 12));
                grafik2D.setStroke(new BasicStroke(1.8f));
                grafik2D.drawLine(x + 4, y + yukseklik / 2, x + genislik / 2, y + yukseklik / 3);
                grafik2D.drawLine(x + genislik / 2, y + yukseklik / 3, x + genislik - 4, y + (2 * yukseklik) / 3);
                break;
            case 'X':
                grafik2D.setColor(new Color(100, 116, 139));
                grafik2D.fillRect(x, y, genislik, yukseklik);
                grafik2D.setColor(Color.WHITE);
                grafik2D.setStroke(new BasicStroke(2f));
                grafik2D.drawLine(x + 5, y + 5, x + genislik - 5, y + yukseklik - 5);
                grafik2D.drawLine(x + genislik - 5, y + 5, x + 5, y + yukseklik - 5);
                break;
            case 'H':
                grafik2D.setColor(VURGU_YESIL_ACIK);
                grafik2D.fillRect(x, y, genislik, yukseklik);
                grafik2D.setColor(VURGU_YESIL);
                grafik2D.setStroke(new BasicStroke(1.8f));
                grafik2D.drawRect(x + 2, y + 2, genislik - 4, yukseklik - 4);
                grafik2D.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, yukseklik / 3)));
                FontMetrics yaziOlcusu = grafik2D.getFontMetrics();
                String rampaSembolu = "H";
                grafik2D.drawString(rampaSembolu, x + (genislik - yaziOlcusu.stringWidth(rampaSembolu)) / 2,
                        y + (yukseklik + yaziOlcusu.getAscent()) / 2 - 2);
                break;
            default:
                grafik2D.setColor(new Color(248, 250, 252));
                grafik2D.fillRect(x, y, genislik, yukseklik);
                break;
        }
    }

    private static int hOran(int deger, double oran) {
        return (int) Math.round(deger * oran);
    }

    private class HaritaPaneli extends JPanel {

        HaritaPaneli() {
            setBackground(KART_ARKA_PLAN);
        }

        @Override
        protected void paintComponent(Graphics grafik) {
            super.paintComponent(grafik);
            IzgaraHarita harita = simulasyon.haritayiAl();
            SimulasyonAdimKaydi kayit = adimKayitlari.get(gecerliKareIndeksi);

            int sutunSayisi = harita.genisligiAl();
            int satirSayisi = harita.yuksekligiAl();
            int solBosluk = 32;
            int ustBosluk = 28;
            int sagBosluk = 16;
            int altBosluk = 16;

            int kullanilabilirGenislik = getWidth() - solBosluk - sagBosluk;
            int kullanilabilirYukseklik = getHeight() - ustBosluk - altBosluk;
            int hucreBoyutu = Math.max(22, Math.min(kullanilabilirGenislik / sutunSayisi, kullanilabilirYukseklik / satirSayisi));

            int izgaraGenisligi = hucreBoyutu * sutunSayisi;
            int izgaraYuksekligi = hucreBoyutu * satirSayisi;
            int baslangicX = solBosluk + (kullanilabilirGenislik - izgaraGenisligi) / 2;
            int baslangicY = ustBosluk + (kullanilabilirYukseklik - izgaraYuksekligi) / 2;

            Graphics2D grafik2D = (Graphics2D) grafik.create();
            grafik2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Eksen etiketleri
            grafik2D.setColor(IKINCIL_METIN_RENGI);
            grafik2D.setFont(new Font("SansSerif", Font.BOLD, 11));
            for (int sutun = 0; sutun < sutunSayisi; sutun++) {
                String etiket = String.valueOf(sutun);
                FontMetrics yaziOlcusu = grafik2D.getFontMetrics();
                grafik2D.drawString(etiket, baslangicX + sutun * hucreBoyutu + (hucreBoyutu - yaziOlcusu.stringWidth(etiket)) / 2, baslangicY - 8);
            }
            for (int satir = 0; satir < satirSayisi; satir++) {
                String etiket = String.valueOf(satir);
                FontMetrics yaziOlcusu = grafik2D.getFontMetrics();
                grafik2D.drawString(etiket, baslangicX - yaziOlcusu.stringWidth(etiket) - 10,
                        baslangicY + satir * hucreBoyutu + (hucreBoyutu + yaziOlcusu.getAscent()) / 2 - 2);
            }

            // Zemin hücreleri
            for (int satir = 0; satir < satirSayisi; satir++) {
                for (int sutun = 0; sutun < sutunSayisi; sutun++) {
                    Zemin zemin = harita.zeminiAl(sutun, satir);
                    int hucreX = baslangicX + sutun * hucreBoyutu;
                    int hucreY = baslangicY + satir * hucreBoyutu;
                    zeminHucresiCiz(grafik2D, zemin.semboluAl(), hucreX, hucreY, hucreBoyutu, hucreBoyutu);
                    grafik2D.setColor(KENARLIK_RENGI);
                    grafik2D.setStroke(new BasicStroke(1f));
                    grafik2D.drawRect(hucreX, hucreY, hucreBoyutu, hucreBoyutu);
                }
            }

            // Robotlar
            for (SimulasyonAdimKaydi.RobotAnlikDurumu robotDurumu : kayit.robotDurumlariniAl()) {
                int hucreX = baslangicX + robotDurumu.konumXAl() * hucreBoyutu;
                int hucreY = baslangicY + robotDurumu.konumYAl() * hucreBoyutu;
                Color temelRenk = ROBOT_RENKLERI[(robotDurumu.numarayiAl() - 1) % ROBOT_RENKLERI.length];

                int kenarBoslugu = Math.max(4, hucreBoyutu / 7);
                int cap = hucreBoyutu - 2 * kenarBoslugu;
                int robotX = hucreX + kenarBoslugu;
                int robotY = hucreY + kenarBoslugu;

                if (robotDurumu.durumuAl() == RobotDurumu.TESLIM) {
                    grafik2D.setColor(new Color(temelRenk.getRed(), temelRenk.getGreen(), temelRenk.getBlue(), 140));
                } else if (robotDurumu.durumuAl() == RobotDurumu.ENERJISIZ) {
                    grafik2D.setColor(new Color(148, 163, 184));
                } else {
                    grafik2D.setColor(temelRenk);
                }
                grafik2D.fillRoundRect(robotX, robotY, cap, cap, 10, 10);

                grafik2D.setColor(Color.WHITE);
                grafik2D.setStroke(new BasicStroke(2f));
                grafik2D.drawRoundRect(robotX, robotY, cap, cap, 10, 10);

                // Numara
                grafik2D.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, cellYaziBoyutu(hucreBoyutu))));
                FontMetrics yaziOlcusu = grafik2D.getFontMetrics();
                String numaraMetni = String.valueOf(robotDurumu.numarayiAl());
                grafik2D.drawString(numaraMetni, robotX + (cap - yaziOlcusu.stringWidth(numaraMetni)) / 2,
                        robotY + (cap + yaziOlcusu.getAscent()) / 2 - 2);

                // Yön işareti
                yonIsaretcisiCiz(grafik2D, robotDurumu.yonuAl(), robotX + cap / 2, robotY + cap / 2, cap / 2 + 3, temelRenk);
            }

            grafik2D.dispose();
        }

        private int cellYaziBoyutu(int hucreBoyutu) {
            return hucreBoyutu / 3;
        }

        private void yonIsaretcisiCiz(Graphics2D grafik2D, Yon yon, int merkezX, int merkezY, int yaricap, Color renk) {
            int ucX = merkezX + yon.yatayDegisimiAl() * (yaricap + 5);
            int ucY = merkezY + yon.dikeyDegisimiAl() * (yaricap + 5);
            int dikX = -yon.dikeyDegisimiAl() * 4;
            int dikY = yon.yatayDegisimiAl() * 4;
            int tabanX = merkezX + yon.yatayDegisimiAl() * (yaricap - 1);
            int tabanY = merkezY + yon.dikeyDegisimiAl() * (yaricap - 1);

            GeneralPath ok = new GeneralPath();
            ok.moveTo(ucX, ucY);
            ok.lineTo(tabanX + dikX, tabanY + dikY);
            ok.lineTo(tabanX - dikX, tabanY - dikY);
            ok.closePath();

            grafik2D.setColor(renk.darker());
            grafik2D.fill(ok);
            grafik2D.setColor(Color.WHITE);
            grafik2D.setStroke(new BasicStroke(1f));
            grafik2D.draw(ok);
        }
    }
}
