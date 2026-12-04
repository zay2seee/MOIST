#include <ESP8266WiFi.h>
#include <ESP8266WebServer.h>
#include <SoftwareSerial.h>

SoftwareSerial mega(14, -1);   // D5 = GPIO14
ESP8266WebServer server(80);
String latest = "0,0,0,0";
String buf;

const char page[] PROGMEM = R"(
<meta name=viewport content="width=device-width,initial-scale=1">
<body style="font-family:sans-serif;background:#111;color:#0f0">
<h2>Sensor Dashboard</h2>
<div id=d style="font-size:2em"></div>
<script>
setInterval(async()=>{
  let t=await (await fetch('/data')).text();
  let v=t.split(',');
  document.getElementById('d').innerHTML=
   v.map((x,i)=>'Sensor '+(i+1)+': '+x).join('<br>');
},1000);
</script>)";

void setup() {
  mega.begin(4800);
  pinMode(14, INPUT_PULLUP);   // makes the HIGH level
  WiFi.softAP("MEGA-DASH", "12345678");
  server.on("/", []() { server.send_P(200, "text/html", page); });
  server.on("/data", []() { server.send(200, "text/plain", latest); });
  server.begin();
}

void loop() {
  server.handleClient();
  while (mega.available()) {
    char c = mega.read();
    if (c == '\n') { buf.trim(); if (buf.length()) latest = buf; buf = ""; }
    else buf += c;
  }
}