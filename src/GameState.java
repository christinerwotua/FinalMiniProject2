import java.util.*;

class GameState {
    private List<Player> players;
    private int currentPlayerIndex;
    private Graph graph;
    private List<Integer> shortestPath;
    private boolean shortestPathActivated;
    private Random random;
    private boolean firstRoll;

    public GameState() {
        players = new ArrayList<>();
        currentPlayerIndex = 0;
        graph = new Graph();
        random = new Random();
        firstRoll = true;
        shortestPathActivated = false;
    }

    public void addPlayer(String name, java.awt.Color color) {
        players.add(new Player(name, color));
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Graph getGraph() {
        return graph;
    }

    public boolean canActivateShortestPath() {
        return graph.isPrime(getCurrentPlayer().getPosition());
    }

    public void activateShortestPath() {
        Player current = getCurrentPlayer();
        if (graph.isPrime(current.getPosition())) {
            shortestPath = graph.dijkstra(current.getPosition(), 64);
            if (!shortestPath.isEmpty()) {
                shortestPathActivated = true;
            }
        }
    }

    public DiceResult rollDice() {
        int diceValue = random.nextInt(6) + 1;
        boolean isGreen;

        if (firstRoll) {
            isGreen = true;
            firstRoll = false;
        } else {
            isGreen = random.nextDouble() < 0.7;
        }

        Player current = getCurrentPlayer();
        int oldPosition = current.getPosition();
        int newPosition;

        // Shortest path hanya digunakan sekali saat diaktifkan
        if (shortestPathActivated && shortestPath != null && !shortestPath.isEmpty()) {
            newPosition = 64; // Langsung ke tujuan
            shortestPathActivated = false;
            shortestPath = null;
        } else {
            // Normal movement: hanya 1 tile per roll
            if (isGreen) {
                newPosition = oldPosition + 1; // Maju 1 kotak
            } else {
                newPosition = oldPosition - 1; // Mundur 1 kotak
            }

            if (newPosition < 1) newPosition = 1;
            if (newPosition > 64) newPosition = 64;
        }

        current.setPosition(newPosition);
        current.addScore(10);

        boolean hasWon = newPosition >= 64;

        if (!hasWon) {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        }

        return new DiceResult(diceValue, isGreen, oldPosition, newPosition, hasWon);
    }

    static class DiceResult {
        int diceValue;
        boolean isGreen;
        int oldPosition;
        int newPosition;
        boolean hasWon;

        DiceResult(int diceValue, boolean isGreen, int oldPosition, int newPosition, boolean hasWon) {
            this.diceValue = diceValue;
            this.isGreen = isGreen;
            this.oldPosition = oldPosition;
            this.newPosition = newPosition;
            this.hasWon = hasWon;
        }
    }
}