package com.gezegen.ui;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.exception.GecersizGirdiIstisnasi;
import com.gezegen.io.HaritaOkuyucu;
import com.gezegen.io.KomutOkuyucu;
import com.gezegen.model.Robot;
import com.gezegen.model.RobotDurumu;
import com.gezegen.model.Yon;
import com.gezegen.model.body.Govde;
import com.gezegen.model.body.GovdeFabrikasi;
import com.gezegen.model.command.Komut;
import com.gezegen.model.command.KomutFabrikasi;
import com.gezegen.model.terrain.Zemin;
import com.gezegen.model.terrain.ZeminFabrikasi;
import com.gezegen.simulation.IzgaraHarita;
import com.gezegen.simulation.SimulasyonAdimKaydi;
import com.gezegen.simulation.SimulasyonBaglami;
import com.gezegen.simulation.SimulasyonYoneticisi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gezegen Postacıları simülasyonu için yuvarlak hatlı (bubbly), renkli uzay temalı arayüz.
 */
public class SimulasyonPenceresi extends JFrame {

    // Kozmik mor-lacivert bubbly renk paleti
    private static final Color ARKA_PLAN_UZAY = new Color(28, 25, 66);
    private static final Color KART_MORU = new Color(43, 39, 94);
    private static final Color KART_IC_MORU = new Color(54, 49, 115);
    private static final Color KENARLIK_RENGI = new Color(99, 102, 241, 130);
    private static final Color ANA_METIN_RENGI = new Color(248, 250, 252);
    private static final Color SOLUK_METIN_RENGI = new Color(196, 194, 235);
    private static final Color VURGU_PEMBE = new Color(244, 63, 94);
    private static final Color VURGU_NANE = new Color(52, 211, 153);
    private static final Color VURGU_TURKUAZ = new Color(56, 189, 248);
    private static final Color VURGU_ALTIN = new Color(251, 191, 36);

    private static final Color[] ROBOT_RENKLERI = {
            new Color(244, 114, 182), // R1 Şeker Pembe
            new Color(56, 189, 248),  // R2 Gökyüzü Mavi
            new Color(52, 211, 153),  // R3 Nane Yeşili
            new Color(251, 191, 36),  // R4 Bal Sarısı
            new Color(167, 139, 250), // R5 Lavanta Mor
            new Color(251, 113, 133), // R6 Mercan
            new Color(163, 230, 53),  // R7 Lime
            new Color(34, 211, 238),  // R8 Buz Turkuaz
            new Color(251, 146, 60)   // R9 Mandalina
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
    private JTextField yeniKomutAlani;
    private JComboBox<String> zeminFircasiSecici;
    private YuvarlakPanel rehberKarti;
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
        setTitle("Gezegen Postacıları");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(ARKA_PLAN_UZAY);
        setLayout(new BorderLayout(14, 14));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(14, 16, 14, 16));

        add(ustBolumuOlustur(), BorderLayout.NORTH);
        add(solTelemetriPaneliniOlustur(), BorderLayout.WEST);
        add(merkezHaritaPaneliniOlustur(), BorderLayout.CENTER);
        add(altOynatmaPaneliniOlustur(), BorderLayout.SOUTH);

        oynatmaZamanlayicisi = new Timer(350, olay -> birAdimIlerleVeyaDur());

