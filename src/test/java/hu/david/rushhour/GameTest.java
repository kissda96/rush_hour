package hu.david.rushhour;

import hu.david.rushhour.persistence.DatabaseManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldPlayCommandsSaveLoadAndExitCleanly() {
        String savePath = tempDir.resolve("savegame.json").toString();
        String commands = String.join("\n",
                "David",
                "help",
                "move A 1",
                "save " + savePath,
                "load " + savePath,
                "score",
                "exit"
        ) + "\n";

        ByteArrayInputStream in = new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);

        DatabaseManager db = new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("game.db"));
        Game game = new Game(null, in, out, db);
        game.start();

        String output = outBytes.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("RUSH HOUR NxM"));
        assertTrue(output.contains("HIGH SCORE"));
        assertTrue(output.contains("Kilepes a jatekbol."));
    }
}