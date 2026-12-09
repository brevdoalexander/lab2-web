import com.fastcgi.FCGIInterface;

public class FastCgiServer {
    public static void main(String[] args) {
        FCGIInterface fastCgi = new FCGIInterface();
        while (fastCgi.FCGIaccept() >= 0) {
            System.err.println("Получен запрос");
            String responseBody = "{\"message\":\"Server works\"}";
            System.out.print("Status: 200 OK\r\n");
            System.out.print("Content-Type: application/json; charset=UTF-8\r\n");
            System.out.print("\r\n");
            System.out.print(responseBody);
            System.out.flush();
        }
    }
}
