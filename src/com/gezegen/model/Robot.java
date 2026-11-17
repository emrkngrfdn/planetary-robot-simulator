package com.gezegen.model;

import com.gezegen.model.body.Govde;

/**
 * Haritada paket taşıyan kargo robotunu temsil eder.
 * Konum, yön, enerji ve durum yalnızca kendi metotlarıyla değiştirilir (kapsülleme).
 */
public class Robot {

    private final int numara;
    private final Govde govde;
    private int konumX;
    private int konumY;
    private Yon yon;
    private int enerji;
    private RobotDurumu durum;

    public Robot(int numara, Govde govde, int baslangicX, int baslangicY, int baslangicEnerjisi) {
        this.numara = numara;
        this.govde = govde;
        this.konumX = baslangicX;
        this.konumY = baslangicY;
        this.yon = Yon.E;
        this.enerji = baslangicEnerjisi;
        this.durum = RobotDurumu.AKTIF;
    }

    public int numarayiAl() {
        return numara;
    }

    public Govde govdeyiAl() {
        return govde;
    }

    public int konumXAl() {
        return konumX;
    }

    public int konumYAl() {
        return konumY;
    }

    public Yon yonuAl() {
        return yon;
    }

    public int enerjiyiAl() {
        return enerji;
    }

    public RobotDurumu durumuAl() {
        return durum;
    }

    public boolean aktifMi() {
        return durum == RobotDurumu.AKTIF;
    }

    public boolean haritadaMi() {
        return durum != RobotDurumu.TESLIM;
    }

    public void konumaGit(int yeniX, int yeniY) {
        this.konumX = yeniX;
        this.konumY = yeniY;
    }

    public void sagaDon() {
        if (aktifMi()) {
            this.yon = this.yon.sagaDon();
        }
    }

    public void solaDon() {
        if (aktifMi()) {
            this.yon = this.yon.solaDon();
        }
    }

    public boolean enerjiYeterliMi(int maliyet) {
        return this.enerji >= maliyet;
    }

    public void enerjiHarca(int maliyet) {
        if (maliyet < 0 || maliyet > this.enerji) {
            throw new IllegalStateException("Yetersiz veya geçersiz enerji harcaması.");
        }
        this.enerji -= maliyet;
    }

    public void teslimEdildiOlarakIsaretle() {
        this.durum = RobotDurumu.TESLIM;
    }

    public void enerjisizOlarakIsaretle() {
        this.durum = RobotDurumu.ENERJISIZ;
    }

    public String ciktiSatiriOlustur() {
        return String.format(
                "ROBOT %d %s KONUM %d %d YON %s ENERJI %d DURUM %s",
                numara,
                govde.turAdiniAl(),
                konumX,
                konumY,
                yon.name(),
                enerji,
                durum.name()
        );
    }
}
