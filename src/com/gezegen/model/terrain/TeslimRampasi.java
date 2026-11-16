package com.gezegen.model.terrain;

import com.gezegen.constants.SimulationConstants;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

public class TeslimRampasi extends Terrain {

    @Override
    public char getSymbol() {
        return 'H';
    }

    @Override
    public String getName() {
        return "Teslim rampası";
    }

    @Override
    public boolean isDeliveryPoint() {
        return true;
    }

    @Override
    public boolean resolveEntry(Robot robot, SimulationContext context, int nx, int ny, int dx, int dy) {
        if (!attemptStandardMove(robot, nx, ny, SimulationConstants.COST_DELIVERY)) {
            return false;
        }
        robot.markDelivered();
        return false;
    }
}
