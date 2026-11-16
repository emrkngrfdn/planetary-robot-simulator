package com.gezegen;

import com.gezegen.exception.InvalidInputException;
import com.gezegen.io.CommandParser;
import com.gezegen.io.MapParser;
import com.gezegen.model.command.Command;
import com.gezegen.simulation.Simulator;
import com.gezegen.ui.SimulationFrame;

import javax.swing.SwingUtilities;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Program giriş noktası.
 * Komut satırından <harita.txt> <komutlar.txt> verildiğinde sonucu standart çıktıya yazar.
 * "--gui" bayrağı ile veya argümansız çalıştırıldığında görsel arayüzü açar.
 */
public class Main {

    public static void main(String[] args) {
        boolean guiMode = false;
        String mapPath;
        String commandPath;

        if (args.length == 2) {
            mapPath = args[0];
            commandPath = args[1];
        } else if (args.length == 3 && "--gui".equals(args[0])) {
            guiMode = true;
            mapPath = args[1];
            commandPath = args[2];
        } else if (args.length == 0) {
            guiMode = true;
            mapPath = "harita.txt";
            commandPath = "komutlar.txt";
            if (!new File(mapPath).exists() || !new File(commandPath).exists()) {
                System.err.println("Kullanım: java com.gezegen.Main <harita.txt> <komutlar.txt>");
                System.err.println("Arayüz için: java com.gezegen.Main --gui <harita.txt> <komutlar.txt>");
                System.exit(1);
                return;
            }
        } else {
            System.err.println("Kullanım: java com.gezegen.Main <harita.txt> <komutlar.txt>");
            System.err.println("Arayüz için: java com.gezegen.Main --gui <harita.txt> <komutlar.txt>");
            System.exit(1);
            return;
        }

        try {
            MapParser.ParsedMap parsedMap = new MapParser().parse(mapPath);
            List<Command> commands = new CommandParser().parse(commandPath);

            Simulator simulator = new Simulator(parsedMap.getMap(), parsedMap.getRobots(), commands);
            simulator.run();

            if (guiMode) {
                SwingUtilities.invokeLater(() -> {
                    SimulationFrame frame = new SimulationFrame(simulator);
                    frame.setVisible(true);
                });
            } else {
                System.out.println(simulator.formatOutput());
            }
        } catch (InvalidInputException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Dosya okuma hatası: " + e.getMessage());
            System.exit(1);
        }
    }
}
