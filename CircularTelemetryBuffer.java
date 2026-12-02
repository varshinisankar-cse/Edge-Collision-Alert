public class CircularTelemetryBuffer {
    private final CollisionEvent[] buffer;
    private int head = 0;
    private int count = 0;

    public CircularTelemetryBuffer(int capacity) {
        this.buffer = new CollisionEvent[capacity];
    }

    public synchronized void add(CollisionEvent event) {
        buffer[head] = event;
        head = (head + 1) % buffer.length;
        if (count < buffer.length) {
            count++;
        }
    }

    public synchronized CollisionEvent latest() {
        if (count == 0) return null;
        int idx = (head - 1 + buffer.length) % buffer.length;
        return buffer[idx];
    }
}