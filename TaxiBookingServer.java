import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

public class TaxiBookingServer {

    private static List<String> bookings = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        // Serve HTML form
        server.createContext("/", (exchange -> {
            if ("GET".equals(exchange.getRequestMethod())) {
                byte[] response = Files.readAllBytes(Paths.get("index.html"));
                exchange.getResponseHeaders().set("Content-Type", "text/html");
                exchange.sendResponseHeaders(200, response.length);
                OutputStream os = exchange.getResponseBody();
                os.write(response);
                os.close();
            }
        }));

        // Handle form submission
        server.createContext("/book", (exchange -> {
            if ("POST".equals(exchange.getRequestMethod())) {
                InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
                BufferedReader br = new BufferedReader(isr);
                StringBuilder buf = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    buf.append(line);
                }
                String formData = buf.toString();

                Map<String, String> params = parseForm(formData);
                String confirmation = "<html><body>"
                        + "<h2 style='color:green;'>Booking Confirmed!</h2>"
                        + "<p>Name: " + params.get("name") + "</p>"
                        + "<p>Pickup: " + params.get("pickup") + "</p>"
                        + "<p>Drop: " + params.get("drop") + "</p>"
                        + "<p>Fare: ₹" + params.get("fare") + "</p>"
                        + "<p>Date: " + params.get("date") + "</p>"
                        + "</body></html>";

                bookings.add(confirmation);

                byte[] response = confirmation.getBytes();
                exchange.getResponseHeaders().set("Content-Type", "text/html");
                exchange.sendResponseHeaders(200, response.length);
                OutputStream os = exchange.getResponseBody();
                os.write(response);
                os.close();
            }
        }));

        server.setExecutor(null);
        System.out.println("Server started at http://localhost:8080");
        server.start();
    }

    private static Map<String, String> parseForm(String formData) throws UnsupportedEncodingException {
        Map<String, String> map = new HashMap<>();
        String[] pairs = formData.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            String key = URLDecoder.decode(keyValue[0], "UTF-8");
            String value = URLDecoder.decode(keyValue[1], "UTF-8");
            map.put(key, value);
        }
        return map;
    }
}
