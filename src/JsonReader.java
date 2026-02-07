import java.util.ArrayList;
import java.util.List;

public class JsonReader {

    public static List<Team> readTeamsFromJsonString(String json) {
        List<Team> teams = new ArrayList<>();

        int teamDataIndex = json.indexOf("\"teamData\"");
        if (teamDataIndex == -1) return teams;

        String teamDataSlice = json.substring(teamDataIndex);
        String clubId = extractValueAfterKeyFlexible(teamDataSlice, "\"clubId\"");
        if (clubId == null) return teams;

        String[] last5 = extractLast5RegularSeasonRecords(json, clubId);

        Team team = new Team(clubId, last5);
        fillPlayersFromRegularSeason(json, team);

        teams.add(team);
        return teams;
    }

    private static String[] extractLast5RegularSeasonRecords(String json, String clubId) {
        String[] out = new String[5];

        int recentGamesIdx = json.indexOf("\"recentGames\"");
        if (recentGamesIdx == -1) return out;

        int regularIdx = json.indexOf("\"RegularSeason\"", recentGamesIdx);
        if (regularIdx == -1) return out;

        int arrayStart = json.indexOf('[', regularIdx);
        int arrayEnd = findMatching(json, arrayStart, '[', ']');
        if (arrayStart == -1 || arrayEnd == -1) return out;

        String seasonArray = json.substring(arrayStart, arrayEnd + 1);

        int pos = 0;
        int filled = 0;

        while (filled < 5) {
            int objStart = seasonArray.indexOf('{', pos);
            if (objStart == -1) break;

            int objEnd = findMatching(seasonArray, objStart, '{', '}');
            if (objEnd == -1) break;

            String matchObj = seasonArray.substring(objStart, objEnd + 1);
            String record = extractRecordFromMatch(matchObj, clubId);

            if (record != null) {
                out[filled++] = record;
            }

            pos = objEnd + 1;
        }

        return out;
    }

    private static String extractRecordFromMatch(String matchObj, String clubId) {
        int clubsIdx = matchObj.indexOf("\"clubs\"");
        if (clubsIdx == -1) return null;

        int clubsStart = matchObj.indexOf('{', clubsIdx);
        int clubsEnd = findMatching(matchObj, clubsStart, '{', '}');
        if (clubsStart == -1 || clubsEnd == -1) return null;

        String clubsObj = matchObj.substring(clubsStart, clubsEnd + 1);

        String directKey = "\"" + clubId + "\":";
        int directIdx = clubsObj.indexOf(directKey);

        if (directIdx != -1) {
            int teamStart = clubsObj.indexOf('{', directIdx);
            int teamEnd = findMatching(clubsObj, teamStart, '{', '}');
            String teamObj = clubsObj.substring(teamStart, teamEnd + 1);

            String gf = extractValueAfterKeyFlexible(teamObj, "\"gfraw\"");
            String ga = extractValueAfterKeyFlexible(teamObj, "\"garaw\"");
            return (gf == null || ga == null) ? null : gf + "-" + ga;
        }

        String oppPattern = "\"opponentClubId\":\"" + clubId + "\"";
        int oppIdx = clubsObj.indexOf(oppPattern);
        if (oppIdx == -1) return null;

        int otherStart = clubsObj.lastIndexOf('{', oppIdx);
        int otherEnd = findMatching(clubsObj, otherStart, '{', '}');
        String otherObj = clubsObj.substring(otherStart, otherEnd + 1);

        String otherGf = extractValueAfterKeyFlexible(otherObj, "\"gfraw\"");
        String otherGa = extractValueAfterKeyFlexible(otherObj, "\"garaw\"");
        return (otherGf == null || otherGa == null) ? null : otherGa + "-" + otherGf;
    }

    private static void fillPlayersFromRegularSeason(String json, Team team) {
        int recentGamesIdx = json.indexOf("\"recentGames\"");
        if (recentGamesIdx == -1) return;

        int regularIdx = json.indexOf("\"RegularSeason\"", recentGamesIdx);
        if (regularIdx == -1) return;

        int arrayStart = json.indexOf('[', regularIdx);
        int arrayEnd = findMatching(json, arrayStart, '[', ']');
        if (arrayStart == -1 || arrayEnd == -1) return;

        String seasonArray = json.substring(arrayStart, arrayEnd + 1);
        int pos = 0;

        while (true) {
            int objStart = seasonArray.indexOf('{', pos);
            if (objStart == -1) break;

            int objEnd = findMatching(seasonArray, objStart, '{', '}');
            if (objEnd == -1) break;

            addPlayersFromMatch(seasonArray.substring(objStart, objEnd + 1), team);
            pos = objEnd + 1;
        }
    }

    private static void addPlayersFromMatch(String matchObj, Team team) {
        int playersIdx = matchObj.indexOf("\"players\"");
        if (playersIdx == -1) return;

        int playersStart = matchObj.indexOf('{', playersIdx);
        int playersEnd = findMatching(matchObj, playersStart, '{', '}');
        if (playersStart == -1 || playersEnd == -1) return;

        String playersObj = matchObj.substring(playersStart, playersEnd + 1);

        String clubKey = "\"" + team.getClubId() + "\":";
        int clubIdx = playersObj.indexOf(clubKey);
        if (clubIdx == -1) return;

        int clubPlayersStart = playersObj.indexOf('{', clubIdx);
        int clubPlayersEnd = findMatching(playersObj, clubPlayersStart, '{', '}');
        String clubPlayersObj = playersObj.substring(clubPlayersStart, clubPlayersEnd + 1);

        int p = 0;
        while (true) {
            int q1 = clubPlayersObj.indexOf('"', p);
            if (q1 == -1) break;

            int q2 = clubPlayersObj.indexOf('"', q1 + 1);
            String playerId = clubPlayersObj.substring(q1 + 1, q2);

            int objStart = clubPlayersObj.indexOf('{', q2);
            int objEnd = findMatching(clubPlayersObj, objStart, '{', '}');
            String playerObj = clubPlayersObj.substring(objStart, objEnd + 1);

            String name = extractValueAfterKeyFlexible(playerObj, "\"playername\"");
            if (name != null) {
                team.addPlayerIfAbsent(new Player(playerId, name));
            }

            p = objEnd + 1;
        }
    }

    private static String extractValueAfterKeyFlexible(String json, String key) {
        int keyIndex = json.indexOf(key);
        if (keyIndex == -1) return null;

        int colon = json.indexOf(':', keyIndex);
        int i = colon + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;

        if (json.charAt(i) == '"') {
            int end = json.indexOf('"', i + 1);
            return json.substring(i + 1, end);
        }

        int end = i;
        while (end < json.length() && ",}]".indexOf(json.charAt(end)) == -1) end++;
        return json.substring(i, end).trim();
    }

    private static int findMatching(String s, int openPos, char open, char close) {
        int depth = 0;
        boolean inString = false;

        for (int i = openPos; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i == 0 || s.charAt(i - 1) != '\\')) inString = !inString;
            if (inString) continue;
            if (c == open) depth++;
            if (c == close && --depth == 0) return i;
        }
        return -1;
    }
}
