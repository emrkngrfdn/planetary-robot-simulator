package com.gezegen.model.terrain;

import com.gezegen.constants.SimulationConstants;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

/**
 * Özel zemin: Lav akıntısı. Havalı robotlar 1 enerjiyle üzerinden uçabilir; diğer gövdeler 3 enerji öder.
 */
public class LavAkintisi extends Terrain {

    @Override
    public char getSymbol() {
        return 'L';
    }

    @Override
    public String getName() {
        return "Lav akıntısı";
    }

    @Override
    public boolean isLandingBlocked() {
        return true;
    }

    @Override
    public boolean resolveEntry(Robot robot, SimulationContext context, int nx, int ny, int dx, int dy) {
        if (robot.getBody().canFly()) {
            return attemptStandardMove(robot, nx, ny, SimulationConstants.COST_LAVA_FLYING);
        }
        return attemptStandardMove(robot, nx, ny, SimulationConstants.COST_LAVA_DEFAULT);
    }
}
