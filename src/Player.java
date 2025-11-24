class Player {
    private String name;
    private int position;
    private int score;
    private java.awt.Color color;

    public Player(String name, java.awt.Color color) {
        this.name = name;
        this.position = 1;
        this.score = 0;
        this.color = color;
    }

    public String getName() { return name; }
    public int getPosition() { return position; }
    public int getScore() { return score; }
    public java.awt.Color getColor() { return color; }

    public void setPosition(int position) { this.position = position; }
    public void addScore(int points) { this.score += points; }
}