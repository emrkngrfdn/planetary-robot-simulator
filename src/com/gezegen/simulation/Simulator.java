package com.gezegen.simulation;

import com.gezegen.model.Robot;
import com.gezegen.model.RobotStatus;
import com.gezegen.model.command.Command;

import java.util.Collections;
import java.util.List;

/**
 * Komutları robotlara numara sırasıyla uygulayan ana simülatör sınıfı.
 */
public class Simulator {

    private final GridMap map;
    private final List<Robot> robots;
    private final List<Command> commands;
    private final SimulationContext context;

    public Simulator(GridMap map, List<Robot> robots, List<Command> commands) {
        this.map = map;
        this.robots = robots;
        this.commands = commands;
        this.context = new SimulationContext(map, robots);
    }

    public void run() {
        for (int i = 0; i < commands.size(); i++) {
            Command command = commands.get(i);
            context.setCurrentCommandIndex(i + 1);
            for (Robot robot : robots) {
                if (robot.isActive()) {
                    command.execute(robot, context);
                }
            }
        }
    }

    public GridMap getMap() {
        return map;
    }

    public List<Robot> getRobots() {
        return Collections.unmodifiableList(robots);
    }

    public List<Command> getCommands() {
        return Collections.unmodifiableList(commands);
    }

    public List<SimulationStepSnapshot> getSnapshots() {
        return context.getSnapshots();
    }

    public int getDeliveredCount() {
        int count = 0;
        for (Robot r : robots) {
            if (r.getStatus() == RobotStatus.TESLIM) {
                count++;
            }
        }
        return count;
    }

    public int getTotalRemainingEnergy() {
        int total = 0;
        for (Robot r : robots) {
            total += r.getEnergy();
        }
        return total;
    }

    public String formatOutput() {
        StringBuilder sb = new StringBuilder();
        for (Robot r : robots) {
            sb.append(r.formatOutputLine()).append(System.lineSeparator());
        }
        sb.append("TESLIM ").append(getDeliveredCount()).append(System.lineSeparator());
        sb.append("KALAN_ENERJI ").append(getTotalRemainingEnergy());
        return sb.toString();
    }
}
