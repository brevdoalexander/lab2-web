public class AreaChecker {
    boolean isHit (double x, double y, double r) {
        boolean inSquare = (x >= 0) && (x <= r) && (y >= 0) && (y <= r);
        boolean inTriangle = (x <= 0) && (y >= 0) && (y <= (x + r/2));
        boolean inCircle = (x <= 0) && (y <= 0) && ((x * x) + (y * y) <= ((r/2) * (r/2)));
        return inSquare || inTriangle || inCircle;
    }
}
