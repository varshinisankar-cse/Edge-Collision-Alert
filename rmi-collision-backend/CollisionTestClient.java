import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class CollisionTestClient {
    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        CollisionAlertService service =
                (CollisionAlertService) registry.lookup("CollisionAlertService");

        String response = service.reportTelemetry("ESP32_FRONT_01", 14.5, 2.8);
        System.out.println("Response: " + response);
        System.out.println("Latest status: " + service.getLatestStatus());
    }
}
