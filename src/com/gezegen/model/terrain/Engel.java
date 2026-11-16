package com.gezegen.model.terrain;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

public class Engel extends Terrain {

    @Override
    public char getSymbol() {
        return 'X';
    }

    @Override
    public String getName() {
        return "Engel";
    }

    @Override
    public boolean isBlocking() {
        return true;
    }

    @Override
    public boolean resolveEntry(Robot robot, SimulationContext context, int nx, int ny, int dx, int dy) {
        return false;
    }
}
