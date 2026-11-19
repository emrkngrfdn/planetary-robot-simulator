package com.gezegen.ui;

import com.gezegen.model.RobotDurumu;
import com.gezegen.model.Yon;
import com.gezegen.model.terrain.Zemin;
import com.gezegen.model.terrain.ZeminFabrikasi;
import com.gezegen.simulation.IzgaraHarita;
import com.gezegen.simulation.SimulasyonAdimKaydi;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.util.function.IntPredicate;

/**
 * Gezegen haritasını, zemin hücrelerini, balon robotları ve tıklama ile zemin değiştirmeyi çizer.
 */
public class HaritaCizimPaneli extends JPanel {

    public interface ZeminDegisimDinleyicisi {
        void zeminDegistirildi(int sutun, int satir, Zemin yeniZemin);
    }

    private IzgaraHarita harita;
    private SimulasyonAdimKaydi kayit;
    private IntPredicate takilmaKontrolu;

    public HaritaCizimPaneli(
            JComboBox<String> zeminFircasiSecici,
            IntPredicate takilmaKontrolu,
            ZeminDegisimDinleyicisi dinleyici) {
        this.takilmaKontrolu = takilmaKontrolu;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent olay) {
                if (harita == null) {
                    return;
                }
                int[] hucre = koordinattanHucreBul(olay.getX(), olay.getY());
                if (hucre == null) {
                    return;
                }
                int sutun = hucre[0];
                int satir = hucre[1];

                boolean sagTik = SwingUtilities.isRightMouseButton(olay);
                if (!sagTik && zeminFircasiSecici != null && zeminFircasiSecici.getSelectedIndex() > 0) {
                    String secim = (String) zeminFircasiSecici.getSelectedItem();
                    if (secim != null && !secim.isEmpty()) {
                        Zemin secilenZemin = ZeminFabrikasi.semboldenAl(secim.charAt(0));
                        if (secilenZemin != null) {
                            dinleyici.zeminDegistirildi(sutun, satir, secilenZemin);
                            return;
                        }
                    }
                }

                JPopupMenu zeminMenusu = new JPopupMenu();
                for (Zemin zemin : ZeminFabrikasi.tumZeminleriAl()) {
                    JMenuItem oge = new JMenuItem(zemin.semboluAl() + "  " + zemin.adiniAl());
                    oge.addActionListener(e -> dinleyici.zeminDegistirildi(sutun, satir, zemin));
                    zeminMenusu.add(oge);
                }
                zeminMenusu.show(HaritaCizimPaneli.this, olay.getX(), olay.getY());
            }
        });
    }

    public void verileriGuncelle(IzgaraHarita harita, SimulasyonAdimKaydi kayit) {
        this.harita = harita;
        this.kayit = kayit;
        repaint();
    }

    private int[] koordinattanHucreBul(int pikselX, int pikselY) {
        int sutunSayisi = harita.genisligiAl();
        int satirSayisi = harita.yuksekligiAl();
        int solBosluk = 32;
        int ustBosluk = 28;
        int kullanilabilirGenislik = getWidth() - solBosluk - 16;
        int kullanilabilirYukseklik = getHeight() - ustBosluk - 16;
        int hucreBoyutu = Math.max(24, Math.min(kullanilabilirGenislik / sutunSayisi, kullanilabilirYukseklik / satirSayisi));
        int baslangicX = solBosluk + (kullanilabilirGenislik - hucreBoyutu * sutunSayisi) / 2;
        int baslangicY = ustBosluk + (kullanilabilirYukseklik - hucreBoyutu * satirSayisi) / 2;

        if (pikselX < baslangicX || pikselY < baslangicY) {
            return null;
        }
        int sutun = (pikselX - baslangicX) / hucreBoyutu;
        int satir = (pikselY - baslangicY) / hucreBoyutu;
        return harita.sinirlarIcindeMi(sutun, satir) ? new int[]{sutun, satir} : null;
    }

    @Override
    protected void paintComponent(Graphics grafik) {
        super.paintComponent(grafik);
        if (harita == null || kayit == null) {
            return;
        }

        int sutunSayisi = harita.genisligiAl();
        int satirSayisi = harita.yuksekligiAl();
        int solBosluk = 32;
        int ustBosluk = 28;
        int kullanilabilirGenislik = getWidth() - solBosluk - 16;
        int kullanilabilirYukseklik = getHeight() - ustBosluk - 16;
        int hucreBoyutu = Math.max(24, Math.min(kullanilabilirGenislik / sutunSayisi, kullanilabilirYukseklik / satirSayisi));
        int hucreBoslugu = Math.max(2, hucreBoyutu / 14);
        int baslangicX = solBosluk + (kullanilabilirGenislik - hucreBoyutu * sutunSayisi) / 2;
        int baslangicY = ustBosluk + (kullanilabilirYukseklik - hucreBoyutu * satirSayisi) / 2;

        Graphics2D grafik2D = (Graphics2D) grafik.create();
        grafik2D.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Eksen etiketleri
        grafik2D.setColor(ArayuzTemasi.SOLUK_METIN_RENGI);
        grafik2D.setFont(new Font("SansSerif", Font.BOLD, 11));
        for (int sutun = 0; sutun < sutunSayisi; sutun++) {
            String etiket = String.valueOf(sutun);
            FontMetrics fm = grafik2D.getFontMetrics();
            grafik2D.drawString(etiket, baslangicX + sutun * hucreBoyutu + (hucreBoyutu - fm.stringWidth(etiket)) / 2, baslangicY - 8);
        }
        for (int satir = 0; satir < satirSayisi; satir++) {
            String etiket = String.valueOf(satir);
            FontMetrics fm = grafik2D.getFontMetrics();
            grafik2D.drawString(etiket, baslangicX - fm.stringWidth(etiket) - 10,
                    baslangicY + satir * hucreBoyutu + (hucreBoyutu + fm.getAscent()) / 2 - 2);
        }

        // Zemin hücreleri
        for (int satir = 0; satir < satirSayisi; satir++) {
            for (int sutun = 0; sutun < sutunSayisi; sutun++) {
                Zemin zemin = harita.zeminiAl(sutun, satir);
                int hucreX = baslangicX + sutun * hucreBoyutu + hucreBoslugu;
                int hucreY = baslangicY + satir * hucreBoyutu + hucreBoslugu;
                int boyut = hucreBoyutu - 2 * hucreBoslugu;
                zeminHucresiCiz(grafik2D, zemin.semboluAl(), hucreX, hucreY, boyut, boyut);
            }
        }

        // Balon robotlar
        for (SimulasyonAdimKaydi.RobotAnlikDurumu robotDurumu : kayit.robotDurumlariniAl()) {
            int hucreX = baslangicX + robotDurumu.konumXAl() * hucreBoyutu;
            int hucreY = baslangicY + robotDurumu.konumYAl() * hucreBoyutu;
            Color temelRenk = ArayuzTemasi.robotRengiAl(robotDurumu.numarayiAl());

            int kenarBoslugu = Math.max(4, hucreBoyutu / 7);
            int cap = hucreBoyutu - 2 * kenarBoslugu;
            int robotX = hucreX + kenarBoslugu;
            int robotY = hucreY + kenarBoslugu;

            boolean takildi = takilmaKontrolu.test(robotDurumu.numarayiAl());
            if (robotDurumu.durumuAl() == RobotDurumu.ENERJISIZ || takildi) {
                grafik2D.setColor(ArayuzTemasi.rengiSoldur(temelRenk));
            } else {
                grafik2D.setColor(temelRenk);
            }
            grafik2D.fillOval(robotX, robotY, cap, cap);

            grafik2D.setColor(new Color(255, 255, 255, 110));
            grafik2D.fillOval(robotX + cap / 5, robotY + cap / 6, cap / 3, cap / 5);

            grafik2D.setColor(Color.WHITE);
            grafik2D.setStroke(new BasicStroke(2f));
            grafik2D.drawOval(robotX, robotY, cap, cap);

            grafik2D.setColor(new Color(15, 23, 42));
            grafik2D.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, hucreBoyutu / 3)));
            FontMetrics fm = grafik2D.getFontMetrics();
            String numaraMetni = String.valueOf(robotDurumu.numarayiAl());
            grafik2D.drawString(numaraMetni, robotX + (cap - fm.stringWidth(numaraMetni)) / 2,
                    robotY + (cap + fm.getAscent()) / 2 - 2);

            yonIsaretcisiCiz(grafik2D, robotDurumu.yonuAl(), robotX + cap / 2, robotY + cap / 2, cap / 2 + 3);
        }

        grafik2D.dispose();
    }

    private void yonIsaretcisiCiz(Graphics2D g2, Yon yon, int merkezX, int merkezY, int yaricap) {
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

        g2.setColor(Color.WHITE);
        g2.fill(ok);
    }

    public static void zeminHucresiCiz(Graphics2D g2, char sembol, int x, int y, int g, int yk) {
        int yuvarlak = Math.max(6, g / 4);
        switch (sembol) {
            case 'T':
                g2.setColor(new Color(217, 119, 6));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(253, 224, 71));
                g2.fillArc(x + 2, y + yk / 2, g - 4, yk / 2 + 2, 0, 180);
                g2.setColor(new Color(254, 249, 195, 220));
                g2.fillOval(x + g / 5, y + yk / 4, Math.max(3, g / 8), Math.max(3, g / 8));
                g2.fillOval(x + (3 * g) / 5, y + yk / 5, Math.max(3, g / 9), Math.max(3, g / 9));
                g2.fillOval(x + g / 2, y + (2 * yk) / 5, Math.max(2, g / 10), Math.max(2, g / 10));
                break;
            case 'K':
                g2.setColor(new Color(71, 85, 105));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(148, 163, 184));
                g2.fillOval(x + g / 6, y + yk / 6, (2 * g) / 3, (2 * yk) / 3);
                g2.setColor(new Color(51, 65, 85));
                g2.fillOval(x + g / 3, y + yk / 3, g / 4, yk / 4);
                g2.fillOval(x + (3 * g) / 5, y + yk / 2, g / 6, yk / 6);
                break;
            case '~':
                g2.setColor(new Color(14, 116, 144));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(103, 232, 249, 210));
                g2.fillOval(x + g / 4, y + yk / 4, Math.max(4, g / 5), Math.max(4, g / 5));
                g2.fillOval(x + (3 * g) / 5, y + yk / 2, Math.max(3, g / 6), Math.max(3, g / 6));
                g2.setColor(new Color(207, 250, 254, 180));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawArc(x + 4, y + (2 * yk) / 3, g - 8, yk / 4, 0, 180);
                break;
            case 'I':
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
            case 'C': // Çamur deryası: koyu toprak kahve + çamur kabarcıkları
                g2.setColor(new Color(113, 63, 18));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(161, 98, 7));
                g2.fillOval(x + g / 5, y + yk / 3, g / 3, yk / 3);
                g2.fillOval(x + (3 * g) / 5, y + yk / 5, g / 4, yk / 4);
                g2.setColor(new Color(217, 119, 6, 190));
                g2.fillOval(x + g / 4, y + yk / 2, Math.max(3, g / 7), Math.max(3, g / 7));
                g2.fillOval(x + (2 * g) / 3, y + (3 * yk) / 5, Math.max(3, g / 8), Math.max(3, g / 8));
                break;
            case 'X':
                g2.setColor(new Color(63, 63, 92));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(ArayuzTemasi.VURGU_PEMBE);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawOval(x + 4, y + 4, g - 8, yk - 8);
                g2.drawLine(x + 6, y + 6, x + g - 6, y + yk - 6);
                break;
            case 'H':
                g2.setColor(new Color(16, 185, 129));
                g2.fillRoundRect(x, y, g, yk, yuvarlak, yuvarlak);
                g2.setColor(new Color(209, 250, 229));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(x + 3, y + 3, g - 6, yk - 6, yuvarlak, yuvarlak);
                g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, yk / 3)));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("H", x + (g - fm.stringWidth("H")) / 2, y + (yk + fm.getAscent()) / 2 - 2);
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
                    FontMetrics ozelFm = g2.getFontMetrics();
                    String s = String.valueOf(sembol);
                    g2.drawString(s, x + (g - ozelFm.stringWidth(s)) / 2, y + (yk + ozelFm.getAscent()) / 2 - 2);
                }
                break;
        }
    }
}
