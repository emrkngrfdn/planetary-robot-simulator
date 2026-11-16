package com.gezegen.model.terrain;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

/**
 * Haritadaki her hücrenin zemin türünü ve giriş kurallarını tanımlayan soyut üst sınıf.
 */
public abstract class Terrain {

    public abstract char getSymbol();

    public abstract String getName();

    public boolean isBlocking() {
        return false;
    }

    public boolean isLandingBlocked() {
        return isBlocking();
    }

    public boolean isSlideSurface() {
        return false;
    }

    public boolean isDeliveryPoint() {
        return false;
    }

    /**
     * Robotun (nx, ny) hücresine (dx, dy) yönünde girme girişimini çözümler.
     *
     * @return Komutun kalan adımlarına devam edilip edilmeyeceği
     */
    public abstract boolean resolveEntry(Robot robot, SimulationContext context, int nx, int ny, int dx, int dy);

    protected boolean attemptStandardMove(Robot robot, int nx, int ny, int cost) {
        if (!robot.canAfford(cost)) {
            robot.markOutOfEnergy();
            return false;
        }
        robot.consumeEnergy(cost);
        robot.moveTo(nx, ny);
        return true;
    }
}
