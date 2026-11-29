package hu.david.rushhour;

import hu.david.rushhour.model.GameState;
import hu.david.rushhour.model.Move;
import hu.david.rushhour.persistence.DatabaseManager;
import hu.david.rushhour.persistence.GameStorageService;
import hu.david.rushhour.service.AIPlayer;
import hu.david.rushhour.service.BoardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class Game {

    private static final Logger LOGGER = LoggerFactory.getLogger(Game.class);
    private static final String DEFAULT_SAVE_FILE = "savegame.json";

    private final BoardService boardService;
    private final AIPlayer aiPlayer;
    private final GameStorageService storageService;
    private final DatabaseManager databaseManager;
    private final Scanner scanner;
    private final PrintStream out;
    private final String initialBoardPath;

    public Game() {
        this(null, System.in, System.out, new DatabaseManager());
    }

    public Game(String initialBoardPath) {
        this(initialBoardPath, System.in, System.out, new DatabaseManager());
    }

    public Game(String initialBoardPath, InputStream in, PrintStream out, DatabaseManager databaseManager) {
        this.boardService = new BoardService();
        this.aiPlayer = new AIPlayer(boardService);
        this.storageService = new GameStorageService();
        this.databaseManager = databaseManager;
        this.scanner = new Scanner(in);
        this.out = out;
        this.initialBoardPath = initialBoardPath;
    }

    public void start() {
        LOGGER.info("Rush Hour jatek inditasa");
        GameState gameState = loadInitialState();

        out.println("=== RUSH HOUR NxM ===");
        out.print("Jatekos neve: ");
        String playerName = scanner.hasNextLine() ? scanner.nextLine().trim() : "Jatekos";
        if (playerName.isEmpty()) {
            playerName = "Jatekos";
        }

        printHelp();
        out.println();
        out.println(boardService.renderBoard(gameState));

        while (true) {
            out.print("Parancs: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                continue;
            }

            String[] parts = input.split("\\s+");
            String cmd = parts[0].toLowerCase();

            switch (cmd) {
                case "exit" -> {
                    out.println("Kilepes a jatekbol.");
                    return;
                }
                case "help" -> printHelp();
                case "score" -> printScoreboard();
                case "save" -> handleSaveJson(gameState, parts);
                case "load" -> {
                    Optional<GameState> loaded = handleLoadJson(parts);
                    if (loaded.isPresent()) {
                        gameState = loaded.get();
                        out.println(boardService.renderBoard(gameState));
                    }
                }
                case "move" -> {
                    Optional<GameState> afterTurn = handleTurn(gameState, parts, playerName);
                    if (afterTurn.isEmpty()) {
                        return;
                    }
                    gameState = afterTurn.get();
                }
                default -> out.println("Ismeretlen parancs! Ird be: help");
            }
        }
    }

    private GameState loadInitialState() {
        if (initialBoardPath != null && !initialBoardPath.isBlank()) {
            Optional<GameState> fromFile = storageService.loadJsonFromFile(initialBoardPath);
            if (fromFile.isPresent()) {
                out.println("Palya betoltve fajlbol: " + initialBoardPath);
                return fromFile.get();
            }
            out.println("A megadott fajl nem talalhato, alapertelmezett palya indul.");
        }
        return storageService.loadJsonFromResource("board.json")
                .orElseGet(boardService::createDefaultState);
    }

    private Optional<GameState> handleTurn(GameState currentState, String[] parts, String playerName) {
        if (parts.length != 3) {
            out.println("Hasznalat: move <JARMU_ID> <TAVOLSAG> (pl. move A 2)");
            return Optional.of(currentState);
        }

        int distance;
        try {
            distance = Integer.parseInt(parts[2]);
        } catch (NumberFormatException e) {
            out.println("A tavolsagnak egesz szamnak kell lennie!");
            return Optional.of(currentState);
        }

        Move playerMove = new Move(parts[1].toUpperCase(), distance);
        if (!boardService.isValidMove(currentState, playerMove)) {
            out.println("Ervenytelen lepes! Utkozes, palya szele vagy hibas azonosito.");
            return Optional.of(currentState);
        }

        GameState nextState = boardService.applyMove(currentState, playerMove);
        out.println();
        out.println(boardService.renderBoard(nextState));

        Optional<String> winnerAfterHuman = boardService.checkWinner(nextState);
        if (winnerAfterHuman.isPresent()) {
            announceWinner(winnerAfterHuman.get(), playerName);
            return Optional.empty();
        }

        Optional<Move> aiMoveOpt = aiPlayer.chooseMove(nextState);
        if (aiMoveOpt.isPresent()) {
            Move aiMove = aiMoveOpt.get();
            nextState = boardService.applyMove(nextState, aiMove);
            out.println("Gep lepese: " + aiMove);
            out.println(boardService.renderBoard(nextState));

            Optional<String> winnerAfterAi = boardService.checkWinner(nextState);
            if (winnerAfterAi.isPresent()) {
                announceWinner(winnerAfterAi.get(), playerName);
                return Optional.empty();
            }
        } else {
            out.println("A gep nem tudott lepni.");
        }

        return Optional.of(nextState);
    }

    private void announceWinner(String winnerHeroId, String playerName) {
        if ("A".equalsIgnoreCase(winnerHeroId)) {
            out.println("GRATULALOK, " + playerName + "! Az A celjarmu elerte a kijaratot!");
            databaseManager.addWin(playerName);
        } else {
            out.println("A GEPI JATEKOS NYERT! A B celjarmu elerte a kijaratot!");
            databaseManager.addWin("AI");
        }
    }

    private void handleSaveJson(GameState state, String[] parts) {
        String path = parts.length >= 2 ? parts[1] : DEFAULT_SAVE_FILE;
        try {
            storageService.saveJsonToFile(state, path);
            out.println("Jatekallas elmentve: " + path);
        } catch (Exception e) {
            out.println("Hiba a mentes soran: " + e.getMessage());
        }
    }

    private Optional<GameState> handleLoadJson(String[] parts) {
        String path = parts.length >= 2 ? parts[1] : DEFAULT_SAVE_FILE;
        Optional<GameState> loaded = storageService.loadJsonFromFile(path);
        if (loaded.isPresent()) {
            out.println("Jatekallas betoltve: " + path);
        } else {
            out.println("Nem sikerult betolteni a mentest: " + path);
        }
        return loaded;
    }

    private void printScoreboard() {
        Map<String, Integer> scores = databaseManager.getHighScores();
        out.println();
        out.println("=== HIGH SCORE ===");
        if (scores.isEmpty()) {
            out.println("Meg nincs rogzitett gyozelem.");
        } else {
            scores.forEach((name, wins) -> out.println(name + " - " + wins + " gyozelem"));
        }
        out.println();
    }

    private void printHelp() {
        out.println("Parancsok:");
        out.println("  move <ID> <tav>   - Jarmu csusztatasa (pl. move A 2 vagy move C -1)");
        out.println("  save [fajl.json]  - Aktualis allas mentese JSON fajlba (alapertelmezett: savegame.json)");
        out.println("  load [fajl.json]  - Allas vagy palya betoltese JSON fajlbol (alapertelmezett: savegame.json)");
        out.println("  score             - High score tablazat");
        out.println("  help              - Segitseg");
        out.println("  exit              - Kilepes");
    }
}