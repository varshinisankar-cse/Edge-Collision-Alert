# Edge Collision Alert System

## Overview
The Edge Collision Alert System is an ESP32-based prototype designed to detect nearby obstacles and monitor sudden movement using sensors. It combines embedded hardware with a Java RMI backend to process sensor readings and generate collision alerts.

## Technologies Used
- ESP32
- HC-SR04 Ultrasonic Sensor
- MPU6050 Accelerometer
- Arduino IDE
- C++
- Java RMI
- MySQL
- JDBC

## Hardware Components
- ESP32 Development Board
- HC-SR04 Ultrasonic Sensor
- MPU6050 Accelerometer and Gyroscope
- Breadboard
- Jumper wires
- Resistors

## ESP32 Pin Connections

| Component | ESP32 Pin |
|---|---|
| HC-SR04 TRIG | D5 |
| HC-SR04 ECHO | D18 |
| MPU6050 SDA | D21 |
| MPU6050 SCL | D22 |

**MPU6050 I2C Address:** `0x68`

## Working Principle
1. The HC-SR04 ultrasonic sensor measures the distance to nearby obstacles.
2. The MPU6050 measures acceleration and detects movement.
3. The ESP32 processes the sensor readings.
4. Sensor data is transmitted to the Java backend through serial communication.
5. The Java RMI backend processes collision-related information.
6. MySQL is used to store relevant collision data.

## Software Architecture
- **ESP32:** Collects sensor readings.
- **Java RMI:** Handles communication between system components.
- **JDBC:** Connects the Java backend to MySQL.
- **MySQL:** Stores collision-related information.

## Project Structure

```text
Edge-Collision-Alert/
│
├── CollisionAlertESP32.ino
├── CircularTelemetryBuffer.java
├── CollisionAlertServer.java
├── CollisionAlertService.java
├── CollisionEvent.java
├── CollisionTestClient.java
└── Esp32RmiBridge.java
```

## Project Objective
To develop a low-cost collision detection prototype that combines real-time sensor monitoring with backend processing and alert generation.

## Project Status
Hardware integration and Java backend development are in progress.
