package com.gezegen.model.command;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

/**
 * Robotlara verilebilecek tüm komutların ortak arayüzü (Command örüntüsü).
 */
public interface Command {

    void execute(Robot robot, SimulationContext context);

    String getDisplayText();
}
