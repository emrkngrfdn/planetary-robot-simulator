package com.gezegen.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

/**
 * Arayüzde kullanılan renk paleti ve ortak görsel bileşenler (yuvarlak paneller, butonlar, kaydırma çubuğu).
 */
public final class ArayuzTemasi {

    public static final Color ARKA_PLAN_UZAY = new Color(28, 25, 66);
    public static final Color KART_MORU = new Color(43, 39, 94);
    public static final Color KART_IC_MORU = new Color(54, 49, 115);
    public static final Color KENARLIK_RENGI = new Color(99, 102, 241, 130);
    public static final Color ANA_METIN_RENGI = new Color(248, 250, 252);
    public static final Color SOLUK_METIN_RENGI = new Color(196, 194, 235);
    public static final Color VURGU_PEMBE = new Color(244, 63, 94);
    public static final Color VURGU_NANE = new Color(52, 211, 153);
    public static final Color VURGU_TURKUAZ = new Color(56, 189, 248);
    public static final Color VURGU_ALTIN = new Color(251, 191, 36);

    public static final Color[] ROBOT_RENKLERI = {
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

    private ArayuzTemasi() {
    }

    public static Color robotRengiAl(int robotNumarasi) {
        return ROBOT_RENKLERI[(robotNumarasi - 1) % ROBOT_RENKLERI.length];
    }

    public static Color rengiSoldur(Color renk) {
        int gri = (renk.getRed() + renk.getGreen() + renk.getBlue()) / 3;
        int kirmizi = (renk.getRed() + gri * 2) / 3;
        int yesil = (renk.getGreen() + gri * 2) / 3;
        int mavi = (renk.getBlue() + gri * 2) / 3;
        return new Color(kirmizi, yesil, mavi, 145);
    }

    public static JButton balonButonOlustur(String metin, Color arkaPlan, Color yaziRengi) {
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

    public static void kaydirmaCubugunuBicimlendir(JScrollBar kaydirmaCubugu) {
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

    public static class YuvarlakPanel extends JPanel {
        private final Color dolguRengi;
        private final Color kenarlikRengi;
        private final int koseYaricapi;

        public YuvarlakPanel(Color dolguRengi, Color kenarlikRengi, int koseYaricapi) {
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

    public static class DikeyKaydirilabilirPanel extends JPanel implements Scrollable {
        public DikeyKaydirilabilirPanel() {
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
}
