import com.gezegen.exception.InvalidInputException;
import com.gezegen.io.CommandParser;
import com.gezegen.io.MapParser;
import com.gezegen.model.command.Command;
import com.gezegen.simulation.Simulator;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class SimulationTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        Path tempDir = Files.createTempDirectory("gezegen-test");

        String sampleMap = String.join("\n",
                "BOYUT 12 8",
                "ENERJI 20",
                "ROBOT 1 KIZAKLI",
                "ROBOT 2 PALETLI",
                "ROBOT 3 HAVALI",
                "ROBOT 4 SICRAYAN",
                "HARITA",
                "1.I.TTTT.IIH",
                "..IK.......H",
                "2.IK.IIX...H",
                "..I.K......H",
                "3...K..III.H",
                ".........T.H",
                "4.~~~~IIII.H",
                "..KKKK...T.H"
        );
        Path sampleMapPath = tempDir.resolve("sample_map.txt");
        Files.writeString(sampleMapPath, sampleMap, StandardCharsets.UTF_8);

        // Test 1: ILERI 11 -> Exact output from PDF
        String expected1 = String.join(System.lineSeparator(),
                "ROBOT 1 KIZAKLI KONUM 11 0 YON E ENERJI 6 DURUM TESLIM",
                "ROBOT 2 PALETLI KONUM 6 2 YON E ENERJI 9 DURUM AKTIF",
                "ROBOT 3 HAVALI KONUM 11 4 YON E ENERJI 9 DURUM TESLIM",
                "ROBOT 4 SICRAYAN KONUM 1 6 YON E ENERJI 19 DURUM AKTIF",
                "TESLIM 2",
                "KALAN_ENERJI 43"
        );
        assertOutput("PDF Test 1 (ILERI 11)", sampleMapPath, writeCmd(tempDir, "c1.txt", "ILERI 11\n"), expected1);

        // Test 2: ILERI 6, SAG, ILERI 2, SOL, ILERI 11 -> Teslim 3, Kalan enerji 33
        Simulator sim2 = runSim(sampleMapPath, writeCmd(tempDir, "c2.txt", "ILERI 6\nSAG\nILERI 2\nSOL\nILERI 11\n"));
        assertEquals("PDF Test 2 Teslim", 3, sim2.getDeliveredCount());
        assertEquals("PDF Test 2 Kalan Enerji", 33, sim2.getTotalRemainingEnergy());

        // Test 3: SOL, ILERI 1, SAG, ILERI 11 -> Teslim 4, Kalan enerji 26
        Simulator sim3 = runSim(sampleMapPath, writeCmd(tempDir, "c3.txt", "SOL\nILERI 1\nSAG\nILERI 11\n"));
        assertEquals("PDF Test 3 Teslim", 4, sim3.getDeliveredCount());
        assertEquals("PDF Test 3 Kalan Enerji", 26, sim3.getTotalRemainingEnergy());

        // Test 4: Custom body YUZEN & custom terrain Lav (L) + comments & blank lines
        String customMap = String.join("\n",
                "# Yorum satiri",
                "",
                "BOYUT 6 3",
                "ENERJI 10",
                "ROBOT 1 YUZEN",
                "ROBOT 2 HAVALI",
                "ROBOT 3 PALETLI",
                "HARITA",
                "1~~~.H",
                "2L...H",
                "3L...H"
        );
        Path customMapPath = tempDir.resolve("custom_map.txt");
        Files.writeString(customMapPath, customMap, StandardCharsets.UTF_8);
        Simulator simCustom = runSim(customMapPath, writeCmd(tempDir, "c4.txt", "# basla\nILERI 5 # tam yol\n"));
        assertEquals("Custom Teslim", 3, simCustom.getDeliveredCount());
        // R1 YUZEN: 3x~ (3) + 1x. (1) + 1xH (1) = 5 spent -> 5 left
        // R2 HAVALI: 1xL (1) + 3x. (3) + 1xH (1) = 5 spent -> 5 left
        // R3 PALETLI: 1xL (3) + 3x. (3) + 1xH (1) = 7 spent -> 3 left
        assertEquals("Custom Kalan Enerji", 13, simCustom.getTotalRemainingEnergy());

        // Test 5: Toz firtinasi (HAVALI savrulur), Sicrayan atlar, Enerjisiz kalma
        String edgeMap = String.join("\n",
                "BOYUT 6 3",
                "ENERJI 5",
                "ROBOT 1 HAVALI",
                "ROBOT 2 SICRAYAN",
                "ROBOT 3 PALETLI",
                "HARITA",
                "1T...H",
                "2K..KK",
                "3....H"
        );
        Path edgeMapPath = tempDir.resolve("edge_map.txt");
        Files.writeString(edgeMapPath, edgeMap, StandardCharsets.UTF_8);
        Simulator simEdge = runSim(edgeMapPath, writeCmd(tempDir, "c5.txt", "ILERI 5\n"));
        String expectedEdge = String.join(System.lineSeparator(),
                "ROBOT 1 HAVALI KONUM 0 0 YON E ENERJI 4 DURUM AKTIF",
                "ROBOT 2 SICRAYAN KONUM 3 1 YON E ENERJI 2 DURUM AKTIF",
                "ROBOT 3 PALETLI KONUM 5 2 YON E ENERJI 0 DURUM TESLIM",
                "TESLIM 1",
                "KALAN_ENERJI 6"
        );
        assertOutput("Edge cases (Toz savrulma + Sicrama engel + Tam enerji teslim)", edgeMapPath,
                tempDir.resolve("c5.txt"), expectedEdge);

        // Test 6: Validation errors throw InvalidInputException with line info
        assertInvalidCommand(tempDir, "bad1.txt", "ILERI 0\n");
        assertInvalidCommand(tempDir, "bad2.txt", "BILINMEYEN\n");
        assertInvalidCommand(tempDir, "bad3.txt", "SAG 1\n");
        assertInvalidMap(tempDir, "badmap1.txt", "BOYUT 3 1\nENERJI 5\nROBOT 1 PALETLI\nHARITA\n1?.\n");
        assertInvalidMap(tempDir, "badmap2.txt", "BOYUT 3 1\nENERJI 5\nROBOT 1 PALETLI\nHARITA\n11.\n");

        System.out.println(String.format("Sonuç: %d başarılı, %d başarısız.", passed, failed));
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static Path writeCmd(Path dir, String name, String content) throws Exception {
        Path p = dir.resolve(name);
        Files.writeString(p, content, StandardCharsets.UTF_8);
        return p;
    }

    private static Simulator runSim(Path mapPath, Path cmdPath) throws Exception {
        MapParser.ParsedMap pm = new MapParser().parse(mapPath.toString());
        List<Command> cmds = new CommandParser().parse(cmdPath.toString());
        Simulator sim = new Simulator(pm.getMap(), pm.getRobots(), cmds);
        sim.run();
        return sim;
    }

    private static void assertOutput(String name, Path mapPath, Path cmdPath, String expected) throws Exception {
        Simulator sim = runSim(mapPath, cmdPath);
        String actual = sim.formatOutput();
        if (expected.equals(actual)) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL [" + name + "]\nBeklenen:\n" + expected + "\nGelen:\n" + actual);
        }
    }

    private static void assertEquals(String name, int expected, int actual) {
        if (expected == actual) {
            passed++;
        } else {
            failed++;
            System.err.println("FAIL [" + name + "] Beklenen=" + expected + ", Gelen=" + actual);
        }
    }

    private static void assertInvalidCommand(Path dir, String fileName, String content) throws Exception {
        Path p = writeCmd(dir, fileName, content);
        try {
            new CommandParser().parse(p.toString());
            failed++;
            System.err.println("FAIL [InvalidCommand " + fileName + "] İstisna fırlatılmadı.");
        } catch (InvalidInputException e) {
            passed++;
        }
    }

    private static void assertInvalidMap(Path dir, String fileName, String content) throws Exception {
        Path p = writeCmd(dir, fileName, content);
        try {
            new MapParser().parse(p.toString());
            failed++;
            System.err.println("FAIL [InvalidMap " + fileName + "] İstisna fırlatılmadı.");
        } catch (InvalidInputException e) {
            passed++;
        }
    }
}
