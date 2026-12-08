public class Main {
    public static void main(String[] args) {
        AreaChecker checker = new AreaChecker();
        InputValidator validator = new InputValidator();
        double x = 1.5;
        double y = 0.5;
        double r = 2;
        if (validator.isValid(x, y, r)) {
            System.out.println(checker.isHit(x,y,r));
        } else {
            System.out.println("Некорректные параметры");
        }
        System.out.println(validator.isValid(1.5, 0, 2));
        System.out.println(validator.isValid(1, 2.9, 5));
        System.out.println(validator.isValid(1, 3, 2));
    }
}
