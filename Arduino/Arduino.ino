#include <Servo.h>

// --- Конфигурация Пинов и Сервоприводов ---
Servo servo1;
Servo servo2;
Servo servo3;
Servo servo4;

const int servoPin1 = 6;
const int servoPin2 = 9;
const int servoPin3 = 10;
const int servoPin4 = 11;

// Пины кнопок
const int buttonPin1 = 2;
const int buttonPin2 = 3;
const int buttonPin3 = 4;
const int buttonPin4 = 5;
const int buttonPin5 = 7;
const int buttonPin6 = 8;
const int buttonPin7 = 12;
const int buttonPin8 = 13;

// Константы углов
const int minAngle1 = 10;
const int maxAngle1 = 180;
const int minAngle2 = 0;
const int maxAngle2 = 16;
const int minAngle3 = 60;
const int maxAngle3 = 90;
const int minAngle4 = 60;
const int maxAngle4 = 90;

const int stepAngle = 1;

bool breakOthers = false;

// --- Режимы Работы Arduino ---
enum MotionMode { STOP_ALL,
                  ACTION_1,
                  ACTION_2,
                  ACTION_3,
                  ACTION_4,
                  ACTION_5,
                  ACTION_6,
                  ACTION_7 };
MotionMode currentMotionMode = STOP_ALL;

// Текущие углы
int servo1CurrentAngle = minAngle1;
int servo2CurrentAngle = minAngle2;
int servo3CurrentAngle = minAngle3;
int servo4CurrentAngle = minAngle4;

// --- Переменные для кнопок ---
int lastButton1State = HIGH;
int lastButton2State = HIGH;
int lastButton3State = HIGH;
int lastButton4State = HIGH;
int lastButton5State = HIGH;
int lastButton6State = HIGH;
int lastButton7State = HIGH;
int lastButton8State = HIGH;

MotionMode currentMode = STOP_ALL;
MotionMode lastMode = STOP_ALL;

void setup() {
  Serial.begin(9600);
  while (!Serial) { ; }
  Serial.println("Arduino System Initialized. Waiting for Server Commands.");

  servo1.attach(servoPin1);
  servo2.attach(servoPin2);
  servo3.attach(servoPin3);
  servo4.attach(servoPin4);

  pinMode(buttonPin1, INPUT_PULLUP);
  pinMode(buttonPin2, INPUT_PULLUP);
  pinMode(buttonPin3, INPUT_PULLUP);
  pinMode(buttonPin4, INPUT_PULLUP);
  pinMode(buttonPin5, INPUT_PULLUP);
  pinMode(buttonPin6, INPUT_PULLUP);
  pinMode(buttonPin7, INPUT_PULLUP);
  pinMode(buttonPin8, INPUT_PULLUP);

  servo1.write(minAngle1);
  servo2.write(minAngle2);
  servo3.write(minAngle3);
  servo4.write(minAngle4);

  servo1CurrentAngle = minAngle1;
  servo2CurrentAngle = minAngle2;
  servo3CurrentAngle = minAngle3;
  servo4CurrentAngle = minAngle4;
}

void loop() {
  currentMode = checkButtons();
  if (currentMode != lastMode) {
    lastMode = currentMode;
  }
  controlServo(currentMode);
  while (currentMode == lastMode) {
    currentMode = checkButtons();
    if (currentMode != lastMode) {
      lastMode = currentMode;
    }
    controlServo(currentMode);
  }
}

bool isSwitchMode() {
  currentMode = checkButtons();
  if (currentMode != lastMode) {
    lastMode = currentMode;
    return true;
  }
  return false;
}

void controlServo(MotionMode mode) {
  switch (mode) {
    case 1:
      stopAllServos();
      if (!breakOthers) servo4Forward();
      if (!breakOthers) servo3Forward();
      if (!breakOthers) servo1Forward();
      if (!breakOthers) servo4Backward();
      if (!breakOthers) servo1Backward();
      if (!breakOthers) servo3Backward();
      else {
        breakOthers = false;
        controlServo(currentMode);
        stopAllServos();
      }
      break;
    case 2:
      stopAllServos();
      if (!breakOthers) servo2Forward();
      if (!breakOthers) servo2Backward();
      else {
        breakOthers = false;
        controlServo(currentMode);
        stopAllServos();
      }
      break;
    case 3:
      stopAllServos();
      if (!breakOthers) servo1Forward();
      if (!breakOthers) servo1Backward();
      else {
        breakOthers = false;
        controlServo(currentMode);
        stopAllServos();
      }
      break;
    case 4:
      stopAllServos();
      if (!breakOthers) servo1Forward();
      if (!breakOthers) servo2Forward();
      if (!breakOthers) servo1Backward();
      if (!breakOthers) servo2Backward();
      else {
        breakOthers = false;
        controlServo(currentMode);
        stopAllServos();
      }
      break;
    case 5:
      stopAllServos();
      if (!breakOthers) servo4Forward();
      if (!breakOthers) servo3Forward();
      if (!breakOthers) servo4Backward();
      if (!breakOthers) servo3Backward();
      else {
        breakOthers = false;
        controlServo(currentMode);
        stopAllServos();
      }
      break;
    case 6:
      stopAllServos();
      if (!breakOthers) servo3Forward();
      if (!breakOthers) servo4Forward();
      if (!breakOthers) servo3Backward();
      if (!breakOthers) servo4Backward();
      else {
        breakOthers = false;
        controlServo(currentMode);
        stopAllServos();
      }
      stopAllServos();
      break;
    case 7:
      stopAllServos();
      if (!breakOthers) servo3Forward();
      if (!breakOthers) servo1Forward();
      if (!breakOthers) servo4Forward();
      if (!breakOthers) servo1Backward();
      if (!breakOthers) servo3Backward();
      if (!breakOthers) servo4Backward();
      else {
        breakOthers = false;
        controlServo(currentMode);
        stopAllServos();
      }
      break;
    case 0:
      stopAllServos();
      break;
  }
}

