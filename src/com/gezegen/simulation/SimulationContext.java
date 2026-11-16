package com.gezegen.simulation;

import com.gezegen.model.Robot;
import com.gezegen.model.RobotStatus;
import com.gezegen.model.command.Command;
import com.gezegen.model.terrain.Terrain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Simülasyonun çalışma zamanı bağlamını (harita, robotlar ve adım kaydı) yönetir.
 */
public class SimulationContext {

    private final GridMap map;
    private final List<Robot> robots;
    private final List<SimulationStepSnapshot> snapshots;
    private int currentCommandIndex = 0;

    public SimulationContext(GridMap map, List<Robot> robots) {
        this.map = map;
        this.robots = robots;
        this.snapshots = new ArrayList<>();
        recordInitialSnapshot();
    }

    private void recordInitialSnapshot() {
        snapshots.add(new SimulationStepSnapshot(0, 0, "Başlangıç durumu", robots));
    }

    public void setCurrentCommandIndex(int currentCommandIndex) {
        this.currentCommandIndex = currentCommandIndex;
    }

    public void recordStep(Robot actingRobot, Command command) {
        String statusNote;
        if (actingRobot.getStatus() == RobotStatus.TESLIM) {
            statusNote = "paketi teslim etti";
        } else if (actingRobot.getStatus() == RobotStatus.ENERJISIZ) {
            statusNote = "enerjisi bitti";
        } else {
            statusNote = String.format("Konum (%d, %d), enerji %d",
                    actingRobot.getX(), actingRobot.getY(), actingRobot.getEnergy());
        }
        String description = String.format("Komut %d (%s), R%d %s: %s",
                currentCommandIndex,
                command.getDisplayText(),
                actingRobot.getId(),
                actingRobot.getBody().getTypeName(),
                statusNote);
        snapshots.add(new SimulationStepSnapshot(snapshots.size(), currentCommandIndex, description, robots));
    }

    public boolean isInBounds(int x, int y) {
        return map.isInBounds(x, y);
    }

    public Terrain getTerrain(int x, int y) {
        return map.getTerrain(x, y);
    }

    public boolean isOccupied(int x, int y) {
        for (Robot r : robots) {
            if (r.isOnMap() && r.getX() == x && r.getY() == y) {
                return true;
            }
        }
        return false;
    }

    /**
     * Robotun baktığı yönde bir adım ilerlemesini dener.
     *
     * @return Komutun kalan adımlarına devam edilip edilmeyeceği
     */
    public boolean tryStepForward(Robot robot) {
        int dx = robot.getDirection().getDx();
        int dy = robot.getDirection().getDy();
        int nx = robot.getX() + dx;
        int ny = robot.getY() + dy;

        if (!isInBounds(nx, ny)) {
            return false;
        }
        if (isOccupied(nx, ny)) {
            return false;
        }
        Terrain targetTerrain = getTerrain(nx, ny);
        return targetTerrain.resolveEntry(robot, this, nx, ny, dx, dy);
    }

    public List<SimulationStepSnapshot> getSnapshots() {
        return Collections.unmodifiableList(snapshots);
    }
}
