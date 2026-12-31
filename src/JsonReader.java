import java.util.ArrayList;
import java.util.List;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;


public class JsonReader {

    /**
     * Reads team data from the given JSON string and constructs Team objects.
     * Root method to called with the raw JSON response from the clubs/stats API.
     * @param json
     * @return
     */
    public static List<Team> readTeamsFromJsonString(String json) {
        List<Team> teams = new ArrayList<>();

        int teamDataIndex = json.indexOf("\"teamData\""); // Look for the "teamData" key which contains the clubId and recent games
        if (teamDataIndex == -1) return teams;

        String teamDataSlice = json.substring(teamDataIndex); // Slice from "teamData" to the end for easier searching
        String clubId = extractValueAfterKeyFlexible(teamDataSlice, "\"clubId\""); // Extract the clubId which is needed to identify the team in the recent games data
        String rankingPoints = extractValueAfterKeyFlexible(teamDataSlice, "\"rankingPoints\""); // Extract the ranking points for the team, which is also in the teamData section
        String teamName = extractValueAfterKeyFlexible(teamDataSlice, "\"name\""); // Extract the team name for display purposes (optional)
        String record = extractValueAfterKeyFlexible(teamDataSlice, "\"record\""); // Extract the overall record for the team
        if (clubId == null) return teams;

        String[] last5 = extractLast5RegularSeasonRecords(json, clubId);

        int clubOverall = extractClubRating(json);

        Team team = new Team(clubId, last5);
        team.setRawTeamJson(json); // Store the raw JSON in the team object for later use when filling player stats, to avoid re-fetching
        team.setRankingPoints(rankingPoints);
        team.setTeamName(teamName);
        team.setRecord(record);
        team.setOverall(clubOverall);
        fillPlayersFromRegularSeason(json, team);

        teams.add(team);
        return teams;
    }

    /**
     * Extracts the club's overall rating from the JSON. We have to find the clubRating section, then extract the value
     * for "Club Overall Rating" inside that section.
     * @param json
     * @return the club's overall rating as an int, or -1 if it can't be found or parsed
     */
    private static int extractClubRating(String json) {
        int clubRatingIdx = json.indexOf("\"clubRating\"");
        if (clubRatingIdx == -1) return -1;

        int objStart = json.indexOf('{', clubRatingIdx);
        if (objStart == -1) return -1;

        int objEnd = findMatching(json, objStart, '{', '}');
        if (objEnd == -1) return -1;

        String clubRatingObj = json.substring(objStart, objEnd + 1);

        String ratingStr = extractValueAfterKeyFlexible(clubRatingObj, "\"Club Overall Rating\"");
        if (ratingStr == null) return -1;

        try {
            return Integer.parseInt(ratingStr);
        } catch (NumberFormatException e) {
            return -1;
        }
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

    /**
     * Fills players who played for the team in recent regular season matches. We have to look for the recentGames
     * section in the JSON, then find the RegularSeason subsection, then iterate through the matches and extract players
     * from each match who belong to our team (identified by clubId).
     * @param json JSON string of the whole API response, which contains the recentGames section with player info nested inside
     * @param team the team object we want to fill with players. We need the clubId from the team to identify which players in the match belong to our team.
     */
    private static void fillPlayersFromRegularSeason(String json, Team team) {
        int recentGamesIdx = json.indexOf("\"recentGames\"");
        if (recentGamesIdx == -1) return;

        int regularIdx = json.indexOf("\"RegularSeason\"", recentGamesIdx);
        if (regularIdx == -1) return;

        int arrayStart = json.indexOf('[', regularIdx);
        int arrayEnd = findMatching(json, arrayStart, '[', ']'); // Find the bounds of the RegularSeason array, containing all recent regular season matches
        if (arrayStart == -1 || arrayEnd == -1) return;

        String seasonArray = json.substring(arrayStart, arrayEnd + 1);
        int pos = 0;

        while (true) {
            int objStart = seasonArray.indexOf('{', pos);
            if (objStart == -1) break;

            int objEnd = findMatching(seasonArray, objStart, '{', '}');
            if (objEnd == -1) break;

            addPlayersFromMatch(seasonArray.substring(objStart, objEnd + 1), team); // Uses string of the whole match object to find the players section and add players from the match if they belong to the team
            pos = objEnd + 1;
        }
    }

    /**
     * Returns the players from the match that belong to the team and adds them to the team object. We have to look for
     * the players section in the match JSON, then find the subsection for our team (organized by clubId keys), then
     * extract player info from there.
     * @param matchObj
     * @param team
     */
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
        if (clubPlayersStart == -1 || clubPlayersEnd == -1) return;

        String clubPlayersObj = playersObj.substring(clubPlayersStart, clubPlayersEnd + 1);

        int p = 0;
        while (true) {
            int q1 = clubPlayersObj.indexOf('"', p);
            if (q1 == -1) break;

            int q2 = clubPlayersObj.indexOf('"', q1 + 1);
            if (q2 == -1) break;

            String playerId = clubPlayersObj.substring(q1 + 1, q2);

            int objStart = clubPlayersObj.indexOf('{', q2);
            if (objStart == -1) break;

            int objEnd = findMatching(clubPlayersObj, objStart, '{', '}');
            if (objEnd == -1) break;

            String playerObj = clubPlayersObj.substring(objStart, objEnd + 1);

            String name = extractValueAfterKeyFlexible(playerObj, "\"playername\"");
            String rp = extractValueAfterKeyFlexible(playerObj, "\"rankpoints\"");
            if (rp == null) rp = extractValueAfterKeyFlexible(playerObj, "\"rankPoints\""); // just in case
            String winPercentage = extractValueAfterKeyFlexible(playerObj, "\"Win %\"");

            if (name != null) {
                // add if missing
                team.addPlayerIfAbsent(new Player(playerId, name));

                // update rankpoints on the existing player object
                Player existing = findPlayerById(team, playerId);
                if (existing != null && rp != null) {
                    existing.setRankPoints(rp);
                }
                if (existing != null && winPercentage != null) {
                    existing.setWinPercentage(winPercentage);
                }
            }

            p = objEnd + 1;
        }
    }

