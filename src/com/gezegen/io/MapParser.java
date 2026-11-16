package com.gezegen.io;

import com.gezegen.constants.SimulationConstants;
import com.gezegen.exception.InvalidInputException;
import com.gezegen.model.Robot;
import com.gezegen.model.body.Body;
import com.gezegen.model.body.BodyFactory;
import com.gezegen.model.terrain.Terrain;
import com.gezegen.model.terrain.TerrainFactory;
import com.gezegen.simulation.GridMap;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * harita.txt dosyasını standart dosya sınıflarıyla okur ve tüm biçim/kural kontrollerini yapar.
 */
public class MapParser {

    public static class ParsedMap {
        private final GridMap map;
        private final List<Robot> robots;

        public ParsedMap(GridMap map, List<Robot> robots) {
            this.map = map;
            this.robots = robots;
        }

        public GridMap getMap() {
            return map;
        }

        public List<Robot> getRobots() {
            return robots;
        }
    }

    public ParsedMap parse(String filePath) throws IOException, InvalidInputException {
        Integer width = null;
        Integer height = null;
        Integer initialEnergy = null;
        Map<Integer, Body> declaredBodies = new HashMap<>();
        Map<Integer, int[]> startPositions = new HashMap<>();
        Terrain[][] grid = null;
        boolean readingGrid = false;
        int gridRowIndex = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
            String rawLine;
            int lineNumber = 0;
            while ((rawLine = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = rawLine.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                if (!readingGrid) {
                    String[] tokens = trimmed.split("\\s+");
                    switch (tokens[0]) {
                        case "BOYUT":
                            if (width != null) {
                                throw new InvalidInputException(filePath, lineNumber, "BOYUT satırı birden fazla kez tanımlanamaz.");
                            }
                            if (tokens.length != 3) {
                                throw new InvalidInputException(filePath, lineNumber, "BOYUT satırı 'BOYUT g y' biçiminde olmalıdır.");
                            }
                            width = parsePositiveInt(tokens[1], filePath, lineNumber, "Genişlik");
                            height = parsePositiveInt(tokens[2], filePath, lineNumber, "Yükseklik");
                            break;

                        case "ENERJI":
                            if (initialEnergy != null) {
                                throw new InvalidInputException(filePath, lineNumber, "ENERJI satırı birden fazla kez tanımlanamaz.");
                            }
                            if (tokens.length != 2) {
                                throw new InvalidInputException(filePath, lineNumber, "ENERJI satırı 'ENERJI e' biçiminde olmalıdır.");
                            }
                            initialEnergy = parseNonNegativeInt(tokens[1], filePath, lineNumber, "Başlangıç enerjisi");
                            break;

                        case "ROBOT":
                            if (tokens.length != 3) {
                                throw new InvalidInputException(filePath, lineNumber, "ROBOT satırı 'ROBOT n GOVDE' biçiminde olmalıdır.");
                            }
                            int robotId = parseInt(tokens[1], filePath, lineNumber, "Robot numarası");
                            if (robotId < SimulationConstants.MIN_ROBOT_ID || robotId > SimulationConstants.MAX_ROBOT_ID) {
                                throw new InvalidInputException(filePath, lineNumber,
                                        String.format("Robot numarası %d ile %d arasında olmalıdır.",
                                                SimulationConstants.MIN_ROBOT_ID, SimulationConstants.MAX_ROBOT_ID));
                            }
                            if (declaredBodies.containsKey(robotId)) {
                                throw new InvalidInputException(filePath, lineNumber,
                                        "Tekrarlanan robot numarası: " + robotId);
                            }
                            Body body = BodyFactory.create(tokens[2]);
                            if (body == null) {
                                throw new InvalidInputException(filePath, lineNumber,
                                        "Bilinmeyen robot gövde türü: " + tokens[2]);
                            }
                            declaredBodies.put(robotId, body);
                            break;

                        case "HARITA":
                            if (tokens.length != 1) {
                                throw new InvalidInputException(filePath, lineNumber, "HARITA satırı parametre almamalıdır.");
                            }
                            if (width == null || height == null) {
                                throw new InvalidInputException(filePath, lineNumber, "HARITA öncesinde BOYUT tanımlanmalıdır.");
                            }
                            if (initialEnergy == null) {
                                throw new InvalidInputException(filePath, lineNumber, "HARITA öncesinde ENERJI tanımlanmalıdır.");
                            }
                            if (declaredBodies.isEmpty()) {
                                throw new InvalidInputException(filePath, lineNumber, "HARITA öncesinde en az bir ROBOT tanımlanmalıdır.");
                            }
                            grid = new Terrain[height][width];
                            readingGrid = true;
                            break;

                        default:
                            throw new InvalidInputException(filePath, lineNumber,
                                    "Geçersiz başlık satırı: " + tokens[0]);
                    }
                } else {
                    if (gridRowIndex >= height) {
                        throw new InvalidInputException(filePath, lineNumber,
                                "Harita satır sayısı belirtilen yükseklikten (" + height + ") fazla.");
                    }
                    if (trimmed.length() != width) {
                        throw new InvalidInputException(filePath, lineNumber,
                                String.format("Harita satır uzunluğu %d olmalı, ancak %d karakter bulundu.",
                                        width, trimmed.length()));
                    }
                    for (int x = 0; x < width; x++) {
                        char ch = trimmed.charAt(x);
                        if (ch >= '1' && ch <= '9') {
                            int robotId = ch - '0';
                            if (!declaredBodies.containsKey(robotId)) {
                                throw new InvalidInputException(filePath, lineNumber,
                                        "Haritada tanımlanmamış robot başlangıç hücresi: " + robotId);
                            }
                            if (startPositions.containsKey(robotId)) {
                                throw new InvalidInputException(filePath, lineNumber,
                                        "Haritada aynı robot numarası birden fazla kez yer alıyor: " + robotId);
                            }
                            startPositions.put(robotId, new int[]{x, gridRowIndex});
                            grid[gridRowIndex][x] = TerrainFactory.fromSymbol('.');
                        } else {
                            Terrain terrain = TerrainFactory.fromSymbol(ch);
                            if (terrain == null) {
                                throw new InvalidInputException(filePath, lineNumber,
                                        "Harita dışı geçersiz karakter: '" + ch + "'");
                            }
                            grid[gridRowIndex][x] = terrain;
                        }
                    }
                    gridRowIndex++;
                }
            }

            if (!readingGrid) {
                throw new InvalidInputException(filePath, lineNumber, "HARITA bölümü bulunamadı.");
            }
            if (gridRowIndex != height) {
                throw new InvalidInputException(filePath, lineNumber,
                        String.format("Harita satır sayısı %d olmalı, ancak %d satır okundu.", height, gridRowIndex));
            }
            for (Integer robotId : declaredBodies.keySet()) {
                if (!startPositions.containsKey(robotId)) {
                    throw new InvalidInputException(filePath, lineNumber,
                            "Tanımlanan robotun haritada başlangıç hücresi bulunamadı: " + robotId);
                }
            }
        }

        List<Robot> robots = new ArrayList<>();
        for (Map.Entry<Integer, Body> entry : declaredBodies.entrySet()) {
            int id = entry.getKey();
            int[] pos = startPositions.get(id);
            robots.add(new Robot(id, entry.getValue(), pos[0], pos[1], initialEnergy));
        }
        robots.sort(Comparator.comparingInt(Robot::getId));

        return new ParsedMap(new GridMap(width, height, grid), robots);
    }

    private int parseInt(String value, String filePath, int lineNumber, String fieldName) throws InvalidInputException {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(filePath, lineNumber, fieldName + " geçerli bir tam sayı değil: " + value);
        }
    }

    private int parsePositiveInt(String value, String filePath, int lineNumber, String fieldName) throws InvalidInputException {
        int parsed = parseInt(value, filePath, lineNumber, fieldName);
        if (parsed <= 0) {
            throw new InvalidInputException(filePath, lineNumber, fieldName + " pozitif bir tam sayı olmalıdır: " + value);
        }
        return parsed;
    }

    private int parseNonNegativeInt(String value, String filePath, int lineNumber, String fieldName) throws InvalidInputException {
        int parsed = parseInt(value, filePath, lineNumber, fieldName);
        if (parsed < 0) {
            throw new InvalidInputException(filePath, lineNumber, fieldName + " negatif olamaz: " + value);
        }
        return parsed;
    }
}
