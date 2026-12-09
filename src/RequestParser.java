import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashMap;

public class RequestParser {
    Map<String, String> parse(String body) {
        String[] parts = body.split("&");
        Map<String, String> params = new HashMap<>();
        for (String part : parts) {
            String[] pair = part.split("=", 2);
            if (pair.length != 2) {
                throw new IllegalArgumentException("Неверный формат параметра");
            }
            String name = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);
            String value = URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
            params.put(name, value);
        }
        return params;
    }
}
