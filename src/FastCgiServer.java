import com.fastcgi.FCGIInterface;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class FastCgiServer {
    public static void main(String[] args) {
        FCGIInterface fastCgi = new FCGIInterface();
        RequestParser parser = new RequestParser();
        InputValidator validator = new InputValidator();
        AreaChecker checker = new AreaChecker();
        while (fastCgi.FCGIaccept() >= 0) {
            long startTime = System.nanoTime();
            System.err.println("Request received");
            String method = FCGIInterface.request.params.getProperty("REQUEST_METHOD");
            if (!"POST".equals(method)) {
                System.out.print("Status: 405 Method Not Allowed\r\n");
                System.out.print("Allow: POST\r\n");
                System.out.print("Content-Type: application/json; charset=UTF-8\r\n");
                System.out.print("\r\n");
                System.out.print("{\"error\":\"Use POST\"}");
                System.out.flush();
                continue;
            }
            try {
                String contentLength = FCGIInterface.request.params.getProperty("CONTENT_LENGTH");
                int length = Integer.parseInt(contentLength);
                if (length < 1 || length > 4096) {
                    sendJson("400 Bad Request", "{\"error\":\"Invalid body length\"}");
                    continue;
                }
                byte[] bytes = System.in.readNBytes(length);
                if (bytes.length != length) {
                    sendJson("400 Bad Request", "{\"error\":\"Incomplete body\"}");
                    continue;
                }
                String body = new String(bytes, StandardCharsets.UTF_8);
                System.err.println("Body: " + body);
                Map<String, String> params = parser.parse(body);
                String rawX = params.get("x");
                String rawY = params.get("y");
                String rawR = params.get("r");
                if (rawX == null || rawY == null || rawR == null) {
                    sendJson("400 Bad Request", "{\"error\":\"Missing parameters\"}");
                    continue;
                }
                double x = Double.parseDouble(rawX);
                double y = Double.parseDouble(rawY);
                double r = Double.parseDouble(rawR);
                if (!validator.isValid(x,y,r)) {
                    sendJson("400 Bad Request", "{\"error\":\"Invalid parameters\"}");
                    continue;
                }
                boolean hit = checker.isHit(x,y,r);
                long executionTime = System.nanoTime() - startTime;
                long currentTime = System.currentTimeMillis();
                double executionTimeMs = executionTime / 1_000_000.0;
                String response = "{"
                        + "\"x\":" + x + ","
                        + "\"y\":" + y + ","
                        + "\"r\":" + r + ","
                        + "\"hit\":" + hit + ","
                        + "\"currentTime\":" + currentTime + ","
                        + "\"executionTimeMs\":" + executionTimeMs +
                        "}";
                sendJson("200 OK", response);
            } catch (IllegalArgumentException error) {
                sendJson("400 Bad Request", "{\"error\":\"Invalid parameters\"}");
            } catch (IOException error) {
                sendJson("500 Internal Server Error", "{\"error\":\"Read error\"}");
            }
        }
    }
    private static void sendJson(String status, String body) {
        System.out.print("Status: " + status + "\r\n");
        System.out.print("Content-Type: application/json; charset=UTF-8\r\n");
        System.out.print("\r\n");
        System.out.print(body);
        System.out.flush();
    }
}
