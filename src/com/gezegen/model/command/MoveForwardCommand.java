package com.gezegen.model.command;

import com.gezegen.model.Robot;
import com.gezegen.simulation.SimulationContext;

public class MoveForwardCommand implements Command {

    private final int steps;

    public MoveForwardCommand(int steps) {
        this.steps = steps;
    }

    public int getSteps() {
        return steps;
    }

    @Override
    public void execute(Robot robot, SimulationContext context) {
        for (int step = 0; step < steps; step++) {
            if (!robot.isActive()) {
                break;
            }
            boolean shouldContinue = context.tryStepForward(robot);
            context.recordStep(robot, this);
            if (!shouldContinue) {
                break;
            }
        }
    }

    @Override
    public String getDisplayText() {
        return "ILERI " + steps;
    }
}
