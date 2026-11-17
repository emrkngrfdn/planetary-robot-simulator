package com.gezegen.model.command;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulasyonBaglami;

/**
 * Robotlara verilebilecek tüm komutların ortak arayüzü (Komut örüntüsü).
 */
public interface Komut {

    void uygula(Robot robot, SimulasyonBaglami baglam);

    String gorunumMetniniAl();
}
