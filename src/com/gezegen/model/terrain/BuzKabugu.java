package com.gezegen.model.terrain;

import com.gezegen.constants.SimulationConstants;
import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

public class BuzKabugu extends Terrain {

    @Override
    public char getSymbol() {
        return 'I';
    }

    @Override
    public String getName() {
        return "Buz kabuğu";
    }

    @Override
    public boolean isSlideSurface() {
        return true;
    }

    @Override
    public boolean resolveEntry(Robot robot, SimulationContext context, int nx, int ny, int dx, int dy) {
        if (robot.getBody().canFly()) {
            return attemptStandardMove(robot, nx, ny, SimulationConstants.COST_ICE_FLYING);
        }
        if (robot.getBody().canSlide()) {
            int cost = SimulationConstants.COST_ICE_SLIDING;
            if (!robot.canAfford(cost)) {
                robot.markOutOfEnergy();
                return false;
            }
            robot.consumeEnergy(cost);

            int currentX = nx;
            int currentY = ny;
            while (true) {
                int nextX = currentX + dx;
                int nextY = currentY + dy;
                if (!context.isInBounds(nextX, nextY)
                        || context.isOccupied(nextX, nextY)
                        || !context.getTerrain(nextX, nextY).isSlideSurface()) {
                    break;
                }
                currentX = nextX;
                currentY = nextY;
            }
            robot.moveTo(currentX, currentY);
            return true;
        }
        return attemptStandardMove(robot, nx, ny, SimulationConstants.COST_ICE_DEFAULT);
    }
}
