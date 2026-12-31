import com.sun.net.httpserver.HttpServer;
import java.awt.Desktop;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import java.time.Duration;
import static java.nio.charset.StandardCharsets.UTF_8;

class Live {
    public static void main(String[] args) throws Exception {
        byte[] page = Files.readAllBytes(Path.of("Open.html"));
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        String host = "127.0.0.1:" + server.getAddress().getPort();
        server.createContext("/", exchange -> {
            try {
                URI uri = exchange.getRequestURI();
                byte[] body = page;
                int status = 200;
                String type = "text/html";
                if (!host.equals(exchange.getRequestHeaders().getFirst("Host")) ||
                    !"GET".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(403, -1);
                    return;
                }
                if ("/club".equals(uri.getPath()) && uri.getRawQuery() != null) {
                    type = "application/json";
                    try {
                        String name = URLDecoder.decode(uri.getRawQuery(), UTF_8).strip();
                        if (name.isEmpty() || name.length() > 80) throw new IllegalArgumentException();
                        URI api = URI.create("https://chelstats.app/api/clubs/stats?teamname=" +
                            URLEncoder.encode(name, UTF_8) + "&console=common-gen5&strict=true");
                        HttpRequest request = HttpRequest.newBuilder(api).timeout(Duration.ofSeconds(25))
                            .header("Accept", "application/json").build();
                        var response = client.send(request, HttpResponse.BodyHandlers.ofByteArray());
                        body = response.body();
                        status = response.statusCode();
                    } catch (Exception e) {
                        System.err.println(e);
                        status = 502;
                        body = "{}".getBytes(UTF_8);
                    }
                } else if (!"/".equals(uri.getPath())) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }
                exchange.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
                exchange.getResponseHeaders().set("Cache-Control", "no-store");
                exchange.sendResponseHeaders(status, body.length);
                exchange.getResponseBody().write(body);
            } finally {
                exchange.close();
            }
        });
        server.start();
        URI home = URI.create("http://" + host + "/");
        System.out.println("ChelLab is running at " + home + "   Press Ctrl+C to stop.");
        try {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(home);
        } catch (Exception ignored) {
            System.out.println("Open the address above in a browser.");
        }
    }
}
