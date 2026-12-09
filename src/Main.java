import java.util.Map;

public class Main {
    public static void main(String[] args) {
        AreaChecker checker = new AreaChecker();
        InputValidator validator = new InputValidator();
        RequestParser parser = new RequestParser();
        String body = "x=1&y=0.5&r=2";
        Map<String, String> params;
        try {
            params = parser.parse(body);
        } catch(IllegalArgumentException error) {
            System.out.println("Ошибка разбора запроса: " + error.getMessage());
            return;
        }
        String rawX = params.get("x");
        String rawY = params.get("y");
        String rawR = params.get("r");
        if (rawX == null || rawY == null || rawR == null) {
            System.out.println("Необходимо объявить X, Y и R");
            return;
        }
        try {
            double parsedY = Double.parseDouble(rawY);
            double parsedX = Double.parseDouble(rawX);
            double parsedR = Double.parseDouble(rawR);
            if (validator.isValid(parsedX, parsedY, parsedR)) {
                System.out.println(checker.isHit(parsedX, parsedY, parsedR));
            } else {
                System.out.println("Некорректные параметры");
            }
        } catch (NumberFormatException error) {
            System.out.println("X, Y и R должны быть числами");
        }
    }
}
