#include <WiFi.h>
#include <HTTPClient.h>
#include <ArduinoJson.h>
#include <Wire.h>
#include <LiquidCrystal_I2C.h>


#define HUMIDITE_PIN 34
#define TRIG_PIN     5
#define ECHO_PIN     18
#define RELAIS_PIN   27
LiquidCrystal_I2C lcd(0x27, 16, 2);


const char* ssid = "TUNISIETELECOM-2.4G-DAp9";
const char* password = "Z9u9pwZC";
String serverUrl = "http://192.168.100.7:8082";
String adresseMac = "";
String modeFonctionnement = "AUTOMATIQUE";

bool etatPompeManuel = false;
int seuilHumiditeMin = 30;
int seuilHumiditeMax = 70;
float seuilNiveauEauMin = 20.0;
float seuilNiveauEauMax = 100.0;
int dureeMaxPompeSecondes = 30;
int intervalleLectureSecondes = 10;
bool planningActif = true;

int humiditeSol = 0;
float niveauEau = 0.0;

float hauteurReservoirCm = 20.0;

bool etatPompe = false;
unsigned long tempsDebutPompe = 0;

// Si ton relais est actif LOW, mets true
bool relaisActifLow = false;

void setup() {
  Serial.begin(115200);

  lcd.init();
  lcd.backlight();
  lcd.setCursor(0, 0);
  lcd.print("AquaSmart");
  lcd.setCursor(0, 1);
  lcd.print("Demarrage...");
  delay(2000);
  lcd.clear();


  pinMode(HUMIDITE_PIN, INPUT);
  pinMode(TRIG_PIN, OUTPUT);
  pinMode(ECHO_PIN, INPUT);
  pinMode(RELAIS_PIN, OUTPUT);

  desactiverPompe();

  connecterWiFi();

  adresseMac = WiFi.macAddress();
  Serial.print("Adresse MAC ESP32 : ");
  Serial.println(adresseMac);
}

void loop() {
  if (WiFi.status() != WL_CONNECTED) {
    connecterWiFi();
  }

  lireCapteurs();

  recupererConfigurationDepuisBackend();

  gererPompe();

  envoyerMesureAuBackend();

  afficherEtatSysteme();

    afficherLCD();

  delay(intervalleLectureSecondes * 1000);
}

void connecterWiFi() {
  Serial.println("Connexion au WiFi...");
  WiFi.begin(ssid, password);

  int tentative = 0;

  while (WiFi.status() != WL_CONNECTED && tentative < 30) {
    delay(500);
    Serial.print(".");
    tentative++;
  }

  Serial.println();

  if (WiFi.status() == WL_CONNECTED) {
    Serial.println("WiFi connecté avec succès !");
    Serial.print("Adresse IP : ");
    Serial.println(WiFi.localIP());
  } else {
    Serial.println("Erreur : impossible de se connecter au WiFi.");
  }
}

void lireCapteurs() {
  humiditeSol = lireHumiditeSol();
  niveauEau = lireNiveauEau();

  Serial.print("Humidité sol : ");
  Serial.print(humiditeSol);
  Serial.println(" %");

  Serial.print("Niveau eau : ");
  Serial.print(niveauEau);
  Serial.println(" %");
}
int lireHumiditeSol() {
  int valeurBrute = analogRead(HUMIDITE_PIN);

  /*
     Calibration à adapter selon ton capteur :
     - dans l'air / sol sec : valeur proche de 4095
     - dans l'eau / sol humide : valeur plus faible
  */
  int valeurSeche = 4095;
  int valeurHumide = 1200;

  int pourcentage = map(valeurBrute, valeurSeche, valeurHumide, 0, 100);

  if (pourcentage < 0) pourcentage = 0;
  if (pourcentage > 100) pourcentage = 100;

  Serial.print("Valeur brute humidité : ");
  Serial.println(valeurBrute);

  return pourcentage;
}

