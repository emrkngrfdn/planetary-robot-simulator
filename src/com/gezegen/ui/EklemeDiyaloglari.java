package com.gezegen.ui;

import com.gezegen.constants.SimulasyonSabitleri;
import com.gezegen.model.Robot;
import com.gezegen.model.body.Govde;
import com.gezegen.model.body.GovdeFabrikasi;
import com.gezegen.model.terrain.Zemin;
import com.gezegen.model.terrain.ZeminFabrikasi;
import com.gezegen.simulation.IzgaraHarita;
import com.gezegen.simulation.SimulasyonBaglami;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Arayüzden yeni robot/gövde ve yeni zemin türü ekleme pencerelerini yönetir.
 */
public final class EklemeDiyaloglari {

    private EklemeDiyaloglari() {
    }

    public static Robot robotVeGovdeEkle(
            Component ustBilesen,
            IzgaraHarita harita,
            List<Robot> mevcutBaslangicRobotlari,
            int varsayilanEnerji) {

        int sonrakiNumara = 1;
        for (Robot r : mevcutBaslangicRobotlari) {
            if (r.numarayiAl() >= sonrakiNumara) {
                sonrakiNumara = r.numarayiAl() + 1;
            }
        }
        if (sonrakiNumara > SimulasyonSabitleri.EN_FAZLA_ROBOT_NO) {
            JOptionPane.showMessageDialog(ustBilesen,
                    "En fazla " + SimulasyonSabitleri.EN_FAZLA_ROBOT_NO + " robot eklenebilir.",
                    "Sınır Doldu", JOptionPane.WARNING_MESSAGE);
            return null;
        }

        JComboBox<String> govdeSecici = new JComboBox<>(GovdeFabrikasi.kayitliTurleriAl().toArray(new String[0]));
        govdeSecici.addItem("+ Yeni Özel Gövde Tanımla");

        JTextField ozelAdAlani = new JTextField("OZEL_GOVDE");
        JCheckBox ucabilirKutusu = new JCheckBox("Uçabilir");
        JCheckBox atlayabilirKutusu = new JCheckBox("Atlayabilir");
        JCheckBox kayabilirKutusu = new JCheckBox("Kayabilir");
        JCheckBox yuzebilirKutusu = new JCheckBox("Yüzebilir");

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

        int[] bosHucre = ilkBosHucreyiBul(harita, mevcutBaslangicRobotlari);
        JTextField konumXAlani = new JTextField(String.valueOf(bosHucre[0]));
        JTextField konumYAlani = new JTextField(String.valueOf(bosHucre[1]));
        JTextField enerjiAlani = new JTextField(String.valueOf(varsayilanEnerji));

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
            ozelGovdePaneli.setVisible("+ Yeni Özel Gövde Tanımla".equals(govdeSecici.getSelectedItem()));
            Window pencere = SwingUtilities.getWindowAncestor(form);
            if (pencere != null) {
                pencere.pack();
            }
        });

        int sonuc = JOptionPane.showConfirmDialog(ustBilesen, form,
                "Robot #" + sonrakiNumara + " / Gövde Ekle", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (sonuc != JOptionPane.OK_OPTION) {
            return null;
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
                secilenGovdeAdi = ozelGovdeKaydet(
                        ozelAdAlani.getText(), ucabilirKutusu.isSelected(),
                        atlayabilirKutusu.isSelected(), kayabilirKutusu.isSelected(),
                        yuzebilirKutusu.isSelected(), zeminMaliyetAlanlari, zeminGecemezKutulari);
            }

            return new Robot(sonrakiNumara, GovdeFabrikasi.olustur(secilenGovdeAdi), x, y, enerji);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(ustBilesen, "Sayısal alanlara geçerli tam sayı girilmelidir.", "Hata", JOptionPane.ERROR_MESSAGE);
            return null;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(ustBilesen, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public static Zemin yeniZeminTanimla(Component ustBilesen) {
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

        int sonuc = JOptionPane.showConfirmDialog(ustBilesen, form,
                "Yeni Zemin Türü Tanımla", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (sonuc != JOptionPane.OK_OPTION) {
            return null;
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
                @Override public char semboluAl() { return sembol; }
                @Override public String adiniAl() { return zeminAdi; }
                @Override public boolean kayganZeminMi() { return kayganMi; }
                @Override public boolean teslimNoktasiMi() { return teslimMi; }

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
            return yeniZemin;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(ustBilesen, "Enerji maliyetleri tam sayı olmalıdır.", "Hata", JOptionPane.ERROR_MESSAGE);
            return null;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(ustBilesen, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private static String ozelGovdeKaydet(
            String hamAd,
            boolean ucabilir,
            boolean atlayabilir,
            boolean kayabilir,
            boolean yuzebilir,
            Map<Character, JTextField> zeminMaliyetAlanlari,
            Map<Character, JCheckBox> zeminGecemezKutulari) {

        String yeniAd = hamAd.trim().toUpperCase().replaceAll("\\s+", "_");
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

        String aciklama = (ucabilir || atlayabilir || kayabilir || yuzebilir)
                ? String.join(", ",
                        ucabilir ? "uçabilir" : "",
                        atlayabilir ? "atlayabilir" : "",
                        kayabilir ? "kayabilir" : "",
                        yuzebilir ? "yüzebilir" : "")
                        .replaceAll("^(, )+|(, )+$", "").replaceAll("(, ){2,}", ", ")
                : "özel maliyetli";

        GovdeFabrikasi.kaydet(yeniAd, () -> new Govde() {
            @Override public String turAdiniAl() { return yeniAd; }
            @Override public String yetenekAciklamasiniAl() { return aciklama; }
            @Override public boolean ucabilirMi() { return ucabilir; }
            @Override public boolean atlayabilirMi() { return atlayabilir; }
            @Override public boolean kayabilirMi() { return kayabilir; }
            @Override public boolean yuzebilirMi() { return yuzebilir; }
            @Override public Integer ozelZeminMaliyetiAl(char zeminSembolu) { return ozelMaliyetler.get(zeminSembolu); }
        });
        return yeniAd;
    }

    private static int[] ilkBosHucreyiBul(IzgaraHarita harita, List<Robot> mevcutRobotlar) {
        for (int satir = 0; satir < harita.yuksekligiAl(); satir++) {
            for (int sutun = 0; sutun < harita.genisligiAl(); sutun++) {
                if (harita.zeminiAl(sutun, satir).gecisiEngellerMi()) {
                    continue;
                }
                boolean dolu = false;
                for (Robot r : mevcutRobotlar) {
                    if (r.konumXAl() == sutun && r.konumYAl() == satir) {
                        dolu = true;
                        break;
                    }
                }
                if (!dolu) {
                    return new int[]{sutun, satir};
                }
            }
        }
        return new int[]{0, 0};
    }
}
