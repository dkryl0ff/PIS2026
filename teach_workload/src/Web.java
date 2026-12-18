import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Web {
    public static String escape(Object value) {
        return String.valueOf(value)
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static Map<String, String> parameters(String text) {
        Map<String, String> values = new HashMap<>();
        if (text == null || text.isEmpty()) {
            return values;
        }
        for (String pair : text.split("&")) {
            String[] parts = pair.split("=", 2);
            String name = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length == 2 ? parts[1] : "";
            values.put(name, URLDecoder.decode(value, StandardCharsets.UTF_8));
        }
        return values;
    }

    public static String page(String title, String body) {
        return """
        <!DOCTYPE html>
        <html lang="ru"><head><meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>%s</title>
        <style>
        body { font: 16px Arial, sans-serif; max-width: 850px; margin: 36px auto; padding: 0 16px; }
        table { border-collapse: collapse; width: 100%%; margin: 16px 0; }
        th, td { border: 1px solid #ccc; padding: 10px; text-align: left; }
        th { background: #eee; }
        a, button { margin-right: 10px; }
        nav { margin: 16px 0; }
                form label { display: block; margin: 12px 0; }
                form.inline { display: inline; }
                input { display: block; padding: 6px; width: min(100%%, 380px); }
                .error { color: #a00000; }
        </style></head><body>%s</body></html>
        """
                .formatted(escape(title), body);
    }

    public static Map<String, String> form(HttpExchange exchange) throws IOException {
        return parameters(
                new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
    }

    public static String refreshParent() {
        return """
        <script>
        window.addEventListener('pagehide', () => {
            if (window.opener && !window.opener.closed) window.opener.location.reload();
        });
        </script>
        """;
    }

    public static String saved() {
        return page(
                "Сохранено",
                """
                <p>Запись сохранена</p><a href="/">К списку</a>
                <script>
                if (window.opener && !window.opener.closed) {
                    window.opener.location.reload();
                    window.close();
                }
                </script>
                """);
    }

    public static void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(303, -1);
    }

    public static void send(HttpExchange exchange, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
