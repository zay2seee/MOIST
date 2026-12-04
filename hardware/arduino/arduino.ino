#include <Arduino.h>

#define PIN_TDS       A1
#define PIN_TURBIDITY A2
#define PIN_PH        A3

const float VREF = 5.0;       // Arduino Uno uses 5 volts
const float TEMPERATURE = 25; // Replace with live reading once the temp sensor arrives

// pH calibration constants (replace with your own measured values)
const float PH_NEUTRAL_VOLTAGE = 2.5;   // voltage measured in pH 7 buffer
const float PH_VOLTS_PER_UNIT  = 0.18;  // voltage change per 1 pH unit

// Median of 30 readings (used for TDS)
int readMedianValue(int pin) {
  const int samples = 30;
  int values[samples];

  for (int i = 0; i < samples; i++) {
    values[i] = analogRead(pin);
    delay(10);
  }

  // Sort the readings
  for (int i = 0; i < samples - 1; i++) {
    for (int j = i + 1; j < samples; j++) {
      if (values[i] > values[j]) {
        int temporary = values[i];
        values[i] = values[j];
        values[j] = temporary;
      }
    }
  }

  return values[samples / 2];
}

// Round a float to a given number of decimal places
float round_to_dp(float in_value, int decimal_place) {
  float multiplier = powf(10.0f, decimal_place);
  return roundf(in_value * multiplier) / multiplier;
}

void setup() {
  Serial.begin(9600);
}

void loop() {
  // ---------- TDS ----------
  int tdsRaw = readMedianValue(PIN_TDS);
  float tdsVoltage = tdsRaw * VREF / 1024.0;

  float compensationCoefficient = 1.0 + 0.02 * (TEMPERATURE - 25.0);
  float compensatedVoltage = tdsVoltage / compensationCoefficient;

  float tdsValue =
    (133.42 * pow(compensatedVoltage, 3)
    
255.86 * pow(compensatedVoltage, 2)+ 857.39 * compensatedVoltage) * 0.5;

  // ---------- Turbidity ----------
  float turbVoltage = 0;
  for (int i = 0; i < 800; i++) {
    turbVoltage += ((float)analogRead(PIN_TURBIDITY) / 1023.0) * 5.0;
  }
  turbVoltage = turbVoltage / 800.0;
  turbVoltage = round_to_dp(turbVoltage, 2);

  float ntu;
  if (turbVoltage < 2.5) {
    ntu = 3000;
  } else {
    ntu = -1120.4 * turbVoltage * turbVoltage
          + 5742.3 * turbVoltage
          
4353.8;
  if (ntu < 0) ntu = 0;  // clear water can compute slightly negative}

  // ---------- pH ----------
  int phRaw = readMedianValue(PIN_PH);
  float phVoltage = phRaw * VREF / 1023.0;
  float phValue = 7.0 + ((PH_NEUTRAL_VOLTAGE - phVoltage) / PH_VOLTS_PER_UNIT);

  // ---------- Output ----------
  Serial.print("TDS: ");
  Serial.print(tdsValue, 0);
  Serial.print(" ppm (");
  Serial.print(tdsVoltage, 2);
  Serial.print(" V)  |  Turbidity: ");
  Serial.print(ntu, 0);
  Serial.print(" NTU (");
  Serial.print(turbVoltage, 2);
  Serial.print(" V)  |  pH: ");
  Serial.print(phValue, 2);
  Serial.print(" (");
  Serial.print(phVoltage, 2);
  Serial.println(" V)");

  delay(1000);
}
const int TX_PIN = 4;

void sendByte(uint8_t b) {
  noInterrupts();
  pinMode(TX_PIN, OUTPUT); digitalWrite(TX_PIN, LOW);      // start bit
  delayMicroseconds(200);
  for (int i = 0; i < 8; i++) {
    if (b & (1 << i)) pinMode(TX_PIN, INPUT);              // HIGH = let go
    else { pinMode(TX_PIN, OUTPUT); digitalWrite(TX_PIN, LOW); }
    delayMicroseconds(200);
  }
  pinMode(TX_PIN, INPUT);                                  // stop bit
  delayMicroseconds(200);
  interrupts();
}

void sendLine(String s) {
  for (unsigned i = 0; i < s.length(); i++) sendByte(s[i]);
  sendByte('\n');
}

void setup() { pinMode(TX_PIN, INPUT); }

void loop() {
  String s = String(analogRead(A0)) + "," + analogRead(A1) + "," +
             analogRead(A2) + "," + analogRead(A3);
  sendLine(s);
  delay(1000);
}