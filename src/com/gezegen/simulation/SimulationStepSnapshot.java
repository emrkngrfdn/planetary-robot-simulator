package com.gezegen.simulation;

import com.gezegen.model.Direction;
import com.gezegen.model.Robot;
import com.gezegen.model.RobotStatus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Arayüzde kare kare ileri/geri oynatma yapabilmek için simülasyonun anlık durumunu saklar.
 */
public class SimulationStepSnapshot {

    public static class RobotState {
        private final int id;
        private final String bodyType;
        private final String abilityDescription;
        private final int x;
        private final int y;
        private final Direction direction;
        private final int energy;
        private final RobotStatus status;

        public RobotState(Robot robot) {
            this.id = robot.getId();
            this.bodyType = robot.getBody().getTypeName();
            this.abilityDescription = robot.getBody().getAbilityDescription();
            this.x = robot.getX();
            this.y = robot.getY();
            this.direction = robot.getDirection();
            this.energy = robot.getEnergy();
            this.status = robot.getStatus();
        }

        public int getId() {
            return id;
        }

        public String getBodyType() {
            return bodyType;
        }

        public String getAbilityDescription() {
            return abilityDescription;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public Direction getDirection() {
            return direction;
        }

        public int getEnergy() {
            return energy;
        }

        public RobotStatus getStatus() {
            return status;
        }
    }

    private final int frameIndex;
    private final int commandIndex;
    private final String eventDescription;
    private final List<RobotState> robotStates;

    public SimulationStepSnapshot(int frameIndex, int commandIndex, String eventDescription, List<Robot> robots) {
        this.frameIndex = frameIndex;
        this.commandIndex = commandIndex;
        this.eventDescription = eventDescription;
        List<RobotState> states = new ArrayList<>(robots.size());
        for (Robot r : robots) {
            states.add(new RobotState(r));
        }
        this.robotStates = Collections.unmodifiableList(states);
    }

    public int getFrameIndex() {
        return frameIndex;
    }

    public int getCommandIndex() {
        return commandIndex;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public List<RobotState> getRobotStates() {
        return robotStates;
    }

    public int getDeliveredCount() {
        int count = 0;
        for (RobotState s : robotStates) {
            if (s.getStatus() == RobotStatus.TESLIM) {
                count++;
            }
        }
        return count;
    }

    public int getTotalRemainingEnergy() {
        int total = 0;
        for (RobotState s : robotStates) {
            total += s.getEnergy();
        }
        return total;
    }
}
