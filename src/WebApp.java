import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class WebApp {

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Home page: form
        server.createContext("/", ex -> {
            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                try {
                    sendHtml(ex, 405, "<h1>405 Method Not Allowed</h1>");
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return;
            }
            try {
                sendHtml(ex, 200, HtmlPages.formPage(null));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        // Results page: fetch + parse + render
        server.createContext("/team", ex -> {
            if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
                try {
                    sendHtml(ex, 405, "<h1>405 Method Not Allowed</h1>");
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return;
            }

            String teamName = getQueryParam(ex.getRequestURI(), "team");
            if (teamName == null || teamName.isBlank()) {
                try {
                    sendHtml(ex, 200, HtmlPages.formPage("Please enter a team name."));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                return;
            }

            try {
                String json = fetchClubStatsJson(teamName);

                List<Team> teams = JsonReader.readTeamsFromJsonString(json);
                if (teams.isEmpty()) {
                    sendHtml(ex, 200, HtmlPages.formPage("No team data found for: " + escape(teamName)));
                    return;
                }

                // Your current parser returns one Team (based on teamData). We'll use the first.
                Team t = teams.get(0);

                // Fill player stats via API (your existing method)
                JsonReader.fillPlayerStatsFromApi(t);

                // Render interactive page
                sendHtml(ex, 200, HtmlPages.teamPage(teamName, t));

            } catch (Exception e) {
                String msg = "<h2>Error</h2><pre>" + escape(e.toString()) + "</pre>";
                try {
                    sendHtml(ex, 500, HtmlPages.formPage("Request failed: " + escape(e.toString())) + msg);
                } catch (Exception exc) {
                    throw new RuntimeException(exc);
                }
            }
        });

        server.setExecutor(null);
        server.start();

        System.out.println("Server running at http://localhost:8080/");
    }

    private static String fetchClubStatsJson(String teamName) throws Exception {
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

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("clubs/stats API failed. Status=" + response.statusCode());
        }
        return response.body();
    }

    private static void sendHtml(HttpExchange ex, int status, String html) throws Exception {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String getQueryParam(URI uri, String key) {
        String q = uri.getRawQuery();
        if (q == null) return null;

        for (String part : q.split("&")) {
            int eq = part.indexOf('=');
            if (eq == -1) continue;

            String k = decode(part.substring(0, eq));
            String v = decode(part.substring(eq + 1));

            if (key.equals(k)) return v;
        }
        return null;
    }

    private static String decode(String s) {
        try { return java.net.URLDecoder.decode(s, StandardCharsets.UTF_8); }
        catch (Exception e) { return s; }
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
