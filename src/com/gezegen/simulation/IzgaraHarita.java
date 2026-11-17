package com.gezegen.simulation;

import com.gezegen.model.terrain.Zemin;

/**
 * Gezegen haritasının boyutlarını ve zemin ızgarasını tutar.
 */
public class IzgaraHarita {

    private final int genislik;
    private final int yukseklik;
    private final Zemin[][] zeminIzgarasi;

    public IzgaraHarita(int genislik, int yukseklik, Zemin[][] zeminIzgarasi) {
        this.genislik = genislik;
        this.yukseklik = yukseklik;
        this.zeminIzgarasi = zeminIzgarasi;
    }

    public int genisligiAl() {
        return genislik;
    }

    public int yuksekligiAl() {
        return yukseklik;
    }

    public boolean sinirlarIcindeMi(int konumX, int konumY) {
        return konumX >= 0 && konumX < genislik && konumY >= 0 && konumY < yukseklik;
    }

    public Zemin zeminiAl(int konumX, int konumY) {
        return zeminIzgarasi[konumY][konumX];
    }

    public void zeminiAyarla(int konumX, int konumY, Zemin yeniZemin) {
        if (sinirlarIcindeMi(konumX, konumY) && yeniZemin != null) {
            zeminIzgarasi[konumY][konumX] = yeniZemin;
        }
    }
}
