public class InputValidator {
    boolean isValid(double x, double y, double r) {
        boolean isXValid = (x >= -4) && (x <= 4) && (x % 1 == 0);
        boolean isYValid = (y > -5) && (y < 3);
        boolean isRValid = (r >= 1) && (r <= 5) && (r % 1 == 0);
        return isXValid && isYValid && isRValid;
    }
}
