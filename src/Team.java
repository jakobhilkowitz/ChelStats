import java.util.ArrayList;

public class Team {
    private final String clubId;
    private final String[] last5Records;
    private final ArrayList<Player> players = new ArrayList<>();

    public Team(String clubId, String[] last5Records) {
        this.clubId = clubId;
        this.last5Records = last5Records;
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
