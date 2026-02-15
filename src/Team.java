import java.util.ArrayList;

public class Team {
    private final String clubId;
    private final String[] last5Records;
    private final ArrayList<Player> players = new ArrayList<>();
    private String rankingPoints;
    private String teamName;
    private String record;
    private int overall;
    private String rawTeamJson;

    /**
     * Constructor for Team. We only have clubId and last5Records from the initial API call, so those are the only parameters.
     * @param clubId
     * @param last5Records
     */
    public Team(String clubId, String[] last5Records) {
        this.clubId = clubId;
        this.last5Records = last5Records;
    }

    public String getRawTeamJson() { return rawTeamJson; }

    public void setRawTeamJson(String rawTeamJson) { this.rawTeamJson = rawTeamJson; }

    public int getOverall() {
        return overall;
    }

    public void setOverall(int overall) {
        this.overall = overall;
    }


    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getRecord() {
        return record;
    }

    public void setRecord(String record) {
        this.record = record;
    }



    public String getRankingPoints() {
        return rankingPoints;
    }

    public void setRankingPoints(String rankingPoints) {
        this.rankingPoints = rankingPoints;
    }

    public String getClubId() {
        return clubId;
    }

    public String[] getLast5Records() {
        return last5Records;
    }

    public ArrayList<Player> getPlayers() {
        return players;
    }

    public void addPlayerIfAbsent(Player p) {
        for (Player existing : players) {
            if (existing.getId().equals(p.getId())) return;
        }
        players.add(p);
    }
}
