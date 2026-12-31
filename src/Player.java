public class Player {

    private final String id;       // from match JSON
    private final String name;     // username from match JSON ("playername")

    // NEW fields (from player stats API)
    private String position;
    private String gps;



    private String winPercentage;
    private String goalsPerGame;
    private String assistsPerGame;
    private String pimsPerGame;
    private String hitsPerGame;
    private String plusMinusPerGame;
    private String pointsPerGame;
    private String rankPoints;

    public String getPointsPerGame() {
        return pointsPerGame;
    }

    public void setPointsPerGame(String pointsPerGame) {
        this.pointsPerGame = pointsPerGame;
    }

    public String getWinPercentage() {
        return winPercentage;
    }

    public void setWinPercentage(String winPercentage) {
        this.winPercentage = winPercentage;
    }
    public String getRankPoints() {
        return rankPoints;
    }

    public void setRankPoints(String rankPoints) {
        this.rankPoints = rankPoints;
    }

    // keep your original constructor
    public Player(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // getters you already had
    public String getId() { return id; }
    public String getName() { return name; }

    // NEW getters
    public String getPosition() { return position; }
    public String getGps() { return gps; }
    public String getGoalsPerGame() { return goalsPerGame; }
    public String getAssistsPerGame() { return assistsPerGame; }
    public String getPimsPerGame() { return pimsPerGame; }
    public String getHitsPerGame() { return hitsPerGame; }
    public String getPlusMinusPerGame() { return plusMinusPerGame; }

    // NEW setters (we’ll fill these after calling the API)
    public void setPosition(String position) { this.position = position; }
    public void setGps(String gps) { this.gps = gps; }
    public void setGoalsPerGame(String goalsPerGame) { this.goalsPerGame = goalsPerGame; }
    public void setAssistsPerGame(String assistsPerGame) { this.assistsPerGame = assistsPerGame; }
    public void setPimsPerGame(String pimsPerGame) { this.pimsPerGame = pimsPerGame; }
    public void setHitsPerGame(String hitsPerGame) { this.hitsPerGame = hitsPerGame; }
    public void setPlusMinusPerGame(String plusMinusPerGame) { this.plusMinusPerGame = plusMinusPerGame; }
}