float lireNiveauEau() {
  digitalWrite(TRIG_PIN, LOW);
  delayMicroseconds(2);

  digitalWrite(TRIG_PIN, HIGH);
  delayMicroseconds(10);
  digitalWrite(TRIG_PIN, LOW);

  long duree = pulseIn(ECHO_PIN, HIGH, 30000);

  if (duree == 0) {
    Serial.println("Erreur : aucune réponse du capteur ultrason.");
    return 0;
  }

  float distanceCm = duree * 0.034 / 2.0;

  /*
     Si le capteur est en haut du réservoir :
     - distance petite = réservoir plein
     - distance grande = réservoir vide
  */
  float niveau = ((hauteurReservoirCm - distanceCm) / hauteurReservoirCm) * 100.0;

  if (niveau < 0) niveau = 0;
  if (niveau > 100) niveau = 100;

  Serial.print("Distance eau : ");
  Serial.print(distanceCm);
  Serial.println(" cm");

  return niveau;
}

void recupererConfigurationDepuisBackend() {
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("WiFi non connecté : impossible de récupérer la configuration.");
    return;
  }

  HTTPClient http;

  String url = serverUrl + "/api/esp32/config/" + adresseMac;

  Serial.print("GET config : ");
  Serial.println(url);

  http.begin(url);

  int httpCode = http.GET();

  if (httpCode == 200) {
    String payload = http.getString();

    Serial.println("Configuration reçue :");
    Serial.println(payload);

    StaticJsonDocument<768> doc;
    DeserializationError error = deserializeJson(doc, payload);

    if (error) {
      Serial.print("Erreur JSON config : ");
      Serial.println(error.c_str());
      http.end();
      return;
    }

    modeFonctionnement = doc["modeFonctionnement"] | "AUTOMATIQUE";
    etatPompeManuel = doc["etatPompeManuel"] | false;

    seuilHumiditeMin = doc["seuilHumiditeMin"] | 30;
    seuilHumiditeMax = doc["seuilHumiditeMax"] | 70;

    seuilNiveauEauMin = doc["seuilNiveauEauMin"] | 20.0;
    seuilNiveauEauMax = doc["seuilNiveauEauMax"] | 100.0;

    dureeMaxPompeSecondes = doc["dureeMaxPompeSecondes"] | 30;
    intervalleLectureSecondes = doc["intervalleLectureSecondes"] | 10;

    planningActif = doc["planningActif"] | true;

  } else {
    Serial.print("Erreur récupération config. HTTP code : ");
    Serial.println(httpCode);
  }

  http.end();
}
void gererPompe() {
  Serial.println("----- DECISION POMPE -----");

  if (modeFonctionnement == "MANUEL") {
    gererModeManuel();
    return;
  }

  if (modeFonctionnement == "AUTOMATIQUE") {
    gererModeAutomatique();
    return;
  }

  Serial.println("Mode inconnu. Pompe arrêtée par sécurité.");
  desactiverPompe();
}

void gererModeManuel() {
  Serial.println("Mode : MANUEL");

  if (etatPompeManuel) {
    if (niveauEau <= seuilNiveauEauMin) {
      Serial.println("Niveau d'eau faible. Pompe bloquée même en mode manuel.");
      desactiverPompe();
      return;
    }

    activerPompe();
    Serial.println("Pompe activée depuis l'application.");
  } else {
    desactiverPompe();
    Serial.println("Pompe désactivée depuis l'application.");
  }

  verifierDureeMaxPompe();
}

void gererModeAutomatique() {
  Serial.println("Mode : AUTOMATIQUE");

  if (!planningActif) {
    Serial.println("Planning inactif actuellement.");
    desactiverPompe();
    return;
  }

  if (niveauEau <= seuilNiveauEauMin) {
    Serial.println("Niveau d'eau faible. Arrêt de la pompe.");
    desactiverPompe();
    return;
  }

  if (humiditeSol < seuilHumiditeMin) {
    Serial.println("Sol sec. Activation pompe.");
    activerPompe();
  }

  if (humiditeSol >= seuilHumiditeMax) {
    Serial.println("Humidité suffisante. Arrêt pompe.");
    desactiverPompe();
  }

  verifierDureeMaxPompe();
}
void activerPompe() {
  if (!etatPompe) {
    if (relaisActifLow) {
      digitalWrite(RELAIS_PIN, LOW);
    } else {
      digitalWrite(RELAIS_PIN, HIGH);
    }

    etatPompe = true;
    tempsDebutPompe = millis();

    Serial.println("Pompe ON");
  }
}

