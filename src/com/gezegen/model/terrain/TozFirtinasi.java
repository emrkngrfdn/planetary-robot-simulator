package com.gezegen.model.terrain;

import com.gezegen.constants.SimulationConstants;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

public class TozFirtinasi extends Terrain {

    @Override
    public char getSymbol() {
        return 'T';
    }

    @Override
    public String getName() {
        return "Toz fırtınası";
    }

    @Override
    public boolean resolveEntry(Robot robot, SimulationContext context, int nx, int ny, int dx, int dy) {
        if (robot.getBody().canFly()) {
            int cost = SimulationConstants.COST_DUST_FLYING;
            if (!robot.canAfford(cost)) {
                robot.markOutOfEnergy();
                return false;
            }
            robot.consumeEnergy(cost);
            // Havalı robot savrulur, yerinde kalır ve komutun kalan adımları iptal olur.
            return false;
        }
        return attemptStandardMove(robot, nx, ny, SimulationConstants.COST_DUST_DEFAULT);
    }
}