MotionMode checkButtons() {
  int currentButton1State = digitalRead(buttonPin1);
  int currentButton2State = digitalRead(buttonPin2);
  int currentButton3State = digitalRead(buttonPin3);
  int currentButton4State = digitalRead(buttonPin4);
  int currentButton5State = digitalRead(buttonPin5);
  int currentButton6State = digitalRead(buttonPin6);
  int currentButton7State = digitalRead(buttonPin7);
  int currentButton8State = digitalRead(buttonPin8);

  if (currentButton1State == LOW && lastButton1State == HIGH) {
    Serial.println("Local Button 1 Pressed!");
    return ACTION_1;
  }
  lastButton1State = currentButton1State;

  if (currentButton2State == LOW && lastButton2State == HIGH) {
    Serial.println("Local Button 2 Pressed!");
    return ACTION_2;
  }
  lastButton2State = currentButton2State;

  if (currentButton3State == LOW && lastButton3State == HIGH) {
    Serial.println("Local Button 3 Pressed!");
    return ACTION_3;
  }
  lastButton3State = currentButton3State;

  if (currentButton4State == LOW && lastButton4State == HIGH) {
    Serial.println("Local Button 4 Pressed!");
    return ACTION_4;
  }
  lastButton4State = currentButton4State;

  if (currentButton5State == LOW && lastButton5State == HIGH) {
    Serial.println("Local Button 5 Pressed!");
    return ACTION_5;
  }
  lastButton5State = currentButton5State;

  if (currentButton6State == LOW && lastButton6State == HIGH) {
    Serial.println("Local Button 6 Pressed!");
    return ACTION_6;
  }
  lastButton6State = currentButton6State;

  if (currentButton7State == LOW && lastButton7State == HIGH) {
    Serial.println("Local Button 7 Pressed!");
    return ACTION_7;
  }
  lastButton7State = currentButton7State;

  if (currentButton8State == LOW && lastButton8State == HIGH) {
    Serial.println("Local Button 8 Pressed!");
    return STOP_ALL;
  }
  lastButton8State = currentButton8State;

  return currentMode;
}

void stopAllServos() {
  while (servo1CurrentAngle > minAngle1) {
    servo1CurrentAngle -= stepAngle;
    servo1.write(servo1CurrentAngle);
    delay(2);
  }
  while (servo2CurrentAngle > minAngle2) {
    servo2CurrentAngle -= stepAngle;
    servo2.write(servo2CurrentAngle);
    delay(10);
  }
  while (servo3CurrentAngle > minAngle3) {
    servo3CurrentAngle -= stepAngle;
    servo3.write(servo3CurrentAngle);
    delay(10);
  }
  while (servo4CurrentAngle > minAngle4) {
    servo4CurrentAngle -= stepAngle;
    servo4.write(servo4CurrentAngle);
    delay(10);
  }

  servo1CurrentAngle = minAngle1;
  servo2CurrentAngle = minAngle2;
  servo3CurrentAngle = minAngle3;
  servo4CurrentAngle = minAngle4;

  Serial.println("All servos stopped.");
}

void servo1Forward() {
  while (servo1CurrentAngle < maxAngle1) {
    if (isSwitchMode()) {
      breakOthers = true;
      break;
    }
    servo1CurrentAngle += stepAngle;
    servo1.write(servo1CurrentAngle);
    delay(5);
  }
}

void servo1Backward() {
  while (servo1CurrentAngle > minAngle1) {
    if (isSwitchMode()) {
      breakOthers = true;
      break;
    }
    servo1CurrentAngle -= stepAngle;
    servo1.write(servo1CurrentAngle);
    delay(5);
  }
}

void servo2Forward() {
  while (servo2CurrentAngle < maxAngle2) {
    if (isSwitchMode()) {
      breakOthers = true;
      break;
    }
    servo2CurrentAngle += stepAngle;
    servo2.write(servo2CurrentAngle);
    delay(20);
  }
}

void servo2Backward() {
  while (servo2CurrentAngle > minAngle2) {
    if (isSwitchMode()) {
      breakOthers = true;
      break;
    }
    servo2CurrentAngle -= stepAngle;
    servo2.write(servo2CurrentAngle);
    delay(20);
  }
}

void servo3Forward() {
  while (servo3CurrentAngle < maxAngle3) {
    if (isSwitchMode()) {
      breakOthers = true;
      break;
    }
    servo3CurrentAngle += stepAngle;
    servo3.write(servo3CurrentAngle);
    delay(20);
  }
}

void servo3Backward() {
  while (servo3CurrentAngle > minAngle3) {
    if (isSwitchMode()) {
      breakOthers = true;
      break;
    }
    servo3CurrentAngle -= stepAngle;
    servo3.write(servo3CurrentAngle);
    delay(20);
  }
}

void servo4Forward() {
  while (servo4CurrentAngle < maxAngle4) {
    if (isSwitchMode()) {
      breakOthers = true;
      break;
    }
    servo4CurrentAngle += stepAngle;
    servo4.write(servo4CurrentAngle);
    delay(20);
  }
}

void servo4Backward() {
  while (servo4CurrentAngle > minAngle4) {
    if (isSwitchMode()) {
      breakOthers = true;
      break;
    }
    servo4CurrentAngle -= stepAngle;
    servo4.write(servo4CurrentAngle);
    delay(20);
  }
}
