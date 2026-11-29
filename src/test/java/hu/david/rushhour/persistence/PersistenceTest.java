package hu.david.rushhour.persistence;

import hu.david.rushhour.model.GameState;
import hu.david.rushhour.service.BoardService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistenceTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldSaveAndLoadJsonState() throws Exception {
        GameStorageService storage = new GameStorageService();
        GameState original = new BoardService().createDefaultState();

        Path jsonPath = tempDir.resolve("test_save.json");
        storage.saveJsonToFile(original, jsonPath.toString());

        Optional<GameState> loaded = storage.loadJsonFromFile(jsonPath.toString());
        assertTrue(loaded.isPresent());
        assertEquals(original, loaded.get());

        assertTrue(storage.loadJsonFromFile(tempDir.resolve("missing.json").toString()).isEmpty());
    }

    @Test
    void shouldRecordAndSortHighScoresInSqlite() {
        String dbUrl = "jdbc:sqlite:" + tempDir.resolve("test_scores.db");
        DatabaseManager db = new DatabaseManager(dbUrl);

        db.addWin("David");
        db.addWin("David");
        db.addWin("AI");

        Map<String, Integer> scores = db.getHighScores();
        assertEquals(2, scores.get("David"));
        assertEquals(1, scores.get("AI"));
    }
}