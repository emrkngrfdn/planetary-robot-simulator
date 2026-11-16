package com.gezegen.model.command;

import com.gezegen.constants.SimulationConstants;
import com.gezegen.exception.InvalidInputException;

/**
 * Metin satırından Command nesnesi üretir ve biçim doğrulaması yapar.
 */
public final class CommandFactory {

    private CommandFactory() {
    }

    public static Command parse(String rawLine, String fileName, int lineNumber) throws InvalidInputException {
        String[] tokens = rawLine.trim().split("\\s+");
        if (tokens.length == 0 || tokens[0].isEmpty()) {
            throw new InvalidInputException(fileName, lineNumber, "Boş komut satırı.");
        }

        String name = tokens[0];
        switch (name) {
            case "ILERI":
                if (tokens.length != 2) {
                    throw new InvalidInputException(fileName, lineNumber,
                            "ILERI komutu tam olarak bir adım sayısı almalıdır.");
                }
                int steps;
                try {
                    steps = Integer.parseInt(tokens[1]);
                } catch (NumberFormatException e) {
                    throw new InvalidInputException(fileName, lineNumber,
                            "ILERI adım sayısı geçerli bir tam sayı değil: " + tokens[1]);
                }
                if (steps < SimulationConstants.MIN_FORWARD_STEPS
                        || steps > SimulationConstants.MAX_FORWARD_STEPS) {
                    throw new InvalidInputException(fileName, lineNumber,
                            String.format("ILERI adım sayısı %d ile %d arasında olmalıdır (verilen: %d).",
                                    SimulationConstants.MIN_FORWARD_STEPS,
                                    SimulationConstants.MAX_FORWARD_STEPS,
                                    steps));
                }
                return new MoveForwardCommand(steps);

            case "SAG":
                if (tokens.length != 1) {
                    throw new InvalidInputException(fileName, lineNumber,
                            "SAG komutu parametre almamalıdır.");
                }
                return new TurnRightCommand();

            case "SOL":
                if (tokens.length != 1) {
                    throw new InvalidInputException(fileName, lineNumber,
                            "SOL komutu parametre almamalıdır.");
                }
                return new TurnLeftCommand();

            default:
                throw new InvalidInputException(fileName, lineNumber,
                        "Bilinmeyen komut: " + name);
        }
    }
}
