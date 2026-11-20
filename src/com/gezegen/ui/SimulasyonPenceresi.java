package com.gezegen.ui;

import com.gezegen.exception.GecersizGirdiIstisnasi;
import com.gezegen.io.HaritaOkuyucu;
import com.gezegen.io.KomutOkuyucu;
import com.gezegen.model.Robot;
import com.gezegen.model.RobotDurumu;
import com.gezegen.model.body.GovdeFabrikasi;
import com.gezegen.model.command.Komut;
import com.gezegen.model.command.KomutFabrikasi;
import com.gezegen.model.terrain.Zemin;
import com.gezegen.model.terrain.ZeminFabrikasi;
import com.gezegen.simulation.SimulasyonAdimKaydi;
import com.gezegen.simulation.SimulasyonYoneticisi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Gezegen Postacıları simülasyonunun ana penceresi.
 * Alt bileşenler ArayuzTemasi, HaritaCizimPaneli ve EklemeDiyaloglari sınıflarına ayrılmıştır.
 */
public class SimulasyonPenceresi extends JFrame {

    private SimulasyonYoneticisi simulasyon;
    private List<SimulasyonAdimKaydi> adimKayitlari;
    private int gecerliKareIndeksi = 0;
    private int baslangicEnerjisi = 1;

    private HaritaCizimPaneli haritaPaneli;
    private JLabel kareSayacEtiketi;
    private JLabel teslimSayisiEtiketi;
    private JLabel toplamEnerjiEtiketi;
    private JLabel olayAciklamaEtiketi;
    private JPanel komutListesiPaneli;
    private JPanel robotlarListesiPaneli;
    private JTextField yeniKomutAlani;
    private JComboBox<String> zeminFircasiSecici;
    private ArayuzTemasi.YuvarlakPanel rehberKarti;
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
        int enYuksekEnerji = 1;
        for (SimulasyonAdimKaydi.RobotAnlikDurumu durum : adimKayitlari.get(0).robotDurumlariniAl()) {
            enYuksekEnerji = Math.max(enYuksekEnerji, durum.enerjiyiAl());
        }
        return enYuksekEnerji;
    }

    private void arayuzuHazirla() {
        setTitle("Gezegen Postacıları");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(ArayuzTemasi.ARKA_PLAN_UZAY);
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

        ArayuzTemasi.YuvarlakPanel ustKart = new ArayuzTemasi.YuvarlakPanel(
                ArayuzTemasi.KART_MORU, ArayuzTemasi.KENARLIK_RENGI, 24);
        ustKart.setLayout(new BorderLayout(16, 0));
        ustKart.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel baslikBolumu = new JPanel();
        baslikBolumu.setLayout(new BoxLayout(baslikBolumu, BoxLayout.Y_AXIS));
        baslikBolumu.setOpaque(false);

        JLabel baslik = new JLabel("Gezegen Postacıları");
        baslik.setFont(new Font("SansSerif", Font.BOLD, 22));
        baslik.setForeground(ArayuzTemasi.ANA_METIN_RENGI);

        JLabel altBaslik = new JLabel("Farklı robot gövdeleriyle gezegen zeminlerini aş ve paketleri teslim rampasına ulaştır!");
        altBaslik.setFont(new Font("SansSerif", Font.PLAIN, 12));
        altBaslik.setForeground(ArayuzTemasi.SOLUK_METIN_RENGI);

        baslikBolumu.add(baslik);
        baslikBolumu.add(Box.createVerticalStrut(2));
        baslikBolumu.add(altBaslik);

        JPanel sagBilgiVeButon = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        sagBilgiVeButon.setOpaque(false);

        teslimSayisiEtiketi = new JLabel();
        toplamEnerjiEtiketi = new JLabel();
        kareSayacEtiketi = new JLabel();

        sagBilgiVeButon.add(ozetBalonuOlustur("TESLİM", teslimSayisiEtiketi, ArayuzTemasi.VURGU_NANE));
        sagBilgiVeButon.add(ozetBalonuOlustur("KALAN ENERJİ", toplamEnerjiEtiketi, ArayuzTemasi.VURGU_TURKUAZ));
        sagBilgiVeButon.add(ozetBalonuOlustur("ADIM", kareSayacEtiketi, ArayuzTemasi.VURGU_ALTIN));

        JButton dosyaSecButonu = ArayuzTemasi.balonButonOlustur("Dosya Seç", ArayuzTemasi.VURGU_PEMBE, Color.WHITE);
        dosyaSecButonu.addActionListener(olay -> dosyalariSecVeYenidenYukle());
        sagBilgiVeButon.add(dosyaSecButonu);

        ustKart.add(baslikBolumu, BorderLayout.WEST);
        ustKart.add(sagBilgiVeButon, BorderLayout.EAST);

        rehberKarti = new ArayuzTemasi.YuvarlakPanel(ArayuzTemasi.KART_MORU, ArayuzTemasi.KENARLIK_RENGI, 20);
        rehberKarti.setLayout(new GridLayout(0, 4, 12, 4));
        rehberKarti.setBorder(new EmptyBorder(8, 14, 8, 14));

        rehberOgesiEkle('.', "Düz (1)");
        rehberOgesiEkle('T', "Kum/Toz (2 • Havalı savrulur)");
        rehberOgesiEkle('K', "Kaya (3 • Sıçrayan atlar)");
        rehberOgesiEkle('~', "Metan Gölü (Havalı/Yüzen 1)");
        rehberOgesiEkle('I', "Buz (2 • Kızaklı kayar)");
        rehberOgesiEkle('C', "Çamur (3 • Havalı/Amfibi 1)");
        rehberOgesiEkle('X', "Engel");
        rehberOgesiEkle('H', "Teslim (1)");

        ustKapsayici.add(ustKart);
        ustKapsayici.add(Box.createVerticalStrut(8));
        ustKapsayici.add(rehberKarti);
        return ustKapsayici;
    }

    private JPanel ozetBalonuOlustur(String etiketBasligi, JLabel degerEtiketi, Color vurguRengi) {
        ArayuzTemasi.YuvarlakPanel balon = new ArayuzTemasi.YuvarlakPanel(ArayuzTemasi.KART_IC_MORU, vurguRengi, 20);
        balon.setLayout(new BoxLayout(balon, BoxLayout.Y_AXIS));
        balon.setBorder(new EmptyBorder(6, 14, 6, 14));

        JLabel baslik = new JLabel(etiketBasligi);
        baslik.setFont(new Font("SansSerif", Font.BOLD, 9));
        baslik.setForeground(ArayuzTemasi.SOLUK_METIN_RENGI);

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
        ArayuzTemasi.YuvarlakPanel robotlarKarti = new ArayuzTemasi.YuvarlakPanel(
                ArayuzTemasi.KART_MORU, ArayuzTemasi.KENARLIK_RENGI, 24);
        robotlarKarti.setLayout(new BorderLayout(0, 8));
        robotlarKarti.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel robotlarBaslikSatiri = new JPanel(new BorderLayout());
        robotlarBaslikSatiri.setOpaque(false);
        JLabel robotlarBasligi = new JLabel("Robotlar");
        robotlarBasligi.setFont(new Font("SansSerif", Font.BOLD, 15));
        robotlarBasligi.setForeground(ArayuzTemasi.ANA_METIN_RENGI);

        JButton govdeEkleButonu = ArayuzTemasi.balonButonOlustur("+ Gövde / Robot", ArayuzTemasi.VURGU_ALTIN, new Color(15, 23, 42));
        govdeEkleButonu.addActionListener(olay -> {
            oynatmayiDurdur();
            List<Robot> baslangicRobotlari = tazeBaslangicRobotlariniOlustur();
            Robot yeniRobot = EklemeDiyaloglari.robotVeGovdeEkle(
                    this, simulasyon.haritayiAl(), baslangicRobotlari, baslangicEnerjisi);
            if (yeniRobot != null) {
                baslangicRobotlari.add(yeniRobot);
                simulasyonuBastanYenidenCalistir(baslangicRobotlari, new ArrayList<>(simulasyon.komutlariAl()));
            }
        });

        robotlarBaslikSatiri.add(robotlarBasligi, BorderLayout.WEST);
        robotlarBaslikSatiri.add(govdeEkleButonu, BorderLayout.EAST);
        robotlarKarti.add(robotlarBaslikSatiri, BorderLayout.NORTH);

        robotlarListesiPaneli = new JPanel();
        robotlarListesiPaneli.setLayout(new BoxLayout(robotlarListesiPaneli, BoxLayout.Y_AXIS));
        robotlarListesiPaneli.setBackground(ArayuzTemasi.KART_MORU);
        robotlarListesiPaneli.setBorder(new EmptyBorder(0, 0, 0, 6));

        JPanel robotListeKapsayici = new ArayuzTemasi.DikeyKaydirilabilirPanel();
        robotListeKapsayici.setBackground(ArayuzTemasi.KART_MORU);
        robotListeKapsayici.add(robotlarListesiPaneli, BorderLayout.NORTH);

        JScrollPane robotKaydirma = new JScrollPane(robotListeKapsayici);
        robotKaydirma.setBorder(null);
        robotKaydirma.setOpaque(false);
        robotKaydirma.getViewport().setBackground(ArayuzTemasi.KART_MORU);
        robotKaydirma.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        ArayuzTemasi.kaydirmaCubugunuBicimlendir(robotKaydirma.getVerticalScrollBar());
        robotlarKarti.add(robotKaydirma, BorderLayout.CENTER);

        // Alt kart: Komut Listesi + Yeni Komut Ekleme
        ArayuzTemasi.YuvarlakPanel komutlarKarti = new ArayuzTemasi.YuvarlakPanel(
                ArayuzTemasi.KART_MORU, ArayuzTemasi.KENARLIK_RENGI, 24);
        komutlarKarti.setLayout(new BorderLayout(0, 8));
        komutlarKarti.setBorder(new EmptyBorder(14, 14, 14, 14));
        komutlarKarti.setPreferredSize(new Dimension(370, 245));

        JLabel komutBasligi = new JLabel("Komut Listesi");
        komutBasligi.setFont(new Font("SansSerif", Font.BOLD, 15));
        komutBasligi.setForeground(ArayuzTemasi.ANA_METIN_RENGI);
        komutlarKarti.add(komutBasligi, BorderLayout.NORTH);

        komutListesiPaneli = new JPanel();
        komutListesiPaneli.setLayout(new BoxLayout(komutListesiPaneli, BoxLayout.Y_AXIS));
        komutListesiPaneli.setBackground(ArayuzTemasi.KART_MORU);
        komutListesiPaneli.setBorder(new EmptyBorder(0, 0, 0, 6));

        JPanel komutListeKapsayici = new ArayuzTemasi.DikeyKaydirilabilirPanel();
        komutListeKapsayici.setBackground(ArayuzTemasi.KART_MORU);
        komutListeKapsayici.add(komutListesiPaneli, BorderLayout.NORTH);

        JScrollPane komutKaydirma = new JScrollPane(komutListeKapsayici);
        komutKaydirma.setBorder(null);
        komutKaydirma.setOpaque(false);
        komutKaydirma.getViewport().setBackground(ArayuzTemasi.KART_MORU);
        komutKaydirma.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        ArayuzTemasi.kaydirmaCubugunuBicimlendir(komutKaydirma.getVerticalScrollBar());
        komutlarKarti.add(komutKaydirma, BorderLayout.CENTER);

        JPanel komutEklemeSatiri = new JPanel(new BorderLayout(6, 0));
        komutEklemeSatiri.setOpaque(false);
        yeniKomutAlani = new JTextField();
        yeniKomutAlani.setBackground(ArayuzTemasi.ARKA_PLAN_UZAY);
        yeniKomutAlani.setForeground(ArayuzTemasi.ANA_METIN_RENGI);
        yeniKomutAlani.setCaretColor(ArayuzTemasi.ANA_METIN_RENGI);
        yeniKomutAlani.setFont(new Font("SansSerif", Font.BOLD, 12));
        yeniKomutAlani.setToolTipText("Örnek: ILERI 3, SAG, SOL");
        yeniKomutAlani.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ArayuzTemasi.KENARLIK_RENGI, 1, true),
                new EmptyBorder(5, 8, 5, 8)));
        yeniKomutAlani.addActionListener(olay -> yeniKomutEkle());

        JButton komutEkleButonu = ArayuzTemasi.balonButonOlustur("+ Ekle", ArayuzTemasi.VURGU_TURKUAZ, new Color(15, 23, 42));
        komutEkleButonu.addActionListener(olay -> yeniKomutEkle());

        komutEklemeSatiri.add(yeniKomutAlani, BorderLayout.CENTER);
        komutEklemeSatiri.add(komutEkleButonu, BorderLayout.EAST);
        komutlarKarti.add(komutEklemeSatiri, BorderLayout.SOUTH);

        solPanel.add(robotlarKarti, BorderLayout.CENTER);
        solPanel.add(komutlarKarti, BorderLayout.SOUTH);
        return solPanel;
    }

    private JPanel merkezHaritaPaneliniOlustur() {
        ArayuzTemasi.YuvarlakPanel merkezKart = new ArayuzTemasi.YuvarlakPanel(
                ArayuzTemasi.KART_MORU, ArayuzTemasi.KENARLIK_RENGI, 24);
        merkezKart.setLayout(new BorderLayout(0, 8));
        merkezKart.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel haritaUstBolum = new JPanel();
        haritaUstBolum.setLayout(new BoxLayout(haritaUstBolum, BoxLayout.Y_AXIS));
        haritaUstBolum.setOpaque(false);

        JPanel haritaUstSatir = new JPanel(new BorderLayout(8, 0));
        haritaUstSatir.setOpaque(false);

        JLabel haritaBasligi = new JLabel("Gezegen Haritası");
        haritaBasligi.setFont(new Font("SansSerif", Font.BOLD, 15));
        haritaBasligi.setForeground(ArayuzTemasi.ANA_METIN_RENGI);

        JPanel zeminAracCubugu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        zeminAracCubugu.setOpaque(false);

        zeminFircasiSecici = new JComboBox<>();
        zeminFircasiListesiniDoldur();
        zeminFircasiSecici.setFont(new Font("SansSerif", Font.BOLD, 11));
        zeminFircasiSecici.setToolTipText("Zemin seçip haritada bir kareye tıklayın");

        JButton yeniZeminButonu = ArayuzTemasi.balonButonOlustur("+ Yeni Zemin", ArayuzTemasi.VURGU_PEMBE, Color.WHITE);
        yeniZeminButonu.addActionListener(olay -> {
            oynatmayiDurdur();
            Zemin yeniZemin = EklemeDiyaloglari.yeniZeminTanimla(this);
            if (yeniZemin != null) {
                zeminFircasiListesiniDoldur();
                zeminFircasiSecici.setSelectedItem(yeniZemin.semboluAl() + "  " + yeniZemin.adiniAl());
                rehberOgesiEkle(yeniZemin.semboluAl(), yeniZemin.adiniAl());
                rehberKarti.revalidate();
                rehberKarti.repaint();
            }
        });

        zeminAracCubugu.add(zeminFircasiSecici);
        zeminAracCubugu.add(yeniZeminButonu);

        haritaUstSatir.add(haritaBasligi, BorderLayout.WEST);
        haritaUstSatir.add(zeminAracCubugu, BorderLayout.EAST);

        olayAciklamaEtiketi = new JLabel(" ");
        olayAciklamaEtiketi.setFont(new Font("SansSerif", Font.BOLD, 12));
        olayAciklamaEtiketi.setForeground(ArayuzTemasi.VURGU_TURKUAZ);

        JPanel olaySatiri = new JPanel(new BorderLayout());
        olaySatiri.setOpaque(false);
        olaySatiri.add(olayAciklamaEtiketi, BorderLayout.WEST);

        haritaUstBolum.add(haritaUstSatir);
        haritaUstBolum.add(Box.createVerticalStrut(4));
        haritaUstBolum.add(olaySatiri);

        haritaPaneli = new HaritaCizimPaneli(zeminFircasiSecici, this::robotTakildiMi, (sutun, satir, yeniZemin) -> {
            oynatmayiDurdur();
            simulasyon.haritayiAl().zeminiAyarla(sutun, satir, yeniZemin);
            simulasyonuBastanYenidenCalistir(tazeBaslangicRobotlariniOlustur(), new ArrayList<>(simulasyon.komutlariAl()));
        });

        merkezKart.add(haritaUstBolum, BorderLayout.NORTH);
        merkezKart.add(haritaPaneli, BorderLayout.CENTER);
        return merkezKart;
    }

    private JPanel altOynatmaPaneliniOlustur() {
        ArayuzTemasi.YuvarlakPanel kontrolKarti = new ArayuzTemasi.YuvarlakPanel(
                ArayuzTemasi.KART_MORU, ArayuzTemasi.KENARLIK_RENGI, 24);
        kontrolKarti.setLayout(new BorderLayout());
        kontrolKarti.setBorder(new EmptyBorder(10, 16, 10, 16));

        JPanel butonGrubu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        butonGrubu.setOpaque(false);

        JButton basaButonu = ArayuzTemasi.balonButonOlustur("Başa", ArayuzTemasi.KART_IC_MORU, ArayuzTemasi.ANA_METIN_RENGI);
        JButton geriButonu = ArayuzTemasi.balonButonOlustur("Geri", ArayuzTemasi.KART_IC_MORU, ArayuzTemasi.ANA_METIN_RENGI);
        oynatDuraklatButonu = ArayuzTemasi.balonButonOlustur("Oynat", ArayuzTemasi.VURGU_NANE, new Color(15, 23, 42));
        JButton ileriButonu = ArayuzTemasi.balonButonOlustur("İleri", ArayuzTemasi.KART_IC_MORU, ArayuzTemasi.ANA_METIN_RENGI);
        JButton sonrakiKomutButonu = ArayuzTemasi.balonButonOlustur("Sonraki Komut", ArayuzTemasi.KART_IC_MORU, ArayuzTemasi.ANA_METIN_RENGI);
        JButton sonaButonu = ArayuzTemasi.balonButonOlustur("Sona", ArayuzTemasi.KART_IC_MORU, ArayuzTemasi.ANA_METIN_RENGI);

        basaButonu.addActionListener(e -> { oynatmayiDurdur(); gecerliKareIndeksi = 0; gorunumuYenile(); });
        geriButonu.addActionListener(e -> {
            oynatmayiDurdur();
            if (gecerliKareIndeksi > 0) { gecerliKareIndeksi--; gorunumuYenile(); }
        });
        oynatDuraklatButonu.addActionListener(e -> oynatmayiAcKapa());
        ileriButonu.addActionListener(e -> {
            oynatmayiDurdur();
            if (gecerliKareIndeksi < adimKayitlari.size() - 1) { gecerliKareIndeksi++; gorunumuYenile(); }
        });
        sonrakiKomutButonu.addActionListener(e -> { oynatmayiDurdur(); sonrakiKomutaAtla(); });
        sonaButonu.addActionListener(e -> {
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
        hizEtiketi.setForeground(ArayuzTemasi.SOLUK_METIN_RENGI);

        hizKaydiricisi = new JSlider(80, 900, 350);
        hizKaydiricisi.setInverted(true);
        hizKaydiricisi.setOpaque(false);
        hizKaydiricisi.setPreferredSize(new Dimension(130, 24));
        hizKaydiricisi.addChangeListener(e -> oynatmaZamanlayicisi.setDelay(hizKaydiricisi.getValue()));

        hizGrubu.add(hizEtiketi);
        hizGrubu.add(hizKaydiricisi);

        kontrolKarti.add(butonGrubu, BorderLayout.WEST);
        kontrolKarti.add(hizGrubu, BorderLayout.EAST);
        return kontrolKarti;
    }

    private void rehberOgesiEkle(char sembol, String aciklama) {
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
                Graphics2D g2 = (Graphics2D) grafik.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                HaritaCizimPaneli.zeminHucresiCiz(g2, sembol, 0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        simgePaneli.setOpaque(false);
        simgePaneli.setPreferredSize(new Dimension(22, 22));

        JLabel metin = new JLabel(aciklama);
        metin.setFont(new Font("SansSerif", Font.PLAIN, 11));
        metin.setForeground(ArayuzTemasi.SOLUK_METIN_RENGI);

        oge.add(simgePaneli);
        oge.add(metin);
        rehberKarti.add(oge);
    }

    private void gorunumuYenile() {
        SimulasyonAdimKaydi kayit = adimKayitlari.get(gecerliKareIndeksi);
        int toplamKomutSayisi = simulasyon.komutlariAl().size();

        kareSayacEtiketi.setText(String.format("%d / %d (Komut %d/%d)",
                gecerliKareIndeksi, adimKayitlari.size() - 1, kayit.komutIndeksiniAl(), toplamKomutSayisi));
        teslimSayisiEtiketi.setText(kayit.teslimEdilenSayisiniAl() + " / " + kayit.robotDurumlariniAl().size());
        toplamEnerjiEtiketi.setText(String.valueOf(kayit.toplamKalanEnerjiyiAl()));
        olayAciklamaEtiketi.setText(kayit.olayAciklamasiniAl());

        komutListesiniYenile(kayit);
        robotListesiniYenile(kayit);
        haritaPaneli.verileriGuncelle(simulasyon.haritayiAl(), kayit);
    }

    private void komutListesiniYenile(SimulasyonAdimKaydi kayit) {
        komutListesiPaneli.removeAll();
        List<Komut> komutlar = simulasyon.komutlariAl();
        for (int indeks = 0; indeks < komutlar.size(); indeks++) {
            boolean aktif = (indeks + 1) == kayit.komutIndeksiniAl();
            ArayuzTemasi.YuvarlakPanel satir = new ArayuzTemasi.YuvarlakPanel(
                    aktif ? ArayuzTemasi.VURGU_TURKUAZ : ArayuzTemasi.KART_IC_MORU,
                    aktif ? ArayuzTemasi.VURGU_TURKUAZ : ArayuzTemasi.KENARLIK_RENGI,
                    16);
            satir.setLayout(new BorderLayout());
            satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            satir.setBorder(new EmptyBorder(4, 10, 4, 8));

            JLabel siraEtiketi = new JLabel((indeks + 1) + ". " + komutlar.get(indeks).gorunumMetniniAl());
            siraEtiketi.setFont(new Font("SansSerif", Font.BOLD, 12));
            siraEtiketi.setForeground(aktif ? new Color(15, 23, 42) : ArayuzTemasi.ANA_METIN_RENGI);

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
            silButonu.setForeground(aktif ? new Color(15, 23, 42) : ArayuzTemasi.VURGU_PEMBE);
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
    }

    private void robotListesiniYenile(SimulasyonAdimKaydi kayit) {
        robotlarListesiPaneli.removeAll();
        for (SimulasyonAdimKaydi.RobotAnlikDurumu robotDurumu : kayit.robotDurumlariniAl()) {
            Color temelRenk = ArayuzTemasi.robotRengiAl(robotDurumu.numarayiAl());
            boolean takildi = robotTakildiMi(robotDurumu.numarayiAl());
            boolean soluk = robotDurumu.durumuAl() == RobotDurumu.ENERJISIZ || takildi;
            Color robotRengi = soluk ? ArayuzTemasi.rengiSoldur(temelRenk) : temelRenk;

            ArayuzTemasi.YuvarlakPanel kart = new ArayuzTemasi.YuvarlakPanel(
                    soluk ? ArayuzTemasi.ARKA_PLAN_UZAY : ArayuzTemasi.KART_IC_MORU,
                    ArayuzTemasi.KENARLIK_RENGI, 20);
            kart.setLayout(new BorderLayout(10, 4));
            kart.setBorder(new EmptyBorder(8, 10, 8, 10));
            kart.setAlignmentX(Component.LEFT_ALIGNMENT);

            ArayuzTemasi.YuvarlakPanel rozet = new ArayuzTemasi.YuvarlakPanel(
                    robotRengi, soluk ? ArayuzTemasi.SOLUK_METIN_RENGI : Color.WHITE, 99);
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
            adEtiketi.setForeground(soluk ? ArayuzTemasi.SOLUK_METIN_RENGI : ArayuzTemasi.ANA_METIN_RENGI);

            JLabel konumVeYetenek = new JLabel(String.format("(%d, %d) • %s • %s",
                    robotDurumu.konumXAl(), robotDurumu.konumYAl(),
                    robotDurumu.yonuAl().name(), robotDurumu.yetenekAciklamasiniAl()));
            konumVeYetenek.setFont(new Font("SansSerif", Font.PLAIN, 10));
            konumVeYetenek.setForeground(ArayuzTemasi.SOLUK_METIN_RENGI);

            JProgressBar enerjiCubugu = new JProgressBar(0, baslangicEnerjisi);
            enerjiCubugu.setValue(Math.min(baslangicEnerjisi, robotDurumu.enerjiyiAl()));
            enerjiCubugu.setStringPainted(true);
            enerjiCubugu.setString("Enerji: " + robotDurumu.enerjiyiAl());
            enerjiCubugu.setFont(new Font("SansSerif", Font.BOLD, 10));
            enerjiCubugu.setForeground(robotRengi);
            enerjiCubugu.setBackground(ArayuzTemasi.ARKA_PLAN_UZAY);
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
                durumRengi = ArayuzTemasi.VURGU_NANE;
            } else if (robotDurumu.durumuAl() == RobotDurumu.ENERJISIZ) {
                durumMetni = "BİTTİ";
                durumRengi = ArayuzTemasi.VURGU_PEMBE;
            } else if (takildi) {
                durumMetni = "TAKILDI";
                durumRengi = ArayuzTemasi.VURGU_ALTIN;
            } else {
                durumMetni = "YOLDA";
                durumRengi = ArayuzTemasi.VURGU_TURKUAZ;
            }

            ArayuzTemasi.YuvarlakPanel durumRozeti = new ArayuzTemasi.YuvarlakPanel(ArayuzTemasi.ARKA_PLAN_UZAY, durumRengi, 14);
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
            JButton robotSilButonu = ArayuzTemasi.balonButonOlustur("×", new Color(190, 24, 93), Color.WHITE);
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
    }

    private void yeniKomutEkle() {
        String girilenMetin = yeniKomutAlani.getText().trim().toUpperCase(Locale.ROOT);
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
                SimulasyonAdimKaydi.RobotAnlikDurumu simdiki = robotDurumunuBul(adim, robotNumarasi);
                SimulasyonAdimKaydi.RobotAnlikDurumu eski = robotDurumunuBul(onceki, robotNumarasi);
                return simdiki != null && eski != null
                        && simdiki.durumuAl() == RobotDurumu.AKTIF
                        && simdiki.konumXAl() == eski.konumXAl()
                        && simdiki.konumYAl() == eski.konumYAl();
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
}
