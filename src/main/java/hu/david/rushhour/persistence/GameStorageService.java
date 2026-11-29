package hu.david.rushhour.persistence;

import com.fasterxml.jackson.databind.ObjectMapper;
import hu.david.rushhour.model.GameState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

public class GameStorageService {

    private static final Logger LOGGER = LoggerFactory.getLogger(GameStorageService.class);

    private final ObjectMapper jsonMapper = new ObjectMapper();

    public Optional<GameState> loadJsonFromFile(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            LOGGER.warn("A JSON fajl nem talalhato: {}", filePath);
            return Optional.empty();
        }
        try {
            GameState state = jsonMapper.readValue(file, GameState.class);
            LOGGER.info("Jatekallas sikeresen betoltve JSON fajlbol: {}", filePath);
            return Optional.of(state);
        } catch (IOException e) {
            LOGGER.error("Hiba a JSON fajl olvasasakor: {}", filePath, e);
            return Optional.empty();
        }
    }

    public Optional<GameState> loadJsonFromResource(String resourceName) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (is == null) {
                LOGGER.warn("Az eroforras nem talalhato: {}", resourceName);
                return Optional.empty();
            }
            return Optional.of(jsonMapper.readValue(is, GameState.class));
        } catch (IOException e) {
            LOGGER.error("Hiba az eroforras olvasasakor: {}", resourceName, e);
            return Optional.empty();
        }
    }

    public void saveJsonToFile(GameState state, String filePath) throws IOException {
        jsonMapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), state);
        LOGGER.info("Jatekallas elmentve JSON fajlba: {}", filePath);
    }
}