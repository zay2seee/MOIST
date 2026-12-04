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
