
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class CollisionAlertServer extends UnicastRemoteObject
        implements CollisionAlertService {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/collision_db";

    private static final String DB_USER = "root";

    // Keep your existing local MySQL password here.
    private static final String DB_PASS =
            "JDBC@2026";

    private final CircularTelemetryBuffer history =
            new CircularTelemetryBuffer(50);

    protected CollisionAlertServer() throws RemoteException {
        super();
    }

    @Override
    public synchronized String reportTelemetry(
            String deviceId,
            double distanceCm,
            double accelG
    ) throws RemoteException {

        String riskLevel;

        // Highest risk
        if (distanceCm <= 40.0 || accelG >= 2.5) {
            riskLevel = "COLLISION_ALERT";
        }

        // Medium risk
        else if (distanceCm <= 100.0 || accelG >= 1.5) {
            riskLevel = "PROXIMITY_WARNING";
        }

        // Safe condition
        else {
            riskLevel = "SAFE";
        }

        CollisionEvent event = new CollisionEvent(
                deviceId,
                distanceCm,
                accelG,
                riskLevel,
                System.currentTimeMillis()
        );

        history.add(event);

        boolean alertTriggered = !"SAFE".equals(riskLevel);

        saveToMySQL(event, alertTriggered);

        return "Status=" + riskLevel
                + " | Distance=" + distanceCm + "cm"
                + " | Accel=" + accelG + "g";
    }

    private void saveToMySQL(
            CollisionEvent event,
            boolean alertTriggered
    ) {

        String sql =
                "INSERT INTO collision_events " +
                        "(device_id, distance_cm, accel_g, risk_level, alert_sent) " +
                        "VALUES (?, ?, ?, ?, ?)";

        try (
                Connection conn = DriverManager.getConnection(
                        DB_URL, DB_USER, DB_PASS
                );

                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, event.deviceId);
            ps.setDouble(2, event.distanceCm);
            ps.setDouble(3, event.accelG);
            ps.setString(4, event.riskLevel);
            ps.setBoolean(5, alertTriggered);

            ps.executeUpdate();

        } catch (Exception e) {
            System.err.println(
                    "DB insert error: " + e.getMessage()
            );
        }
    }

    @Override
    public synchronized String getLatestStatus()
            throws RemoteException {

        CollisionEvent latest = history.latest();

        if (latest == null) {
            return "No telemetry received yet.";
        }

        return latest.deviceId + " -> "
                + latest.riskLevel
                + " (" + latest.distanceCm
                + " cm, " + latest.accelG + " g)";
    }

    public static void main(String[] args) throws Exception {

        Registry registry =
                LocateRegistry.createRegistry(1099);

        CollisionAlertService service =
                new CollisionAlertServer();

        registry.rebind(
                "CollisionAlertService",
                service
        );

        System.out.println(
                "CollisionAlert RMI Server running on port 1099..."
        );
    }
}
