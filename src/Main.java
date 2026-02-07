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
                        "&console=common-gen5&strict=false";

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        List<Team> teams = JsonReader.readTeamsFromJsonString(response.body());

        for (Team t : teams) {
            System.out.println("Club ID: " + t.getClubId());
            System.out.println(java.util.Arrays.toString(t.getLast5Records()));
            for (Player p : t.getPlayers()) {
                System.out.println("  " + p.getId() + " -> " + p.getName());
            }
        }
    }
}