void desactiverPompe() {
  if (relaisActifLow) {
    digitalWrite(RELAIS_PIN, HIGH);
  } else {
    digitalWrite(RELAIS_PIN, LOW);
  }

  if (etatPompe) {
    Serial.println("Pompe OFF");
  }

  etatPompe = false;
}
void verifierDureeMaxPompe() {
  if (etatPompe) {
    unsigned long dureePompe = (millis() - tempsDebutPompe) / 1000;

    if (dureePompe >= dureeMaxPompeSecondes) {
      Serial.println("Sécurité : durée maximale de pompe atteinte.");
      desactiverPompe();
    }
  }
}

void envoyerMesureAuBackend() {
  if (WiFi.status() != WL_CONNECTED) {
    Serial.println("WiFi non connecté : mesure non envoyée.");
    return;
  }

  HTTPClient http;

  String url = serverUrl + "/api/esp32/mesure";

  http.begin(url);
  http.addHeader("Content-Type", "application/json");

  StaticJsonDocument<256> doc;

  doc["adresseMac"] = adresseMac;
  doc["humiditeSol"] = humiditeSol;
  doc["niveauEau"] = niveauEau;
  doc["etatPompe"] = etatPompe;

  String json;
  serializeJson(doc, json);

  Serial.print("POST mesure : ");
  Serial.println(json);

  int httpCode = http.POST(json);

  if (httpCode > 0) {
    Serial.print("Réponse POST mesure HTTP : ");
    Serial.println(httpCode);

    String response = http.getString();
    Serial.println(response);
  } else {
    Serial.print("Erreur POST mesure : ");
    Serial.println(http.errorToString(httpCode));
  }

  http.end();
}

void afficherEtatSysteme() {
  Serial.println("========== ETAT SYSTEME ==========");
  Serial.print("MAC : ");
  Serial.println(adresseMac);

  Serial.print("Mode : ");
  Serial.println(modeFonctionnement);

  Serial.print("Planning actif : ");
  Serial.println(planningActif ? "OUI" : "NON");

  Serial.print("Etat pompe manuel : ");
  Serial.println(etatPompeManuel ? "ON" : "OFF");

  Serial.print("Etat pompe réel : ");
  Serial.println(etatPompe ? "ON" : "OFF");

  Serial.print("Humidité : ");
  Serial.print(humiditeSol);
  Serial.println(" %");

  Serial.print("Niveau eau : ");
  Serial.print(niveauEau);
  Serial.println(" %");

  Serial.print("Seuil humidité min : ");
  Serial.print(seuilHumiditeMin);
  Serial.println(" %");

  Serial.print("Seuil humidité max : ");
  Serial.print(seuilHumiditeMax);
  Serial.println(" %");

  Serial.print("Seuil niveau eau min : ");
  Serial.print(seuilNiveauEauMin);
  Serial.println(" %");

  Serial.print("Intervalle lecture : ");
  Serial.print(intervalleLectureSecondes);
  Serial.println(" secondes");

  Serial.println("==================================");
}

void afficherLCD() {

  lcd.clear();

  // Ligne 1
  lcd.setCursor(0, 0);

  if (humiditeSol >= seuilHumiditeMin) {
    lcd.print("Sol: Humide");
  } else {
    lcd.print("Sol: Sec");
  }

  // Ligne 2
  lcd.setCursor(0, 1);

  if (etatPompe) {
    lcd.print("P:ON ");
  } else {
    lcd.print("P:OFF ");
  }

  if (niveauEau > seuilNiveauEauMin) {
    lcd.print("R:OK");
  } else {
    lcd.print("R:VIDE");
  }
}
