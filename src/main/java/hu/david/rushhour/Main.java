package hu.david.rushhour;

public class Main {

    public static void main(String[] args) {
        String initialBoard = args.length > 0 ? args[0] : null;
        Game game = new Game(initialBoard);
        game.start();
    }
}