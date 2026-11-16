package com.gezegen.model.terrain;

import com.gezegen.constants.SimulationConstants;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

public class KraterliKaya extends Terrain {

    @Override
    public char getSymbol() {
        return 'K';
    }

    @Override
    public String getName() {
        return "Kraterli kaya";
    }

    @Override
    public boolean isLandingBlocked() {
        return true;
    }

    @Override
    public boolean resolveEntry(Robot robot, SimulationContext context, int nx, int ny, int dx, int dy) {
        if (robot.getBody().canFly()) {
            return attemptStandardMove(robot, nx, ny, SimulationConstants.COST_ROCK_FLYING);
        }
        if (robot.getBody().canJump()) {
            int landX = nx + dx;
            int landY = ny + dy;
            if (!context.isInBounds(landX, landY)
                    || context.isOccupied(landX, landY)
                    || context.getTerrain(landX, landY).isLandingBlocked()) {
                return false;
            }
            int cost = SimulationConstants.COST_ROCK_JUMPING;
            if (!robot.canAfford(cost)) {
                robot.markOutOfEnergy();
                return false;
            }
            robot.consumeEnergy(cost);
            robot.moveTo(landX, landY);
            if (context.getTerrain(landX, landY).isDeliveryPoint()) {
                robot.markDelivered();
                return false;
            }
            return true;
        }
        return attemptStandardMove(robot, nx, ny, SimulationConstants.COST_ROCK_DEFAULT);
    }
}
