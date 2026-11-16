package com.gezegen.io;

import com.gezegen.exception.InvalidInputException;
import com.gezegen.model.command.Command;
import com.gezegen.model.command.CommandFactory;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * komutlar.txt dosyasını standart dosya sınıflarıyla okur ve Command listesi üretir.
 */
public class CommandParser {

    public List<Command> parse(String filePath) throws IOException, InvalidInputException {
        List<Command> commands = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String rawLine;
            int lineNumber = 0;
            while ((rawLine = reader.readLine()) != null) {
                lineNumber++;
                int commentIdx = rawLine.indexOf('#');
                String cleanLine = (commentIdx >= 0 ? rawLine.substring(0, commentIdx) : rawLine).trim();
                if (cleanLine.isEmpty()) {
                    continue;
                }
                commands.add(CommandFactory.parse(cleanLine, filePath, lineNumber));
            }
        }
        return commands;
    }
}
