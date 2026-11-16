package com.gezegen.model.command;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

public class TurnLeftCommand implements Command {

    @Override
    public void execute(Robot robot, SimulationContext context) {
        if (!robot.isActive()) {
            return;
        }
        robot.turnLeft();
        context.recordStep(robot, this);
    }

    @Override
    public String getDisplayText() {
        return "SOL";
    }
}
