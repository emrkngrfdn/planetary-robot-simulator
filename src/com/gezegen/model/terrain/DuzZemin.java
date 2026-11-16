package com.gezegen.model.terrain;

import com.gezegen.constants.SimulationConstants;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

public class DuzZemin extends Terrain {

    @Override
    public char getSymbol() {
        return '.';
    }

    @Override
    public String getName() {
        return "Düz zemin";
    }

    @Override
    public boolean resolveEntry(Robot robot, SimulationContext context, int nx, int ny, int dx, int dy) {
        return attemptStandardMove(robot, nx, ny, SimulationConstants.COST_FLAT);
    }
}
