import java.io.Serializable;

public class CollisionEvent implements Serializable {
    private static final long serialVersionUID = 1L;
    public final String deviceId;
    public final double distanceCm;
    public final double accelG;
    public final String riskLevel;
    public final long timestampMs;

    public CollisionEvent(String deviceId, double distanceCm, double accelG, String riskLevel, long timestampMs) {
        this.deviceId = deviceId;
        this.distanceCm = distanceCm;
        this.accelG = accelG;
        this.riskLevel = riskLevel;
        this.timestampMs = timestampMs;
    }
}
