
import com.fazecast.jSerialComm.SerialPort;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.atomic.AtomicReference;

public class Esp32RmiBridge {

    private static final String POWERSHELL =
            "C:\\Windows\\System32\\WindowsPowerShell\\v1.0\\powershell.exe";

    private static final AtomicReference<String> pendingSpeech =
            new AtomicReference<>(null);

    private static String currentLevel = "";

    private static void startSpeechService() {

        Thread speechThread = new Thread(() -> {

            try {
                ProcessBuilder builder = new ProcessBuilder(
                        POWERSHELL,
                        "-NoProfile",
                        "-Command",
                        "Add-Type -AssemblyName System.Speech; " +
                                "$s = New-Object System.Speech.Synthesis.SpeechSynthesizer; " +
                                "while ($true) { " +
                                "$message = [Console]::In.ReadLine(); " +
                                "if ($null -eq $message) { break }; " +
                                "$s.Speak($message); " +
                                "}"
                );

                Process process = builder.start();

                try (BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(
                                process.getOutputStream(),
                                StandardCharsets.UTF_8))) {

                    while (true) {

                        String message = pendingSpeech.getAndSet(null);

                        if (message == null) {
                            Thread.sleep(100);
                            continue;
                        }

                        writer.write(message);
                        writer.newLine();
                        writer.flush();
                    }
                }

            } catch (Exception e) {
                System.out.println("Speech error: " + e.getMessage());
            }

        });

        speechThread.setDaemon(true);
        speechThread.start();
    }

    private static void announce(String message) {
        pendingSpeech.set(message);
    }

    private static void updateVoice(double distanceCm) {

        if (distanceCm <= 0 || distanceCm >= 999) {
            return;
        }

        if (currentLevel.isEmpty()) {

            currentLevel = distanceCm <= 100 ? "DANGER" : "SAFE";

            announce(
                    currentLevel.equals("SAFE")
                            ? "Vehicle is safe. No immediate obstacle detected."
                            : "Warning! Object very close. Stop the vehicle!"
            );

            return;
        }

        if (currentLevel.equals("SAFE") && distanceCm <= 100) {

            currentLevel = "DANGER";

            announce(
                    "Warning! Object very close. Stop the vehicle!"
            );

        } else if (currentLevel.equals("DANGER") && distanceCm > 110) {

            currentLevel = "SAFE";

            announce(
                    "Vehicle is safe. No immediate obstacle detected."
            );
        }
    }

    public static void main(String[] args) throws Exception {

        startSpeechService();

        Registry registry =
                LocateRegistry.getRegistry("localhost", 1099);

        CollisionAlertService service =
                (CollisionAlertService)
                        registry.lookup("CollisionAlertService");

        System.out.println("Connected to CollisionAlert RMI Server.");

        SerialPort port = SerialPort.getCommPort("COM3");

        port.setComPortParameters(
                115200, 8,
                SerialPort.ONE_STOP_BIT,
                SerialPort.NO_PARITY
        );

        port.setComPortTimeouts(
                SerialPort.TIMEOUT_READ_SEMI_BLOCKING,
                1000, 0
        );

        if (!port.openPort()) {
            System.out.println("Could not open COM3.");
            return;
        }

        System.out.println("ESP32 connected on COM3.");
        System.out.println("Waiting for sensor readings...");

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        port.getInputStream(),
                        StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {

                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] values = line.split(",");

                if (values.length != 3) {
                    continue;
                }

                try {
                    String deviceId = values[0].trim();

                    double distanceCm =
                            Double.parseDouble(values[1].trim());

                    double accelG =
                            Double.parseDouble(values[2].trim());

                    String result = service.reportTelemetry(
                            deviceId,
                            distanceCm,
                            accelG
                    );

                    System.out.println(result);

                    updateVoice(distanceCm);

                } catch (NumberFormatException e) {
                    System.out.println("Invalid sensor data: " + line);

                } catch (Exception e) {
                    System.out.println(
                            "Processing error: " + e.getMessage()
                    );
                }
            }

        } finally {
            port.closePort();
            System.out.println("ESP32 connection closed.");
        }
    }
}
