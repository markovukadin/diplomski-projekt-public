#include <Arduino.h>
#include <WiFi.h>
#include <PubSubClient.h>
#include <ArduinoJson.h>
#include <PZEM004Tv30.h>
#include <Preferences.h>


const char* ssid = "SSID Mreže";
const char* password = "Zaporka mreže";

const char* mqtt_host = "127.0.0.1";
const int mqtt_port = 1883;
const char* mqtt_user = "admin";
const char* mqtt_pass = "diplomskiprojekt";

const char* socket_id = "socket-001";
const char* command_topic = "sockets/+/command";


WiFiClient wifiClient;
JsonDocument doc;
PubSubClient mqtt(wifiClient);
PZEM004Tv30 pzem(Serial2, 16, 17);
const int relayPin = 13;
unsigned long lastTelemetryMs = 0;
bool isOn = false;
Preferences preferences;


void connectWifi();
void connectMqtt();
void mqttCallback(char* topic, byte* payload, unsigned int length);
void handleCommand(const String& message);
void publishTelemetry();


void setup(){
  Serial.begin(115200);
  connectWifi();

  mqtt.setServer(mqtt_host, mqtt_port);
  mqtt.setCallback(mqttCallback);

  pinMode(relayPin, OUTPUT);
  digitalWrite(relayPin, LOW);
  preferences.begin("diplomski-projekt", false);

  isOn = preferences.getBool("socket-state", false);
  if (isOn) {
    digitalWrite(relayPin, HIGH);
  }
}

void loop() {
  connectWifi();
  connectMqtt();
  mqtt.loop();

  if(millis() - lastTelemetryMs > 5000){
    lastTelemetryMs = millis();
    publishTelemetry();
  }
}

void connectWifi(){
  if (WiFi.status() == WL_CONNECTED) return;

  Serial.print("Connecting to WiFi SSID: ");
  WiFi.mode(WIFI_STA);
  WiFi.begin(ssid, password);

  while(WiFi.status() != WL_CONNECTED){
    delay(1000);
    Serial.print(".");
  }
  Serial.print("WiFi connected");
}

void connectMqtt(){
  if(mqtt.connected()) return;

  String clientId = "esp32-client-" + String((uint32_t)ESP.getEfuseMac(), HEX);

  while(!mqtt.connected()){
    Serial.print("Connecting to MQTT broker...");
    if(mqtt.connect(clientId.c_str(), mqtt_user, mqtt_pass)){
      Serial.println("connected");
      mqtt.subscribe(command_topic, 1);
    } else {
      Serial.print("MQTT connect failed, rc=");
      Serial.print(mqtt.state());
      Serial.println(" try again in 2 seconds");
      delay(2000);
    }
  }
}

void mqttCallback(char* topic, byte* payload, unsigned int length){
  String message;
  message.reserve(length);
  for(unsigned int i = 0; i < length; i++){
    message += (char)payload[i];
  }
  message.trim();
  Serial.printf("Message arrived on topic: %s. Message: %s\n", topic, message.c_str());

  if(String(topic) == "sockets/" + String(socket_id) + "/command"){
    handleCommand(message);
    return;
  }
}

void handleCommand(const String& command){
  JsonDocument cmd;
  if (deserializeJson(cmd, command)){
    return;
  }

  const char* commandType = cmd["commandType"];
  const char* value = cmd["commandValue"];

  if(String(commandType) == "TURN"){
    isOn = (String(value) == "ON");
    digitalWrite(relayPin, isOn ? HIGH : LOW);
    preferences.putBool("socket-state", isOn);
    preferences.end();
    publishTelemetry();
  }
}

void publishTelemetry(){
  float voltage = pzem.voltage();
  float current = pzem.current();
  float power = pzem.power();
  float energy = pzem.energy();

  String topic = "sockets/" + String(socket_id) + "/status/response";
  doc["socketId"]= socket_id;
  doc["state"] = isOn;

  doc["power"]   = isnan(power)   ? String(0) : String(power);
  doc["voltage"] = isnan(voltage) ? String(0) : String(voltage);
  doc["current"] = isnan(current) ? String(0) : String(current);
  doc["energy"]  = isnan(energy)  ? String(0) : String(energy);

  char buffer[256];
  serializeJson(doc, buffer);
  mqtt.publish(topic.c_str(), buffer);
  doc.clear();
}
