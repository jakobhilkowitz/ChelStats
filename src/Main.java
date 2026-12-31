import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {

        Scanner in = new Scanner(System.in);

        System.out.print("Enter team name: ");
        String teamName = in.nextLine().trim();

        String url =
                "https://chelstats.app/api/clubs/stats" +
                        "?teamname=" + URLEncoder.encode(teamName, StandardCharsets.UTF_8) +
                        "&console=common-gen5" +
                        "&strict=true";

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.out.println("Request failed. Status = " + response.statusCode());
            return;
        }

        List<Team> teams = JsonReader.readTeamsFromJsonString(response.body());

        if (teams.isEmpty()) {
            System.out.println("No team found. Try typing the exact team name.");
            return;
        }

        for (Team t : teams) {
            JsonReader.fillPlayerStatsFromApi(t);
            printTeamReport(t);
        }

        in.close();
    }

    private static void printTeamReport(Team t) {
        System.out.println();
        System.out.println("Team: " + t.getTeamName() + " | Record: " + t.getRecord());
        System.out.println("Club ID: " + t.getClubId()
                + " | Ranking Points: " + t.getRankingPoints()
                + " | Overall: " + t.getOverall());
        System.out.println("Last 5 Games (GF-GA): " + java.util.Arrays.toString(t.getLast5Records()));
        System.out.println();

        System.out.printf(
                "%-15s %-14s %4s %6s %6s %7s %7s %7s %8s %7s%n",
                "Username", "Position", "GP", "G/GP", "A/GP",
                "PIM/GP", "HIT/GP", "+/-/GP", "RP", "Win%"
        );

        System.out.println("--------------------------------------------------------------------------------------------");

        for (Player p : t.getPlayers()) {
            System.out.printf(
                    "%-15s %-14s %4s %6s %6s %7s %7s %7s %8s %7s%n",
                    p.getName(),
                    p.getPosition(),
                    p.getGps(),
                    p.getGoalsPerGame(),
                    p.getAssistsPerGame(),
                    p.getPimsPerGame(),
                    p.getHitsPerGame(),
                    p.getPlusMinusPerGame(),
                    p.getRankPoints(),
                    p.getWinPercentage()
            );
        }
    }
}