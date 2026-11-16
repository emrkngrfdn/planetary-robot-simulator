package com.gezegen.model.command;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

public class TurnRightCommand implements Command {

    @Override
    public void execute(Robot robot, SimulationContext context) {
        if (!robot.isActive()) {
            return;
        }
        robot.turnRight();
        context.recordStep(robot, this);
    }

    @Override
    public String getDisplayText() {
        return "SAG";
    }
}
