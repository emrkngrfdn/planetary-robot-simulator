package com.gezegen.model.terrain;

import com.gezegen.constants.SimulationConstants;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

public class MetanGolu extends Terrain {

    @Override
    public char getSymbol() {
        return '~';
    }

    @Override
    public String getName() {
        return "Metan gölü";
    }

    @Override
    public boolean isLandingBlocked() {
        return true;
    }

    @Override
    public boolean resolveEntry(Robot robot, SimulationContext context, int nx, int ny, int dx, int dy) {
        if (robot.getBody().canFly() || robot.getBody().canSwim()) {
            return attemptStandardMove(robot, nx, ny, SimulationConstants.COST_LAKE_PASSABLE);
        }
        return false;
    }
}