    /**
     * Finds a Player inside a Team by their playerId.
     */
    private static Player findPlayerById(Team team, String playerId) {
        for (Player p : team.getPlayers()) {
            if (p.getId().equals(playerId)) {
                return p;
            }
        }
        return null;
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

    /**
     * For each player in the team, call the player stats API to get their stats JSON, then extract the relevant stats
     * and fill the Player fields using the setters we added. We have to build the API URL with the player's username as
     * a query parameter, send a GET request, and then parse the response to fill the player's stats.
     * @param team
     * @throws Exception
     */
    public static void fillPlayerStatsFromApi(Team team) throws Exception {
        HttpClient client = HttpClient.newHttpClient();


        for (Player p : team.getPlayers()) {
            String username = p.getName(); // this is the EA username from match JSON

            if (username == null || username.isBlank()) continue;

            String statsJson = fetchPlayerStatsJson(client, username);
            if (statsJson == null) continue;

            // Fill Player fields (you already added setters)
            p.setPosition(extractValueAfterKeyFlexible(statsJson, "\"Position\""));
            p.setGps(extractValueAfterKeyFlexible(statsJson, "\"GPs\""));


//            p.setWinPercentage(extractValueAfterKeyFlexible(statsJson, "\"Win %\""));

            p.setGoalsPerGame(extractValueAfterKeyFlexible(statsJson, "\"Goals per game\""));
            p.setAssistsPerGame(extractValueAfterKeyFlexible(statsJson, "\"Assists per game\""));
            p.setPimsPerGame(extractValueAfterKeyFlexible(statsJson, "\"PIMS per game\""));
            p.setHitsPerGame(extractValueAfterKeyFlexible(statsJson, "\"Hits per game\""));
            p.setPlusMinusPerGame(extractValueAfterKeyFlexible(statsJson, "\"+/- per game\""));
        }
    }



    /**
     * Fetches the player's stats JSON from the API using their username. We have to build the URL with query
     * parameters including the username, then send a GET request and return the response body as a string.
     * @param client
     * @param username
     * @return
     * @throws Exception
     */
    private static String fetchPlayerStatsJson(HttpClient client, String username) throws Exception {
        String url =
                "https://chelstats.app/api/players/stats" +
                        "?username=" + URLEncoder.encode(username, StandardCharsets.UTF_8) +
                        "&freeAgent=True" +
                        "&console=common-gen5";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) return null;

        return response.body();
    }

}
