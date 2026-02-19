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
        System.out.print("Enter team name: "); // Example: "ronaszn
        String teamName = in.nextLine().trim();

        // Build the API URL with query parameters
        String url =
                "https://chelstats.app/api/clubs/stats" +
                        "?teamname=" + URLEncoder.encode(teamName, StandardCharsets.UTF_8) +
                        "&console=common-gen5&strict=true";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        // Send the request and get the response as a string
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        List<Team> teams = JsonReader.readTeamsFromJsonString(response.body());

        for (Team t : teams) {

            // Fetch & fill player stats
            JsonReader.fillPlayerStatsFromApi(t);

            java.nio.file.Path file = HtmlReport.writeTeamReport(t);
            System.out.println("Wrote report to: " + file);

            // Open in default browser (Windows/macOS/Linux supported)
            java.awt.Desktop.getDesktop().browse(file.toUri());

            // Print team header
            System.out.println();
            System.out.println("Team: " + t.getTeamName() + " | Record: " + t.getRecord());
            System.out.println("Club ID: " + t.getClubId() + " | Ranking Points: " + t.getRankingPoints() + " | Overall: " + t.getOverall());
            System.out.println("Last 5 Games: (GF-GA)" + java.util.Arrays.toString(t.getLast5Records()));
            System.out.println();
            System.out.printf(
                    "%-15s %-14s %4s %6s %6s %7s %7s %7s %8s%n",
                    "Username", "Position", "GP", "G/GP", "A/GP",
                    "PIM/GP", "HIT/GP", "+/-/GP", "RP"
            );
            System.out.println("------------------------------------------------------------------------------------");

            for (Player p : t.getPlayers()) {
                System.out.printf(
                        "%-15s %-14s %4s %6s %6s %7s %7s %7s %8s%n",
                        p.getName(),
                        p.getPosition(),
                        p.getGps(),
                        p.getGoalsPerGame(),
                        p.getAssistsPerGame(),
                        p.getPimsPerGame(),
                        p.getHitsPerGame(),
                        p.getPlusMinusPerGame(),
                        p.getRankPoints()
                );
            }
            // ======== PLAYER TABLE OUTPUT (PASTE ENDS HERE) ========
        }
    }
}