        setMinimumSize(new Dimension(1180, 760));
        setLocationRelativeTo(null);
    }

    private JPanel ustBolumuOlustur() {
        JPanel ustKapsayici = new JPanel();
        ustKapsayici.setLayout(new BoxLayout(ustKapsayici, BoxLayout.Y_AXIS));
        ustKapsayici.setOpaque(false);

        YuvarlakPanel ustKart = new YuvarlakPanel(KART_MORU, KENARLIK_RENGI, 24);
        ustKart.setLayout(new BorderLayout(16, 0));
        ustKart.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel baslikBolumu = new JPanel();
        baslikBolumu.setLayout(new BoxLayout(baslikBolumu, BoxLayout.Y_AXIS));
        baslikBolumu.setOpaque(false);

        JLabel baslik = new JLabel("Gezegen Postacıları");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 22));
        baslik.setForeground(ANA_METIN_RENGI);

        JLabel altBaslik = new JLabel("Farklı robot gövdeleriyle gezegen zeminlerini aş ve paketleri teslim rampasına ulaştır!");
        altBaslik.setFont(new Font("SansSerif", Font.PLAIN, 12));
        altBaslik.setForeground(SOLUK_METIN_RENGI);

        baslikBolumu.add(baslik);
        baslikBolumu.add(Box.createVerticalStrut(2));
        baslikBolumu.add(altBaslik);

        JPanel sagBilgiVeButon = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sagBilgiVeButon.setOpaque(false);

        teslimSayisiEtiketi = new JLabel();
        toplamEnerjiEtiketi = new JLabel();
        kareSayacEtiketi = new JLabel();

        sagBilgiVeButon.add(ozetBalonuOlustur("TESLİM", teslimSayisiEtiketi, VURGU_NANE));
        sagBilgiVeButon.add(ozetBalonuOlustur("KALAN ENERJİ", toplamEnerjiEtiketi, VURGU_TURKUAZ));
        sagBilgiVeButon.add(ozetBalonuOlustur("ADIM", kareSayacEtiketi, VURGU_ALTIN));

        JButton dosyaSecButonu = balonButonOlustur("Dosya Seç", VURGU_PEMBE, Color.WHITE);
        dosyaSecButonu.addActionListener(olay -> dosyalariSecVeYenidenYukle());
        sagBilgiVeButon.add(dosyaSecButonu);

        ustKart.add(baslikBolumu, BorderLayout.WEST);
        ustKart.add(sagBilgiVeButon, BorderLayout.EAST);

        // Yer tipleri (Zemin rehberi) en üstte (4 sütunlu düzenli satırlar)
        rehberKarti = new YuvarlakPanel(KART_MORU, KENARLIK_RENGI, 20);
        rehberKarti.setLayout(new GridLayout(0, 4, 12, 4));
        rehberKarti.setBorder(new EmptyBorder(8, 14, 8, 14));

        rehberOgesiEkle(rehberKarti, '.', "Düz (1)");
        rehberOgesiEkle(rehberKarti, 'T', "Kum/Toz (2 • Havalı savrulur)");
        rehberOgesiEkle(rehberKarti, 'K', "Kaya (3 • Sıçrayan atlar)");
        rehberOgesiEkle(rehberKarti, '~', "Metan Gölü (Havalı/Yüzen 1)");
        rehberOgesiEkle(rehberKarti, 'I', "Buz (2 • Kızaklı kayar)");
        rehberOgesiEkle(rehberKarti, 'L', "Lav (3 • Havalı 1)");
        rehberOgesiEkle(rehberKarti, 'X', "Engel");
        rehberOgesiEkle(rehberKarti, 'H', "Teslim (1)");

        ustKapsayici.add(ustKart);
        ustKapsayici.add(Box.createVerticalStrut(8));
        ustKapsayici.add(rehberKarti);
        return ustKapsayici;
    }

    private JPanel ozetBalonuOlustur(String etiketBasligi, JLabel degerEtiketi, Color vurguRengi) {
        YuvarlakPanel balon = new YuvarlakPanel(KART_IC_MORU, vurguRengi, 20);
        balon.setLayout(new BoxLayout(balon, BoxLayout.Y_AXIS));
        balon.setBorder(new EmptyBorder(6, 14, 6, 14));

        JLabel baslik = new JLabel(etiketBasligi);
        baslik.setFont(new Font("SansSerif", Font.BOLD, 9));
        baslik.setForeground(SOLUK_METIN_RENGI);

        degerEtiketi.setFont(new Font("SansSerif", Font.BOLD, 14));
        degerEtiketi.setForeground(vurguRengi);

        balon.add(baslik);
        balon.add(degerEtiketi);
        return balon;
    }

    private JPanel solTelemetriPaneliniOlustur() {
        JPanel solPanel = new JPanel(new BorderLayout(0, 12));
        solPanel.setOpaque(false);
        solPanel.setPreferredSize(new Dimension(370, 0));

        // Üst kart: Robotlar
        YuvarlakPanel robotlarKarti = new YuvarlakPanel(KART_MORU, KENARLIK_RENGI, 24);
        robotlarKarti.setLayout(new BorderLayout(0, 8));
        robotlarKarti.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel robotlarBaslikSatiri = new JPanel(new BorderLayout());
        robotlarBaslikSatiri.setOpaque(false);
        JLabel robotlarBasligi = new JLabel("Robotlar");
        robotlarBasligi.setFont(new Font("SansSerif", Font.BOLD, 15));
        robotlarBasligi.setForeground(ANA_METIN_RENGI);

        JButton govdeEkleButonu = balonButonOlustur("+ Gövde / Robot", VURGU_ALTIN, new Color(15, 23, 42));
        govdeEkleButonu.addActionListener(olay -> robotVeGovdeEklemePenceresiAc());

        robotlarBaslikSatiri.add(robotlarBasligi, BorderLayout.WEST);
        robotlarBaslikSatiri.add(govdeEkleButonu, BorderLayout.EAST);
        robotlarKarti.add(robotlarBaslikSatiri, BorderLayout.NORTH);

        robotlarListesiPaneli = new JPanel();
        robotlarListesiPaneli.setLayout(new BoxLayout(robotlarListesiPaneli, BoxLayout.Y_AXIS));
        robotlarListesiPaneli.setBackground(KART_MORU);
        robotlarListesiPaneli.setBorder(new EmptyBorder(0, 0, 0, 6));

        JPanel robotListeKapsayici = new DikeyKaydirilabilirPanel();
        robotListeKapsayici.setBackground(KART_MORU);
        robotListeKapsayici.add(robotlarListesiPaneli, BorderLayout.NORTH);

        JScrollPane robotKaydirma = new JScrollPane(robotListeKapsayici);
        robotKaydirma.setBorder(null);
        robotKaydirma.setOpaque(false);
        robotKaydirma.getViewport().setBackground(KART_MORU);
        robotKaydirma.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        robotKaydirma.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        kaydirmaCubugunuBicimlendir(robotKaydirma.getVerticalScrollBar());
        robotlarKarti.add(robotKaydirma, BorderLayout.CENTER);

        // Alt kart: Komut Akışı + Yeni Komut Ekleme
        YuvarlakPanel komutlarKarti = new YuvarlakPanel(KART_MORU, KENARLIK_RENGI, 24);
        komutlarKarti.setLayout(new BorderLayout(0, 8));
        komutlarKarti.setBorder(new EmptyBorder(14, 14, 14, 14));
        komutlarKarti.setPreferredSize(new Dimension(370, 245));

        JLabel komutBasligi = new JLabel("Komut Listesi");
        komutBasligi.setFont(new Font("SansSerif", Font.BOLD, 15));
        komutBasligi.setForeground(ANA_METIN_RENGI);
        komutlarKarti.add(komutBasligi, BorderLayout.NORTH);

        komutListesiPaneli = new JPanel();
        komutListesiPaneli.setLayout(new BoxLayout(komutListesiPaneli, BoxLayout.Y_AXIS));
        komutListesiPaneli.setBackground(KART_MORU);
        komutListesiPaneli.setBorder(new EmptyBorder(0, 0, 0, 6));

        JPanel komutListeKapsayici = new DikeyKaydirilabilirPanel();
        komutListeKapsayici.setBackground(KART_MORU);
        komutListeKapsayici.add(komutListesiPaneli, BorderLayout.NORTH);

        JScrollPane komutKaydirma = new JScrollPane(komutListeKapsayici);
        komutKaydirma.setBorder(null);
        komutKaydirma.setOpaque(false);
        komutKaydirma.getViewport().setBackground(KART_MORU);
        komutKaydirma.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        komutKaydirma.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        kaydirmaCubugunuBicimlendir(komutKaydirma.getVerticalScrollBar());
        komutlarKarti.add(komutKaydirma, BorderLayout.CENTER);

        JPanel komutEklemeSatiri = new JPanel(new BorderLayout(6, 0));
        komutEklemeSatiri.setOpaque(false);
        yeniKomutAlani = new JTextField();
        yeniKomutAlani.setBackground(ARKA_PLAN_UZAY);
        yeniKomutAlani.setForeground(ANA_METIN_RENGI);
        yeniKomutAlani.setCaretColor(ANA_METIN_RENGI);
        yeniKomutAlani.setFont(new Font("SansSerif", Font.BOLD, 12));
        yeniKomutAlani.setToolTipText("Örnek: ILERI 3, SAG, SOL");
        yeniKomutAlani.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK_RENGI, 1, true),
                new EmptyBorder(5, 8, 5, 8)));
        yeniKomutAlani.addActionListener(olay -> yeniKomutEkle());

        JButton komutEkleButonu = balonButonOlustur("+ Ekle", VURGU_TURKUAZ, new Color(15, 23, 42));
        komutEkleButonu.addActionListener(olay -> yeniKomutEkle());

        komutEklemeSatiri.add(yeniKomutAlani, BorderLayout.CENTER);
        komutEklemeSatiri.add(komutEkleButonu, BorderLayout.EAST);
        komutlarKarti.add(komutEklemeSatiri, BorderLayout.SOUTH);

        solPanel.add(robotlarKarti, BorderLayout.CENTER);
        solPanel.add(komutlarKarti, BorderLayout.SOUTH);
        return solPanel;
    }

    private JPanel merkezHaritaPaneliniOlustur() {
        YuvarlakPanel merkezKart = new YuvarlakPanel(KART_MORU, KENARLIK_RENGI, 24);
        merkezKart.setLayout(new BorderLayout(0, 8));
        merkezKart.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel haritaUstBolum = new JPanel();
        haritaUstBolum.setLayout(new BoxLayout(haritaUstBolum, BoxLayout.Y_AXIS));
        haritaUstBolum.setOpaque(false);

        JPanel haritaUstSatir = new JPanel(new BorderLayout(8, 0));
        haritaUstSatir.setOpaque(false);

        JLabel haritaBasligi = new JLabel("Gezegen Haritası");
        haritaBasligi.setFont(new Font("SansSerif", Font.BOLD, 15));
        haritaBasligi.setForeground(ANA_METIN_RENGI);

        JPanel zeminAracCubugu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        zeminAracCubugu.setOpaque(false);

        zeminFircasiSecici = new JComboBox<>();
        zeminFircasiListesiniDoldur();
        zeminFircasiSecici.setFont(new Font("SansSerif", Font.BOLD, 11));
        zeminFircasiSecici.setToolTipText("Zemin seçip haritada bir kareye tıklayın");

        JButton yeniZeminButonu = balonButonOlustur("+ Yeni Zemin", VURGU_PEMBE, Color.WHITE);
        yeniZeminButonu.addActionListener(olay -> yeniZeminTanimlaPenceresiAc());

        zeminAracCubugu.add(zeminFircasiSecici);
        zeminAracCubugu.add(yeniZeminButonu);

        haritaUstSatir.add(haritaBasligi, BorderLayout.WEST);
        haritaUstSatir.add(zeminAracCubugu, BorderLayout.EAST);

        olayAciklamaEtiketi = new JLabel(" ");
        olayAciklamaEtiketi.setFont(new Font("SansSerif", Font.BOLD, 12));
        olayAciklamaEtiketi.setForeground(VURGU_TURKUAZ);

        JPanel olaySatiri = new JPanel(new BorderLayout());
        olaySatiri.setOpaque(false);
        olaySatiri.add(olayAciklamaEtiketi, BorderLayout.WEST);

        haritaUstBolum.add(haritaUstSatir);
        haritaUstBolum.add(Box.createVerticalStrut(4));
        haritaUstBolum.add(olaySatiri);

        haritaPaneli = new HaritaPaneli();

        merkezKart.add(haritaUstBolum, BorderLayout.NORTH);
        merkezKart.add(haritaPaneli, BorderLayout.CENTER);
        return merkezKart;
    }

    private JPanel altOynatmaPaneliniOlustur() {
        YuvarlakPanel kontrolKarti = new YuvarlakPanel(KART_MORU, KENARLIK_RENGI, 24);
        kontrolKarti.setLayout(new BorderLayout());
        kontrolKarti.setBorder(new EmptyBorder(10, 16, 10, 16));

        JPanel butonGrubu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        butonGrubu.setOpaque(false);

        JButton basaButonu = balonButonOlustur("Başa", KART_IC_MORU, ANA_METIN_RENGI);
        JButton geriButonu = balonButonOlustur("Geri", KART_IC_MORU, ANA_METIN_RENGI);
        oynatDuraklatButonu = balonButonOlustur("Oynat", VURGU_NANE, new Color(15, 23, 42));
        JButton ileriButonu = balonButonOlustur("İleri", KART_IC_MORU, ANA_METIN_RENGI);
        JButton sonrakiKomutButonu = balonButonOlustur("Sonraki Komut", KART_IC_MORU, ANA_METIN_RENGI);
        JButton sonaButonu = balonButonOlustur("Sona", KART_IC_MORU, ANA_METIN_RENGI);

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
        hizGrubu.setOpaque(false);
        JLabel hizEtiketi = new JLabel("Hız");
        hizEtiketi.setFont(new Font("SansSerif", Font.BOLD, 12));
        hizEtiketi.setForeground(SOLUK_METIN_RENGI);

        hizKaydiricisi = new JSlider(80, 900, 350);
        hizKaydiricisi.setInverted(true);
        hizKaydiricisi.setOpaque(false);
        hizKaydiricisi.setPreferredSize(new Dimension(130, 24));
        hizKaydiricisi.addChangeListener(olay -> oynatmaZamanlayicisi.setDelay(hizKaydiricisi.getValue()));

        hizGrubu.add(hizEtiketi);
        hizGrubu.add(hizKaydiricisi);

        kontrolKarti.add(butonGrubu, BorderLayout.WEST);
        kontrolKarti.add(hizGrubu, BorderLayout.EAST);
        return kontrolKarti;
    }

    private void rehberOgesiEkle(JPanel ustPanel, char sembol, String aciklama) {
        JPanel oge = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        oge.setOpaque(false);
        oge.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        oge.setToolTipText("Seçip haritaya uygulamak için tıklayın");
        oge.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent olay) {
                if (zeminFircasiSecici == null) {
                    return;
                }
                for (int i = 1; i < zeminFircasiSecici.getItemCount(); i++) {
                    String item = zeminFircasiSecici.getItemAt(i);
                    if (item != null && !item.isEmpty() && item.charAt(0) == sembol) {
                        zeminFircasiSecici.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });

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
        simgePaneli.setOpaque(false);
        simgePaneli.setPreferredSize(new Dimension(22, 22));

        JLabel metin = new JLabel(aciklama);
        metin.setFont(new Font("SansSerif", Font.PLAIN, 11));
        metin.setForeground(SOLUK_METIN_RENGI);

        oge.add(simgePaneli);
        oge.add(metin);
        ustPanel.add(oge);
    }

    private void gorunumuYenile() {
        SimulasyonAdimKaydi kayit = adimKayitlari.get(gecerliKareIndeksi);
        int toplamKomutSayisi = simulasyon.komutlariAl().size();

        kareSayacEtiketi.setText(String.format("%d / %d (Komut %d/%d)",
                gecerliKareIndeksi, adimKayitlari.size() - 1, kayit.komutIndeksiniAl(), toplamKomutSayisi));
        teslimSayisiEtiketi.setText(kayit.teslimEdilenSayisiniAl() + " / " + kayit.robotDurumlariniAl().size());
        toplamEnerjiEtiketi.setText(String.valueOf(kayit.toplamKalanEnerjiyiAl()));
        olayAciklamaEtiketi.setText(kayit.olayAciklamasiniAl());

        // Komut listesi
        komutListesiPaneli.removeAll();
        List<Komut> komutlar = simulasyon.komutlariAl();
        for (int indeks = 0; indeks < komutlar.size(); indeks++) {
            boolean aktif = (indeks + 1) == kayit.komutIndeksiniAl();
            YuvarlakPanel satir = new YuvarlakPanel(
                    aktif ? VURGU_TURKUAZ : KART_IC_MORU,
                    aktif ? VURGU_TURKUAZ : KENARLIK_RENGI,
                    16);
            satir.setLayout(new BorderLayout());
            satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            satir.setBorder(new EmptyBorder(4, 10, 4, 8));

            JLabel siraEtiketi = new JLabel((indeks + 1) + ". " + komutlar.get(indeks).gorunumMetniniAl());
            siraEtiketi.setFont(new Font("SansSerif", Font.BOLD, 12));
            siraEtiketi.setForeground(aktif ? new Color(15, 23, 42) : ANA_METIN_RENGI);

            JPanel sagKisim = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
            sagKisim.setOpaque(false);

            if (aktif) {
                JLabel durumIsareti = new JLabel("AKTİF");
                durumIsareti.setFont(new Font("SansSerif", Font.BOLD, 10));
                durumIsareti.setForeground(new Color(15, 23, 42));
                sagKisim.add(durumIsareti);
            }

            final int silinecekIndeks = indeks;
            JButton silButonu = new JButton("×");
            silButonu.setFont(new Font("SansSerif", Font.BOLD, 15));
            silButonu.setForeground(aktif ? new Color(15, 23, 42) : VURGU_PEMBE);
            silButonu.setOpaque(false);
            silButonu.setContentAreaFilled(false);
            silButonu.setBorderPainted(false);
            silButonu.setFocusPainted(false);
            silButonu.setBorder(new EmptyBorder(0, 6, 0, 4));
            silButonu.setPreferredSize(new Dimension(26, 24));
            silButonu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            silButonu.setToolTipText("Bu komutu sil");
            silButonu.addActionListener(ev -> {
                oynatmayiDurdur();
                List<Komut> guncelKomutlar = new ArrayList<>(simulasyon.komutlariAl());
                guncelKomutlar.remove(silinecekIndeks);
                simulasyonuBastanYenidenCalistir(tazeBaslangicRobotlariniOlustur(), guncelKomutlar);
            });
            sagKisim.add(silButonu);

            satir.add(siraEtiketi, BorderLayout.WEST);
            satir.add(sagKisim, BorderLayout.EAST);

            komutListesiPaneli.add(satir);
            komutListesiPaneli.add(Box.createVerticalStrut(5));
        }
        komutListesiPaneli.revalidate();
        komutListesiPaneli.repaint();

        // Robot balon kartları
        robotlarListesiPaneli.removeAll();
        for (SimulasyonAdimKaydi.RobotAnlikDurumu robotDurumu : kayit.robotDurumlariniAl()) {
            Color temelRenk = ROBOT_RENKLERI[(robotDurumu.numarayiAl() - 1) % ROBOT_RENKLERI.length];
            boolean takildi = robotTakildiMi(robotDurumu.numarayiAl());
            boolean soluk = robotDurumu.durumuAl() == RobotDurumu.ENERJISIZ || takildi;
            Color robotRengi = soluk ? rengiSoldur(temelRenk) : temelRenk;
            YuvarlakPanel kart = new YuvarlakPanel(soluk ? ARKA_PLAN_UZAY : KART_IC_MORU, KENARLIK_RENGI, 20);
            kart.setLayout(new BorderLayout(10, 4));
            kart.setBorder(new EmptyBorder(8, 10, 8, 10));
            kart.setAlignmentX(Component.LEFT_ALIGNMENT);

            YuvarlakPanel rozet = new YuvarlakPanel(robotRengi, soluk ? SOLUK_METIN_RENGI : Color.WHITE, 99);
            rozet.setLayout(new GridBagLayout());
            rozet.setPreferredSize(new Dimension(34, 34));
            JLabel rozetYazi = new JLabel("R" + robotDurumu.numarayiAl());
            rozetYazi.setFont(new Font("SansSerif", Font.BOLD, 12));
            rozetYazi.setForeground(new Color(15, 23, 42));
            rozet.add(rozetYazi);

            JPanel ortaBilgi = new JPanel();
            ortaBilgi.setLayout(new BoxLayout(ortaBilgi, BoxLayout.Y_AXIS));
            ortaBilgi.setOpaque(false);

            JLabel adEtiketi = new JLabel("R" + robotDurumu.numarayiAl() + " • " + robotDurumu.govdeTurunuAl());
            adEtiketi.setFont(new Font("SansSerif", Font.BOLD, 12));
            adEtiketi.setForeground(soluk ? SOLUK_METIN_RENGI : ANA_METIN_RENGI);

            JLabel konumVeYetenek = new JLabel(String.format("(%d, %d) • %s • %s",
                    robotDurumu.konumXAl(), robotDurumu.konumYAl(),
                    robotDurumu.yonuAl().name(), robotDurumu.yetenekAciklamasiniAl()));
            konumVeYetenek.setFont(new Font("SansSerif", Font.PLAIN, 10));
            konumVeYetenek.setForeground(SOLUK_METIN_RENGI);

            JProgressBar enerjiCubugu = new JProgressBar(0, baslangicEnerjisi);
            enerjiCubugu.setValue(Math.min(baslangicEnerjisi, robotDurumu.enerjiyiAl()));
            enerjiCubugu.setStringPainted(true);
            enerjiCubugu.setString("Enerji: " + robotDurumu.enerjiyiAl());
            enerjiCubugu.setFont(new Font("SansSerif", Font.BOLD, 10));
            enerjiCubugu.setForeground(robotRengi);
            enerjiCubugu.setBackground(ARKA_PLAN_UZAY);
            enerjiCubugu.setBorderPainted(false);
            enerjiCubugu.setPreferredSize(new Dimension(120, 15));

            ortaBilgi.add(adEtiketi);
            ortaBilgi.add(konumVeYetenek);
            ortaBilgi.add(Box.createVerticalStrut(3));
            ortaBilgi.add(enerjiCubugu);

            String durumMetni;
            Color durumRengi;
            if (robotDurumu.durumuAl() == RobotDurumu.TESLIM) {
                durumMetni = "TESLİM";
                durumRengi = VURGU_NANE;
            } else if (robotDurumu.durumuAl() == RobotDurumu.ENERJISIZ) {
                durumMetni = "BİTTİ";
                durumRengi = VURGU_PEMBE;
            } else if (takildi) {
                durumMetni = "TAKILDI";
                durumRengi = VURGU_ALTIN;
            } else {
                durumMetni = "YOLDA";
                durumRengi = VURGU_TURKUAZ;
            }

            YuvarlakPanel durumRozeti = new YuvarlakPanel(ARKA_PLAN_UZAY, durumRengi, 14);
            durumRozeti.setLayout(new GridBagLayout());
            durumRozeti.setBorder(new EmptyBorder(3, 8, 3, 8));
            JLabel durumYazi = new JLabel(durumMetni);
            durumYazi.setForeground(durumRengi);
            durumYazi.setFont(new Font("SansSerif", Font.BOLD, 10));
            durumRozeti.add(durumYazi);

            JPanel robotSagKisim = new JPanel();
            robotSagKisim.setLayout(new BoxLayout(robotSagKisim, BoxLayout.X_AXIS));
            robotSagKisim.setOpaque(false);
            robotSagKisim.add(durumRozeti);
            robotSagKisim.add(Box.createHorizontalStrut(6));

            final int silinecekRobotNo = robotDurumu.numarayiAl();
            JButton robotSilButonu = balonButonOlustur("×", new Color(190, 24, 93), Color.WHITE);
            robotSilButonu.setFont(new Font("SansSerif", Font.BOLD, 14));
            robotSilButonu.setBorder(new EmptyBorder(2, 8, 2, 8));
            robotSilButonu.setToolTipText("Bu robotu sil");
            robotSilButonu.addActionListener(ev -> {
                oynatmayiDurdur();
                List<Robot> guncelRobotlar = tazeBaslangicRobotlariniOlustur();
                guncelRobotlar.removeIf(r -> r.numarayiAl() == silinecekRobotNo);
                simulasyonuBastanYenidenCalistir(guncelRobotlar, new ArrayList<>(simulasyon.komutlariAl()));
            });
            robotSagKisim.add(robotSilButonu);

            kart.add(rozet, BorderLayout.WEST);
            kart.add(ortaBilgi, BorderLayout.CENTER);
            kart.add(robotSagKisim, BorderLayout.EAST);
            kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, kart.getPreferredSize().height));

            robotlarListesiPaneli.add(kart);
            robotlarListesiPaneli.add(Box.createVerticalStrut(6));
        }
        robotlarListesiPaneli.revalidate();
        robotlarListesiPaneli.repaint();

        haritaPaneli.repaint();
    }

    private void yeniKomutEkle() {
        String girilenMetin = yeniKomutAlani.getText().trim().toUpperCase();
        if (girilenMetin.isEmpty()) {
            return;
        }
        oynatmayiDurdur();
        try {
            int yeniKomutNo = simulasyon.komutlariAl().size() + 1;
            Komut yeniKomut = KomutFabrikasi.ayristir(girilenMetin, "Arayüz", yeniKomutNo);

            List<Komut> yeniKomutListesi = new ArrayList<>(simulasyon.komutlariAl());
            yeniKomutListesi.add(yeniKomut);

            simulasyonuBastanYenidenCalistir(tazeBaslangicRobotlariniOlustur(), yeniKomutListesi);
            yeniKomutAlani.setText("");
        } catch (GecersizGirdiIstisnasi hata) {
            JOptionPane.showMessageDialog(this, hata.getMessage(), "Geçersiz Komut", JOptionPane.ERROR_MESSAGE);
        }
    }

    private List<Robot> tazeBaslangicRobotlariniOlustur() {
        SimulasyonAdimKaydi baslangicKaydi = adimKayitlari.get(0);
        List<Robot> tazeRobotlar = new ArrayList<>();
        for (SimulasyonAdimKaydi.RobotAnlikDurumu durum : baslangicKaydi.robotDurumlariniAl()) {
            tazeRobotlar.add(new Robot(
                    durum.numarayiAl(),
                    GovdeFabrikasi.olustur(durum.govdeTurunuAl()),
                    durum.konumXAl(),
                    durum.konumYAl(),
                    durum.enerjiyiAl()));
        }
        return tazeRobotlar;
    }

    private void simulasyonuBastanYenidenCalistir(List<Robot> baslangicRobotlari, List<Komut> komutListesi) {
        SimulasyonYoneticisi yeniSimulasyon = new SimulasyonYoneticisi(
                simulasyon.haritayiAl(), baslangicRobotlari, komutListesi);
        yeniSimulasyon.calistir();
        this.simulasyon = yeniSimulasyon;
        this.adimKayitlari = yeniSimulasyon.adimKayitlariniAl();
        this.baslangicEnerjisi = baslangicEnerjisiniHesapla();
        this.gecerliKareIndeksi = Math.min(gecerliKareIndeksi, adimKayitlari.size() - 1);
        gorunumuYenile();
    }

    private void zeminFircasiListesiniDoldur() {
        Object oncekiSecim = zeminFircasiSecici.getSelectedItem();
        zeminFircasiSecici.removeAllItems();
        zeminFircasiSecici.addItem("Zemin Seç (Tıkla)");
        for (Zemin zemin : ZeminFabrikasi.tumZeminleriAl()) {
            zeminFircasiSecici.addItem(zemin.semboluAl() + "  " + zemin.adiniAl());
        }
        if (oncekiSecim != null) {
            zeminFircasiSecici.setSelectedItem(oncekiSecim);
        }
    }

    private void robotVeGovdeEklemePenceresiAc() {
        oynatmayiDurdur();
        List<Robot> mevcutBaslangicRobotlari = tazeBaslangicRobotlariniOlustur();
        int sonrakiNumara = 1;
        for (Robot r : mevcutBaslangicRobotlari) {
            if (r.numarayiAl() >= sonrakiNumara) {
                sonrakiNumara = r.numarayiAl() + 1;
            }
        }
        if (sonrakiNumara > SimulasyonSabitleri.EN_FAZLA_ROBOT_NO) {
            JOptionPane.showMessageDialog(this,
                    "En fazla " + SimulasyonSabitleri.EN_FAZLA_ROBOT_NO + " robot eklenebilir.",
                    "Sınır Doldu", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<String> govdeSecici = new JComboBox<>(GovdeFabrikasi.kayitliTurleriAl().toArray(new String[0]));
        govdeSecici.addItem("+ Yeni Özel Gövde Tanımla");

        JTextField ozelAdAlani = new JTextField("OZEL_GOVDE");
        JCheckBox ucabilirKutusu = new JCheckBox("Uçabilir");
        JCheckBox atlayabilirKutusu = new JCheckBox("Atlayabilir");
        JCheckBox kayabilirKutusu = new JCheckBox("Kayabilir");
        JCheckBox yuzebilirKutusu = new JCheckBox("Yüzebilir");

        // Her zemin için enerji maliyeti seçimi (sabit kurallı olanlar hariç)
        Map<Character, JTextField> zeminMaliyetAlanlari = new HashMap<>();
        Map<Character, JCheckBox> zeminGecemezKutulari = new HashMap<>();

        JPanel ozelGovdePaneli = new JPanel();
        ozelGovdePaneli.setLayout(new BoxLayout(ozelGovdePaneli, BoxLayout.Y_AXIS));
        ozelGovdePaneli.setBorder(BorderFactory.createTitledBorder("Özel Gövde Özellikleri ve Zemin Enerjileri"));

        JPanel adVeYetenekPaneli = new JPanel(new GridLayout(3, 2, 6, 4));
        adVeYetenekPaneli.add(new JLabel("Yeni Gövde Adı:"));
        adVeYetenekPaneli.add(ozelAdAlani);
        adVeYetenekPaneli.add(ucabilirKutusu);
        adVeYetenekPaneli.add(atlayabilirKutusu);
        adVeYetenekPaneli.add(kayabilirKutusu);
        adVeYetenekPaneli.add(yuzebilirKutusu);
        ozelGovdePaneli.add(adVeYetenekPaneli);
        ozelGovdePaneli.add(Box.createVerticalStrut(6));

        JPanel zeminMaliyetPaneli = new JPanel(new GridLayout(0, 3, 6, 4));
        zeminMaliyetPaneli.add(new JLabel("<html><b>Zemin</b></html>"));
        zeminMaliyetPaneli.add(new JLabel("<html><b>Enerji</b></html>"));
        zeminMaliyetPaneli.add(new JLabel("<html><b>Durum</b></html>"));

        for (Zemin zemin : ZeminFabrikasi.tumZeminleriAl()) {
            char sembol = zemin.semboluAl();
            zeminMaliyetPaneli.add(new JLabel(sembol + " " + zemin.adiniAl()));
            if (sembol == '.' || sembol == 'H') {
                JTextField sabitAlan = new JTextField("1");
                sabitAlan.setEnabled(false);
                zeminMaliyetPaneli.add(sabitAlan);
                zeminMaliyetPaneli.add(new JLabel("Sabit kural (1)"));
            } else if (sembol == 'X') {
                JTextField sabitAlan = new JTextField("-");
                sabitAlan.setEnabled(false);
                zeminMaliyetPaneli.add(sabitAlan);
                zeminMaliyetPaneli.add(new JLabel("Sabit (Geçemez)"));
            } else {
                String varsayilan = (sembol == 'K' || sembol == 'L') ? "3" : (sembol == '~' ? "1" : "2");
                JTextField maliyetAlani = new JTextField(varsayilan);
                JCheckBox gecemezKutusu = new JCheckBox("Geçemez", sembol == '~');
                maliyetAlani.setEnabled(!gecemezKutusu.isSelected());
                gecemezKutusu.addActionListener(ev -> maliyetAlani.setEnabled(!gecemezKutusu.isSelected()));
                zeminMaliyetAlanlari.put(sembol, maliyetAlani);
                zeminGecemezKutulari.put(sembol, gecemezKutusu);
                zeminMaliyetPaneli.add(maliyetAlani);
                zeminMaliyetPaneli.add(gecemezKutusu);
            }
        }
        ozelGovdePaneli.add(zeminMaliyetPaneli);
        ozelGovdePaneli.setVisible(false);

        // Başlangıç için ilk boş (robot olmayan ve engel olmayan) hücreyi bul
        IzgaraHarita harita = simulasyon.haritayiAl();
        int bosX = 0;
        int bosY = 0;
        boolean bosBulundu = false;
        for (int satir = 0; satir < harita.yuksekligiAl() && !bosBulundu; satir++) {
            for (int sutun = 0; sutun < harita.genisligiAl() && !bosBulundu; sutun++) {
                if (harita.zeminiAl(sutun, satir).gecisiEngellerMi()) {
                    continue;
                }
                boolean dolu = false;
                for (Robot r : mevcutBaslangicRobotlari) {
                    if (r.konumXAl() == sutun && r.konumYAl() == satir) {
                        dolu = true;
                        break;
                    }
                }
                if (!dolu) {
                    bosX = sutun;
                    bosY = satir;
                    bosBulundu = true;
                }
            }
        }

        JTextField konumXAlani = new JTextField(String.valueOf(bosX));
        JTextField konumYAlani = new JTextField(String.valueOf(bosY));
        JTextField enerjiAlani = new JTextField(String.valueOf(baslangicEnerjisi));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        JPanel ustForm = new JPanel(new GridLayout(4, 2, 8, 6));
        ustForm.add(new JLabel("Gövde Türü:"));
        ustForm.add(govdeSecici);
        ustForm.add(new JLabel("Başlangıç X:"));
        ustForm.add(konumXAlani);
        ustForm.add(new JLabel("Başlangıç Y:"));
        ustForm.add(konumYAlani);
        ustForm.add(new JLabel("Başlangıç Enerjisi:"));
        ustForm.add(enerjiAlani);

        form.add(ustForm);
        form.add(Box.createVerticalStrut(8));
        form.add(ozelGovdePaneli);

        govdeSecici.addActionListener(e -> {
            boolean ozelSecildi = "+ Yeni Özel Gövde Tanımla".equals(govdeSecici.getSelectedItem());
            ozelGovdePaneli.setVisible(ozelSecildi);
            Window pencere = SwingUtilities.getWindowAncestor(form);
            if (pencere != null) {
                pencere.pack();
            }
        });

        int sonuc = JOptionPane.showConfirmDialog(this, form,
                "Robot #" + sonrakiNumara + " / Gövde Ekle", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (sonuc != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            int x = Integer.parseInt(konumXAlani.getText().trim());
            int y = Integer.parseInt(konumYAlani.getText().trim());
            int enerji = Integer.parseInt(enerjiAlani.getText().trim());

            if (!harita.sinirlarIcindeMi(x, y)) {
                throw new IllegalArgumentException("Konum harita sınırları dışında.");
            }
            if (enerji < 0) {
                throw new IllegalArgumentException("Enerji negatif olamaz.");
            }
            for (Robot r : mevcutBaslangicRobotlari) {
                if (r.konumXAl() == x && r.konumYAl() == y) {
                    throw new IllegalArgumentException("Bu hücrede zaten başka bir robot başlıyor.");
                }
            }

            String secilenGovdeAdi = (String) govdeSecici.getSelectedItem();
            if ("+ Yeni Özel Gövde Tanımla".equals(secilenGovdeAdi)) {
                String yeniAd = ozelAdAlani.getText().trim().toUpperCase().replaceAll("\\s+", "_");
                if (yeniAd.isEmpty()) {
                    throw new IllegalArgumentException("Gövde adı boş olamaz.");
                }
                Map<Character, Integer> ozelMaliyetler = new HashMap<>();
                for (Map.Entry<Character, JTextField> kayit : zeminMaliyetAlanlari.entrySet()) {
                    char sembol = kayit.getKey();
                    if (zeminGecemezKutulari.get(sembol).isSelected()) {
                        ozelMaliyetler.put(sembol, -1);
                    } else {
                        int maliyet = Integer.parseInt(kayit.getValue().getText().trim());
                        if (maliyet < 0) {
                            throw new IllegalArgumentException("Enerji maliyeti negatif olamaz.");
                        }
                        ozelMaliyetler.put(sembol, maliyet);
                    }
                }

                boolean ucabilir = ucabilirKutusu.isSelected();
                boolean atlayabilir = atlayabilirKutusu.isSelected();
                boolean kayabilir = kayabilirKutusu.isSelected();
                boolean yuzebilir = yuzebilirKutusu.isSelected();
                String aciklama = (ucabilir || atlayabilir || kayabilir || yuzebilir)
                        ? String.join(", ",
                                ucabilir ? "uçabilir" : "",
                                atlayabilir ? "atlayabilir" : "",
                                kayabilir ? "kayabilir" : "",
                                yuzebilir ? "yüzebilir" : "")
                                .replaceAll("^(, )+|(, )+$", "").replaceAll("(, ){2,}", ", ")
                        : "özel maliyetli";

                GovdeFabrikasi.kaydet(yeniAd, () -> new Govde() {
                    @Override
                    public String turAdiniAl() {
                        return yeniAd;
                    }

                    @Override
                    public String yetenekAciklamasiniAl() {
                        return aciklama;
                    }

                    @Override
                    public boolean ucabilirMi() {
                        return ucabilir;
                    }

                    @Override
                    public boolean atlayabilirMi() {
                        return atlayabilir;
                    }

                    @Override
                    public boolean kayabilirMi() {
                        return kayabilir;
                    }

                    @Override
                    public boolean yuzebilirMi() {
                        return yuzebilir;
                    }

                    @Override
                    public Integer ozelZeminMaliyetiAl(char zeminSembolu) {
                        return ozelMaliyetler.get(zeminSembolu);
                    }
                });
                secilenGovdeAdi = yeniAd;
            }

            Govde govde = GovdeFabrikasi.olustur(secilenGovdeAdi);
            mevcutBaslangicRobotlari.add(new Robot(sonrakiNumara, govde, x, y, enerji));
            simulasyonuBastanYenidenCalistir(mevcutBaslangicRobotlari, new ArrayList<>(simulasyon.komutlariAl()));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sayısal alanlara geçerli tam sayı girilmelidir.", "Hata", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void yeniZeminTanimlaPenceresiAc() {
        oynatmayiDurdur();
        JTextField sembolAlani = new JTextField("M");
        JTextField adAlani = new JTextField("Manyetik Alan");
        JCheckBox kayganKutusu = new JCheckBox("Kaygan Zemin");
        JCheckBox teslimKutusu = new JCheckBox("Teslim Noktası");

        JPanel ustBilgi = new JPanel(new GridLayout(3, 2, 8, 6));
        ustBilgi.add(new JLabel("Tek Karakter Sembol:"));
        ustBilgi.add(sembolAlani);
        ustBilgi.add(new JLabel("Zemin Adı:"));
        ustBilgi.add(adAlani);
        ustBilgi.add(kayganKutusu);
        ustBilgi.add(teslimKutusu);

        Map<String, JTextField> govdeMaliyetAlanlari = new HashMap<>();
        Map<String, JCheckBox> govdeGecemezKutulari = new HashMap<>();

        JPanel govdeMaliyetPaneli = new JPanel(new GridLayout(0, 3, 6, 4));
        govdeMaliyetPaneli.setBorder(BorderFactory.createTitledBorder("Robot Gövdelerine Göre Enerji Maliyeti"));
        govdeMaliyetPaneli.add(new JLabel("<html><b>Gövde Türü</b></html>"));
        govdeMaliyetPaneli.add(new JLabel("<html><b>Enerji</b></html>"));
        govdeMaliyetPaneli.add(new JLabel("<html><b>Geçiş</b></html>"));

        for (String govdeTuru : GovdeFabrikasi.kayitliTurleriAl()) {
            JTextField maliyetAlani = new JTextField("HAVALI".equals(govdeTuru) ? "1" : "2");
            JCheckBox gecemezKutusu = new JCheckBox("Geçemez");
            gecemezKutusu.addActionListener(ev -> maliyetAlani.setEnabled(!gecemezKutusu.isSelected()));
            govdeMaliyetAlanlari.put(govdeTuru, maliyetAlani);
            govdeGecemezKutulari.put(govdeTuru, gecemezKutusu);
            govdeMaliyetPaneli.add(new JLabel(govdeTuru));
            govdeMaliyetPaneli.add(maliyetAlani);
            govdeMaliyetPaneli.add(gecemezKutusu);
        }

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(ustBilgi);
        form.add(Box.createVerticalStrut(8));
        form.add(govdeMaliyetPaneli);

        int sonuc = JOptionPane.showConfirmDialog(this, form,
                "Yeni Zemin Türü Tanımla", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (sonuc != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String sembolMetni = sembolAlani.getText().trim();
            if (sembolMetni.length() != 1 || Character.isDigit(sembolMetni.charAt(0))) {
                throw new IllegalArgumentException("Sembol tek bir karakter olmalı ve rakam olmamalıdır.");
            }
            char sembol = sembolMetni.charAt(0);
            String zeminAdi = adAlani.getText().trim();
            if (zeminAdi.isEmpty()) {
                throw new IllegalArgumentException("Zemin adı boş olamaz.");
            }

            Map<String, Integer> govdeMaliyetleri = new HashMap<>();
            for (String govdeTuru : govdeMaliyetAlanlari.keySet()) {
                if (govdeGecemezKutulari.get(govdeTuru).isSelected()) {
                    govdeMaliyetleri.put(govdeTuru, -1);
                } else {
                    int maliyet = Integer.parseInt(govdeMaliyetAlanlari.get(govdeTuru).getText().trim());
                    if (maliyet < 0) {
                        throw new IllegalArgumentException("Enerji maliyeti negatif olamaz.");
                    }
                    govdeMaliyetleri.put(govdeTuru, maliyet);
                }
            }

            boolean kayganMi = kayganKutusu.isSelected();
            boolean teslimMi = teslimKutusu.isSelected();

            Zemin yeniZemin = new Zemin() {
                @Override
                public char semboluAl() {
                    return sembol;
                }

                @Override
                public String adiniAl() {
                    return zeminAdi;
                }

                @Override
                public boolean kayganZeminMi() {
                    return kayganMi;
                }

                @Override
                public boolean teslimNoktasiMi() {
                    return teslimMi;
                }

                @Override
                public boolean girisiCozumle(Robot robot, SimulasyonBaglami baglam, int hedefX, int hedefY, int yatayYon, int dikeyYon) {
                    int maliyet = govdeMaliyetleri.getOrDefault(robot.govdeyiAl().turAdiniAl(), 1);
                    if (maliyet < 0) {
                        return false;
                    }
                    if (!standartGecisDene(robot, hedefX, hedefY, maliyet)) {
                        return false;
                    }
                    if (teslimMi) {
                        robot.teslimEdildiOlarakIsaretle();
                        return false;
                    }
                    return true;
                }
            };

            ZeminFabrikasi.kaydet(yeniZemin);
            zeminFircasiListesiniDoldur();
            zeminFircasiSecici.setSelectedItem(sembol + "  " + zeminAdi);
            rehberOgesiEkle(rehberKarti, sembol, zeminAdi);
            rehberKarti.revalidate();
            rehberKarti.repaint();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enerji maliyetleri tam sayı olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void kaydirmaCubugunuBicimlendir(JScrollBar kaydirmaCubugu) {
        kaydirmaCubugu.setUnitIncrement(18);
        kaydirmaCubugu.setPreferredSize(new Dimension(8, 0));
        kaydirmaCubugu.setOpaque(false);
        kaydirmaCubugu.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(129, 140, 248, 170);
                this.trackColor = KART_MORU;
            }

            @Override
            protected JButton createDecreaseButton(int yon) {
                return bosKaydirmaButonu();
            }

            @Override
            protected JButton createIncreaseButton(int yon) {
                return bosKaydirmaButonu();
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(KART_MORU);
                g2.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
                g2.dispose();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty() || !kaydirmaCubugu.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 1, r.y + 2, r.width - 2, Math.max(16, r.height - 4), 8, 8);
                g2.dispose();
            }

            private JButton bosKaydirmaButonu() {
                JButton buton = new JButton();
                buton.setPreferredSize(new Dimension(0, 0));
                buton.setMinimumSize(new Dimension(0, 0));
                buton.setMaximumSize(new Dimension(0, 0));
                return buton;
            }
        });
    }

    private boolean robotTakildiMi(int robotNumarasi) {
        String robotEtiketi = ", R" + robotNumarasi + " ";
        for (int indeks = gecerliKareIndeksi; indeks >= 1; indeks--) {
            SimulasyonAdimKaydi adim = adimKayitlari.get(indeks);
            String aciklama = adim.olayAciklamasiniAl();
            if (aciklama.contains(robotEtiketi)) {
                if (!aciklama.contains("(ILERI ")) {
                    return false;
                }
                SimulasyonAdimKaydi onceki = adimKayitlari.get(indeks - 1);
                SimulasyonAdimKaydi.RobotAnlikDurumu simdikiDurum = robotDurumunuBul(adim, robotNumarasi);
                SimulasyonAdimKaydi.RobotAnlikDurumu oncekiDurum = robotDurumunuBul(onceki, robotNumarasi);
                if (simdikiDurum == null || oncekiDurum == null) {
                    return false;
                }
                return simdikiDurum.durumuAl() == RobotDurumu.AKTIF
                        && simdikiDurum.konumXAl() == oncekiDurum.konumXAl()
                        && simdikiDurum.konumYAl() == oncekiDurum.konumYAl();
            }
        }
        return false;
    }

    private static SimulasyonAdimKaydi.RobotAnlikDurumu robotDurumunuBul(SimulasyonAdimKaydi kayit, int robotNumarasi) {
        for (SimulasyonAdimKaydi.RobotAnlikDurumu durum : kayit.robotDurumlariniAl()) {
            if (durum.numarayiAl() == robotNumarasi) {
                return durum;
            }
        }
        return null;
    }

    private static Color rengiSoldur(Color renk) {
        int gri = (renk.getRed() + renk.getGreen() + renk.getBlue()) / 3;
        int kirmizi = (renk.getRed() + gri * 2) / 3;
        int yesil = (renk.getGreen() + gri * 2) / 3;
        int mavi = (renk.getBlue() + gri * 2) / 3;
        return new Color(kirmizi, yesil, mavi, 145);
    }

    private void oynatmayiAcKapa() {
        if (oynatmaZamanlayicisi.isRunning()) {
            oynatmayiDurdur();
        } else {
            if (gecerliKareIndeksi >= adimKayitlari.size() - 1) {
                gecerliKareIndeksi = 0;
            }
            oynatDuraklatButonu.setText("Duraklat");
            oynatmaZamanlayicisi.start();
        }
    }

    private void oynatmayiDurdur() {
        if (oynatmaZamanlayicisi.isRunning()) {
            oynatmaZamanlayicisi.stop();
        }
        oynatDuraklatButonu.setText("Oynat");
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

    private JButton balonButonOlustur(String metin, Color arkaPlan, Color yaziRengi) {
        JButton buton = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics grafik) {
                Graphics2D g2 = (Graphics2D) grafik.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? arkaPlan.brighter() : arkaPlan);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(grafik);
            }
        };
        buton.setContentAreaFilled(false);
        buton.setBorderPainted(false);
        buton.setFocusPainted(false);
        buton.setForeground(yaziRengi);
        buton.setFont(new Font("SansSerif", Font.BOLD, 12));
        buton.setBorder(new EmptyBorder(7, 15, 7, 15));
        buton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return buton;
    }

    private static void zeminHucresiCiz(Graphics2D g2, char sembol, int x, int y, int g, int yk) {
        int yuvarlak = Math.max(6, g / 4);
        switch (sembol) {
            case 'T': // Kum / Toz fırtınası: altın kum tepesi ve uçuşan kum taneleri
                g2.setColor(new Color(217, 119, 6));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(253, 224, 71));
                g2.fillArc(x + 2, y + yk / 2, g - 4, yk / 2 + 2, 0, 180);
                g2.setColor(new Color(254, 249, 195, 220));
                g2.fillOval(x + g / 5, y + yk / 4, Math.max(3, g / 8), Math.max(3, g / 8));
                g2.fillOval(x + (3 * g) / 5, y + yk / 5, Math.max(3, g / 9), Math.max(3, g / 9));
                g2.fillOval(x + g / 2, y + (2 * yk) / 5, Math.max(2, g / 10), Math.max(2, g / 10));
                break;
            case 'K': // Kraterli kaya: yuvarlak gök taşı + krater çukurları
                g2.setColor(new Color(71, 85, 105));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(148, 163, 184));
                g2.fillOval(x + g / 6, y + yk / 6, (2 * g) / 3, (2 * yk) / 3);
                g2.setColor(new Color(51, 65, 85));
                g2.fillOval(x + g / 3, y + yk / 3, g / 4, yk / 4);
                g2.fillOval(x + (3 * g) / 5, y + yk / 2, g / 6, yk / 6);
                break;
            case '~': // Metan gölü: baloncuklu turkuaz sıvı
                g2.setColor(new Color(14, 116, 144));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(103, 232, 249, 210));
                g2.fillOval(x + g / 4, y + yk / 4, Math.max(4, g / 5), Math.max(4, g / 5));
                g2.fillOval(x + (3 * g) / 5, y + yk / 2, Math.max(3, g / 6), Math.max(3, g / 6));
                g2.setColor(new Color(207, 250, 254, 180));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawArc(x + 4, y + (2 * yk) / 3, g - 8, yk / 4, 0, 180);
                break;
            case 'I': // Buz kabuğu: parlak buz kristali (kar tanesi yıldızı)
                g2.setColor(new Color(125, 211, 252));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(224, 242, 254));
                g2.setStroke(new BasicStroke(1.8f));
                int mx = x + g / 2;
                int my = y + yk / 2;
                int kol = Math.max(4, g / 3);
                g2.drawLine(mx - kol, my, mx + kol, my);
                g2.drawLine(mx, my - kol, mx, my + kol);
                g2.drawLine(mx - kol + 2, my - kol + 2, mx + kol - 2, my + kol - 2);
                g2.drawLine(mx + kol - 2, my - kol + 2, mx - kol + 2, my + kol - 2);
                break;
            case 'L': // Lav akıntısı: kızıl magma ve parlayan lav baloncukları
                g2.setColor(new Color(185, 28, 28));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(249, 115, 22));
                g2.fillOval(x + g / 5, y + yk / 3, g / 3, yk / 3);
                g2.fillOval(x + (3 * g) / 5, y + yk / 5, g / 4, yk / 4);
                g2.setColor(new Color(253, 224, 71));
                g2.fillOval(x + g / 4, y + yk / 2, Math.max(3, g / 7), Math.max(3, g / 7));
                g2.fillOval(x + (2 * g) / 3, y + (3 * yk) / 5, Math.max(3, g / 8), Math.max(3, g / 8));
                break;
            case 'X': // Engel: yuvarlak köşeli kırmızı-gri bariyer
                g2.setColor(new Color(63, 63, 92));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(VURGU_PEMBE);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawOval(x + 4, y + 4, g - 8, yk - 8);
                g2.drawLine(x + 6, y + 6, x + g - 6, y + yk - 6);
                break;
            case 'H': // Teslim rampası: parlayan nane yeşili hedef balonu
                g2.setColor(new Color(16, 185, 129));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(209, 250, 229));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(x + 3, y + 3, g - 6, yk - 6, yuvarlak, yuvarlak);
                g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, yk / 3)));
                FontMetrics yaziOlcusu = g2.getFontMetrics();
                String rampaSembolu = "H";
                g2.drawString(rampaSembolu, x + (g - yaziOlcusu.stringWidth(rampaSembolu)) / 2,
                        y + (yk + yaziOlcusu.getAscent()) / 2 - 2);
                break;
            default:
                if (sembol == '.') {
                    g2.setColor(new Color(55, 50, 120));
                    g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                    g2.setColor(new Color(129, 140, 248, 70));
                    g2.fillOval(x + g / 2 - 2, y + yk / 2 - 2, 4, 4);
                } else {
                    g2.setColor(new Color(126, 34, 206));
                    g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                    g2.setColor(new Color(233, 213, 255));
                    g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, yk / 3)));
                    FontMetrics ozelYaziOlcusu = g2.getFontMetrics();
                    String s = String.valueOf(sembol);
                    g2.drawString(s, x + (g - ozelYaziOlcusu.stringWidth(s)) / 2,
                            y + (yk + ozelYaziOlcusu.getAscent()) / 2 - 2);
                }
                break;
        }
    }

    /**
     * Yatay taşmayı önleyip yalnızca dikey kaydırmaya izin veren yardımcı panel.
     */
    private static class DikeyKaydirilabilirPanel extends JPanel implements Scrollable {
        DikeyKaydirilabilirPanel() {
            super(new BorderLayout());
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle gorunenAlan, int yon, int yonDegeri) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle gorunenAlan, int yon, int yonDegeri) {
            return 54;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /**
     * Yuvarlak köşeli kart ve rozetler için yardımcı panel.
     */
    private static class YuvarlakPanel extends JPanel {
        private final Color dolguRengi;
        private final Color kenarlikRengi;
        private final int koseYaricapi;

        YuvarlakPanel(Color dolguRengi, Color kenarlikRengi, int koseYaricapi) {
            this.dolguRengi = dolguRengi;
            this.kenarlikRengi = kenarlikRengi;
            this.koseYaricapi = koseYaricapi;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics grafik) {
            Graphics2D g2 = (Graphics2D) grafik.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int r = Math.min(koseYaricapi, Math.min(getWidth(), getHeight()));
            g2.setColor(dolguRengi);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);
            g2.setColor(kenarlikRengi);
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, r, r);
            g2.dispose();
            super.paintComponent(grafik);
        }
    }

    private class HaritaPaneli extends JPanel {

        HaritaPaneli() {
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent olay) {
                    IzgaraHarita harita = simulasyon.haritayiAl();
                    int sutunSayisi = harita.genisligiAl();
                    int satirSayisi = harita.yuksekligiAl();
                    int solBosluk = 32;
                    int ustBosluk = 28;
                    int sagBosluk = 16;
                    int altBosluk = 16;
                    int kullanilabilirGenislik = getWidth() - solBosluk - sagBosluk;
                    int kullanilabilirYukseklik = getHeight() - ustBosluk - altBosluk;
                    int hucreBoyutu = Math.max(24, Math.min(kullanilabilirGenislik / sutunSayisi, kullanilabilirYukseklik / satirSayisi));
                    int baslangicX = solBosluk + (kullanilabilirGenislik - hucreBoyutu * sutunSayisi) / 2;
                    int baslangicY = ustBosluk + (kullanilabilirYukseklik - hucreBoyutu * satirSayisi) / 2;

                    int sutun = (olay.getX() - baslangicX) / hucreBoyutu;
                    int satir = (olay.getY() - baslangicY) / hucreBoyutu;
                    if (olay.getX() < baslangicX || olay.getY() < baslangicY || !harita.sinirlarIcindeMi(sutun, satir)) {
                        return;
                    }

                    boolean sagTik = SwingUtilities.isRightMouseButton(olay);
                    if (!sagTik && zeminFircasiSecici != null && zeminFircasiSecici.getSelectedIndex() > 0) {
                        String secim = (String) zeminFircasiSecici.getSelectedItem();
                        if (secim != null && !secim.isEmpty()) {
                            Zemin secilenZemin = ZeminFabrikasi.semboldenAl(secim.charAt(0));
                            if (secilenZemin != null) {
                                oynatmayiDurdur();
                                harita.zeminiAyarla(sutun, satir, secilenZemin);
                                simulasyonuBastanYenidenCalistir(tazeBaslangicRobotlariniOlustur(), new ArrayList<>(simulasyon.komutlariAl()));
                                return;
                            }
                        }
                    }

                    // Fırça seçili değilse veya sağ tıklandıysa doğrudan hücre için zemin menüsü aç
                    JPopupMenu zeminMenusu = new JPopupMenu();
                    for (Zemin zemin : ZeminFabrikasi.tumZeminleriAl()) {
                        JMenuItem oge = new JMenuItem(zemin.semboluAl() + "  " + zemin.adiniAl());
                        oge.addActionListener(e -> {
                            oynatmayiDurdur();
                            harita.zeminiAyarla(sutun, satir, zemin);
                            simulasyonuBastanYenidenCalistir(tazeBaslangicRobotlariniOlustur(), new ArrayList<>(simulasyon.komutlariAl()));
                        });
                        zeminMenusu.add(oge);
                    }
                    zeminMenusu.show(HaritaPaneli.this, olay.getX(), olay.getY());
                }
            });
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
            int hucreBoyutu = Math.max(24, Math.min(kullanilabilirGenislik / sutunSayisi, kullanilabilirYukseklik / satirSayisi));
            int hucreBoslugu = Math.max(2, hucreBoyutu / 14);

            int izgaraGenisligi = hucreBoyutu * sutunSayisi;
            int izgaraYuksekligi = hucreBoyutu * satirSayisi;
            int baslangicX = solBosluk + (kullanilabilirGenislik - izgaraGenisligi) / 2;
            int baslangicY = ustBosluk + (kullanilabilirYukseklik - izgaraYuksekligi) / 2;

            Graphics2D grafik2D = (Graphics2D) grafik.create();
            grafik2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Eksen etiketleri
            grafik2D.setColor(SOLUK_METIN_RENGI);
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

            // Zemin hücreleri (aralıklı bubbly kutucuklar)
            for (int satir = 0; satir < satirSayisi; satir++) {
                for (int sutun = 0; sutun < sutunSayisi; sutun++) {
                    Zemin zemin = harita.zeminiAl(sutun, satir);
                    int hucreX = baslangicX + sutun * hucreBoyutu + hucreBoslugu;
                    int hucreY = baslangicY + satir * hucreBoyutu + hucreBoslugu;
                    int cizimBoyutu = hucreBoyutu - 2 * hucreBoslugu;
                    zeminHucresiCiz(grafik2D, zemin.semboluAl(), hucreX, hucreY, cizimBoyutu, cizimBoyutu);
                }
            }

            // Balon robotlar
            for (SimulasyonAdimKaydi.RobotAnlikDurumu robotDurumu : kayit.robotDurumlariniAl()) {
                int hucreX = baslangicX + robotDurumu.konumXAl() * hucreBoyutu;
                int hucreY = baslangicY + robotDurumu.konumYAl() * hucreBoyutu;
                Color temelRenk = ROBOT_RENKLERI[(robotDurumu.numarayiAl() - 1) % ROBOT_RENKLERI.length];

                int kenarBoslugu = Math.max(4, hucreBoyutu / 7);
                int cap = hucreBoyutu - 2 * kenarBoslugu;
                int robotX = hucreX + kenarBoslugu;
                int robotY = hucreY + kenarBoslugu;

                boolean takildi = robotTakildiMi(robotDurumu.numarayiAl());
                if (robotDurumu.durumuAl() == RobotDurumu.ENERJISIZ || takildi) {
                    grafik2D.setColor(rengiSoldur(temelRenk));
                } else {
                    grafik2D.setColor(temelRenk);
                }
                grafik2D.fillOval(robotX, robotY, cap, cap);

                // Balon parlama efekti
                grafik2D.setColor(new Color(255, 255, 255, 110));
                grafik2D.fillOval(robotX + cap / 5, robotY + cap / 6, cap / 3, cap / 5);

                grafik2D.setColor(Color.WHITE);
                grafik2D.setStroke(new BasicStroke(2f));
                grafik2D.drawOval(robotX, robotY, cap, cap);

                // Numara
                grafik2D.setColor(new Color(15, 23, 42));
                grafik2D.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, hucreBoyutu / 3)));
                FontMetrics yaziOlcusu = grafik2D.getFontMetrics();
                String numaraMetni = String.valueOf(robotDurumu.numarayiAl());
                grafik2D.drawString(numaraMetni, robotX + (cap - yaziOlcusu.stringWidth(numaraMetni)) / 2,
                        robotY + (cap + yaziOlcusu.getAscent()) / 2 - 2);

                // Yön işareti
                yonIsaretcisiCiz(grafik2D, robotDurumu.yonuAl(), robotX + cap / 2, robotY + cap / 2, cap / 2 + 3);
            }

            grafik2D.dispose();
        }

        private void yonIsaretcisiCiz(Graphics2D grafik2D, Yon yon, int merkezX, int merkezY, int yaricap) {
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

            grafik2D.setColor(Color.WHITE);
            grafik2D.fill(ok);
        }
    }
}
