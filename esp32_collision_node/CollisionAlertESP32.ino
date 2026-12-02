
#include <Wire.h>

// HC-SR04 pins
#define TRIG_PIN 5
#define ECHO_PIN 18

// MPU6050 address
#define MPU_ADDR 0x68

const char* DEVICE_ID = "ESP32_FRONT_01";

int16_t ax, ay, az;

float readDistance() {
  digitalWrite(TRIG_PIN, LOW);
  delayMicroseconds(2);

  digitalWrite(TRIG_PIN, HIGH);
  delayMicroseconds(10);
  digitalWrite(TRIG_PIN, LOW);

  long duration = pulseIn(ECHO_PIN, HIGH, 30000);

  if (duration == 0) {
    return 999.0;
  }

  return duration * 0.0343 / 2.0;
}

bool readAcceleration(float &accelG) {
  Wire.beginTransmission(MPU_ADDR);
  Wire.write(0x3B);

  if (Wire.endTransmission(false) != 0) {
    return false;
  }

  if (Wire.requestFrom(MPU_ADDR, 6, true) != 6) {
    return false;
  }

  ax = (int16_t)(Wire.read() << 8 | Wire.read());
  ay = (int16_t)(Wire.read() << 8 | Wire.read());
  az = (int16_t)(Wire.read() << 8 | Wire.read());

  // MPU6050 default accelerometer range: +/- 2g
  float x = ax / 16384.0;
  float y = ay / 16384.0;
  float z = az / 16384.0;

  // Total acceleration magnitude
  accelG = sqrt(x * x + y * y + z * z);

  return true;
}

void setup() {
  Serial.begin(115200);

  pinMode(TRIG_PIN, OUTPUT);
  pinMode(ECHO_PIN, INPUT);

  Wire.begin(21, 22);

  // Wake up MPU6050
  Wire.beginTransmission(MPU_ADDR);
  Wire.write(0x6B);
  Wire.write(0);
  Wire.endTransmission(true);

  delay(500);
}

void loop() {
  float distanceCm = readDistance();
  float accelG = 1.0;

  if (readAcceleration(accelG)) {
    Serial.print(DEVICE_ID);
    Serial.print(",");
    Serial.print(distanceCm, 2);
    Serial.print(",");
    Serial.println(accelG, 3);
  } else {
    Serial.println("MPU_ERROR");
  }

  delay(300);
}
